package com.sisyphe.mirror.view

import android.annotation.SuppressLint
import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.viewpager.widget.ViewPager
import com.makeramen.roundedimageview.RoundedImageView
import com.sisyphe.framework.image.loadSrcImage
import com.sisyphe.framework.utils.jumpNewAction

import com.sisyphe.framework.viewModel.TopActivityViewModel
import com.sisyphe.gaea.pojo.response.BannerResponseX
import com.sisyphe.gaea.provider.FocusCardViewProvider
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibMirrorFragmentWinWillMainPickBannerBinding
import com.stx.xhb.androidx.XBanner
import com.stx.xhb.androidx.entity.SimpleBannerInfo
import com.stx.xhb.androidx.transformers.Transformer
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

/**
 * 问闻书店banner
 */
@AndroidEntryPoint
class MirrorBannerView @JvmOverloads constructor(context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0) : ConstraintLayout(context, attrs, defStyleAttr) {
    @Inject
    lateinit var viewModel: TopActivityViewModel

    var binding: LibMirrorFragmentWinWillMainPickBannerBinding? = null
    var mBannerBeans = mutableListOf<BannerResponseX.DataBean>()
    private var storeCurrentCode: String? = null


    init {
        binding = LibMirrorFragmentWinWillMainPickBannerBinding.inflate(LayoutInflater.from(context), this, true)
        initView()
    }

    private fun initView() {
        val bannerView = binding?.libMirrorPickBanner
        bannerView?.setPageTransformer(Transformer.Default)
        bannerView?.setOnPageChangeListener(object : ViewPager.OnPageChangeListener {
            override fun onPageScrolled(position: Int, positionOffset: Float, positionOffsetPixels: Int) {}

            override fun onPageSelected(position: Int) {}

            override fun onPageScrollStateChanged(state: Int) {}
        })
    }

    fun requestBanner(storeCurrentCode: String) {
        this.storeCurrentCode = storeCurrentCode
        visibility = View.GONE
        viewModel.getBannerList(FocusCardViewProvider.BannerType.MIRROR_CONCEPT).observeForever {
            val dataBean = it.response
            if (dataBean != null) {
                setBindView(dataBean)
            }
        }
    }


    @SuppressLint("UseCompatLoadingForDrawables")
    fun setBindView(dataBean: BannerResponseX) {
        //将数据全局化
        mBannerBeans = dataBean.data ?: mutableListOf()
        val bannerView = binding?.libMirrorPickBanner
        if (dataBean.data == null || dataBean.data?.size == 0) {
            //产生占位数据
            val placeholderBannerInfos: MutableList<BannerInfo> = ArrayList()
            val placeholder = BannerInfo()
            placeholderBannerInfos.add(placeholder)
            bannerView?.setBannerData(R.layout.lib_framework_banner_image, placeholderBannerInfos)
            //1、此处使用的Glide加载图片，可自行替换自己项目中的图片加载框架
            bannerView?.loadImage { banner, model, view, position ->
                val bannerImageView = view.findViewById<RoundedImageView>(R.id.lib_framework_banner_image_view)
                bannerImageView.loadSrcImage(
                    url = "",
                    placeResource = R.drawable.lib_framework_banner_pld_rectangle,
                    errorResource = R.drawable.lib_framework_banner_pld_rectangle,
                    radius = 10
                )
            }
            //重置banner参数
            bannerView?.isEnabled = false
            return
        }

        visibility = View.VISIBLE
        bannerView?.setBannerData(R.layout.lib_framework_banner_image, convertInternalData(mBannerBeans))
        //加载广告图片
        bannerView?.loadImage { _, model, view, position ->
            val bannerImageView = view.findViewById<RoundedImageView>(R.id.lib_framework_banner_image_view)
            //1、此处使用的Glide加载图片，可自行替换自己项目中的图片加载框架
            //2、返回的图片路径为Object类型，你只需要强转成你传输的类型就行，切记不要胡乱强转！
            val imageUrl = (model as BannerInfo).xBannerUrl
            bannerImageView.loadSrcImage(
                url = imageUrl,
                placeResource = R.drawable.lib_framework_banner_pld_rectangle,
                errorResource = R.drawable.lib_framework_banner_pld_rectangle,
                radius = 10
            )
        }
        bannerView?.setOnItemClickListener(XBanner.OnItemClickListener { banner: XBanner?, model: Any?, view: View?, position: Int ->
            if (mBannerBeans.size <= position) {
                return@OnItemClickListener
            }
            // 精选Banner，banner里面包含：常规banner、活动、重磅等，对应各自的跳转（不仅限于URL跳转），点击进入对应的页面- 0 ：链接、1： 页面
//            val (_, skipType, skipValue, _, name) = mBannerBeans[position]
//            //1外部链接 2APP内书单详情 3APP内商品详情 4非书
//            dealJump(name, skipType, skipValue)
            val bean = mBannerBeans[position]
            jumpNewAction(
                linkType = bean.linkType,
                skipValue = bean.skipValue,
                subSkipValue = bean.subSkipValue,
                subSkipType = bean.subSkipType,
                skipName = bean.skipName,
                sourceName = "镜像店概念店店铺页",
            )
        })
    }

    /**
     * 设置是否可以自动播放
     */
    fun setAutoPlay(isAutoPlay: Boolean) {
        if (isAutoPlay) {
            binding?.libMirrorPickBanner?.startAutoPlay()
        } else {
            binding?.libMirrorPickBanner?.stopAutoPlay()
        }
    }

    /**
     * 内部数据转换（XBanner只接受SimpleBannerInfo类型实体）
     */
    private fun convertInternalData(dataBeans: List<BannerResponseX.DataBean>): List<BannerInfo> {
        val bannerInfos: MutableList<BannerInfo> = ArrayList()
        dataBeans.forEach { dataBean ->
            val bannerInfo = BannerInfo()
            bannerInfo.imgUrl = dataBean.imgUrlList?.get(0) ?: ""
            bannerInfo.id = dataBean.id ?: -1
            bannerInfo.name = dataBean.name ?: ""
            bannerInfos.add(bannerInfo)
        }
        return bannerInfos
    }

    internal class BannerInfo : SimpleBannerInfo() {
        var id: Int = -1
        var imgUrl: String = ""
        var name: String = ""

        override fun getXBannerUrl(): String {
            return imgUrl
        }

        override fun getXBannerTitle(): String {
            return name
        }
    }
}