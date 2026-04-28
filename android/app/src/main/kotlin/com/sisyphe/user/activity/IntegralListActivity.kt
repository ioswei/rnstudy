package com.sisyphe.user.activity

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Color
import android.os.Bundle
import android.util.TypedValue
import android.view.View
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentStatePagerAdapter
import androidx.viewpager.widget.ViewPager
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.gyf.immersionbar.ImmersionBar
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.utils.NumericalCovertUtil
import com.sisyphe.framework.view.ClickType
import com.sisyphe.framework.view.showWheelTimeDialog
import com.sisyphe.mobile.databinding.LibUserActivityIntegralListBinding
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.getIntegralRule
import com.sisyphe.toolkit.roundPx
import com.sisyphe.user.event.IntegralListTimeEvent
import com.sisyphe.user.viewModel.IntegralListViewModel
import com.sobot.chat.utils.DateUtil
import dagger.hilt.android.AndroidEntryPoint
import net.lucode.hackware.magicindicator.ViewPagerHelper
import net.lucode.hackware.magicindicator.buildins.commonnavigator.CommonNavigator
import net.lucode.hackware.magicindicator.buildins.commonnavigator.abs.CommonNavigatorAdapter
import net.lucode.hackware.magicindicator.buildins.commonnavigator.abs.IPagerIndicator
import net.lucode.hackware.magicindicator.buildins.commonnavigator.abs.IPagerTitleView
import net.lucode.hackware.magicindicator.buildins.commonnavigator.indicators.LinePagerIndicator
import net.lucode.hackware.magicindicator.buildins.commonnavigator.titles.SimplePagerTitleView
import org.greenrobot.eventbus.EventBus
import java.util.Calendar

@Route(path = Router.ActivityScope.vipIntegralList, name = "会员积分明细记录")
@AndroidEntryPoint
class IntegralListActivity : AppCompatActivity() {

    private val integralListViewModel: IntegralListViewModel by viewModels()

    lateinit var binding: LibUserActivityIntegralListBinding

    private val mFragments = mutableListOf<Fragment>()

    private val mDataList = mutableListOf<String>()

    private var commonNavigator: CommonNavigator? = null

    // 筛选时间
    private var filterTime = Calendar.getInstance().weekYear.toString()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        ARouter.getInstance().inject(this)
        binding = LibUserActivityIntegralListBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ImmersionBar.with(this)
            .statusBarView(binding.statusBar)
            .statusBarDarkFont(true)
            .autoNavigationBarDarkModeEnable(true)
            .init()
        binding.ivNavBack.setRepeatClickListener {
            finish()
        }
        binding.tvNavRight.setRepeatClickListener {
            ARouter.getInstance().build(Router.ActivityScope.websiteAct)
                .withString(CommonConstant.BundleKey.TITLE, "积分规则说明")
                .withString(CommonConstant.BundleKey.TURN_URL, getIntegralRule())
                .navigation()
        }

        binding.libUserActivityIntegralListYear.text = "年份筛选：$filterTime"

