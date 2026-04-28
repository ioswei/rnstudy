//package com.sisyphe.search
//
//import android.view.View
//import androidx.fragment.app.viewModels
//import androidx.recyclerview.widget.LinearLayoutManager
//import androidx.recyclerview.widget.RecyclerView
//import com.alibaba.android.arouter.facade.annotation.Autowired
//import com.alibaba.android.arouter.facade.annotation.Route
//import com.alibaba.android.arouter.launcher.ARouter
//import com.gaea.viewModel.ProductViewModel
//import com.gaea.viewModel.SearchViewModel
//import com.gaea.viewModel.ShoppingCartViewModel
//import com.sisyphe.framework.BaseBindingFragment
//import com.sisyphe.framework.databinding.LibSearchFragmentComprehensiveBinding
//import com.sisyphe.framework.dismissLoading
//import com.sisyphe.framework.event.NormalSearchEvent
//import com.sisyphe.framework.event.SearchResultEvent
//import com.sisyphe.framework.view.FailedView
//import com.sisyphe.framework.view.showNormalDialog
//import com.sisyphe.gaea.entity.UserEntity
//import com.sisyphe.gaea.exec.entity.ErrorType
//import com.sisyphe.gaea.pojo.request.BlackListRequest
//import com.sisyphe.gaea.pojo.request.PersonalFollowRequest
//import com.sisyphe.gaea.pojo.request.SearchResultRequest
//import com.sisyphe.gaea.pojo.response.SearchResultResponse
//import com.sisyphe.search.adapter.ComprehensiveListAdapter
//import com.sisyphe.search.viewModel.SearchResultViewModel
//import com.sisyphe.toolkit.CommonConstant
//import com.sisyphe.toolkit.Router
//import com.sisyphe.toolkit.diagnosisAsync
//import com.sisyphe.toolkit.toast
//import dagger.hilt.android.AndroidEntryPoint
//import org.greenrobot.eventbus.EventBus
//import org.greenrobot.eventbus.Subscribe
//import org.greenrobot.eventbus.ThreadMode
//import javax.inject.Inject
//
///**
// * 综合搜索
// */
//@Route(path = Router.FragmentScope.comprehensiveFragment, name = "综合页面")
//@AndroidEntryPoint
//@Deprecated("已废弃，可删除，删除时请同时删除相关依赖类和资源")
//class ComprehensiveFragment : BaseBindingFragment<LibSearchFragmentComprehensiveBinding>() {
//
//    @Inject
//    lateinit var searchResultViewModel: SearchResultViewModel
//
//
//    private val searchViewModel: SearchViewModel by viewModels()
//
//    private val productViewModel: ProductViewModel by viewModels()
//
//    private val shoppingCartViewModel: ShoppingCartViewModel by viewModels()
//
//    @Inject
//    lateinit var comprehensiveListAdapter: ComprehensiveListAdapter
//
//    // 搜索关键字
//    @Autowired(name = CommonConstant.BundleKey.TITLE)
//    @JvmField
//    var keyWord: String? = ""
//
//    @Autowired(name = CommonConstant.BundleKey.SOURCE_FROM)
//    @JvmField
//    var sourceFrom: String? = ""
//
//    @Autowired(name = CommonConstant.BundleKey.SUB_TITLE)
//    @JvmField
//    var correctKeyword: String? = ""
//    private var keyChange = false
//
//    override fun initView() {
//        ARouter.getInstance().inject(this)
//        EventBus.getDefault().register(this)
//        onFailed(FailedView.FAILED_NORMAL)
//        comprehensiveListAdapter.apply {
//            searchStr = keyWord ?: ""
//            sourceFrom = this@ComprehensiveFragment.sourceFrom ?: ""
//            fragmentManager = childFragmentManager
//            productViewModel = this@ComprehensiveFragment.productViewModel
//            shoppingCartViewModel = this@ComprehensiveFragment.shoppingCartViewModel
//            sourceName = "搜索结果页"
//            block = object : (Int, UserEntity) -> Unit {
//                override fun invoke(position: Int, entity: UserEntity) {
//                    if (entity.focusStatus == 2 || entity.focusStatus == 3) {
//                        showDeleteDialog(position, entity)
//                    } else {
//                        followStateClick(position, entity)
//                    }
//                }
//            }
//        }
//        mViewBinding.libSearchFragmentComprehensiveRefreshView.apply {
//            setEnableAutoLoadMore(false)
//            setOnRefreshListener { getData() }
//            setOnLoadMoreListener {
//                it.finishLoadMore()
//                EventBus.getDefault().post(SearchResultEvent(1))
//            }
//        }
//        mViewBinding.libSearchFragmentComprehensiveRecyclerView.apply {
//            adapter = comprehensiveListAdapter
//            layoutManager = LinearLayoutManager(context, RecyclerView.VERTICAL, false)
//        }
//    }
//
//    override fun onVisibleChange(isVisible: Boolean) {
//        if (isVisible) {
//            comprehensiveListAdapter.updateSelfFollow()
//            if (keyChange) {
//                getData()
//            }
//        }
//    }
//
//    override fun loadDataLazy() {
//    }
//
//    @Subscribe(threadMode = ThreadMode.MAIN, sticky = true)
//    fun onEvent(event: Any) {
//        when (event) {
//            is NormalSearchEvent -> {
//                this.keyWord = event.keyWord
//                this.correctKeyword = event.correctKeyword
//                keyChange = true
//                if (isFragmentVisible) getData()
//            }
//        }
//    }
//
//    /**
//     * 显示取消关注提示
//     */
//    private fun showDeleteDialog(position: Int, entity: UserEntity) {
//        showNormalDialog(contentStr = "确认取消关注？", cancelStr = "取消", mFragmentManager = childFragmentManager) {
//            if (it) {
//                followStateClick(position, entity)
//            }
//        }
//    }
//
//    /**
//     * 状态点击事件
//     */
//    fun followStateClick(position: Int, entity: UserEntity) {
//        when (entity.focusStatus) {
//            // 1+关注,2已关注,3互相关注
//            null, 1 -> {
//                addFollow(position, entity)
//            }
//            2, 3 -> {
//                delFollow(position, entity)
//            }
//        }
//    }
//
//    private fun addFollow(position: Int, entity: UserEntity) {
//        val params = PersonalFollowRequest(entity.userCode)
//        searchResultViewModel.addFollow(params).observe(this.viewLifecycleOwner) {
//            val mUser = (comprehensiveListAdapter.allList[position] as UserEntity)
//            when {
//                it.response != null -> {
//                    mUser.focusStatus = it.response?.data ?: 3
//                    mUser.focusAmount.passtiveAmount = mUser.focusAmount.passtiveAmount + 1
//                    comprehensiveListAdapter.notifyItemChanged(position)
//                }
//                it.errorResponse?.errorType == ErrorType.IN_BLACKLIST.code -> {
//                    /*被加入黑名单*/
//                    showNormalDialog(
//                        contentStr = "确定将对方移出黑名单，并关注TA吗？", cancelStr = "取消",
//                        mFragmentManager = childFragmentManager
//                    ) { isConfirm ->
//                        if (isConfirm) {
//                            /*移出黑名单后加关注*/
//                            removeBlacklist(position, mUser, true)
//                        }
//                    }
//                }
//                else -> {
//                    context?.toast(it.errorResponse?.errorMessage ?: "加关注失败")
//                }
//            }
//        }
//    }
//
//    private fun delFollow(position: Int, entity: UserEntity) {
//        val params = PersonalFollowRequest(entity.userCode)
//        searchResultViewModel.delFollow(params).observe(this.viewLifecycleOwner) {
//            val response = it.response
//            val errorMsg = it.errorResponse?.errorMessage ?: ""
//            if (response != null) {
//                (comprehensiveListAdapter.allList[position] as UserEntity).focusStatus = response.data
//                    ?: 1
//                comprehensiveListAdapter.notifyItemChanged(position)
//            } else if (it.errorResponse != null) {
//                context?.toast(errorMsg)
//            }
//        }
//    }
//
//    /**
//     * 移出黑名单
//     *
//     * @param isAddFollow 是否是加关注的联动操作
//     */
//    private fun removeBlacklist(position: Int, mUser: UserEntity, isAddFollow: Boolean = false) {
//        val params = BlackListRequest(mUser.userCode)
//        searchResultViewModel.removeBlacklist(params).observe(this.viewLifecycleOwner) {
//            if (it.response != null) {
//                if (isAddFollow) {
//                    addFollow(position, mUser)
//                } else {
//                    context?.toast("移出黑名单成功")
//                }
//            } else {
//                context?.toast(it.errorResponse?.errorMessage ?: "移出黑名单失败")
//            }
//        }
//    }
//
//    private fun getData() {
//        if (keyWord.isNullOrEmpty()) {
//            return
//        }
//        keyChange = false
//        getContentData(keyWord ?: "")
//    }
//
//    private fun getContentData(keyWord: String) {
//        // 清空原始数据
//        comprehensiveListAdapter.apply {
//            optimumList?.clear()
//            goodsList?.clear()
//            articleList?.clear()
//            userList?.clear()
//            notifyDataSetChanged()
//        }
//        val request1 = SearchResultRequest(
//            searchKey = keyWord,
//            searchPageDetailChannel = "1",
//            correctKey = correctKeyword,
//            searchType = "1",
//            pageNum = 1,
//            pageSize = 10
//        )
//        searchViewModel.getSearchByKey(request1).observe(this.viewLifecycleOwner) {
//            dismissLoading()
//            it.response?.data?.comprehensive?.let { comprehensive ->
//                getDataSuccess(comprehensive, keyWord)
//            } ?: it.response?.data?.restricted?.let { restricted ->
//                if (!restricted) onFailed(FailedView.V2_OTHER)
//            } ?: onFailed(FailedView.FAILED_NORMAL)
//        }
//    }
//
//    private fun getDataSuccess(comprehensive: SearchResultResponse.ComprehensiveData, keyWord: String) {
//        val optimumList = mutableListOf<Any>()
//        comprehensive.bastMatchFofGoods?.let { goodsEntity ->
//            optimumList.add(goodsEntity)
//        }
//        comprehensive.bastMatchForArticle?.let { articleEntity ->
//            optimumList.add(articleEntity)
//        }
//        comprehensive.bastMatchForUser?.let { userEntity ->
//            optimumList.add(userEntity)
//        }
//        comprehensiveListAdapter.optimumList?.apply {
//            clear()
//            addAll(optimumList)
//        }
//
//        comprehensive.matchFofGoods?.let { goodsList ->
//            comprehensiveListAdapter.goodsMore = goodsList.size > 3
//            comprehensiveListAdapter.goodsList?.apply {
//                clear()
//                addAll(goodsList)
//            }
//        }
//        comprehensive.matchForArticle?.let { articleList ->
//            comprehensiveListAdapter.articleMore = articleList.size > 3
//            comprehensiveListAdapter.articleList?.apply {
//                clear()
//                addAll(articleList)
//            }
//        }
//        comprehensive.matchForUser?.let { userList ->
//            comprehensiveListAdapter.userMore = userList.size > 3
//            comprehensiveListAdapter.userList?.apply {
//                clear()
//                addAll(userList)
//            }
//        }
//
//        // 去掉3个以上的结果
//        for (index in (comprehensiveListAdapter.goodsList?.count() ?: 0) - 1 downTo 3) {
//            comprehensiveListAdapter.goodsList?.removeAt(index)
//        }
//        for (index in (comprehensiveListAdapter.articleList?.count() ?: 0) - 1 downTo 3) {
//            comprehensiveListAdapter.articleList?.removeAt(index)
//        }
//        for (index in (comprehensiveListAdapter.userList?.count() ?: 0) - 1 downTo 3) {
//            comprehensiveListAdapter.userList?.removeAt(index)
//        }
//        onFailed(FailedView.FAILED_NORMAL)
//        comprehensiveListAdapter.searchStr = keyWord
//        comprehensiveListAdapter.notifyDataSetChanged()
//    }
//
//    override fun onDestroy() {
//        EventBus.getDefault().unregister(this)
//        super.onDestroy()
//    }
//
//    private fun dismissLoading() {
//        context?.dismissLoading()
//        mViewBinding.libSearchFragmentComprehensiveRefreshView.finishRefresh()
//    }
//
//    private fun onFailed(failType: Int) {
//        mViewBinding.libSearchFragmentComprehensiveEmptyView.setFailedDataTips("暂无内容，先看看别的吧")
//        diagnosisAsync {
//            if (it) {
//                //有网络
//                if (comprehensiveListAdapter.itemCount == 0) {
//                    mViewBinding.libSearchFragmentComprehensiveRecyclerView.visibility = View.GONE
//                    if (failType == FailedView.V2_FAILED_FAIL) {
//                        mViewBinding.libSearchFragmentComprehensiveEmptyView.setFailedType(FailedView.V2_FAILED_FAIL)
//                    } else if (FailedView.V2_OTHER == failType) {
//                        mViewBinding.libSearchFragmentComprehensiveEmptyView.setFailedDataTips("根据相关法律法规和政策，搜索结果不予显示")
//                        mViewBinding.libSearchFragmentComprehensiveEmptyView.setFailedType(FailedView.V2_NO_DATA)
//                    } else {
//                        //显示无数据，并且显示推荐位(只有在订单无数据是才显示推荐位)
//                        mViewBinding.libSearchFragmentComprehensiveEmptyView.setFailedType(FailedView.V2_NO_DATA)
//                    }
//                } else {
//                    mViewBinding.libSearchFragmentComprehensiveEmptyView.setFailedType(FailedView.FAILED_NORMAL)
//                    mViewBinding.libSearchFragmentComprehensiveRecyclerView.visibility = View.VISIBLE
//                }
//
//            } else {
//                //没有网络
//                if (comprehensiveListAdapter.itemCount == 0) {
//                    mViewBinding.libSearchFragmentComprehensiveEmptyView.setFailedType(FailedView.V2_NET_FAIL)
//                    mViewBinding.libSearchFragmentComprehensiveRecyclerView.visibility = View.GONE
//                }
//                context?.toast("网络不可用，请稍后再试")
//            }
//        }
//    }
//}