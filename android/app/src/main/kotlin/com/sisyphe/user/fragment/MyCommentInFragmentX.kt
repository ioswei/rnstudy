package com.sisyphe.user.fragment

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.alibaba.android.arouter.facade.annotation.Autowired
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.gaea.viewModel.CommentsViewModel
import com.sisyphe.comments.dialog.CommentMoreDialog
import com.sisyphe.comments.viewModel.CommentViewModel
import com.sisyphe.framework.BaseAdapter
import com.sisyphe.framework.BaseDialog
import com.sisyphe.framework.R
import com.sisyphe.framework.fragment.BaseLazyFragment
import com.sisyphe.framework.utils.jumpPersonal
import com.sisyphe.framework.view.FailedView
import com.sisyphe.gaea.entity.CommentEntity
import com.sisyphe.gaea.pojo.request.CommentThumbUpRequest
import com.sisyphe.gaea.pojo.request.PersonalHomepageGetCommentsRequest
import com.sisyphe.login.event.LoginResultEvent

import com.sisyphe.framework.networkAvailable
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.toast
import com.sisyphe.mobile.databinding.LibCommentsFragmentMyCommentInBinding
import com.sisyphe.user.fragment.adapter.MyCommentInAdapterX
import dagger.hilt.android.AndroidEntryPoint
import org.greenrobot.eventbus.EventBus
import org.greenrobot.eventbus.Subscribe
import org.greenrobot.eventbus.ThreadMode
import javax.inject.Inject

/**
 * 评论-碎片
 */
@AndroidEntryPoint
@Route(path = Router.FragmentScope.myCommentFragment, name = "我的评论碎片")
class MyCommentInFragmentX : BaseLazyFragment() {

    @Inject
    lateinit var viewModel: CommentViewModel

    private val commentViewModel: CommentsViewModel by viewModels()

    // 我的评论集合
    private val mComments: MutableList<CommentEntity> by lazy { arrayListOf() }
    private val mAdapter by lazy {
        this.context?.let {
            MyCommentInAdapterX(mComments, it, true) { entity, type, pos ->
                nowActionPosition = pos
                when (type) {
                    MyCommentInAdapterX.OpreateType.TYPE_COMMENT_THUMBS.type -> {
                        //点赞
                        thumb(entity)
                    }

                    MyCommentInAdapterX.OpreateType.TYPE_COMMENT_MORE.type -> {
                        //更多
                        showMore()
                    }

                    MyCommentInAdapterX.OpreateType.TYPE_COMMENT_DETAIL.type -> {
                        //评论详情页
                        goCommentDetail(entity)
                    }

                    MyCommentInAdapterX.OpreateType.TYPE_BOOK_COMMENT_DETAIL.type -> {
                        //书评详情
                        ARouter.getInstance().build(Router.ActivityScope.bookExtractActivity)
                            .withString(
                                CommonConstant.BundleKey.CATEGORY_ID,
                                entity.appCommentMainDTO?.review?.reviewComment?.reviewId ?: ""
                            )
                            .withInt(CommonConstant.BundleKey.COMMENT_REFTYPE, 8)
                            .navigation()
                    }

                    MyCommentInAdapterX.OpreateType.TYPE_BOOK_DIGEST_DETAIL.type -> {
                        //书摘详情
                        ARouter.getInstance().build(Router.ActivityScope.bookExtractActivity)
                            .withString(
                                CommonConstant.BundleKey.CATEGORY_ID,
                                entity.appCommentMainDTO?.review?.reviewAbstract?.reviewId ?: ""
                            )
                            .withInt(CommonConstant.BundleKey.COMMENT_REFTYPE, 9)
                            .navigation()
                    }

                    MyCommentInAdapterX.OpreateType.TYPE_VIDEO_DETAIL.type -> {
                        //视频详情
                        ARouter.getInstance().build(Router.ActivityScope.videoDetail)
                            .withString(CommonConstant.BundleKey.VIDEO_ID, entity.appCommentMainDTO?.review?.reviewVideo?.videoId ?: "")
                            .navigation()
                    }

                    MyCommentInAdapterX.OpreateType.TYPE_USER_PAGE.type -> {
                        //用户详情
                        this@MyCommentInFragmentX.context?.let { it1 ->
                            goPersonalHomepage(
                                entity,
                                it1
                            )
                        }
                    }
                }

            }
        }
    }


