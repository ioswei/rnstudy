package com.sisyphe.read.fragment

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import androidx.fragment.app.FragmentPagerAdapter
import androidx.fragment.app.viewModels
import androidx.viewpager.widget.ViewPager
import com.alibaba.android.arouter.facade.annotation.Autowired
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.gaea.viewModel.NewBookViewModel
import com.sisyphe.framework.widget.CustomCommonNavigator
import com.sisyphe.gaea.pojo.market.request.NewBookCategoryRequest
import com.sisyphe.gaea.pojo.market.response.MarketFrontCategoryResponse
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibReadActivityFocusNewBookTabFragmentBinding
import com.sisyphe.read.view.NewBookTabView
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.roundPx
import dagger.hilt.android.AndroidEntryPoint
import net.lucode.hackware.magicindicator.MagicIndicator
import net.lucode.hackware.magicindicator.ViewPagerHelper
import net.lucode.hackware.magicindicator.buildins.commonnavigator.abs.CommonNavigatorAdapter
import net.lucode.hackware.magicindicator.buildins.commonnavigator.abs.IPagerIndicator
import net.lucode.hackware.magicindicator.buildins.commonnavigator.abs.IPagerTitleView
import net.lucode.hackware.magicindicator.buildins.commonnavigator.titles.CommonPagerTitleView

@Route(path = Router.FragmentScope.newBookContainerFragment, name = "新品(书)速递容器")
@AndroidEntryPoint
class NewBookContainerFragment : Fragment() {

    private var binding: LibReadActivityFocusNewBookTabFragmentBinding? = null

    @Autowired(name = CommonConstant.BundleKey.NEW_BOOK_POSITION)
    @JvmField
    var tabType: NewBookTabView.NewBookTab = NewBookTabView.NewBookTab.NEWBOOK_BOOK

    /**
     * 用于懒加载
     */
    @Volatile
    private var onVisible = false

    /**
     * 特有字段（人气新品、前台分类、分类商品）
     */
    private val newBookModel: NewBookViewModel by viewModels()

    private val indicatorTitles = mutableListOf<MarketFrontCategoryResponse.FrontCategoryEntity>()

    private var commonNavigator: CustomCommonNavigator? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        ARouter.getInstance().inject(this)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View? {
        if (binding == null) {
            binding = LibReadActivityFocusNewBookTabFragmentBinding.inflate(
                inflater, container, false
            )
        }
        //用于懒加载
        onVisible = true
        return binding?.root
    }

    override fun onResume() {
        super.onResume()
        //用于懒加载
        if (onVisible) {
            when (tabType.position) {
                NewBookTabView.NewBookTab.NEWBOOK_BOOK.position -> {
                    requestBookCategory(newBookTab = NewBookTabView.NewBookTab.NEWBOOK_BOOK)
                }

                NewBookTabView.NewBookTab.NEWBOOK_CULTURAL.position -> {
                    requestBookCategory(newBookTab = NewBookTabView.NewBookTab.NEWBOOK_CULTURAL)
                }

                NewBookTabView.NewBookTab.NEWBOOK_CHILD.position -> {
                    requestBookCategory(newBookTab = NewBookTabView.NewBookTab.NEWBOOK_CHILD)
                }
            }
            onVisible = false
        }
    }

    override fun onDestroy() {
        binding = null
        super.onDestroy()
    }

    /**
     * 请求商品分类
     */
    private fun requestBookCategory(newBookTab: NewBookTabView.NewBookTab) {
        //新品速递分类数据请求-分类类型(1:图书 2:文创 3:少儿)
        newBookModel.doNewBookFrontCategory(NewBookCategoryRequest(categoryType = newBookTab.requestType))
            .observe(viewLifecycleOwner) {
                val categoryBeans = it.response?.data ?: arrayListOf()
                categoryBeans.forEach { entity ->
                    entity.tagType = tabType.requestType
                }

                // 需要处理新书前台分类
                dealBookCategory(categoryBeans)
            }
    }

    /**
     * 处理分类
     */
    private fun dealBookCategory(tagBeans: ArrayList<MarketFrontCategoryResponse.FrontCategoryEntity>) {
        val newTagBeans = tagBeans.apply {
            add(
                0, MarketFrontCategoryResponse.FrontCategoryEntity(
                    tagType = tabType.requestType,
                    frontCategoryCode = "",
                    name = "全部",
                )
            )
        }

        indicatorTitles.clear()
        indicatorTitles.addAll(newTagBeans)
        binding?.libReadActivityFocusNewBookTabFragmentIndicator?.let { indicator ->
            setParentIndicator(
                indicator, indicatorTitles
            )
        }
        dealVpFragment()
    }

