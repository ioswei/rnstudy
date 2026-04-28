package com.sisyphe.user.activity

import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.ImageView
import android.widget.PopupWindow
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.content.res.ResourcesCompat
import androidx.fragment.app.Fragment
import com.alibaba.android.arouter.facade.annotation.Autowired
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.makeramen.roundedimageview.RoundedImageView
import com.gaea.viewModel.FocusCardViewViewModel
import com.gaea.viewModel.UserViewModel
import com.sisyphe.framework.BasePagerAdapter

import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.image.loadSrcImage
import com.sisyphe.framework.setStatusBarColor
import com.sisyphe.framework.statusBarLightMode
import com.sisyphe.framework.view.NormalTitleView
import com.sisyphe.framework.view.initMagicIndicator
import com.sisyphe.gaea.pojo.response.BannerResponseX
import com.sisyphe.gaea.provider.FocusCardViewProvider
import com.sisyphe.framework.trackLambda
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.roundPx
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibUserActivityCouponListBinding
import com.sisyphe.mobile.databinding.LibUserPopupWindowCouponBinding
import com.stx.xhb.androidx.entity.SimpleBannerInfo
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

@Route(path = Router.ActivityScope.couponListActivity, name = "我的优惠劵列表")
@AndroidEntryPoint
class CouponListActivity : AppCompatActivity() {

    private lateinit var binding: LibUserActivityCouponListBinding

    private val userViewModel: UserViewModel by viewModels()

    private val focusCardViewViewModel: FocusCardViewViewModel by viewModels()

//    @Autowired(name = CommonConstant.BundleKey.MEMBERCODE)
//    @JvmField
//    var memberCode: String = ""

    @Autowired(name = CommonConstant.BundleKey.COUPON_NUM)
    @JvmField
    var couponNum = 0

    @Autowired(name = CommonConstant.BundleKey.USEEDCOUPON_NUM)
    @JvmField
    var usedCouponNum = 0

    @Autowired(name = CommonConstant.BundleKey.OVERDEUCOUPON_NUM)
    @JvmField
    var overdueCouponNum = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = LibUserActivityCouponListBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setStatusBarColor(android.R.color.white)
        statusBarLightMode()

        ARouter.getInstance().inject(this)

        binding.libUserActivityCouponListTitle.apply {
            setTitleContent("优惠券")
            setTitleRight(
                content = "兑换/赠送",
                textColor = Color.parseColor("#046626"),
                textSize = 16f
            )
            setClickBlock {
                when (it) {
                    NormalTitleView.CLICK_LEFT -> {
                        onBackPressed()
                    }

                    NormalTitleView.CLICK_RIGHT -> {
                        //埋点处理
                        showMore()
                    }
                }
            }
        }

        initViewPager(
            mutableListOf(
                ARouter.getInstance().build(Router.FragmentScope.couponListFragment)
                    .withInt(CommonConstant.BundleKey.POSITION, 0)
//                    .withString(CommonConstant.BundleKey.MEMBERCODE, memberCode)
                    .navigation() as Fragment,

                ARouter.getInstance().build(Router.FragmentScope.couponListFragment)
                    .withInt(CommonConstant.BundleKey.POSITION, 1)
//                    .withString(CommonConstant.BundleKey.MEMBERCODE, memberCode)
                    .navigation() as Fragment,

                ARouter.getInstance().build(Router.FragmentScope.couponListFragment)
                    .withInt(CommonConstant.BundleKey.POSITION, 2)
//                    .withString(CommonConstant.BundleKey.MEMBERCODE, memberCode)
                    .navigation() as Fragment,
            )
        )

//        binding.libUserActivityCouponListActionBar.layoutParams =
//            (binding.libUserActivityCouponListActionBar.layoutParams as ConstraintLayout.LayoutParams).apply {
//                setMargins(0, statusBarHeight(), 0, 0)
//            }

        requestCouponNum()

