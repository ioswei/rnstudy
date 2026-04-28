package com.sisyphe.user.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.alibaba.android.arouter.facade.annotation.Autowired
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.gaea.viewModel.ReadViewModel
import com.sisyphe.framework.Cache
import com.sisyphe.framework.adapter.VideoSwipeListAdapter
import com.sisyphe.framework.view.FailedView
import com.sisyphe.framework.widget.SwipeItemLayout
import com.sisyphe.gaea.exec.entity.ErrorType
import com.sisyphe.gaea.pojo.read.request.VideoDetailCollectionThumbsRequest
import com.sisyphe.gaea.pojo.request.VideoCollectionListRequest
import com.sisyphe.gaea.pojo.response.CollectionVideoListResponse
import com.sisyphe.login.event.LoginResultEvent

import com.sisyphe.framework.networkAvailable
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.toast
import com.sisyphe.mobile.databinding.LibUserFragmentMyVideoListBinding
import dagger.hilt.android.AndroidEntryPoint
import org.greenrobot.eventbus.EventBus
import org.greenrobot.eventbus.Subscribe
import org.greenrobot.eventbus.ThreadMode

@Route(path = Router.FragmentScope.myVideoListFragment, name = "我的视频收藏")
@AndroidEntryPoint
class MyFavoritesVideoListFragment : Fragment() {

    private val readViewModel: ReadViewModel by viewModels()

    @Autowired(name = CommonConstant.BundleKey.PERSONAL_HOMEPAGE_USER_CODE)
    @JvmField
    var userCode: String? = null

    private var pageNum = 1

    private var binding: LibUserFragmentMyVideoListBinding? = null