    private fun dealVpFragment() {
        val mVpAdapter = PagerAdapter(
            fm = childFragmentManager,
            datas = indicatorTitles,
            newTab = tabType
        )

        binding?.libReadActivityFocusNewBookTabFragmentViewPager.apply {
            this?.adapter = mVpAdapter
            this?.addOnPageChangeListener(object : ViewPager.OnPageChangeListener {
                override fun onPageScrolled(
                    position: Int, positionOffset: Float, positionOffsetPixels: Int
                ) {
                }

                override fun onPageSelected(position: Int) {
                    when (position) {
                        0 -> {
                            //
                        }

                        1 -> {
                            //
                        }
                    }
                }

                override fun onPageScrollStateChanged(state: Int) {
                }
            })
            this?.offscreenPageLimit = 1
        }
        binding?.libReadActivityFocusNewBookTabFragmentViewPager?.adapter?.notifyDataSetChanged()
    }

    private fun setParentIndicator(
        magicIndicator: MagicIndicator,
        indicatorTitles: MutableList<MarketFrontCategoryResponse.FrontCategoryEntity>
    ) {
        if (indicatorTitles.isEmpty()) {
            return
        }
        commonNavigator = CustomCommonNavigator(context)
        commonNavigator?.itemPadding = 8.roundPx()
        commonNavigator?.isSkimOver = true
        commonNavigator?.isAdjustMode = false
        commonNavigator?.isEnablePivotScroll = true
        commonNavigator?.adapter = object : CommonNavigatorAdapter() {
            override fun getCount(): Int {
                return indicatorTitles.size
            }

            @SuppressLint("NewApi")
            override fun getTitleView(context: Context, index: Int): IPagerTitleView {
                val commonPagerTitleView = CommonPagerTitleView(context)
                commonPagerTitleView.setContentView(R.layout.lib_read_activity_focus_new_book_category_fragment_indicator)
                val tvItem =
                    commonPagerTitleView.findViewById<TextView>(R.id.lib_read_activity_focus_new_book_category_fragment_indicator_item)

                val classifyName = indicatorTitles[index].name
                tvItem.text = classifyName

                commonPagerTitleView.onPagerTitleChangeListener =
                    object : CommonPagerTitleView.OnPagerTitleChangeListener {
                        override fun onSelected(position: Int, total: Int) {
                            tvItem.apply {
                                setTextColor(Color.parseColor("#046626"))
                                setBackgroundResource(R.drawable.lib_framework_shape_green_stroke_radius_20)
                            }
                        }

                        override fun onDeselected(position: Int, total: Int) {
                            tvItem.apply {
                                setTextColor(Color.parseColor("#000000"))
                                setTypeface(null, Typeface.NORMAL)
                                setBackgroundResource(R.drawable.lib_framework_shape_gray_radius_20)
                            }
                        }

                        override fun onLeave(
                            index: Int, total: Int, leavePercent: Float, leftToRight: Boolean
                        ) {
                        }

                        override fun onEnter(
                            index: Int, total: Int, enterPercent: Float, leftToRight: Boolean
                        ) {
                        }
                    }
                commonPagerTitleView.setOnClickListener { v: View? ->
                    // 这里不需要设置indicator的切换效果,因为在设置currentItem之后viewpager会带动indicator滑动
                    //切换fragment
                    binding?.libReadActivityFocusNewBookTabFragmentViewPager?.currentItem = index
                }
                return commonPagerTitleView
            }

            override fun getIndicator(context: Context?): IPagerIndicator? {
                return null
            }

        }
        //导航栏设置指示器
        magicIndicator.navigator = commonNavigator
        //绑定指示器与viewpager
        ViewPagerHelper.bind(
            magicIndicator, binding?.libReadActivityFocusNewBookTabFragmentViewPager
        )
    }

    /**
     * 首页ViewPage适配器
     * @param BEHAVIOR_RESUME_ONLY_CURRENT_FRAGMENT 用于处理懒加载是fragment的生命周期，替换原setUserVisibleHint过时方案
     */
    class PagerAdapter(
        fm: FragmentManager,
        val datas: MutableList<MarketFrontCategoryResponse.FrontCategoryEntity>,
        val newTab: NewBookTabView.NewBookTab
    ) : FragmentPagerAdapter(fm, BEHAVIOR_RESUME_ONLY_CURRENT_FRAGMENT) {

        override fun getCount(): Int {
            return datas.size
        }

        override fun getItem(position: Int): Fragment {
            val packageCategoryBean = MarketFrontCategoryResponse.PackageCategoryBean(datas)
            return ARouter.getInstance()
                .build(Router.FragmentScope.newBookFragment)
                .withString(
                    CommonConstant.BundleKey.CATEGORY_CODE,
                    datas[position].frontCategoryCode
                )
                .withParcelable(CommonConstant.BundleKey.CATEGORY_INFO, packageCategoryBean)
                .withSerializable(CommonConstant.BundleKey.NEW_BOOK_POSITION, newTab)
                .navigation() as Fragment
        }
    }
}