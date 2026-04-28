package com.sisyphe.market.view.banner

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.alibaba.android.arouter.facade.annotation.Autowired
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.dialog.PermissionDescriptionDialog
import com.sisyphe.framework.dialog.PermissionDescriptionDialogHelper
import com.sisyphe.framework.image.loadImage
import com.sisyphe.framework.image.loadSrcImage
import com.sisyphe.framework.view.BottomSheetSaveImage
import com.sisyphe.gaea.entity.BannerMediaEntity
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibMarketFragmentProductBannerImageBinding
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.PaletteEnum
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.getThemeColorTemplate
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Route(path = Router.FragmentScope.productBannerImageFragment, name = "商品详情Banner图片")
class ProductBannerImageFragment : ProductBannerBaseFragment() {

    @Autowired(name = CommonConstant.BundleKey.MEDIA_URL)
    lateinit var mediaEntity: BannerMediaEntity

    @Autowired(name = CommonConstant.BundleKey.KEY_FRAME)
    lateinit var mediaUrl: String

    @Autowired(name = CommonConstant.BundleKey.MEDIA_INDEX)
    @JvmField
    var mediaIndex: Int = -1

    /**
     * 0显示常规图片 1显示正方形图片
     */
    @Autowired(name = CommonConstant.BundleKey.PIC_DISPLAY_MODE)
    @JvmField
    var picDisplayMode: Int = 0

    @Autowired(name = CommonConstant.BundleKey.PRODUCT_BANNER_VIEW_ID)
    @JvmField
    var productBannerViewId: Int = -1

    /**
     * 是否拾取背景色
     */
    @Autowired(name = CommonConstant.BundleKey.IS_GET_BACKGROUD_COLOR)
    @JvmField
    var isBackground: Boolean = false

    /**
     * banner控件是否全屏展示
     */
    private var isBigView: Boolean = false

    private var binding: LibMarketFragmentProductBannerImageBinding? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = LibMarketFragmentProductBannerImageBinding.inflate(inflater, container, false)
        return binding?.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        ARouter.getInstance().inject(this)
    }

    override fun onActivityCreated(savedInstanceState: Bundle?) {
        super.onActivityCreated(savedInstanceState)
        initNormalView()
    }

    override fun onVisibleChange(isVisible: Boolean) {
        if (isVisible) {
            mShowIndicatorBlock?.invoke(true)
        }
    }

    private fun initNormalView() {
        binding?.libMarketFragmentProductDetailBannerImageImageView?.apply {
            setRepeatClickListener {
                mShowBigBlock?.invoke(mediaIndex, mediaEntity)
            }
        }

        binding?.libMarketFragmentProductDetailBannerImageImageView?.loadImage(
            url = mediaUrl,
            placeResource = R.mipmap.lib_framework_pld_banner_square,
            errorResource = R.mipmap.lib_framework_pld_banner_square,
            isCropSquareTran = true
        )

        if (isBackground) {
            binding?.libMarketFragmentProductDetailBannerImageImageView?.let {
                setCoverBackground(
                    imageView = it,
                    mediaUrl
                )
            }
        }
        // banner处于放大状态，当缩小动画执行后，修改界面展示样式
        Handler(Looper.getMainLooper()).postDelayed({
            binding?.root?.setBackgroundColor(Color.parseColor("#00FFFFFF"))
            binding?.libMarketIvContent?.visibility = View.GONE
            binding?.libMarketFragmentProductDetailBannerImageImageView?.visibility = View.VISIBLE
        }, ProductBannerView.ANIMAL_DURATION)
    }

    private fun initBigView() {
        binding?.root?.setBackgroundColor(Color.parseColor("#000000"))
        binding?.libMarketFragmentProductDetailBannerImageImageView?.visibility = View.GONE
        binding?.libMarketIvContent?.apply {
            visibility = View.VISIBLE
            setRepeatClickListener {
                mShowNormalBlock?.invoke(mediaIndex, mediaEntity)
            }
        }

        if (picDisplayMode == 0) {
            binding?.libMarketIvContent?.loadSrcImage(
                url = mediaEntity.mediaUrl ?: "",
                placeResource = R.mipmap.lib_framework_pld_banner_square,
                errorResource = R.mipmap.lib_framework_pld_banner_square
            )
        } else {
            binding?.libMarketIvContent?.loadImage(
                url = mediaEntity.mediaUrl ?: "",
                placeResource = R.mipmap.lib_framework_pld_banner_square,
                errorResource = R.mipmap.lib_framework_pld_banner_square,
                isCropSquareTran = true
            )
        }
        // 文创封面长按保存
        binding?.libMarketIvContent?.setOnLongClickListener {
            if (Build.VERSION_CODES.R <= Build.VERSION.SDK_INT) {
                saveFile()
            } else {
                if (PackageManager.PERMISSION_GRANTED == ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.WRITE_EXTERNAL_STORAGE)) {
                    requestPermissions(arrayOf(Manifest.permission.WRITE_EXTERNAL_STORAGE), 1000)
                } else {
                    PermissionDescriptionDialogHelper.showPermissionDescription(
                        fragmentManager = this.childFragmentManager,
                        permissionType = PermissionDescriptionDialog.PHOTO_TYPE,
                     ) { type ->
                        if (type == 1) {
                            requestPermissions(arrayOf(Manifest.permission.WRITE_EXTERNAL_STORAGE), 1000)
                        } else {
                            onRequestPermissionsResult(
                                1000,
                                arrayOf(""),
                                IntArray(1).apply {
                                    set(0, -1)
                                },
                            )
                        }
                    }
                }
            }
            true
        }
    }

    private fun setCoverBackground(imageView: ImageView, coverImageUrl: String) {
        coverImageUrl.getThemeColorTemplate {
            lifecycleScope.launch(Dispatchers.Main) {
                when (it) {
                    PaletteEnum.RED -> {
                        imageView.setBackgroundColor(
                            Color.parseColor("#FFF0E4E1")
                        )
                    }

                    PaletteEnum.YELLOW -> {
                        imageView.setBackgroundColor(
                            Color.parseColor("#FFF0EBE1")
                        )
                    }

                    PaletteEnum.BLUE -> {
                        imageView.setBackgroundColor(
                            Color.parseColor("#FFE1EBF0")
                        )
                    }

                    PaletteEnum.GREEN -> {
                        imageView.setBackgroundColor(
                            Color.parseColor("#FFE9F0E1")
                        )
                    }

                    PaletteEnum.PURPLE -> {
                        imageView.setBackgroundColor(
                            Color.parseColor("#FFE1E1F0")
                        )
                    }

                    else -> {
                        imageView.setBackgroundColor(
                            Color.parseColor("#FFF0F0F0")
                        )
                    }
                }
            }
        }
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (Manifest.permission.WRITE_EXTERNAL_STORAGE == permissions[0] && PackageManager.PERMISSION_GRANTED == grantResults[0]) {
            if (1000 == requestCode) {
                saveFile()
            }
        }
    }

    private fun saveFile() {
        mediaEntity.mediaUrl?.let { url -> BottomSheetSaveImage.saveImageShow(requireContext(), url, this.parentFragmentManager) }
    }

    override fun showBigStyle(position: Int, entity: BannerMediaEntity?) {
        isBigView = true
        initBigView()
    }

    override fun showNormalStyle(position: Int, entity: BannerMediaEntity?) {
        isBigView = false
        initNormalView()
    }

    override fun onDestroy() {
        binding = null
        super.onDestroy()
    }

}