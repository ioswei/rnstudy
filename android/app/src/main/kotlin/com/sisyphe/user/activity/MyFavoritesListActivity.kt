package com.sisyphe.user.activity

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.viewpager.widget.ViewPager
import com.alibaba.android.arouter.facade.annotation.Autowired
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.sisyphe.framework.Cache

import com.sisyphe.framework.event.MyFavoritesListPageChangeEvent
import com.sisyphe.framework.setStatusBarColor
import com.sisyphe.framework.statusBarLightMode
import com.sisyphe.framework.view.CommonTabAdapter
import com.sisyphe.framework.view.initMagicIndicator
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.user.activity.adapter.FavoritesSectionsPagerAdapter
import com.sisyphe.mobile.databinding.LibUserActivityMyFavoritesListBinding
import dagger.hilt.android.AndroidEntryPoint
import org.greenrobot.eventbus.EventBus

@Route(path = Router.ActivityScope.myFavoritesList, name = "我的收藏列表")
@AndroidEntryPoint
class MyFavoritesListActivity : AppCompatActivity() {

    private val titleList by lazy { mutableListOf("商品", "文化活动") }

    @Autowired(name = CommonConstant.BundleKey.PERSONAL_HOMEPAGE_USER_CODE)
    @JvmField
    var userCode: String? = null

    @Autowired(name = CommonConstant.BundleKey.SET_CURRENT_ITEM_INDEX)
    @JvmField
    var currentItem: Int? = 0

    lateinit var binding: LibUserActivityMyFavoritesListBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = LibUserActivityMyFavoritesListBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setStatusBarColor(android.R.color.white)
        statusBarLightMode()
        ARouter.getInstance().inject(this)

        binding.libUserActivityMyFavoritesListTitle.apply {
            setTitleContent(
                contentStr = if (userCode == null || userCode == Cache.userInfo?.userCode) {
                    "我的收藏"
                } else {
                    "TA的收藏"
                },
                fontSize = 18f
            )
            setClickBlock {
                onBackPressed()
            }
        }

        initFragments()
        initIndicator()

    }

    private fun initFragments() {
        val bookFragment = ARouter.getInstance()
            .build(Router.FragmentScope.myProductListFragment)
            .withString(CommonConstant.BundleKey.PERSONAL_HOMEPAGE_USER_CODE, userCode)
            .navigation() as Fragment

        val cultureFragment = ARouter.getInstance()
            .build(Router.FragmentScope.myCultureListFragment)
            .withString(CommonConstant.BundleKey.PERSONAL_HOMEPAGE_USER_CODE, userCode)
            .navigation() as Fragment

        val fragmentList = mutableListOf<Fragment>()
        fragmentList.add(bookFragment)
        fragmentList.add(cultureFragment)

        val sectionsPagerAdapter = FavoritesSectionsPagerAdapter(supportFragmentManager, fragmentList)
        with(binding.libUserActivityMyFavoritesListViewPager) {
            adapter = sectionsPagerAdapter
            noScroll = true
            addOnPageChangeListener(object : ViewPager.OnPageChangeListener {
                override fun onPageScrolled(position: Int, positionOffset: Float, positionOffsetPixels: Int) {
                }

                override fun onPageSelected(position: Int) {
                    EventBus.getDefault().post(MyFavoritesListPageChangeEvent(position))
                }

                override fun onPageScrollStateChanged(state: Int) {
                }
            })
            offscreenPageLimit = fragmentList.size
        }
    }

    private fun initIndicator() {
        initMagicIndicator(
            this,
            binding.libUserActivityMyFavoritesListIndicator,
            titleList,
            binding.libUserActivityMyFavoritesListViewPager,
            indicatorStyle = CommonTabAdapter.INDICATOR_STYLE_CUSTOM
        )

        binding.libUserActivityMyFavoritesListViewPager.currentItem = currentItem ?: 0
    }
}