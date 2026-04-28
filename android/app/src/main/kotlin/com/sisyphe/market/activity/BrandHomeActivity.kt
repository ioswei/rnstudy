package com.sisyphe.market.activity

import android.graphics.Color
import android.os.Bundle
import android.view.View
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.gaea.viewModel.MarketViewModel
import com.pocket.doraemon.SystemBarIconAppearance
import com.pocket.doraemon.systemBarAppearance
import com.sisyphe.framework.BitmapUtil
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.view.NormalTitleView
import com.sisyphe.gaea.pojo.response.BrandHomeThemeShareResponse
import com.sisyphe.market.view.BrandHomeCategoryViewModel
import com.sisyphe.market.view.BrandHomeNewBookCategoryViewModel
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibMarketActivityBrandHomeBinding
import com.sisyphe.share.ShareNaviBarDialog
import com.sisyphe.share.bean.ShareEnum
import com.sisyphe.share.bean.ShareObject
import com.sisyphe.toolkit.Router
import dagger.hilt.android.AndroidEntryPoint

/**
 * 榜单详情页
 *
 * 榜单详情 @see [com.sisyphe.market.activity.BrandDetailActivity]
 */
@Route(path = Router.ActivityScope.brandHomeActivity, name = "榜单首页")
@AndroidEntryPoint
class BrandHomeActivity : AppCompatActivity() {

    private lateinit var binding: LibMarketActivityBrandHomeBinding

    private val marketViewModel: MarketViewModel by viewModels()

    private var shareEntity: BrandHomeThemeShareResponse.BrandHomeShareEntity? = null

    private val brandHomeNewBookCategoryViewModel: BrandHomeNewBookCategoryViewModel by viewModels()

    private val brandHomeCategoryViewModel: BrandHomeCategoryViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = LibMarketActivityBrandHomeBinding.inflate(layoutInflater)
        setContentView(binding.root)

        systemBarAppearance {
            systemWindowFits(true)
            statusBarColor(Color.TRANSPARENT)
            navigationBarColor(Color.TRANSPARENT)
            statusBarIconAppearance(SystemBarIconAppearance.BLACK)
        }

        initView()

        marketViewModel.getBrandHomeShareConfig().observe(this) {
            if (it.response?.data == null) {
                binding.libMarketActivityBrandHomeTitle.setTitleRightVisibility(View.INVISIBLE)
            } else {
                binding.libMarketActivityBrandHomeTitle.setTitleRightVisibility(View.VISIBLE)
            }
            shareEntity = it.response?.data
        }

    }

    private fun initView() {
        binding.libMarketActivityBrandHomeTitle.apply {
            setTitleLeft(0)
            setTitleContent(
                contentStr = "西西弗榜单",
                contentColor = Color.parseColor("#FF000000"),
                fontSize = 18f
            )
            titleShareView(true)
            setStateBarVisible(View.VISIBLE)
            setClickBlock {
                when (it) {
                    NormalTitleView.CLICK_LEFT -> {
                        this@BrandHomeActivity.finish()
                    }

                    NormalTitleView.CLICK_RIGHT -> {
                        val shareDialog =
                            ShareNaviBarDialog(shareDataConverter(), true, this@BrandHomeActivity) {

                            }
                        shareDialog.isPosterShow = false
                        shareDialog.open()
                    }
                }
            }
        }
        binding.libMarketActivityBrandHomeBannerView.setRepeatClickListener {
            ARouter.getInstance().build(Router.ActivityScope.annualBrandDetailActivity)
                .navigation()
        }

        binding.libMarketActivityBrandHomeRefreshView.setOnRefreshListener {
            refreshRequest()
        }

        refreshRequest()
    }

    private fun refreshRequest() {
        binding.libMarketActivityBrandHomeBannerView.requestBanner()
        binding.libMarketActivityBrandHomeHotConcernView.requestConfig()
        binding.libMarketActivityBrandHomeNewBookView.requestConfig(supportFragmentManager, brandHomeNewBookCategoryViewModel)
        binding.libMarketActivityBrandHomeCategoryView.requestConfig(brandHomeCategoryViewModel)
        binding.libMarketActivityBrandHomeThemeView.requestConfig()

        //暂时无法提供处理方案，在此处完成刷新关闭
        binding.libMarketActivityBrandHomeRefreshView.finishRefresh()
    }


    /**
     * 分享数据转换器
     */
    private fun shareDataConverter(): ShareObject {
        val mCoverBitmap = BitmapUtil.drawable2Bitmap(this, R.mipmap.lib_share_ic_market_brand_home_share_cover)
        //处理分享链接
        val linkObject = ShareObject.LinkObject(
            wechatTitle = shareEntity?.title,
            momentsTitle = shareEntity?.title,
            weiboTitle = shareEntity?.title,
            desc = shareEntity?.subtitle,
            linkUrl = shareEntity?.shareUrl,
            coverBt = mCoverBitmap
        )

        val specialObject = ShareObject.SpecialObject(
            title = shareEntity?.title ?: "",
            description = shareEntity?.subtitle ?: "",
            coverImageUrl = shareEntity?.squareImgUrl,
            chatCoverImageUrl = shareEntity?.rectangleImgUrl,
            type = ShareObject.SpecialType.MarketBrandList.type,
        )

        val personalLetterObj = ShareObject.PersonalLetterObject(
            type = ShareObject.MessageType.SpecialGuard,
            specialObject = specialObject
        )

        return ShareObject(
            stype = ShareEnum.SourceType.MARKET_EXAMPLE_LIST,
            qrUrl = null,
            linkUrl = null,
            linkObject = linkObject,
            personalLetterObject = personalLetterObj,
        )
    }

}