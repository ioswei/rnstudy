package com.sisyphe.user.activity

import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.viewpager.widget.ViewPager
import com.alibaba.android.arouter.facade.annotation.Autowired
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.sisyphe.framework.BasePagerAdapter

import com.sisyphe.framework.setStatusBarColor
import com.sisyphe.framework.statusBarLightMode
import com.sisyphe.framework.view.CommonTabAdapter
import com.sisyphe.framework.view.NormalTitleView
import com.sisyphe.framework.view.initMagicIndicator
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.mobile.databinding.LibUserActivityPersonalFollowBinding
import com.sisyphe.user.viewModel.PersonalFollowViewModel
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

/**
 * 我的关注
 */
@AndroidEntryPoint
@Route(path = Router.ActivityScope.personalFollow, name = "我的关注")
class PersonalFollowActivity : AppCompatActivity() {

    @Inject
    lateinit var viewModel: PersonalFollowViewModel

    private var binding: LibUserActivityPersonalFollowBinding? = null

    @Autowired(name = CommonConstant.BundleKey.PERSONAL_HOMEPAGE_USER_CODE)
    @JvmField
    var userCode: String? = null

    @Autowired(name = CommonConstant.BundleKey.PERSONAL_HOMEPAGE_USER_NAME)
    @JvmField
    var userName: String? = "我的关注"

    @Autowired(name = CommonConstant.BundleKey.SET_CURRENT_ITEM_INDEX)
    @JvmField
    var currentItem: Int? = 0

    // 从哪个页面进入的
    @Autowired(name = CommonConstant.BundleKey.COME_FROM_INFO)
    @JvmField
    var comeFromInfo: String? = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = LibUserActivityPersonalFollowBinding.inflate(layoutInflater)
        setContentView(binding?.root)
        setStatusBarColor(android.R.color.white)
        statusBarLightMode()
        ARouter.getInstance().inject(this)

        initView()
        viewModel.initData(userCode, comeFromInfo)
    }

    private fun initView() {
        initTitle()
        initBottomContent()
        initIndicator()
    }

    private fun initTitle() {
        binding?.libUserFallowNtvTitle?.apply {
            setTitleContent(contentStr = "$userName", fontSize = 18f)
            binding?.libUserFallowMagicIndicator?.visibility = View.VISIBLE
        }
        binding?.libUserFallowNtvTitle?.onClickListener = object : NormalTitleView.OnClickListener {
            override fun onClick(type: Int) {
                finish()
            }
        }
    }

    /**
     * 初始化分类指示器
     */
    private fun initIndicator() {
        val indicators: MutableList<String> = mutableListOf()
        viewModel.indicatorsMutableLiveData.observe(this) {
            indicators.clear()
            indicators.addAll(it)
            binding?.libUserFallowMagicIndicator?.let { it1 ->
                binding?.libUserFallowViewPager?.let { it2 ->
                    initMagicIndicator(
                        this,
                        it1, indicators, it2, CommonTabAdapter.INDICATOR_STYLE_ONE
                    )
                }
            }
        }
    }

    /**
     * 初始化底部内容
     */
    private fun initBottomContent() {
        val mFragments = mutableListOf<Fragment>()
        val mVpAdapter = BasePagerAdapter(supportFragmentManager, mFragments)
        binding?.libUserFallowViewPager?.apply {
            // 是否从消息/搜索进入
            noScroll = comeFromInfo == Router.ActivityScope.messageNotify
            adapter = mVpAdapter
            addOnPageChangeListener(object : ViewPager.OnPageChangeListener {
                override fun onPageScrolled(position: Int, positionOffset: Float, positionOffsetPixels: Int) {
                }

                override fun onPageSelected(position: Int) {
                }

                override fun onPageScrollStateChanged(state: Int) {
                }

            })
        }
        viewModel.mFragmentsMutableLiveData.observe(this) {
            mFragments.clear()
            mFragments.addAll(it)
            binding?.libUserFallowViewPager?.adapter?.notifyDataSetChanged()
            binding?.libUserFallowViewPager?.currentItem = currentItem ?: 0
        }
    }
}