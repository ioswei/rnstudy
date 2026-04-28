package com.sisyphe.user.activity.integral.view

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.viewpager.widget.ViewPager
import com.alibaba.android.arouter.launcher.ARouter
import com.makeramen.roundedimageview.RoundedImageView
import com.pocket.doraemon.screenWidth
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.image.loadSrcImage
import com.sisyphe.framework.trackLambda
import com.sisyphe.gaea.pojo.response.LuckyDrawActivityResponse
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.mobile.R
import com.sisyphe.user.activity.integral.bean.IntegralActionBean
import com.sisyphe.mobile.databinding.LibUserAdapterPersonalIntegralItemActionBannerBinding
import com.stx.xhb.androidx.XBanner
import com.stx.xhb.androidx.entity.SimpleBannerInfo
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import java.lang.ref.WeakReference

/**
 * 用户-Banner控件
 */
@AndroidEntryPoint
class IntegralActionBannerView(context: Context) : ConstraintLayout(context) {
    private var mBannerBeans = mutableListOf<BannerInfo>()

    private var mAutoSwitchTask: AutoSwitchTask? = null
    private var bannerView: XBanner? = null

    var binding: LibUserAdapterPersonalIntegralItemActionBannerBinding? = null


    init {
        binding =
            LibUserAdapterPersonalIntegralItemActionBannerBinding.inflate(
                LayoutInflater.from(
                    context
                ), this, true
            )
        layoutParams = ViewGroup.LayoutParams(screenWidth, ViewGroup.LayoutParams.WRAP_CONTENT)

    }


    fun updateBanner(dataBean: IntegralActionBean) {
        //将数据全局化
        val bannerEntitys = dataBean.actionBeans
        mBannerBeans = convertInternalData(bannerEntitys)
        bannerView = binding?.libUserAdapterPersonalIntegralItemActionBanner
        //加载banner图片
        loadBannerData2View(mBannerBeans)
        bannerView?.viewPager?.setCurrentItem(0, false)
    }

    private fun loadBannerData2View(bannerInfos: List<BannerInfo>) {
        if (mAutoSwitchTask == null) {
            mAutoSwitchTask = AutoSwitchTask(this)
            startAutoPlay()
        }
        bannerView?.setOnPageChangeListener(object : ViewPager.OnPageChangeListener {
            override fun onPageScrolled(
                position: Int,
                positionOffset: Float,
                positionOffsetPixels: Int
            ) {
            }

            override fun onPageSelected(position: Int) {
                val bannerMaxPosition = (bannerView?.realCount ?: 0) - 1
                if (position < bannerMaxPosition) {
                    startAutoPlay()
                }
            }

            override fun onPageScrollStateChanged(state: Int) {
            }

        })
        bannerView?.setBannerData(
            R.layout.lib_user_adapter_personal_integral_item_action_banner_item,
            bannerInfos
        )
        //加载广告图片
        bannerView?.loadImage { _, _, view, position ->
            //1、此处使用的Glide加载图片，可自行替换自己项目中的图片加载框架
            //2、返回的图片路径为Object类型，你只需要强转成你传输的类型就行，切记不要胡乱强转！
            val bannerInfo = bannerInfos[position]
            val imageUrl = bannerInfo.xBannerUrl

            val bannerImageView = view.findViewById<RoundedImageView>(R.id.lib_user_adapter_personal_integral_item_action_banner_item_image)

            bannerImageView.loadSrcImage(
                url = imageUrl,
                placeResource = R.drawable.lib_framework_banner_pld_rectangle,
                errorResource = R.drawable.lib_framework_banner_pld_rectangle,
            )

            jumpPage(view, bannerInfo, position)
        }
    }

    //跳转对应页面
    private fun jumpPage(itemView: View, bannerInfo: BannerInfo, position: Int) {
        itemView.setRepeatClickListener {
            //埋点处理
            trackLambda("MyRewardPointsPageLotteryAreaBannerCardClick") {
                buildJsonObject {
                    put("JumpType", "INTEGRAL_LOTTERY_ACTIVITY")
                    put("JumpCode", bannerInfo.activityId)
                    put("JumpName", bannerInfo.activityname)
                    put("DisplaySortNo", position + 1)
                }
            }
            ARouter.getInstance().build(Router.ActivityScope.integralLuckyDraw)
                .withString(CommonConstant.BundleKey.ACTIVITY_ID, bannerInfo.activityId)
                .navigation()
        }
    }

    /**
     * 内部数据转换（XBanner只接受SimpleBannerInfo类型实体）
     */
    private fun convertInternalData(activityBeans: MutableList<LuckyDrawActivityResponse.DataBean>): MutableList<BannerInfo> {
        val bannerInfos = ArrayList<BannerInfo>()
        activityBeans.forEach { activityBean ->
            bannerInfos.add(
                BannerInfo(
                    activityId = activityBean.id,
                    activityname = activityBean.name,
                    activityImgUrl = activityBean.imgUrl
                )
            )
        }
        return bannerInfos
    }

    data class BannerInfo(
        /**
         * 活动ID
         */
        val activityId: String,
        /**
         * 图片地址
         */
        val activityImgUrl: String,
        /**
         * 活动名称
         */
        val activityname: String
    ) :
        SimpleBannerInfo() {
        override fun getXBannerUrl(): String {
            return activityImgUrl
        }
    }

    private fun startAutoPlay() {
        stopAutoPlay()
        postDelayed(mAutoSwitchTask, 5000)
    }

    private fun stopAutoPlay() {
        removeCallbacks(mAutoSwitchTask)
    }

    class AutoSwitchTask(currentView: IntegralActionBannerView) : Runnable {
        private val currentView: WeakReference<IntegralActionBannerView>
        override fun run() {
            val banner = currentView.get()?.bannerView
            val scrollPosition = (banner?.bannerCurrentItem ?: 0) + 1
            if (scrollPosition == banner?.realCount) {
                return
            }
            banner?.viewPager?.setCurrentItem(scrollPosition, true)
        }

        init {
            this.currentView = WeakReference(currentView)
        }
    }
}