        binding.libUserActivityIntegralListYearCl.apply {
            setRepeatClickListener {
                showWheelTimeDialog(supportFragmentManager, filterTime) { clickType, year ->
                    if (clickType == ClickType.TYPE_CONFIRM) {
                        filterTime = year ?: filterTime
                        mFragments.forEach {
                            it.arguments = Bundle().apply {
                                putString(CommonConstant.BundleKey.FILTER_TIME, filterTime)
                            }
                        }
                        EventBus.getDefault().post(IntegralListTimeEvent(filterTime))
                        binding.libUserActivityIntegralListYear.text = "年份筛选：$filterTime"
                    }
                }
            }
        }
    }

    override fun onPostCreate(savedInstanceState: Bundle?) {
        super.onPostCreate(savedInstanceState)
        initViewpager()
    }

    private fun initViewpager() {
        val integralAll1 = ARouter.getInstance().build(Router.FragmentScope.vipIntegralAll)
            .withInt(CommonConstant.BundleKey.VIP_INTEGRAL, 0)
            .navigation() as Fragment
        val integralAll2 = ARouter.getInstance().build(Router.FragmentScope.vipIntegralGet)
            .withInt(CommonConstant.BundleKey.VIP_INTEGRAL, 1)
            .navigation() as Fragment
        val integralAll3 = ARouter.getInstance().build(Router.FragmentScope.vipIntegralCost)
            .withInt(CommonConstant.BundleKey.VIP_INTEGRAL, 2)
            .navigation() as Fragment
        val integralAll4 = ARouter.getInstance().build(Router.FragmentScope.vipIntegralPast)
            .withInt(CommonConstant.BundleKey.VIP_INTEGRAL, 3)
            .navigation() as Fragment
        mFragments.add(integralAll1)
        mFragments.add(integralAll2)
        mFragments.add(integralAll3)
        mFragments.add(integralAll4)
        mFragments.forEach {
            it.arguments = Bundle().apply {
                putString(CommonConstant.BundleKey.FILTER_TIME, filterTime)
            }
        }
        mDataList.add("全部")
        mDataList.add("获取")
        mDataList.add("消耗")
        mDataList.add("过期")

        val pagerAdapter: FragmentStatePagerAdapter =
            object : FragmentStatePagerAdapter(supportFragmentManager) {
                override fun getItem(position: Int): Fragment {
                    return mFragments[position]
                }

                override fun getCount(): Int {
                    return mFragments.size
                }

                override fun getPageTitle(position: Int): CharSequence {
                    return mDataList[position]
                }
            }
        binding.viewPager.adapter = pagerAdapter
        binding.viewPager.addOnPageChangeListener(object : ViewPager.OnPageChangeListener {
            override fun onPageScrolled(position: Int, positionOffset: Float, positionOffsetPixels: Int) {

            }

            override fun onPageSelected(position: Int) {
                integralListViewModel.nowChooseIndex.intValue = position
            }

            override fun onPageScrollStateChanged(state: Int) {

            }
        })

        initIndicator()
    }

    private fun initIndicator() {
        commonNavigator = CommonNavigator(this)
        commonNavigator?.isEnablePivotScroll = true
        commonNavigator?.isFollowTouch = true
        commonNavigator?.isAdjustMode = true
        commonNavigator?.isSkimOver = true
        commonNavigator?.adapter = object : CommonNavigatorAdapter() {
            override fun getTitleView(context: Context?, index: Int): IPagerTitleView {
                val simplePagerTitleView = SimplePagerTitleView(context)
                simplePagerTitleView.text = mDataList[index]
                simplePagerTitleView.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 16f)
                simplePagerTitleView.normalColor = Color.parseColor("#7A7A7A")
                simplePagerTitleView.selectedColor = Color.parseColor("#000000")
                simplePagerTitleView.setRepeatClickListener {
                    binding.viewPager.currentItem = index
                }
                return simplePagerTitleView
            }

            override fun getCount(): Int {
                return mDataList.size
            }

            override fun getIndicator(context: Context?): IPagerIndicator {
                val indicator = LinePagerIndicator(context)
                indicator.mode = LinePagerIndicator.MODE_EXACTLY
                indicator.lineWidth = 12f.roundPx().toFloat()
                indicator.lineHeight = 2f.roundPx().toFloat()
                indicator.roundRadius = 1f.roundPx().toFloat()
                indicator.offsetTopAndBottom(10.roundPx())
                indicator.setPadding(10, 0, 10, 0)
                indicator.setColors(Color.parseColor("#048726"))
                return indicator
            }

        }
        binding.indicator.navigator = commonNavigator
        ViewPagerHelper.bind(binding.indicator, binding.viewPager)
        binding.viewPager.currentItem = 0
        loadStatistics()
    }

    @SuppressLint("SetTextI18n")
    private fun loadStatistics() {
        integralListViewModel.getUserIntegralStatistics().observe(this) {
            val userIntegralInfoResponse = it.response
            val totalAmount = NumericalCovertUtil.dealDecimalAndIntegerString2Double(
                userIntegralInfoResponse?.data?.totalAmount ?: 0.0, 2
            )
            val waitAmount = NumericalCovertUtil.dealDecimalAndIntegerString2Double(
                userIntegralInfoResponse?.data?.waitAmount ?: 0.0, 2
            )
            val willDueAmount = NumericalCovertUtil.dealDecimalAndIntegerString2Double(
                userIntegralInfoResponse?.data?.willDueAmount ?: 0.0, 2
            )
            binding.integralText.text = totalAmount
            if (userIntegralInfoResponse?.data?.waitAmount != 0.0) {
                binding.integralWait.visibility = View.VISIBLE
                binding.integralWait.text = "含待生效${waitAmount}积分"
            }
            if (userIntegralInfoResponse?.data?.willDueAmount != 0.0) {
                binding.integralWillDue.visibility = View.VISIBLE
                binding.integralWillDue.text =
                    "${willDueAmount}积分${DateUtil.getLastDayOfMonth()}将过期！"
            }
        }
    }
}