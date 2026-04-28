package com.sisyphe.market.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import androidx.fragment.app.FragmentTransaction
import com.alibaba.android.arouter.launcher.ARouter
import com.pocket.doraemon.screenHeight
import com.sisyphe.framework.widget.BaseDialogFragment
import com.sisyphe.mobile.R
import com.sisyphe.market.activity.view.ThemeSearchBookSearchTitleXView
import com.sisyphe.mobile.databinding.LibMarketFragmentThemeBookSearchBinding
import com.sisyphe.market.event.SearchBookSearchSearchResultEvent
import com.sisyphe.market.event.SearchTopicEvent
import com.sisyphe.market.event.SearchTopicHistoryEvent
import com.sisyphe.market.event.ThemeSearchBookSearchHistoryEvent
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.px
import org.greenrobot.eventbus.EventBus
import org.greenrobot.eventbus.Subscribe
import org.greenrobot.eventbus.ThreadMode


/**
 * 新版主题找书-搜索主题
 */
class ThemeSearchBookAnimSearchDialogFragment : BaseDialogFragment() {

    private lateinit var mBinding: LibMarketFragmentThemeBookSearchBinding

    private var mFragmentManager: FragmentManager? = null

    private val mFragmentTags = mutableListOf<String>()

    private var mNowShowFragmentTag: String = ""

    /**
     * 历史记录以及热门主题页面
     */
    private var mHistoryFragment: Fragment? = null

    /**
     * 搜索结果页
     */
    private var mReFragment: Fragment? = null

    /**
     * 搜索联想词页
     */
    private var mAssociateFragment: Fragment? = null

    /**
     *正在搜索的关键词
     */
    private var mStartSearchTitle = ""


    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        ARouter.getInstance().inject(this)
        mBinding = LibMarketFragmentThemeBookSearchBinding.inflate(layoutInflater, container, false)
        initView()
        loadData()
        return mBinding.root
    }


    fun initView() {
        mFragmentManager = childFragmentManager
        ARouter.getInstance().inject(this)
        EventBus.getDefault().register(this)

        //历史记录
        mHistoryFragment = ARouter.getInstance()
            .build(Router.FragmentScope.SearchThemeBookSearchHistoryFragment)
            .navigation() as Fragment

        //搜索结果
        mReFragment = ARouter.getInstance()
            .build(Router.FragmentScope.ThemeSearchBookSearchResultFragment)
            .navigation() as Fragment


        //联想词使用以前的，以前的没人使用
        mAssociateFragment = ARouter.getInstance()
            .build(Router.FragmentScope.ThemeSearchBookAnimAssociatedFragment)
            .navigation() as Fragment


        mBinding.libMarketActivityTopicSearch.apply {
            setBackState(false)
            setClickBlock { type, content ->
                when (type) {
                    //点击取消
                    ThemeSearchBookSearchTitleXView.CLICK_BACK -> {
                        if (content.isNotEmpty()) {
                            dismiss()
                        }
                    }

                    //点击搜索
                    ThemeSearchBookSearchTitleXView.CLICK_SEARCH -> {
                        startSearch(content)
                    }

                    //实时输入提示
                    ThemeSearchBookSearchTitleXView.INPUT_CONTENT -> {
                        if (content.isNotEmpty()) {

                            //这样做的目的，为了避免重复的请求搜索接口，因为点击联想词开始搜索后，联想词会自动触发这里
                            if (content != mStartSearchTitle) {
                                showAssociateFragment()
                                EventBus.getDefault().post(SearchTopicEvent(content, true))
                            } else {
                                mStartSearchTitle = ""
                            }
                            mBinding.libMarketActivityTopicSearch.setSearchText("搜索")

                        } else {
                            mHistoryFragment?.let { popFragment(it) }
                            mBinding.libMarketActivityTopicSearch.setSearchText("取消")
                            EventBus.getDefault().post(ThemeSearchBookSearchHistoryEvent())
                        }
                    }
                }
            }
            setHintStr("搜索主题")
            setContentStr("", false)
        }
        mHistoryFragment?.let { popFragment(it) }
    }


    /**
     * 搜索
     */
    private fun startSearch(content: String) {
        mBinding.libMarketActivityTopicSearch.hideKeyboard()
        EventBus.getDefault().postSticky(SearchBookSearchSearchResultEvent(content, true))
        mReFragment?.let { popFragment(it) }
    }


    /**
     * 联想词
     */
    private fun showAssociateFragment() {
        if (mNowShowFragmentTag != "searchTopicAssociatedFragment") {
            mAssociateFragment?.let { popFragment(it) }
        }
    }

    override fun getHeight(): Int {
        return (screenHeight - 96.px()).toInt()
    }


    fun loadData() {
        mBinding.libMarketActivityTopicSearch.setContentStr("", true)
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    fun onEvent(event: Any?) {
        when (event) {
            //搜索通知
            is SearchTopicHistoryEvent -> {
                mStartSearchTitle = event.keyWord
                startSearch(mStartSearchTitle)
                mBinding.libMarketActivityTopicSearch.setContentStr(mStartSearchTitle)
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
            fragmentTransaction?.add(R.id.lib_market_activity_topic_search_fragment_container, replaceFragment, replaceFragment.javaClass.name)
        }
        fragmentTransaction?.commitAllowingStateLoss()
        mFragmentManager?.executePendingTransactions()
    }

    override fun onDestroy() {
        EventBus.getDefault().unregister(this)
        super.onDestroy()
    }
}