package com.sisyphe.market.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.GridLayoutManager
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.gaea.viewModel.TopicViewModel
import com.sisyphe.framework.LoginJumpUtils
import com.sisyphe.framework.click.click
import com.sisyphe.framework.widget.GridSpacingItemDecoration
import com.sisyphe.gaea.pojo.request.ThemeSearchBookMySubscribe
import com.sisyphe.gaea.pojo.topic.MySubscribeEntity
import com.sisyphe.login.event.LoginResultEvent
import com.sisyphe.mobile.databinding.LibMarketLayoutThemeSearchBookMyThemeBinding
import com.sisyphe.market.event.ThemeBookSearchMyThemeEvent
import com.sisyphe.market.event.ThemeBookSearchMyThemeIndexChangeEvent
import com.sisyphe.market.event.ThemeBookSearchMyThemeSubscribeCount
import com.sisyphe.market.fragment.adapter.ThemeSearchBookMyBrowsingHistoryListAdapter
import com.sisyphe.market.fragment.adapter.ThemeSearchBookMySubscriptionListAdapter
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.roundPx
import dagger.hilt.android.AndroidEntryPoint
import org.greenrobot.eventbus.EventBus
import org.greenrobot.eventbus.Subscribe
import org.greenrobot.eventbus.ThreadMode
import javax.inject.Inject


/**
 * 我的主题-我的订阅和浏览历史
 */

@AndroidEntryPoint
@Route(path = Router.FragmentScope.ThemeSearchBookMyThemeFragment, name = "我的主题-我的订阅和浏览历史")
class ThemeSearchBookMyThemeFragment : Fragment() {

    private lateinit var mBinding: LibMarketLayoutThemeSearchBookMyThemeBinding

    private val mTopicViewModel: TopicViewModel by viewModels()

    /**
     * 0 我的订阅  1 我的历史
     */
    private var mNowChooseIndex = 0

    /**
     * 订阅index
     */
    private var mPageSubscribeIndex = 1


    @Inject
    lateinit var mThemeSearchBookMySubscriptionListAdapter: ThemeSearchBookMySubscriptionListAdapter

    @Inject
    lateinit var mThemeSearchBookMyBrowsingHistoryListAdapter: ThemeSearchBookMyBrowsingHistoryListAdapter

    /**
     *是否有订阅的数据
     */
    private var mHasSubscribeData = true

