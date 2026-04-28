package com.sisyphe.read.view

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.util.AttributeSet
import android.view.LayoutInflater
import androidx.constraintlayout.widget.ConstraintLayout
import com.sisyphe.login.util.setRepeatClickListener
import com.sisyphe.mobile.databinding.LibReadActivityFocusNewBookTabBinding

/**
 * 新书速递顶部tab（图书新品、文创新品、少儿新品）
 */
class NewBookTabView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs) {

    private val indicatorTitles = mutableListOf(
        NewBookTab.NEWBOOK_BOOK,
        NewBookTab.NEWBOOK_CHILD,
        NewBookTab.NEWBOOK_CULTURAL,
    )

    private lateinit var mBlock: (Int, NewBookTab) -> Unit

    private val binding =
        LibReadActivityFocusNewBookTabBinding.inflate(LayoutInflater.from(context), this, true)

    fun getIndicatorTitles(): MutableList<NewBookTab> {
        return indicatorTitles
    }

    /**
     * 设置监听与回调
     */
    fun setTabSwitchListener(block: (Int, NewBookTab) -> Unit) {
        mBlock = block
        binding.libReadActivityFocusNewBookTab1.setRepeatClickListener {
            setSwitchTab(indicatorTitles[0])
        }
        binding.libReadActivityFocusNewBookTab2.setRepeatClickListener {
            setSwitchTab(indicatorTitles[1])
        }
        binding.libReadActivityFocusNewBookTab3.setRepeatClickListener {
            setSwitchTab(indicatorTitles[2])
        }

    }

    /**
     * 切换Tab和ViewPager页面
     */
    fun setSwitchTab(newBookTab: NewBookTab) {
        resetTab()
        val position = newBookTab.position - 1
        when (newBookTab.position) {
            1 -> {
                binding.libReadActivityFocusNewBookTab1.apply {
                    setTextColor(Color.parseColor("#000000"))
                    setTypeface(null, Typeface.BOLD)
                }
                binding.libReadActivityFocusNewBookTabIndicator1.visibility = VISIBLE
                if (position < indicatorTitles.size) {
                    mBlock.invoke(position, indicatorTitles[position])
                }
            }

            2 -> {
                binding.libReadActivityFocusNewBookTab2.apply {
                    setTextColor(Color.parseColor("#000000"))
                    setTypeface(null, Typeface.BOLD)
                }
                binding.libReadActivityFocusNewBookTabIndicator2.visibility = VISIBLE
                if (position < indicatorTitles.size) {
                    mBlock.invoke(position, indicatorTitles[position])
                }
            }

            3 -> {
                binding.libReadActivityFocusNewBookTab3.apply {
                    setTextColor(Color.parseColor("#000000"))
                    setTypeface(null, Typeface.BOLD)
                }
                binding.libReadActivityFocusNewBookTabIndicator3.visibility = VISIBLE
                if (position < indicatorTitles.size) {
                    mBlock.invoke(position, indicatorTitles[position])
                }
            }
        }
    }

    private fun resetTab() {
        binding.libReadActivityFocusNewBookTabIndicator1.visibility = GONE
        binding.libReadActivityFocusNewBookTabIndicator2.visibility = GONE
        binding.libReadActivityFocusNewBookTabIndicator3.visibility = GONE

        binding.libReadActivityFocusNewBookTab1.apply {
            setTextColor(Color.parseColor("#7A7A7A"))
            setTypeface(null, Typeface.NORMAL)
        }
        binding.libReadActivityFocusNewBookTab2.apply {
            setTextColor(Color.parseColor("#7A7A7A"))
            setTypeface(null, Typeface.NORMAL)
        }
        binding.libReadActivityFocusNewBookTab3.apply {
            setTextColor(Color.parseColor("#7A7A7A"))
            setTypeface(null, Typeface.NORMAL)
        }
    }

    enum class NewBookTab(var position: Int, var alias: String, var requestType: Int) {
        NEWBOOK_BOOK(1, "图书新品", 1),
        NEWBOOK_CHILD(2, "少儿新品", 3),
        NEWBOOK_CULTURAL(3, "文创新品", 2)
    }