        getBannerData()
    }

    private fun initViewPager(fragmentList: MutableList<Fragment>) {
        with(binding.libUserActivityCouponListViewPager) {
            adapter = BasePagerAdapter(supportFragmentManager, fragmentList)
            offscreenPageLimit = fragmentList.size
        }
    }

    /**
     * 优惠券数量获取
     * */
    private fun requestCouponNum() {
        userViewModel.userCouponNum().observe(this) {
            val userCouponNumResponse = it.response
            if (null != userCouponNumResponse) {
                val couponNumBean = userCouponNumResponse.data
                couponNum = couponNumBean?.unusedDiscountedPrice ?: 0
                usedCouponNum = couponNumBean?.usedDiscountedPrice ?: 0
                overdueCouponNum = couponNumBean?.expiredSpecialPrice ?: 0

                val titleList = mutableListOf(
                    "未使用(${couponNum})",
                    "已使用(${usedCouponNum})",
                    "已过期(${overdueCouponNum})",
                )
                initMagicIndicator(this, binding.libUserActivityCouponListTabIndicator, titleList, binding.libUserActivityCouponListViewPager)
            }
        }
    }

    /**
     * 获取Banner数据
     */
    private fun getBannerData() {
        focusCardViewViewModel.getBannerList(
            FocusCardViewProvider.BannerType.S_PAGE.type
        ).observeForever {
            it.response?.let { response ->
                updateBannerInfo(response.data)
            } ?: it.errorResponse?.let {}
        }
    }

    private fun updateBannerInfo(dataList: MutableList<BannerResponseX.DataBean>) {
        binding.libUserActivityCouponListBanner.visibility = if (dataList.isEmpty()) {
            View.GONE
        } else {
            View.VISIBLE
        }
        val dataItems = mutableListOf<BannerItem>()
        dataList.forEach {
            dataItems.add(BannerItem(it))
        }
        with(binding.libUserViewUserHomeBanner) {
            if (dataList.size > 1) {
                setHandLoop(true)
                setAutoPlayAble(true)
            } else {
                setHandLoop(false)
                setAutoPlayAble(false)
            }
            setBannerData(
                R.layout.lib_user_view_user_home_banner_item,
                dataItems
            )
            loadImage { _, model, view, position ->
                val bannerInfo = (model as BannerItem).bannerBean

                val imageView = view.findViewById<RoundedImageView>(R.id.lib_user_view_user_home_banner_item)
                view.findViewById<ImageView>(R.id.lib_user_view_user_home_banner_item_player).apply {
                    visibility = if (bannerInfo.linkType == com.sisyphe.gaea.entity.LinkEnums.VIDEO_DETAIL.name) {
                        ConstraintLayout.VISIBLE
                    } else {
                        ConstraintLayout.GONE
                    }
                }

                imageView.loadSrcImage(
                    url = bannerInfo.imgUrl,
                    placeDrawable = imageView.drawable,
                    errorDrawable = imageView.drawable,
                    radius = 8
                )

                imageView.setRepeatClickListener {
                    //埋点处理
                    if ("FIXED_TYPE" == bannerInfo.linkType) {
                        trackLambda("MyCouponPageBannerCardClick") {
                            buildJsonObject {
                                put("JumpType", bannerInfo.skipValue)
                                put("JumpCode", bannerInfo.skipValue)
                                put("JumpName", bannerInfo.skipName)
                                put("DisplaySortNo", "${position + 1}")
                            }
                        }
                    } else {
                        trackLambda("MyCouponPageBannerCardClick") {
                            buildJsonObject {
                                put("JumpType", bannerInfo.linkType)
                                put("JumpCode", bannerInfo.skipValue)
                                put("JumpName", bannerInfo.skipName)
                                put("DisplaySortNo", "${position + 1}")
                            }
                        }
                    }
                    com.sisyphe.framework.utils.jumpNewAction(
                        linkType = bannerInfo.linkType,
                        skipValue = bannerInfo.skipValue,
                        subSkipValue = bannerInfo.subSkipValue,
                        subSkipType = bannerInfo.subSkipType,
                        skipName = bannerInfo.skipName,
                        sourceName = "发现页,banner"
                    )
                }

            }
        }
    }


    /**
     * xbanner相关数据模型
     */
    data class BannerItem(
        /**
         * banner实体
         */
        var bannerBean: BannerResponseX.DataBean,
    ) : SimpleBannerInfo() {
        override fun getXBannerUrl(): Any {
            return ""
        }
    }

    /*******************************************更多按钮弹窗（标题栏）*******************************************/
    /**
     * 显示更多弹框
     */
    private var popupWindow: PopupWindow? = null
    private var dismissTimeMillis = 0L
    private var windowBinding: LibUserPopupWindowCouponBinding? = null

    /**
     * 标题栏更多按钮弹窗
     */
    private fun showMore() {
        if (System.currentTimeMillis() - dismissTimeMillis < 500) {
            return
        }
        if (popupWindow == null) {
            popupWindow = PopupWindow(this)
            popupWindow?.setOnDismissListener {
                dismissTimeMillis = System.currentTimeMillis()
            }
            windowBinding = LibUserPopupWindowCouponBinding.inflate(
                LayoutInflater.from(this),
                null,
                false
            )
            windowBinding?.libUserPopupWindowCouponRedeemCodes?.setRepeatClickListener {
                // 兑换码
                trackLambda("MyCouponPageRedeemButtonClick")
                ARouter.getInstance().build(Router.ActivityScope.exchangeCouponActivity)
                    .navigation()
                popupWindow?.dismiss()
            }
            windowBinding?.libUserPopupWindowCouponSentCoupon?.setRepeatClickListener {
                // 送TA优惠券
                ARouter.getInstance().build(Router.ActivityScope.couponGiveActivity)
                    .navigation()
                popupWindow?.dismiss()
            }
            windowBinding?.libUserPopupWindowCouponRecording?.setRepeatClickListener {
                // 赠送记录
                ARouter.getInstance().build(Router.ActivityScope.giftRecord)
                    .navigation()
                popupWindow?.dismiss()
            }
            val drawable = ResourcesCompat.getDrawable(resources, android.R.color.transparent, null)
            popupWindow?.apply {
                setBackgroundDrawable(drawable)
                contentView = windowBinding?.root
                isOutsideTouchable = true
                isFocusable = true

                val w = View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED)
                val h = View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED)
                windowBinding?.root?.measure(w, h)
                animationStyle =
                    com.sisyphe.framework.R.style.lib_framework_theme_popup_scale_animation
            }
        }
        val width = windowBinding?.root?.measuredWidth ?: 0
        popupWindow?.showAsDropDown(
            binding.libUserActivityCouponListTitle,
            binding.libUserActivityCouponListTitle.measuredWidth - width - 16f.roundPx(),
            (-12f).roundPx()
        )
    }
}