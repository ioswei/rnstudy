package com.sisyphe.market.fragment

import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import androidx.fragment.app.FragmentTransaction
import com.alibaba.android.arouter.launcher.ARouter
import com.pocket.doraemon.screenHeight
import com.sisyphe.framework.widget.BaseDialogFragment
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibMarketFragmentThemeBookMyThemeBinding
import com.sisyphe.market.event.ThemeBookSearchMyThemeCloseMyThemeEvent
import com.sisyphe.market.event.ThemeBookSearchMyThemeEvent
import com.sisyphe.market.event.ThemeBookSearchMyThemeIndexChangeEvent
import com.sisyphe.market.event.ThemeBookSearchMyThemeSubscribeCount
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.px
import org.greenrobot.eventbus.EventBus
import org.greenrobot.eventbus.Subscribe
import org.greenrobot.eventbus.ThreadMode


/**
 *主题找书-我的主题
 */
class ThemeSearchBookAnimMyThemeDialogFragment : BaseDialogFragment() {

    private lateinit var mBinding: LibMarketFragmentThemeBookMyThemeBinding

    /**
     * 我的订阅和浏览历史
     */
    private var mThemeSearchBookMyThemeFragment: Fragment? = null
    private var mNowShowFragmentTag: String = ""
    private val mFragmentTags = mutableListOf<String>()
    private var mFragmentManager: FragmentManager? = null
    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {

        mBinding = LibMarketFragmentThemeBookMyThemeBinding.inflate(layoutInflater, container, false)
        initView()
        return mBinding.root
    }

    init {
        ARouter.getInstance().inject(this)
        EventBus.getDefault().register(this)
    }

    private fun initView() {
        mBinding.libMarketFragmentThemeBookMyThemeSubscription.setOnClickListener {
            chooseTextColor(0)
        }
        mBinding.libMarketFragmentThemeBookMyThemeHistory.setOnClickListener {
            chooseTextColor(1)
        }
        mFragmentManager = childFragmentManager

        //我的订阅和浏览历史

        mThemeSearchBookMyThemeFragment = ARouter.getInstance()
            .build(Router.FragmentScope.ThemeSearchBookMyThemeFragment)
            .navigation() as Fragment
        mThemeSearchBookMyThemeFragment?.let { popFragment(it) }

    }

    /***
     * 文字颜色变化
     */
    private fun chooseTextColor(index: Int) {
        EventBus.getDefault().post(ThemeBookSearchMyThemeEvent(index))
        mBinding.libMarketFragmentThemeBookMyThemeSubscription.setTextColor(Color.parseColor("#7A7A7A"))
        mBinding.libMarketFragmentThemeBookMyThemeHistory.setTextColor(Color.parseColor("#7A7A7A"))
        mBinding.libMarketFragmentThemeBookMyThemeSubscriptionCount.setTextColor(Color.parseColor("#7A7A7A"))
        mBinding.libMarketFragmentThemeBookMyThemeHistoryCount.setTextColor(Color.parseColor("#7A7A7A"))
        mBinding.libMarketFragmentThemeBookMyThemeSubscriptionConstraintLayout.background = null
        mBinding.libMarketFragmentThemeBookMyThemeHistoryConstraintLayout.background = null

        //我的订阅
        if (index == 0) {
            mBinding.libMarketFragmentThemeBookMyThemeSubscriptionCount.setTextColor(Color.parseColor("#046626"))
            mBinding.libMarketFragmentThemeBookMyThemeSubscription.setTextColor(Color.parseColor("#046626"))
            mBinding.libMarketFragmentThemeBookMyThemeSubscriptionConstraintLayout.background =
                ContextCompat.getDrawable(requireActivity(), R.drawable.lib_market_fragment_theme_book_my_theme_title_bg)
            return
        }

        //我的历史
        mBinding.libMarketFragmentThemeBookMyThemeHistoryCount.setTextColor(Color.parseColor("#046626"))
        mBinding.libMarketFragmentThemeBookMyThemeHistory.setTextColor(Color.parseColor("#046626"))
        mBinding.libMarketFragmentThemeBookMyThemeHistoryConstraintLayout.background =
            ContextCompat.getDrawable(requireActivity(), R.drawable.lib_market_fragment_theme_book_my_theme_title_bg)
    }


    @Subscribe(threadMode = ThreadMode.MAIN)
    fun onEvent(event: Any?) {
        when (event) {
            //来自我的主题去逛逛
            is ThemeBookSearchMyThemeCloseMyThemeEvent -> {
                dismiss()
            }

            is ThemeBookSearchMyThemeIndexChangeEvent -> {
                chooseTextColor(event.chooseIndex)
            }

            is ThemeBookSearchMyThemeSubscribeCount -> {
                if (event.count > 0) {
                    mBinding.libMarketFragmentThemeBookMyThemeSubscriptionCount.text = event.count.toString()
                }
            }
        }
    }


    /**
     * fragment 的替换
     */
    private fun popFragment(replaceFragment: Fragment) {
        mNowShowFragmentTag = replaceFragment.javaClass.name
        val fragmentTransaction: FragmentTransaction? = mFragmentManager?.beginTransaction()
        for (i in mFragmentTags.indices) {
            val fragment = mFragmentManager?.findFragmentByTag(mFragmentTags[i])
            if (fragment != null && fragment.isAdded) {
                fragmentTransaction?.hide(fragment)
            }
        }
        if (replaceFragment.isAdded) {
            fragmentTransaction?.show(replaceFragment)
        } else {
            mFragmentTags.add(replaceFragment.javaClass.name)
            fragmentTransaction?.add(R.id.lib_market_fragment_theme_book_my_theme_fragment_container, replaceFragment, replaceFragment.javaClass.name)
        }
        fragmentTransaction?.commitAllowingStateLoss()
        mFragmentManager?.executePendingTransactions()
    }

    override fun getHeight(): Int {
        return (screenHeight - 96.px()).toInt()
    }


    override fun onDestroy() {
        EventBus.getDefault().unregister(this)
        super.onDestroy()
    }


}