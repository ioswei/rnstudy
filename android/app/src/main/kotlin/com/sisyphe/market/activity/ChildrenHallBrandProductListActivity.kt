package com.sisyphe.market.activity

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.viewpager.widget.ViewPager
import com.alibaba.android.arouter.facade.annotation.Autowired
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.pocket.doraemon.SystemBarIconAppearance
import com.pocket.doraemon.systemBarAppearance
import com.sisyphe.framework.widget.CustomCommonNavigator
import com.sisyphe.gaea.entity.childrens.response.ChildrenHallBrandListResponse
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibMarketActivityChildrenHallBrandProductListBinding
import com.sisyphe.market.fragment.adapter.ViewPagerAdapter
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import dagger.hilt.android.AndroidEntryPoint
import net.lucode.hackware.magicindicator.ViewPagerHelper
import net.lucode.hackware.magicindicator.buildins.commonnavigator.abs.CommonNavigatorAdapter
import net.lucode.hackware.magicindicator.buildins.commonnavigator.abs.IPagerIndicator
import net.lucode.hackware.magicindicator.buildins.commonnavigator.abs.IPagerTitleView
import net.lucode.hackware.magicindicator.buildins.commonnavigator.titles.CommonPagerTitleView


@Route(path = Router.ActivityScope.childrenHallBrandProductListActivity, name = "榜单商品列表")
@AndroidEntryPoint
class ChildrenHallBrandProductListActivity : AppCompatActivity() {

    @Autowired(name = CommonConstant.BundleKey.CATEGORY_TYPE)
    lateinit var rankTypeEnum: ChildrenHallBrandListResponse.RankTypeEnum

    @Autowired(name = CommonConstant.BundleKey.TITLE)
    lateinit var title: String

    @Autowired(name = CommonConstant.BundleKey.CATEGORY_INFO)
    lateinit var categoryEntityList: ArrayList<ChildrenHallBrandListResponse.ChildrenHallBrandListEntity>

    private lateinit var binding: LibMarketActivityChildrenHallBrandProductListBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = LibMarketActivityChildrenHallBrandProductListBinding.inflate(layoutInflater)
        setContentView(binding.root)

        systemBarAppearance {
            statusBarColor(Color.WHITE)
            statusBarIconAppearance(SystemBarIconAppearance.BLACK)
        }

        ARouter.getInstance().inject(this)

        binding.libMarketActivityChildrenHallBrandProductListNavBack.setOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }

        var currentPosition = 0
        categoryEntityList.forEachIndexed { index, entity ->
            if (entity.rankTypeEnum == rankTypeEnum) {
                currentPosition = index
                return@forEachIndexed
            }
        }

        binding.libMarketActivityChildrenHallBrandProductListTitle.text = title

        ViewPagerHelper.bind(binding.libMarketActivityChildrenHallBrandProductListIndicator, binding.libMarketActivityChildrenHallBrandProductListViewPager)

        with(binding.libMarketActivityChildrenHallBrandProductListIndicator) {
            navigator = CustomCommonNavigator(this@ChildrenHallBrandProductListActivity).apply {
                isEnablePivotScroll = true
                adapter = object : CommonNavigatorAdapter() {

                    override fun getCount(): Int {
                        return categoryEntityList.size
                    }

                    override fun getTitleView(context: Context, index: Int): IPagerTitleView {
                        val commonPagerTitleView = CommonPagerTitleView(context)
                        commonPagerTitleView.setContentView(R.layout.lib_market_item_list_category_list_category_one)
                        val tvItem = commonPagerTitleView.findViewById<TextView>(R.id.lib_market_item_list_category_list_category_one_content)
                        tvItem.text = categoryEntityList[index].title
                        commonPagerTitleView.onPagerTitleChangeListener = object : CommonPagerTitleView.OnPagerTitleChangeListener {
                            override fun onSelected(index: Int, total: Int) {
                                tvItem.setTextColor(Color.parseColor("#9A5913"))
                                tvItem.setBackgroundResource(R.drawable.lib_market_shape_children_hall_brand_product_list_orange_bg)
                                tvItem.typeface = Typeface.DEFAULT
                            }

                            override fun onDeselected(index: Int, total: Int) {
                                tvItem.setTextColor(Color.parseColor("#FF000000"))
                                tvItem.setBackgroundResource(R.drawable.lib_market_shape_list_category_list_category_one_gray_bg)
                                tvItem.typeface = Typeface.DEFAULT
                            }

                            override fun onLeave(index: Int, total: Int, leavePercent: Float, leftToRight: Boolean) {}
                            override fun onEnter(index: Int, total: Int, enterPercent: Float, leftToRight: Boolean) {}
                        }
                        commonPagerTitleView.setOnClickListener {
//                            //切换indicator
                            binding.libMarketActivityChildrenHallBrandProductListIndicator.onPageSelected(index)
                            binding.libMarketActivityChildrenHallBrandProductListIndicator.onPageScrolled(index, 0.0f, 0)
//                            //切换fragment
                            binding.libMarketActivityChildrenHallBrandProductListViewPager.currentItem = index
                        }
                        return commonPagerTitleView
                    }

                    override fun getIndicator(context: Context): IPagerIndicator? {
                        return null
                    }
                }
            }
        }

        with(binding.libMarketActivityChildrenHallBrandProductListViewPager) {
            val fragmentList = arrayListOf<Fragment>()
            categoryEntityList.forEach {
                fragmentList.add(
                    ARouter.getInstance()
                        .build(Router.FragmentScope.childrenHallBrandProductListFragment)
                        .withSerializable(CommonConstant.BundleKey.CATEGORY_TYPE, it.rankTypeEnum)
                        .withSerializable(CommonConstant.BundleKey.CATEGORY_NAME, it.title)
                        .navigation() as Fragment
                )
            }

            adapter = ViewPagerAdapter(supportFragmentManager).apply {
                setFragments(fragmentList)
            }
            currentItem = currentPosition
            addOnPageChangeListener(object : ViewPager.OnPageChangeListener {
                override fun onPageScrolled(position: Int, positionOffset: Float, positionOffsetPixels: Int) {
                    binding.libMarketActivityChildrenHallBrandProductListIndicator.onPageScrolled(position, positionOffset, positionOffsetPixels)
                }

                override fun onPageSelected(position: Int) {
                    binding.libMarketActivityChildrenHallBrandProductListIndicator.onPageSelected(position)

                    binding.libMarketActivityChildrenHallBrandProductListTitle.text = String.format("%s", categoryEntityList[position].title)
                }

                override fun onPageScrollStateChanged(state: Int) {
                    binding.libMarketActivityChildrenHallBrandProductListIndicator.onPageScrollStateChanged(state)
                }
            })

            offscreenPageLimit = fragmentList.size
        }
    }
}