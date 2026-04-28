package com.sisyphe.mirror

import android.graphics.BitmapFactory
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.ViewTreeObserver
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.alibaba.android.arouter.facade.annotation.Autowired
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.gyf.immersionbar.ImmersionBar
import com.poseidon.Poseidon
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.gaea.entity.StoreInfoEntity
import com.sisyphe.mirror.adapter.WinWillIntroductionAdapter
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibMirrorActivityWinWillIntroductionBinding
import com.sisyphe.share.ShareNaviBarDialog
import com.sisyphe.share.bean.ShareEnum
import com.sisyphe.share.bean.ShareObject
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
@Route(path = Router.ActivityScope.winWillIntroduction, name = "镜像店-问闻书店-介绍页")
class WinWillIntroductionActivity : AppCompatActivity() {

    lateinit var binding: LibMirrorActivityWinWillIntroductionBinding

    @Autowired(name = CommonConstant.BundleKey.PARCELABLE_OBJECT)
    @JvmField
    var mStoreInfo: StoreInfoEntity? = null

    @Autowired(name = CommonConstant.BundleKey.MEDIA_INDEX)
    @JvmField
    var anchorPosition: Int = 0

    private var introductionAdapter: WinWillIntroductionAdapter? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = LibMirrorActivityWinWillIntroductionBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ImmersionBar.with(this)
            .statusBarView(binding.libMirrorActivityWinWillIntroductionTopBar)
            .init()
        ARouter.getInstance().inject(this)
        binding.libMirrorWinWillNavBack.setRepeatClickListener {
            finish()
        }
        binding.libMirrorActivityWinWillIntroductionShare.setRepeatClickListener {
            shareShow()
        }
        initView()
    }

    private fun initView() {
        introductionAdapter = WinWillIntroductionAdapter(this)
        binding.libMirrorActivityWinWillIntroductionRecycler.apply {
            layoutManager = LinearLayoutManager(this@WinWillIntroductionActivity, RecyclerView.VERTICAL, false)
            adapter = introductionAdapter
        }
        val datas = mutableListOf(
            "https://fts.sisyphe.cn/resources/winwill/winwill-introduce-0.png",
            "https://fts.sisyphe.cn/resources/winwill/winwill-introduce-1.png",
            "https://fts.sisyphe.cn/resources/winwill/winwill-introduce-2.png",
            "https://fts.sisyphe.cn/resources/winwill/winwill-introduce-4-1.png",
            "https://fts.sisyphe.cn/resources/winwill/winwill-introduce-4-2.png",
            "https://fts.sisyphe.cn/resources/winwill/winwill-introduce-4.png",
            "https://fts.sisyphe.cn/resources/winwill/winwill-introduce-5.png",
        )
        introductionAdapter?.insertData(datas)


        var globalLayoutListener = object : ViewTreeObserver.OnGlobalLayoutListener {
            override fun onGlobalLayout() {
                binding.libMirrorActivityWinWillIntroductionRecycler.scrollToPosition(anchorPosition)
            }
        }

        Handler(Looper.getMainLooper()).postDelayed({
            binding.libMirrorActivityWinWillIntroductionRecycler.viewTreeObserver.removeOnGlobalLayoutListener(globalLayoutListener)
        }, 1000)

        // 注册监听器
        binding.libMirrorActivityWinWillIntroductionRecycler.viewTreeObserver.addOnGlobalLayoutListener(globalLayoutListener)
    }


    private fun shareShow() {
        this.let { context ->
            ShareNaviBarDialog(shareDataConverter(), true, context as AppCompatActivity) {
            }.open()
        }
    }

    /**
     * 分享数据转换器
     */
    private fun shareDataConverter(): ShareObject {
        val code = Poseidon.getString(CommonConstant.SpKey.MIRROR_QUESTION_CODE)
        val coverBitMap = BitmapFactory.decodeResource(resources, R.mipmap.lib_share_super_mirror_thumb_icon)
        //处理分享链接
        var linkUrl = mStoreInfo?.shareUrl
        if (code.isNotEmpty()) {
            linkUrl = "$linkUrl&questionCode=$code"
        }
        val linkObject = ShareObject.LinkObject(
            "西西弗 | " + mStoreInfo?.showName,
            "西西弗 | " + mStoreInfo?.showName,
            "分享西西弗" + mStoreInfo?.showName,
            "我在西西弗发现一家好店，快来逛逛吧！",
            linkUrl,
            "https://obs-sisyapp.obs.cn-north-1.myhuaweicloud.com/2021/06/17/yher82-kbqm-1key-ltiz-dmwz-mx92l8dwh.jpg",
            coverBitMap,
        )
        //分享海报
        val mirror = ShareEnum.PosterType.WINWILL
        val normalObject = ShareObject.NormalObject(
            title = mStoreInfo?.showName,
            desc = mStoreInfo?.cityAddressName + mStoreInfo?.areaAddressName + mStoreInfo?.addressDetail,
            coverUrl = null,
            bitmaps = null,
            imageUrls = null,
            null,
            mirror
        )

        val mirrorObject = ShareObject.MirrorObject(
            stationCode = mStoreInfo?.stationCode ?: "",
            showName = mStoreInfo?.showName ?: "",
            questionCode = code,
            mirrorType = ShareObject.MirrorType.SuperMirror.type
        )

        val personalLetterObject = ShareObject.PersonalLetterObject(type = ShareObject.MessageType.NormalMirror, mirrorObject = mirrorObject)

        return ShareObject(
            stype = ShareEnum.SourceType.MIRROR,
            qrUrl = linkUrl,
            linkUrl = linkUrl,
            normalObject = normalObject,
            null,
            null,
            linkObject = linkObject,
            personalLetterObject = personalLetterObject
        )
    }
}