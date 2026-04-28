package com.sisyphe.share

import android.content.DialogInterface
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import android.graphics.drawable.Drawable
import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.Window
import android.view.WindowManager
import android.widget.LinearLayout
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.app.ActivityCompat
import androidx.core.view.get
import androidx.core.view.marginLeft
import androidx.core.view.marginRight
import androidx.fragment.app.DialogFragment
import androidx.fragment.app.FragmentManager
import androidx.lifecycle.lifecycleScope
import com.pocket.doraemon.screenWidth
import com.sisyphe.framework.BitmapUtil
import com.sisyphe.framework.R
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.databinding.LibShareLayoutSisypheShareFrameworkBinding
import com.sisyphe.framework.databinding.LibShareLayoutSisypheShareFrameworkNaviBarBinding
import com.sisyphe.framework.dialog.PermissionDescriptionDialog
import com.sisyphe.framework.dialog.PermissionDescriptionDialogHelper
import com.sisyphe.framework.event.PermissionsResultEvent
import com.sisyphe.framework.image.blurSrcImage
import com.sisyphe.framework.image.loadSrcImage
import com.sisyphe.framework.utils.BitmapUtils
import com.sisyphe.framework.utils.QRCodeCreate
import com.sisyphe.framework.view.SisypheFragmentDialog
import com.sisyphe.framework.workmanager.viewModel.FileOperatorViewModel
import com.sisyphe.share.bean.ShareEnum
import com.sisyphe.share.listener.ClickShareListener
import com.sisyphe.share.utils.ShareUtils
import com.sisyphe.toolkit.roundPx
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.greenrobot.eventbus.EventBus
import org.greenrobot.eventbus.Subscribe
import org.greenrobot.eventbus.ThreadMode
import javax.inject.Inject


/**
 * 分享主框架
 */