    private val myVideoListAdapter by lazy {
        context?.let {
            VideoSwipeListAdapter(false, userCode == null || userCode == Cache.userInfo?.userCode) { _, entity ->
                val id = entity.videoId
                requestVideoCancelCollection(videoId = id)
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        ARouter.getInstance().inject(this)
        EventBus.getDefault().register(this)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = LibUserFragmentMyVideoListBinding.inflate(layoutInflater, container, false)
        return binding?.root
    }

    override fun onDestroy() {
        binding = null
        if (EventBus.getDefault().isRegistered(this)) {
            EventBus.getDefault().unregister(this)
        }
        super.onDestroy()
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    fun onEvent(event: LoginResultEvent) {
        //是否登录成功，登录成功者取用户信息保存，并通知更新用户信息
        val resultCode = event.resultCode
        if (resultCode == 0) {
            requestRefresh()
        }
    }

    @Deprecated("Deprecated in Java")
    override fun onActivityCreated(savedInstanceState: Bundle?) {
        super.onActivityCreated(savedInstanceState)

        binding?.libUserFragmentMyVideoListRecyclerView?.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = myVideoListAdapter
        }
        if (userCode == null || userCode == Cache.userInfo?.userCode) {
            binding?.libUserFragmentMyVideoListRecyclerView?.addOnItemTouchListener(
                SwipeItemLayout.OnSwipeItemTouchListener(
                    context
                )
            )
        }

        binding?.libUserFragmentMyVideoListSmartRefresh?.setEnableRefresh(true)
        binding?.libUserFragmentMyVideoListSmartRefresh?.setOnRefreshListener { requestRefresh() }
        binding?.libUserFragmentMyVideoListSmartRefresh?.setOnLoadMoreListener {
            pageNum++
            loadData()
        }

        initFailed()
        onFailed(FailedView.FAILED_DEFAULT)

    }

    override fun onResume() {
        super.onResume()
        loadData()
    }

    private fun loadData() {
        if (context != null) {
            val request = VideoCollectionListRequest()
            val mUserCode = if (userCode == Cache.userInfo?.userCode) {
                null
            } else {
                request.onlyRelease = true
                userCode
            }
            request.pageNum = "$pageNum"
            request.pageSize = "20"
            request.userCode = mUserCode
            readViewModel.myCollectionVideoList(request).observe(viewLifecycleOwner) {
                val response = it.response
                if (null != response) {
                    getFavoriteVideoListSuccess(response)
                } else {
                    getFavoriteVideoListFailure(
                        it.errorResponse?.errorMessage ?: ErrorType.OTHER.errorMessage
                    )
                }
            }
        }
    }

    /**
     * 取消收藏
     */
    private fun requestVideoCancelCollection(videoId: String) {
        readViewModel.videoDetailCollection(
            VideoDetailCollectionThumbsRequest(
                videoId = videoId,
                oprType = 2
            )
        ).observe(this) {
            if (it != null) {
                postFavoriteBookSelectionHandSuccess()
            }
        }
    }

    private fun getFavoriteVideoListSuccess(response: CollectionVideoListResponse) {
        val dataEntity = response.data
        if (binding?.libUserFragmentMyVideoListSmartRefresh != null) {
            if (dataEntity.hasNextPage) {
                binding?.libUserFragmentMyVideoListSmartRefresh?.setEnableLoadMore(true)
            } else {
                binding?.libUserFragmentMyVideoListSmartRefresh?.setEnableLoadMore(false)
            }
        }
        if (pageNum == 1) {
            if (binding?.libUserFragmentMyVideoListSmartRefresh != null) {
                binding?.libUserFragmentMyVideoListSmartRefresh?.finishRefresh()
            }
            myVideoListAdapter?.insertData(dataEntity.records)
        } else {
            if (binding?.libUserFragmentMyVideoListSmartRefresh != null) {
                binding?.libUserFragmentMyVideoListSmartRefresh?.finishLoadMore()
            }
            if (dataEntity.records.size > 0) {
                myVideoListAdapter?.addData(dataEntity.records)
            }
        }
        onFailed(FailedView.FAILED_DEFAULT)
    }

    private fun getFavoriteVideoListFailure(errorMsg: String) {
        if (errorMsg == "${ErrorType.NO_PERMISSION.code}") {
            onFailed(FailedView.V2_PRIVATE_DATA)
        } else {
            onFailed(FailedView.V2_FAILED_FAIL)
        }
        binding?.libUserFragmentMyVideoListSmartRefresh?.apply {
            finishRefresh()
            finishLoadMore()
        }
    }

    private fun postFavoriteBookSelectionHandSuccess() {
        Toast.makeText(context, "取消收藏成功", Toast.LENGTH_SHORT).show()
        pageNum = 1
        loadData()
    }

    private fun requestRefresh() {
        if (!context.networkAvailable()) {
            binding?.libUserFragmentMyVideoListSmartRefresh?.finishRefresh()
            onFailed(FailedView.FAILED_DEFAULT)
            context?.toast("网络不可用，请稍后再试")
        } else {
            pageNum = 1
            loadData()
        }
    }

    private fun initFailed() {
        binding?.libUserFragmentMyVideoListFaile?.setRefreshShow(true)

        binding?.libUserFragmentMyVideoListFaile?.setOnRefreshClickListener(object :
            FailedView.OnRefreshClickListener {
            override fun onRefresh() {
                binding?.libUserFragmentMyVideoListSmartRefresh?.autoRefresh()
            }
        })
    }

    private fun onFailed(failType: Int) {
        if (isAdded) {
            if (requireActivity().networkAvailable()) {
                if (myVideoListAdapter?.itemCount == 0) {
                    when (failType) {
                        FailedView.V2_FAILED_FAIL -> {
                            binding?.libUserFragmentMyVideoListFaile?.setFailedType(FailedView.V2_FAILED_FAIL)
                        }

                        FailedView.V2_PRIVATE_DATA -> {
                            binding?.libUserFragmentMyVideoListFaile?.setFailedType(FailedView.V2_PRIVATE_DATA)
                        }

                        else -> {
                            binding?.libUserFragmentMyVideoListFaile?.setFailedType(FailedView.V2_NO_DATA)
                        }
                    }

                    binding?.libUserFragmentMyVideoListRecyclerView?.visibility = View.GONE
                } else {
                    binding?.libUserFragmentMyVideoListFaile?.setFailedType(FailedView.FAILED_NORMAL)

                    binding?.libUserFragmentMyVideoListRecyclerView?.visibility = View.VISIBLE
                }
            } else {
                context?.toast("网络不可用，请稍后再试")
                if (myVideoListAdapter?.itemCount == 0) {
                    binding?.libUserFragmentMyVideoListFaile?.setFailedType(FailedView.V2_NET_FAIL)

                    binding?.libUserFragmentMyVideoListRecyclerView?.visibility = View.GONE
                }
            }
        }
    }
}