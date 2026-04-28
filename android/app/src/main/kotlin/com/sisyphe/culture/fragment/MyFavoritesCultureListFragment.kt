package com.sisyphe.culture.fragment

import android.graphics.Rect
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.alibaba.android.arouter.facade.annotation.Autowired
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.gaea.viewModel.CultureViewModel
import com.sisyphe.culture.adapter.MyFavoritesCultureListAdapter
import com.sisyphe.mobile.databinding.LibCultureFragmentMyFavoritesCultureListBinding
import com.sisyphe.framework.Cache
import com.sisyphe.framework.event.MyFavoritesListPageChangeEvent
import com.sisyphe.framework.view.FailedView
import com.sisyphe.framework.widget.SwipeItemLayout
import com.sisyphe.gaea.event.FavoritesEvent
import com.sisyphe.gaea.event.FavoritesType
import com.sisyphe.gaea.pojo.request.GetCollectionCulturalActivityListRequest
import com.sisyphe.login.event.LoginExceptionInterceptorEvent
import com.sisyphe.login.event.LoginResultEvent

import com.sisyphe.framework.networkAvailable
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.roundPx
import com.sisyphe.toolkit.toast
import dagger.hilt.android.AndroidEntryPoint
import org.greenrobot.eventbus.EventBus
import org.greenrobot.eventbus.Subscribe
import org.greenrobot.eventbus.ThreadMode
import javax.inject.Inject

@Route(path = Router.FragmentScope.myCultureListFragment, name = "我的文化活动收藏")
@AndroidEntryPoint
class MyFavoritesCultureListFragment : Fragment() {

    private val cultureViewModel: CultureViewModel by viewModels()

    @Autowired(name = CommonConstant.BundleKey.PERSONAL_HOMEPAGE_USER_CODE)
    @JvmField
    var userCode: String? = null

    @Inject
    lateinit var mAdapter: MyFavoritesCultureListAdapter

    private var pageIndex = 1