@AndroidEntryPoint
abstract class ShareFrameworkDialog(
    private val mantleColor: String?,
    private val shareListener: ClickShareListener?,
    private val activity: AppCompatActivity,
    private var block: ((ShareEnum.DestType) -> Unit)?,
) : DialogFragment(), CoroutineScope by MainScope() {

    var posterBmp: Bitmap? = null

    private var bgBlurMantle: View? = null

    var manager: FragmentManager? = null

    /**
     * 原图地址
     */
    var imgUrl = ""

    var binding: LibShareLayoutSisypheShareFrameworkBinding? = null

    private var bindingX: LibShareLayoutSisypheShareFrameworkNaviBarBinding? = null

    @Inject
    lateinit var fileOperatorViewModel: FileOperatorViewModel

    private var isBottomPadding = true

    abstract fun getCustomView(): View?

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setStyle(STYLE_NORMAL, android.R.style.Theme_Translucent_NoTitleBar_Fullscreen)
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        binding = LibShareLayoutSisypheShareFrameworkBinding.inflate(inflater, container, false)
        bindingX = binding?.libShareLayoutSisypheShareFrameworkNaviBarLayout

        if (mantleColor != null) {
            binding?.libFrameworkSharePosterMantle?.setBackgroundColor(Color.parseColor(mantleColor))
            bgBlurMantle?.visibility = View.GONE
            binding?.libFrameworkShareBlurLayout?.visibility = View.GONE
            binding?.libShareIvBg?.visibility = View.GONE
        }

        //自定义分享布局处理
        if (getCustomView() == null) {
            binding?.libFrameworkShareCustomLayout?.visibility = View.GONE
            binding?.libFrameworkSharePosterLayout?.visibility = View.VISIBLE
        } else {
            binding?.libFrameworkShareCustomLayout?.visibility = View.VISIBLE
            binding?.libFrameworkSharePosterLayout?.visibility = View.GONE

            val customLayoutParams = ConstraintLayout.LayoutParams(ConstraintLayout.LayoutParams.MATCH_PARENT, ConstraintLayout.LayoutParams.MATCH_PARENT)
            binding?.libFrameworkShareCustomLayout?.apply {
                removeAllViews()
                addView(getCustomView(), customLayoutParams)
            }
        }

        bindingX?.libFrameworkShareNaviPoster?.visibility = View.GONE

        equally()

        return binding?.root
    }

    override fun onDestroy() {
        binding = null
        bindingX = null
        super.onDestroy()
    }

    override fun onActivityCreated(savedInstanceState: Bundle?) {
        super.onActivityCreated(savedInstanceState)
        EventBus.getDefault().register(this)
        val window = dialog?.window
        specialAdaptHuaWeiStatusBar(window)
        window?.setWindowAnimations(R.style.lib_share_animation)

        bandDataView()
        //计算控件
        val w = View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED)
        val h = View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED)
        bindingX?.libFrameworkShareButtonLayout?.measure(w, h)
        if (isBottomPadding) {
            val height = bindingX?.libFrameworkShareButtonLayout?.measuredHeight ?: 0
            binding?.libFrameworkShareCustomLayout?.setPadding(0, 0, 0, height)
        } else {
            binding?.libFrameworkShareCustomLayout?.setPadding(0, 0, 0, 0)
        }
        if (mantleColor != null) {
            binding?.libFrameworkShareCustomLayout?.setBackgroundColor(Color.parseColor(mantleColor))
        }
        setShareClickListener()
    }

    fun open(fragmentManager: FragmentManager) {
        manager = fragmentManager
        show(fragmentManager, SisypheFragmentDialog::class.java.simpleName)
    }

    override fun onDismiss(dialog: DialogInterface) {
        EventBus.getDefault().unregister(this)
        super.onDismiss(dialog)
    }


    /**
     * 均分4等分效果（少于5个的时候）
     */
    private fun equally() {
        val childCount = bindingX?.libFrameworkShareNaviLayout?.childCount ?: 0
        var validCount = 0
        var ratoMargin = 0
        val items: MutableList<ConstraintLayout> = mutableListOf() //TextView
        for (index in 0 until childCount) {
            val item = bindingX?.libFrameworkShareNaviLayout?.get(index) as ConstraintLayout //TextView
            if (item.visibility == View.VISIBLE) {
                ++validCount
                ratoMargin += item.marginLeft + item.marginRight
                items.add(item)
            }
        }
        //小于5则均分，否则滚动
        if (validCount < 5) {
            val width = screenWidth / validCount
            for (index in 0 until items.size) {
                items[index].layoutParams.width = width
                val params = items[index].layoutParams as LinearLayout.LayoutParams
                params.leftMargin = 0
                params.rightMargin = 0
                items[index].layoutParams = params
            }
        }
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    fun onEvent(event: PermissionsResultEvent) {
        if (event.requestCode != PermissionsResultEvent.WRITE_EXTERNAL_STORAGE) {
            return
        }
        if (event.grantResults.isNotEmpty() && event.grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            dealCoverDown()
        } else {
            Toast.makeText(activity, "权限不足，请打开存储权限", Toast.LENGTH_SHORT).show()
        }
    }

    /**
     * 华为、Vivo等手机覆盖状态栏适配方案
     */
    private fun specialAdaptHuaWeiStatusBar(window: Window?) {
        window?.decorView?.systemUiVisibility = View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN or View.SYSTEM_UI_FLAG_LAYOUT_STABLE
        window?.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS)
        //设置页面全屏显示
        val lp = window?.attributes
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            lp?.layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
            //设置页面延伸到刘海区显示
            window?.attributes = lp
        }
    }

    /**
     * 设置背景
     *
     * @param isShowMantle 是否显示背景半透明蒙层
     * @param isBlur 是否进行高斯模糊
     * @param local 本地图片
     * @param coverUrl 网络图片
     * @param pld 加载失败图片
     */
    fun setCustomBackground(
        isShowMantle: Boolean = false,
        isBlur: Boolean = false,
        local: Drawable? = null,
        coverUrl: String? = null,
        pld: Drawable? = null,
        mantleColor: String? = null
    ) {
        if (isShowMantle) {
            if (mantleColor != null) {
                binding?.libFrameworkSharePosterMantle?.setBackgroundColor(Color.parseColor(mantleColor))
            }
            binding?.libFrameworkSharePosterMantle?.visibility = View.VISIBLE
        } else {
            binding?.libFrameworkSharePosterMantle?.visibility = View.GONE
        }
        if (local != null) {
            if (mantleColor == null) {
                binding?.libFrameworkSharePosterMantle?.setBackgroundColor(Color.parseColor("#18FFFFFF"))
            }
            if (isBlur) {
                binding?.libShareLocalIvBg?.blurSrcImage(
                    url = "",
                    placeDrawable = local,
                    errorDrawable = local,
                    blurRadius = 5,
                    scale = 1
                )
            } else {
                binding?.libShareLocalIvBg?.setImageDrawable(local)
            }

            binding?.libShareLocalIvBg?.visibility = View.VISIBLE
            binding?.libFrameworkShareBlurLayout?.visibility = View.GONE
            binding?.libShareIvBg?.visibility = View.GONE
        } else if (coverUrl != null) {
            if (mantleColor == null) {
                binding?.libFrameworkSharePosterMantle?.setBackgroundColor(Color.parseColor("#99000000"))
            }
            binding?.libShareIvBg?.visibility = View.VISIBLE
            binding?.libFrameworkShareBlurLayout?.visibility = View.GONE
            if (isBlur) {
                pld?.let {
                    binding?.libShareIvBg?.blurSrcImage(
                        url = coverUrl,
                        placeDrawable = it,
                        errorDrawable = it,
                        blurRadius = 50,
                        scale = 2
                    )
                }
            } else {
                pld?.let {
                    binding?.libShareIvBg?.loadSrcImage(
                        url = coverUrl,
                        placeDrawable = it,
                        errorDrawable = it,
                    )
                }
            }
        } else {
            binding?.libShareIvBg?.visibility = View.GONE
            binding?.libShareLocalIvBg?.visibility = View.GONE
            binding?.libFrameworkShareBlurLayout?.visibility = View.VISIBLE
        }
    }

    open fun bandDataView() {}

    private fun setShareClickListener() {
        binding?.libShareLayoutSisypheShareFrameworkCloseButton?.setRepeatClickListener {
            dismiss()
        }

        bindingX?.libFrameworkShareNaviWx?.setOnClickListener {
            shareChannel("微信")
            block?.invoke(ShareEnum.DestType.POSTER_WECHAT)
            if (shareListener == null) {
                val sharePicture = getView2ShareImage()
                launch(Dispatchers.IO) {
                    val file = sharePicture?.let { BitmapUtils.bitmap2Storage(activity, it) }
                    withContext(Dispatchers.Main) {
                        BitmapUtils.getFileUriForWechat(activity, file).let {
                            ShareUtils.shareTargetPic(activity, ShareUtils.SHARE_WX, sharePicture, it)
                        }
                    }
                }
            } else {
                shareListener.onShareToWx(getView2ShareImage())
            }
            dismiss()
        }

        bindingX?.libFrameworkShareNaviFr?.setOnClickListener {
            shareChannel("微信朋友圈")
            block?.invoke(ShareEnum.DestType.POSTER_MOMENTS)
            if (shareListener == null) {
                val sharePicture = getView2ShareImage()
                viewLifecycleOwner.lifecycleScope.launch(Dispatchers.IO) {
                    val file = sharePicture?.let { BitmapUtils.bitmap2Storage(activity, it) }
                    withContext(Dispatchers.Main) {
                        BitmapUtils.getFileUriForWechat(activity, file).let {
                            ShareUtils.shareTargetPic(activity, ShareUtils.SHARE_FR, sharePicture, it)
                        }
                    }
                }
            } else {
                shareListener.onShareToFr(getView2ShareImage())
            }
            dismiss()
        }

        bindingX?.libFrameworkShareNaviWb?.setOnClickListener {
            shareChannel("微博")
            block?.invoke(ShareEnum.DestType.POSTER_WEIBO)
            if (shareListener == null) {
                ShareUtils.shareTargetPic(activity, ShareUtils.SHARE_WB, getView2ShareImage())
            } else {
                shareListener.onShareToWb(getView2ShareImage())
            }
            dismiss()
        }

        bindingX?.libFrameworkShareNaviDownload?.setOnClickListener {
            block?.invoke(ShareEnum.DestType.POSTER_DOWNLOAD)
            storagePermissions()
        }
    }

    /**
     * 下载图片
     */
    private fun dealCoverDown() {
        shareChannel("下载")
        if (shareListener == null) {
            ShareUtils.shareTargetPic(activity, ShareUtils.SHARE_DW, getView2ShareImage())
        } else {
            shareListener.onShareToDw(getView2ShareImage())
        }
        dismiss()
    }

    private fun storagePermissions() {
        //检测是否有写的权限
        val permission = ActivityCompat.checkSelfPermission(activity, "android.permission.WRITE_EXTERNAL_STORAGE")
        if (permission != PackageManager.PERMISSION_GRANTED && Build.VERSION.SDK_INT < Build.VERSION_CODES.R) {
            // 没有写的权限，去申请写的权限，会弹出对话框
            val permissions = arrayOf("android.permission.WRITE_EXTERNAL_STORAGE")
            PermissionDescriptionDialogHelper.showPermissionDescription(
                fragmentManager = this.childFragmentManager,
                permissionType = PermissionDescriptionDialog.PHOTO_TYPE,
            ) { type ->
                if (type == 1) {
                    ActivityCompat.requestPermissions(activity, permissions, PermissionsResultEvent.WRITE_EXTERNAL_STORAGE)
                }
            }
        } else {
            dealCoverDown()
        }
    }

    /**
     * 生成分享二维码
     * */
    fun createQR(isShowLogo: Boolean, url: String, isShowBackground: Boolean? = true, color: String = "#000000"): Bitmap {
        //创建二维码图片
        val downloadUrl = url.ifEmpty { "https://m.sisyphe.cn" }
        return if (isShowLogo) {
            val bmp = BitmapFactory.decodeResource(resources, R.mipmap.lib_framework_ic_share_download_logo)
            QRCodeCreate.createQRCodeWithLogo(downloadUrl, 420f.roundPx(), bmp, 0, isShowBackground ?: true)
        } else {
            QRCodeCreate.createQRCode(downloadUrl, 420f.roundPx(), 420f.roundPx(), 0, isShowBackground ?: true, color)
        }
    }

    /**
     * 获取分享内容图片
     * */
    open fun getView2ShareImage(): Bitmap? {
        if (posterBmp == null) {
            posterBmp = BitmapUtil.view2ClusterBitmap(bindingX?.root)
        }
        return BitmapUtils.bitmapByBg(posterBmp)
    }

    /**
     * 设置分享内容图片
     * 包含：阅历分享
     * */
    fun setShareImage(shareBmp: Bitmap) {
        posterBmp = shareBmp
    }

    /**
     * 分享渠道
     * @param channel（微信，微信朋友圈，微博，下载）
     */
    open fun shareChannel(channel: String) {

    }

}