    /**
     * 进入评论详情页
     */
    private fun goCommentDetail(entity: CommentEntity) {
        ARouter.getInstance().build(Router.ActivityScope.oneCommentX)
            .withString(CommonConstant.BundleKey.COMMENT_ID, entity.commentCode)
            .withString(CommonConstant.BundleKey.CATEGORY_ID, entity.refId)
            .withInt(
                CommonConstant.BundleKey.COMMENT_REFTYPE,
                entity.refType ?: 1
            )
            .navigation()
    }


    private var pageNumber = 1
    private var pageSize = 10
    private var nowActionPosition = 0 // 当前操作的评论的索引

    @JvmField
    @Autowired(name = CommonConstant.FragmentKey.INDEX_FRAGMENT)
    var indexFragment: Int = 0

    @JvmField
    @Autowired(name = CommonConstant.BundleKey.PERSONAL_HOMEPAGE_USER_CODE)
    var userCode: String? = null

    private var binding: LibCommentsFragmentMyCommentInBinding? = null

    override fun initView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = LibCommentsFragmentMyCommentInBinding.inflate(inflater, container, false)
        return binding?.root
    }

    override fun initPrepare() {
        EventBus.getDefault().register(this)
    }

    override fun onInvisible() {
    }

    override fun onVisible() {
    }

    override fun onDestroy() {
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

    override fun initData() {

        initFailed()

        indexFragment = arguments?.getInt(CommonConstant.FragmentKey.INDEX_FRAGMENT) ?: 0

        val mLayoutManager = LinearLayoutManager(this.context, RecyclerView.VERTICAL, false)
        mAdapter?.let {
            it.mViewClickListener = object : BaseAdapter.OnViewClickListener<CommentEntity> {
                override fun onClick(position: Int, item: CommentEntity, view: View?) {
                    nowActionPosition = position
                    when (view?.id) {
                        R.id.lib_comments_cl_item_content -> {
                            // 进入评论详情
                            //跳转单条评论详情页----注意commentId是Int类型
                            goCommentDetail(item)
                        }

                        R.id.lib_comments_tv_username -> {
                            this@MyCommentInFragmentX.context?.let { it1 ->
                                goPersonalHomepage(
                                    item,
                                    it1
                                )
                            }
                        }
                    }
                }
            }
        }

        mAdapter?.let { initContent(it, mLayoutManager) }

        getData(0)

        binding?.libCommentsFragmentMyCommentInSrlContent?.setOnRefreshListener {
            getData(0)
            setLoadMoreState(true)
        }
        binding?.libCommentsFragmentMyCommentInSrlContent?.setOnLoadMoreListener {
            getData(1)
        }
    }


    /**
     * adapter点赞
     */
    private fun thumb(entity: CommentEntity) {
        val params = CommentThumbUpRequest(
            entity.commentCode ?: "",
            if (entity.hasThumbsUp == 0) "2" else "1"
        )
        viewModel.thumbUpComment(params)
            .observe(this@MyCommentInFragmentX) { it1 ->
                val response = it1.response
                if (response != null) {
//                    thumbUpSuccess()
                } else {
                    val errorMessage = it1.errorResponse?.errorMessage ?: "点赞失败"
                    context?.toast(errorMessage)
                }
            }
    }


    override fun loadView(view: View, savedInstanceState: Bundle?) {
    }

    private fun initContent(
        mAdapter: RecyclerView.Adapter<RecyclerView.ViewHolder>,
        mLayoutManager: RecyclerView.LayoutManager
    ) {
        binding?.libCommentsFragmentMyCommentInRvContent?.apply {
            adapter = mAdapter
            layoutManager = mLayoutManager
            itemAnimator?.changeDuration = 0
            itemAnimator = null
        }
    }

    private fun getData(type: Int) {
        pageNumber = if (type == 0) {
            0
        } else {
            mComments.size
        }
        val params = PersonalHomepageGetCommentsRequest()
        params.beginNum = "$pageNumber"
        params.pageSize = "$pageSize"
        params.userCode = userCode
        params.type = if (indexFragment == 0) "1" else "2"

        commentViewModel.getPersonalHomepageCommentV2(params).observe(this) {
            val response = it.response
            if (response != null) {
                getDataSuccess(response.data.records)
            } else {
                onFailed(FailedView.V2_FAILED_FAIL)
            }
            dealSmartRefresh()
        }
    }

    private fun getDataSuccess(mComments: MutableList<CommentEntity>) {
        if (pageNumber == 0) {
            this.mComments.clear()
            mAdapter?.notifyDataSetChanged()
        }
        if (mComments.size > 0) {
            this.mComments.addAll(mComments)
            mAdapter?.notifyDataSetChanged()
        } else {
            pageNumber--
            setLoadMoreState(false)
        }
        onFailed(FailedView.FAILED_NORMAL)
        dealSmartRefresh()
    }

    private fun setLoadMoreState(isOpen: Boolean) {
        binding?.libCommentsFragmentMyCommentInSrlContent?.setEnableLoadMore(isOpen)
    }

    private fun thumbUpSuccess() {
        mComments[nowActionPosition].hasThumbsUp =
            if (mComments[nowActionPosition].hasThumbsUp == 0) 1 else 0
        if (mComments[nowActionPosition].hasThumbsUp == 0) {
            mComments[nowActionPosition].thumbsUp?.let {
                mComments[nowActionPosition].thumbsUp = it + 1
            }
        } else {
            mComments[nowActionPosition].thumbsUp?.let {
                mComments[nowActionPosition].thumbsUp = it - 1
            }
        }
        mAdapter?.notifyItemChanged(nowActionPosition)
    }

    private fun dealSmartRefresh() {
        binding?.libCommentsFragmentMyCommentInSrlContent?.finishLoadMore()
        binding?.libCommentsFragmentMyCommentInSrlContent?.finishRefresh()
    }

    private fun requestRefresh() {
        getData(0)
    }

    /**
     * 进入用户主页
     */
    private fun goPersonalHomepage(entity: CommentEntity, context: Context) {
        entity.userCode?.let { jumpPersonal(it, context) }
    }

    @Inject
    lateinit var moreDialog: CommentMoreDialog

    /**
     * 显示更多弹框
     */
    private fun showMore() {
        context?.apply {
            val commentBean: CommentEntity = mComments[nowActionPosition]
            val data = Bundle()
            data.putParcelable("commentEntity", commentBean)
            moreDialog.backOff = object : BaseDialog.BackOff {
                override fun callback(data: Bundle?) {
                    when (data?.getString("index")) {
                        "3" -> { // 删除成功
                            mComments.removeAt(nowActionPosition)
                            mAdapter?.notifyDataSetChanged()
                            onFailed(FailedView.FAILED_NORMAL)
                        }
                    }
                }
            }
            moreDialog.arguments = data
            moreDialog.show(childFragmentManager, "CommentMoreDialog")
        }
    }

    private fun initFailed() {
        binding?.libCommentsFvCommentIn?.setRefreshShow(true)
        binding?.libCommentsFvCommentIn?.setFailedType(FailedView.V2_DEFAULT_LOADING)
        binding?.libCommentsFvCommentIn?.setOnRefreshClickListener(object :
            FailedView.OnRefreshClickListener {
            override fun onRefresh() {
                binding?.libCommentsFragmentMyCommentInSrlContent?.autoRefresh()
            }
        })
    }

    override fun onFailed(failType: Int) {
        if (requireContext().networkAvailable()) {
            /*有网络*/
            if (binding?.libCommentsFragmentMyCommentInRvContent?.adapter?.itemCount == 0) {
                if (failType == FailedView.V2_FAILED_FAIL) {
                    binding?.libCommentsFvCommentIn?.setFailedType(FailedView.V2_FAILED_FAIL)
                } else {
                    binding?.libCommentsFvCommentIn?.setFailedType(FailedView.V2_NO_DATA)
                }
            } else {
                binding?.libCommentsFvCommentIn?.setFailedType(FailedView.FAILED_NORMAL)
            }
        } else {
            /*没有网络*/
            if (binding?.libCommentsFragmentMyCommentInRvContent?.adapter?.itemCount == 0) {
                binding?.libCommentsFvCommentIn?.setFailedType(FailedView.V2_NET_FAIL)
            }
            requireContext().toast("请检查网络")
        }
    }

}