    /**
     * 是否有历史数据
     */
    private var mHasHistoryData = false


    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        mBinding = LibMarketLayoutThemeSearchBookMyThemeBinding.inflate(inflater, container, false)
        initView()
        return mBinding.root
    }

    fun initView() {
        ARouter.getInstance().inject(this)
        EventBus.getDefault().register(this)

        mBinding.libMarketLayoutThemeSearchBookMyThemeListRefreshView.setOnLoadMoreListener {
            mPageSubscribeIndex += 1
            requestSubscribeData(mPageSubscribeIndex)
        }

        mBinding.libMarketLayoutThemeSearchBookMyThemeListRefreshView.setOnRefreshListener {
            mPageSubscribeIndex = 1
            mThemeSearchBookMySubscriptionListAdapter.clearData()
            requestSubscribeData(mPageSubscribeIndex)
        }


        with(mBinding.libMarketLayoutThemeSearchBookMyThemeListRecyclerView) {
            layoutManager = GridLayoutManager(context, 2)
            addItemDecoration(GridSpacingItemDecoration(2, 11f.roundPx(), 16f.roundPx(), false))
            adapter = mThemeSearchBookMySubscriptionListAdapter.apply {
            }
        }

        with(mBinding.libMarketLayoutThemeSearchBookMyThemeHistoryListRecyclerView) {
            layoutManager = GridLayoutManager(context, 2)
            addItemDecoration(GridSpacingItemDecoration(2, 11f.roundPx(), 16f.roundPx(), false))
            adapter = mThemeSearchBookMyBrowsingHistoryListAdapter.apply {
            }
        }

        mBinding.libMarketFragmentThemeBookMyThemeHistoryListToLoginTextview.click {
            LoginJumpUtils.isLoginJump(requireActivity(), true)
        }

        if (LoginJumpUtils.isLoginJump(requireContext(), false)) {
            mBinding.libMarketLayoutThemeSearchBookMyThemeLoadDialog.visibility = View.VISIBLE
            requestSubscribeData()
        } else {
            setNoLogin(true)
        }
        setChooseIndex(0)
    }

    /**
     * 请求我的订阅页面
     */
    private fun requestSubscribeData(pageNum: Int = 1) {

        mTopicViewModel.mySubscribe(
            ThemeSearchBookMySubscribe("2", pageNum = pageNum)
        ).observe(viewLifecycleOwner) {
            it.response?.let { response ->
                hideLoading()

                if (mPageSubscribeIndex == 1 && !mHasHistoryData) {
                    getHistoryData()
                }

                //没有数据
                if (response.data.mySub.size == 0 && mPageSubscribeIndex == 1) {
                    mHasSubscribeData = false
                    mThemeSearchBookMySubscriptionListAdapter.addNoData()
                    mBinding.libMarketLayoutThemeSearchBookMyThemeListRefreshView.setEnableLoadMore(false)
                } else {
                    val count = response.data.subCount
                    EventBus.getDefault().post(ThemeBookSearchMyThemeSubscribeCount(count))
                    mHasSubscribeData = true
                    finishLoadMoreRefreshView()
                    mThemeSearchBookMySubscriptionListAdapter.insertData(response.data.mySub, false)
                    if (response.data.mySub.size < 10) {
                        mBinding.libMarketLayoutThemeSearchBookMyThemeListRefreshView.setEnableLoadMore(false)
                    } else {
                        mBinding.libMarketLayoutThemeSearchBookMyThemeListRefreshView.setEnableLoadMore(true)
                    }
                }
            } ?: it.errorResponse?.let { _ ->
                //登录失效
                Toast.makeText(requireActivity(), it?.errorResponse?.errorMessage, Toast.LENGTH_SHORT).show()
                hideLoading()
            }
        }
    }


    private fun hideLoading() {
        if (mBinding.libMarketLayoutThemeSearchBookMyThemeLoadDialog.visibility == View.VISIBLE) {
            mBinding.libMarketLayoutThemeSearchBookMyThemeLoadDialog.cancelAnimation()
            mBinding.libMarketLayoutThemeSearchBookMyThemeLoadDialog.visibility = View.GONE
        }
    }


    /**
     * 请求历史数据
     * 不需要分页，只有20条数据
     */
    private fun getHistoryData() {
        mTopicViewModel.mySubscribe(
            ThemeSearchBookMySubscribe("3")
        ).observe(viewLifecycleOwner) {
            val response = it.response
            if (null != response) {
                mHasHistoryData = response.data.myHistory.size != 0
                mThemeSearchBookMyBrowsingHistoryListAdapter.insertData(response.data.myHistory, false)
            }
            setDefaultChooseIndex()
        }
    }


    private fun finishLoadMoreRefreshView() {
        mBinding.libMarketLayoutThemeSearchBookMyThemeListRefreshView.finishLoadMore()
        mBinding.libMarketLayoutThemeSearchBookMyThemeListRefreshView.finishRefresh()
    }


    /**
     * 未登录提示
     */
    private fun setNoLogin(isNotLogin: Boolean = true) {
        if (isNotLogin) {
            mBinding.libMarketFragmentThemeBookMyThemeHistoryListToLogin.visibility = View.VISIBLE
            return
        }
        mBinding.libMarketFragmentThemeBookMyThemeHistoryListToLogin.visibility = View.GONE
    }

    fun finishLoadMore(myHistory: MutableList<MySubscribeEntity>) {
        finishLoadMoreRefreshView()
        mThemeSearchBookMyBrowsingHistoryListAdapter.insertData(myHistory, false)
    }


    private fun setChooseIndex(nowChooseIndex: Int) {
        mNowChooseIndex = nowChooseIndex
        if (nowChooseIndex == 0) {
            mBinding.libMarketLayoutThemeSearchBookMyThemeNestedScroll.visibility = View.VISIBLE
            mBinding.libMarketLayoutThemeSearchBookMyThemeHistoryListRecyclerView.visibility = View.INVISIBLE
            mBinding.libMarketFragmentThemeBookMyThemeHistoryListToLoginTitle.text = "登录后可查看订阅的主题"
        } else {
            mBinding.libMarketFragmentThemeBookMyThemeHistoryListToLoginTitle.text = "登录后可查看我的浏览历史"
            mBinding.libMarketLayoutThemeSearchBookMyThemeNestedScroll.visibility = View.GONE
            mBinding.libMarketLayoutThemeSearchBookMyThemeHistoryListRecyclerView.visibility = View.VISIBLE
        }
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    fun onEvent(event: Any?) {
        when (event) {
            // 登录结果通知
            is LoginResultEvent -> {
                // 是否登录成功，登录成功者取用户信息保存，并通知更新用户信息
                val resultCode: Int = event.resultCode
                if (resultCode == 0) {
                    setNoLogin(false)
                    mPageSubscribeIndex = 1
                    // 登录成功,是否登录成功,0:成功，1：取消，-1：失败
                    requestSubscribeData(1)
                }
            }

            is ThemeBookSearchMyThemeEvent -> {
                setChooseIndex(event.chooseIndex)
            }

        }
    }


    /**
     * 用户进入【我的主题】时，如果：
     * 两个 tab 下都有/都没有内容，默认进入【我的订阅】；
     * 只有一个 tab 下有内容时默认进入有内容那个
     */

    private fun setDefaultChooseIndex() {
        //程序中只有一种情况，没订阅但是历史有数据的情况
        if (!mHasSubscribeData && mHasHistoryData) {
            EventBus.getDefault().post(ThemeBookSearchMyThemeIndexChangeEvent(1))
        }
    }


    override fun onDestroy() {
        EventBus.getDefault().unregister(this)
        super.onDestroy()
    }
}