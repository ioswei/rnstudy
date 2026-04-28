package com.sisyphe.user.activity

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentPagerAdapter
import androidx.viewpager.widget.ViewPager
import com.alibaba.android.arouter.facade.annotation.Autowired
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.sisyphe.framework.event.MyFavoritesListPageChangeEvent
import com.sisyphe.framework.setStatusBarColor
import com.sisyphe.framework.statusBarLightMode
import com.sisyphe.framework.view.CommonTabAdapter
import com.sisyphe.framework.view.initMagicIndicator
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.mobile.databinding.LibUserActivityThumbUpCommentsBinding
import dagger.hilt.android.AndroidEntryPoint

/**
 * 点赞与评论
 */
@AndroidEntryPoint
@Route(path = Router.ActivityScope.thumbUpComments, name = "点赞与评论")
class ThumbUpCommentsActivity : AppCompatActivity() {

    private val titleList by lazy { mutableListOf("点赞", "评论") }

    @Autowired(name = CommonConstant.BundleKey.PERSONAL_HOMEPAGE_USER_CODE)
    @JvmField
    var userCode: String? = null

    @Autowired(name = CommonConstant.BundleKey.SET_CURRENT_ITEM_INDEX)
    @JvmField
    var currentItem: Int? = 0

    lateinit var binding: LibUserActivityThumbUpCommentsBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = LibUserActivityThumbUpCommentsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        statusBarLightMode()
        setStatusBarColor(android.R.color.white)

        ARouter.getInstance().inject(this)

        binding.libUserActivityThumbUpCommentsTitle.apply {
            setTitleContent(
                contentStr = "点赞评论",
                fontSize = 18f
            )
            setClickBlock {
                finish()
            }
        }

        initFragments()
        initIndicator()
    }

    private fun initFragments() {
        val thumbUpFragment = ARouter.getInstance()
            .build(Router.FragmentScope.myThumbUpFragment)
            .withInt(CommonConstant.FragmentKey.INDEX_FRAGMENT, 0)
            .withString(CommonConstant.BundleKey.PERSONAL_HOMEPAGE_USER_CODE, userCode)
            .navigation() as Fragment

        val commentsFragment = ARouter.getInstance()
            .build(Router.FragmentScope.myCommentFragment)
            .withString(CommonConstant.BundleKey.PERSONAL_HOMEPAGE_USER_CODE, userCode)
            .withInt(CommonConstant.FragmentKey.INDEX_FRAGMENT, 0)
            .navigation() as Fragment

        val fragmentList = mutableListOf<Fragment>()
        fragmentList.add(thumbUpFragment)
        fragmentList.add(commentsFragment)

        val sectionsPagerAdapter = object : FragmentPagerAdapter(supportFragmentManager) {

            override fun getItem(position: Int): Fragment {
                return fragmentList[position]
            }

            override fun getCount(): Int {
                return fragmentList.size
            }
        }
        with(binding.libUserActivityThumbUpCommentsViewPager) {
            adapter = sectionsPagerAdapter
            noScroll = true
            addOnPageChangeListener(object : ViewPager.OnPageChangeListener {
                override fun onPageScrolled(position: Int, positionOffset: Float, positionOffsetPixels: Int) {
                }

                override fun onPageSelected(position: Int) {
                    org.greenrobot.eventbus.EventBus.getDefault().post(MyFavoritesListPageChangeEvent(position))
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
            binding.libUserActivityThumbUpCommentsIndicator,
            titleList,
            binding.libUserActivityThumbUpCommentsViewPager,
            indicatorStyle = CommonTabAdapter.INDICATOR_STYLE_TEN
        )

        binding.libUserActivityThumbUpCommentsViewPager.currentItem = currentItem ?: 0
    }
}