    /**
     * 初始化Fragment
     */
//    private fun initVpFragment() {
//        val mVpAdapter = supportFragmentManager?.let { PagerAdapter(it, indicatorTitles) }
//
//        binding.libMarketActivityBrandHomeNewBookViewPager.apply {
//            this.isAllowSlide(false)
//            this.adapter = mVpAdapter
//            this.addOnPageChangeListener(object : ViewPager.OnPageChangeListener {
//                override fun onPageScrolled(
//                    position: Int,
//                    positionOffset: Float,
//                    positionOffsetPixels: Int
//                ) {
//                }
//
//                override fun onPageSelected(position: Int) {
//                    when (position) {
//                        0 -> {
//                            //
//                        }
//                        1 -> {
//                            //
//                        }
//                    }
//                }
//
//                override fun onPageScrollStateChanged(state: Int) {
//                }
//            })
//            this.offscreenPageLimit = 0
//        }
//        binding.libMarketActivityBrandHomeNewBookViewPager.adapter?.notifyDataSetChanged()
//    }

//    private fun setParentIndicator(
//        magicIndicator: MagicIndicator,
//        indicatorTitles: MutableList<BrandHomeCommonCategoryConfigResponse.BrandHomeCommonCategoryConfigEntity>
//    ) {
//        if (indicatorTitles.isEmpty()) {
//            return
//        }
//        commonNavigator = CustomCommonNavigator(context)
//        commonNavigator?.itemPadding = 16.roundPx()
//        commonNavigator?.isSkimOver = true
//        commonNavigator?.isAdjustMode = false
//        commonNavigator?.isEnablePivotScroll = true
//        commonNavigator?.adapter = object : CommonNavigatorAdapter() {
//            override fun getCount(): Int {
//                return indicatorTitles.size
//            }
//
//            @SuppressLint("NewApi")
//            override fun getTitleView(context: Context, index: Int): IPagerTitleView {
//                val commonPagerTitleView = CommonPagerTitleView(context)
//                commonPagerTitleView.setContentView(R.layout.lib_market_view_brand_home_new_book_indicator)
//                val tvItem =
//                    commonPagerTitleView.findViewById<TextView>(R.id.lib_market_view_brand_home_new_book_indicator_item)
//
//                val classifyName = indicatorTitles[index].categoryName
//                tvItem.text = classifyName
//
//                commonPagerTitleView.onPagerTitleChangeListener =
//                    object : CommonPagerTitleView.OnPagerTitleChangeListener {
//                        override fun onSelected(position: Int, total: Int) {
//                            tvItem.apply {
//                                setTextColor(Color.parseColor("#046626"))
//                                setTypeface(null, Typeface.BOLD)
//                                setBackgroundResource(R.drawable.lib_framework_shape_green_stroke_radius_20)
//                            }
//                        }
//
//                        override fun onDeselected(position: Int, total: Int) {
//                            tvItem.apply {
//                                setTextColor(Color.parseColor("#000000"))
//                                setTypeface(null, Typeface.NORMAL)
//                                setBackgroundResource(R.drawable.lib_framework_shape_gray_radius_20)
//                            }
//                        }
//
//                        override fun onLeave(
//                            index: Int,
//                            total: Int,
//                            leavePercent: Float,
//                            leftToRight: Boolean
//                        ) {
//                        }
//
//                        override fun onEnter(
//                            index: Int,
//                            total: Int,
//                            enterPercent: Float,
//                            leftToRight: Boolean
//                        ) {
//                        }
//                    }
//                commonPagerTitleView.setOnClickListener { v: View? ->
//                    // 这里不需要设置indicator的切换效果,因为在设置currentItem之后viewpager会带动indicator滑动
//                    //切换fragment
//                    binding.libMarketActivityBrandHomeNewBookViewPager.currentItem = index
//                }
//                return commonPagerTitleView
//            }
//
//            override fun getIndicator(context: Context?): IPagerIndicator? {
//                return null
//            }
//
//        }
//        //导航栏设置指示器
//        magicIndicator.navigator = commonNavigator
//        //绑定指示器与viewpager
//        ViewPagerHelper.bind(
//            magicIndicator,
//            binding.libMarketActivityBrandHomeNewBookViewPager
//        )
//    }

    /**
     * 首页ViewPage适配器
     */
//    class PagerAdapter(
//        fm: FragmentManager,
//        val datas: MutableList<BrandHomeCommonCategoryConfigResponse.BrandHomeCommonCategoryConfigEntity>
//    ) : FragmentPagerAdapter(fm) {
//
//        override fun getCount(): Int {
//            return datas.size
//        }
//
//        override fun getItem(position: Int): Fragment {
//            return ARouter.getInstance()
//                .build(Router.FragmentScope.brandNewBookFragment)
//                .withString(
//                    CommonConstant.BundleKey.CATEGORY_CODE,
//                    datas[position].categoryCode
//                )
//                .navigation() as Fragment
//        }
//    }
}