    private var binding: LibCultureFragmentMyFavoritesCultureListBinding? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        ARouter.getInstance().inject(this)
        EventBus.getDefault().register(this)
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        binding = LibCultureFragmentMyFavoritesCultureListBinding.inflate(layoutInflater, container, false)
        return binding?.root
    }

    override fun onViewStateRestored(savedInstanceState: Bundle?) {
        super.onViewStateRestored(savedInstanceState)
        initView()
        initData()
    }

    private fun initView() {
        mAdapter.apply {
            isUserMaster = userCode == null || userCode == Cache.userInfo?.userCode
            setClickBlock { _, entity, _ ->
                cultureViewModel.doCancelCollect(entity.activityId ?: "").observe(viewLifecycleOwner) {
                    it.response?.let {
                        postFavoriteBookSelectionHandSuccess()
                    } ?: it.errorResponse?.let {

                    }
                }
            }
        }

        binding?.libCultureFragmentMyFavoritesCultureListRecyclerView?.apply {
            layoutManager = LinearLayoutManager(context)
            addItemDecoration(object : RecyclerView.ItemDecoration() {

                @Deprecated("Deprecated in Java")
                override fun getItemOffsets(outRect: Rect, itemPosition: Int, parent: RecyclerView) {
                    if (itemPosition == 0) {
                        outRect.top = 20f.roundPx()
                    } else {
                        outRect.top = 11f.roundPx()
                    }
                }

            })
            adapter = mAdapter
        }

        if (userCode == null || userCode == Cache.userInfo?.userCode) {
            binding?.libCultureFragmentMyFavoritesCultureListRecyclerView?.addOnItemTouchListener(SwipeItemLayout.OnSwipeItemTouchListener(context))
        }

        binding?.libCultureFragmentMyFavoritesCultureListRefreshView?.apply {
            setEnableLoadMore(false)
            setOnRefreshListener { getCultureList(true) }
            setOnLoadMoreListener { getCultureList() }
        }

        initFailed()
    }

    private fun initData() {
        getCultureList(true)
    }

    override fun onDestroy() {
        binding = null
        if (EventBus.getDefault().isRegistered(this)) {
            EventBus.getDefault().unregister(this)
        }
        super.onDestroy()
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    fun onEvent(event: Any) {
        when (event) {
            is FavoritesEvent -> {
                if (FavoritesType.CULTURE == event.type) {
                    mAdapter.items.filter { entity -> entity.activityId == event.id }.let {
                        if (it.isNotEmpty()) {
                            it[0].isFavorites = !event.isCancel
                        }
                    }
                    mAdapter.notifyDataSetChanged()
                }
            }

            is LoginResultEvent -> {
                //是否登录成功，登录成功者取用户信息保存，并通知更新用户信息
                val resultCode = event.resultCode
                if (resultCode == 0) {
                    requestRefresh()
                }
            }

            is MyFavoritesListPageChangeEvent -> {
                mAdapter.pageChangeListener()
            }

            is LoginExceptionInterceptorEvent -> {
                ARouter.getInstance().build(Router.ActivityScope.loginTips).navigation()
                Cache.userInfo = null
                requireActivity().finish()
            }
        }
    }

    /**
     * 获取活动列表
     */
    private fun getCultureList(isFirst: Boolean = false) {
        if (isFirst) {
            pageIndex = 1
            mAdapter.addData(mutableListOf())
            binding?.libCultureFragmentMyFavoritesCultureListRefreshView?.setEnableLoadMore(false)
        } else {
            pageIndex += 1
        }
        val request = GetCollectionCulturalActivityListRequest()
        val mUserCode = if (userCode == Cache.userInfo?.userCode) {
            null
        } else {
            request.onlyRelease = true
            userCode
        }
        request.pageNum = "$pageIndex"
        request.pageSize = "20"
        request.userCode = mUserCode
        cultureViewModel.getCollectionCulturalActivityList(request).observe(viewLifecycleOwner) {
            it.response?.let { response ->
                if (pageIndex == 1) {
                    mAdapter.setData(response.data.records)
                } else {
                    mAdapter.addData(response.data.records)
                }
                binding?.libCultureFragmentMyFavoritesCultureListRefreshView?.setEnableLoadMore(response.data.hasNextPage)
                onFailed(FailedView.FAILED_NORMAL)
            } ?: it.errorResponse?.let { response ->
                onFailed(FailedView.V2_FAILED_FAIL)
                if (401 == response.errorType || 200002 == response.errorType) {
                    EventBus.getDefault().post(LoginExceptionInterceptorEvent())
                }
            }
            binding?.libCultureFragmentMyFavoritesCultureListRefreshView?.apply {
                finishRefresh()
                finishLoadMore()
            }
        }
    }

    private fun requestRefresh() {
        if (!context.networkAvailable()) {
            binding?.libCultureFragmentMyFavoritesCultureListRefreshView?.finishRefresh()
            onFailed(FailedView.FAILED_DEFAULT)
            context?.toast("网络不可用，请稍后再试")
        } else {
            getCultureList(true)
        }
    }

    private fun postFavoriteBookSelectionHandSuccess() {
        context?.toast("取消收藏成功")
        getCultureList(true)
    }

    private fun initFailed() {
        binding?.libCultureFragmentMyFavoritesCultureListEmptyView?.setRefreshShow(true)
        binding?.libCultureFragmentMyFavoritesCultureListEmptyView?.setFailedType(FailedView.V2_DEFAULT_LOADING)
        binding?.libCultureFragmentMyFavoritesCultureListEmptyView?.setOnRefreshClickListener(object : FailedView.OnRefreshClickListener {
            override fun onRefresh() {
                binding?.libCultureFragmentMyFavoritesCultureListRefreshView?.autoRefresh()
            }
        })
    }

    private fun onFailed(failType: Int) {
        if (isAdded) {
            if (requireActivity().networkAvailable()) {
                if (mAdapter.itemCount == 0) {
                    if (failType == FailedView.V2_FAILED_FAIL) {
                        binding?.libCultureFragmentMyFavoritesCultureListEmptyView?.setFailedType(FailedView.V2_FAILED_FAIL)
                    } else {
                        binding?.libCultureFragmentMyFavoritesCultureListEmptyView?.setFailedType(FailedView.V2_NO_DATA)
                    }
                } else {
                    binding?.libCultureFragmentMyFavoritesCultureListEmptyView?.setFailedType(FailedView.FAILED_NORMAL)
                }
            } else {
                if (mAdapter.itemCount == 0) {
                    binding?.libCultureFragmentMyFavoritesCultureListEmptyView?.setFailedType(FailedView.V2_NET_FAIL)
                }
                context?.toast("网络不可用，请稍后再试")
            }
        }
    }
}