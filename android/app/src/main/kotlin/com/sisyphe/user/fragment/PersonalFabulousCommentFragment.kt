package com.sisyphe.user.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.alibaba.android.arouter.facade.annotation.Autowired
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.gaea.ext.exec.entity.ErrorResponse
import com.sisyphe.comments.dialog.CommentMoreDialog
import com.sisyphe.comments.viewModel.PersonalFabulousCommentViewModel
import com.sisyphe.framework.BaseAdapter
import com.sisyphe.framework.BaseDialog
import com.sisyphe.framework.R
import com.sisyphe.framework.view.FailedView
import com.sisyphe.gaea.entity.CommentEntity
import com.sisyphe.gaea.exec.entity.ErrorType

import com.sisyphe.framework.networkAvailable
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.toast
import com.sisyphe.mobile.databinding.LibCommentsFragmentPersonalFabulousCommentBinding
import com.sisyphe.user.fragment.adapter.MyCommentInAdapterX
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

/**
 * 我的点赞-评论点赞
 */
@AndroidEntryPoint
@Route(path = Router.FragmentScope.personalFabulousCommentFragment, name = "我的点赞-评论点赞")
class PersonalFabulousCommentFragment : Fragment() {

    @Inject
    lateinit var viewModel: PersonalFabulousCommentViewModel
    private var binding: LibCommentsFragmentPersonalFabulousCommentBinding? = null

    @Autowired(name = CommonConstant.BundleKey.PERSONAL_HOMEPAGE_USER_CODE)
    @JvmField
    var userCode: String? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = LibCommentsFragmentPersonalFabulousCommentBinding.inflate(inflater, container, false)
        return binding?.root
    }

    override fun onActivityCreated(savedInstanceState: Bundle?) {
        super.onActivityCreated(savedInstanceState)
        ARouter.getInstance().inject(this)
        viewModel.initData(userCode)
        initView()
        viewModel.getData(0)
    }

    override fun onResume() {
        super.onResume()
    }

    private fun initView() {
        initFailedView()
        initListView()
        binding?.libCommentsPersonalFabulousRefresh?.apply {
            setOnRefreshListener {
                viewModel.getData(0)
            }
            setOnLoadMoreListener {
                viewModel.getData(1)
            }
        }
    }

    private fun initListView() {
        var mAdapter: MyCommentInAdapterX? = null
        var mLayoutManager: RecyclerView.LayoutManager? = null
        context?.let {
            mAdapter = MyCommentInAdapterX(viewModel.mDataMutableLiveData.value, it, false) { entity, type, pos ->
                when (type) {
                    MyCommentInAdapterX.OpreateType.TYPE_COMMENT_THUMBS.type -> {
                        //点赞
                        viewModel.fabulousComment(pos, entity)
                    }

                    MyCommentInAdapterX.OpreateType.TYPE_COMMENT_MORE.type -> {
                        //更多
                        viewModel.moreComment(pos, entity)
                        showMore(entity)
                    }

                    MyCommentInAdapterX.OpreateType.TYPE_COMMENT_DETAIL.type -> {
                        //评论详情页
                        viewModel.goCommentDetail(entity)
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
                        context?.let { context -> viewModel.goPersonalHomepage(entity, context) }
                    }
                }
            }
            mLayoutManager = LinearLayoutManager(it, RecyclerView.VERTICAL, false)
            mAdapter?.comeFrom = 1
        }
        binding?.libCommentsPersonalFabulousContent?.apply {
            adapter = mAdapter
            layoutManager = mLayoutManager
            itemAnimator?.changeDuration = 0
        }

        mAdapter?.mViewClickListener = object : BaseAdapter.OnViewClickListener<CommentEntity> {
            override fun onClick(position: Int, item: CommentEntity, view: View?) {
                when (view?.id) {
//                    R.id.lib_comments_my_comments_lottie_thumbs -> {
//                        /*点赞*/
//                        viewModel.fabulousComment(position, item)
//                    }
//                    R.id.lib_comments_tv_more -> {
//                        /*更多*/
//                        viewModel.moreComment(position, item)
//                        showMore(item)
//                    }
                    R.id.lib_comments_cl_item_content -> {
                        viewModel.goCommentDetail(item)
                    }

                    R.id.lib_comments_tv_username -> {
                        context?.let { viewModel.goPersonalHomepage(item, it) }
                    }
                }
            }
        }
        viewModel.mAdapterLD.observe(this.viewLifecycleOwner) {
            mAdapter?.notifyItemChanged(it)
        }
        viewModel.mDataMutableLiveData.observe(this.viewLifecycleOwner) {
            if (it.isNullOrEmpty()) {
                onFailed(FailedView.FAILED_DATA)
            } else {
                onFailed(FailedView.FAILED_NORMAL)
            }
            binding?.libCommentsPersonalFabulousRefresh?.apply {
                finishLoadMore()
                finishRefresh()
            }
            mAdapter?.notifyDataSetChanged()
        }
        viewModel.requestErrorLD.observe(this.viewLifecycleOwner) {
            it?.let {
                binding?.libCommentsPersonalFabulousRefresh?.apply {
                    finishLoadMore()
                    finishRefresh()
                }
                val errorResponse: ErrorResponse = it[1] as ErrorResponse
                when (it[0]) {
                    0 -> {
                        if (errorResponse.errorType == ErrorType.NO_PERMISSION.code) {
                            onFailed(FailedView.V2_PRIVATE_DATA)
                        } else {
                            onFailed(FailedView.V2_FAILED_FAIL)
                        }
                        binding?.libCommentsPersonalFabulousRefresh?.apply {
                            finishRefresh()
                            finishLoadMore()
                        }
                    }
                }
            }
        }
        viewModel.mToastLD.observe(this.viewLifecycleOwner) {
            it?.let {
                context?.toast(it)
            }
        }
    }

    @Inject
    lateinit var moreDialog: CommentMoreDialog

    /**
     * 显示更多弹框
     */
    private fun showMore(commentBean: CommentEntity) {
        context?.apply {
//            val moreDialog = CommentMoreDialog(this as AppCompatActivity)
            val data = Bundle()
            data.putParcelable("commentEntity", commentBean)
            moreDialog.backOff = object : BaseDialog.BackOff {
                override fun callback(data: Bundle?) {
                    when (data?.getString("index")) {
                        "3" -> {
                            /*删除成功*/
                            viewModel.delCommentSuccess()
                            onFailed(FailedView.FAILED_NORMAL)
                        }
                    }
                }
            }
            moreDialog.arguments = data
            moreDialog.show(childFragmentManager, "CommentMoreDialog")
        }
    }

    private fun initFailedView() {
        binding?.libCommentsPersonalFabulousFailed?.setRefreshShow(true)
        binding?.libCommentsPersonalFabulousFailed?.setOnRefreshClickListener(object :
            FailedView.OnRefreshClickListener {
            override fun onRefresh() {
                binding?.libCommentsPersonalFabulousRefresh?.autoRefresh()
            }
        })
        onFailed(FailedView.FAILED_NORMAL)
    }

    private fun onFailed(failType: Int) {
        if (isAdded) {
            if (requireActivity().networkAvailable()) {
                if (binding?.libCommentsPersonalFabulousContent?.adapter?.itemCount == 0) {
                    when (failType) {
                        FailedView.V2_FAILED_FAIL -> {
                            binding?.libCommentsPersonalFabulousFailed?.setFailedType(FailedView.V2_FAILED_FAIL)
                        }

                        FailedView.V2_PRIVATE_DATA -> {
                            binding?.libCommentsPersonalFabulousFailed?.setFailedType(FailedView.V2_PRIVATE_DATA)
                        }

                        else -> {
                            binding?.libCommentsPersonalFabulousFailed?.setFailedType(FailedView.V2_NO_DATA)
                        }
                    }
                } else {
                    binding?.libCommentsPersonalFabulousFailed?.setFailedType(FailedView.FAILED_NORMAL)
                }
            } else {
                if (binding?.libCommentsPersonalFabulousContent?.adapter?.itemCount == 0) {
                    binding?.libCommentsPersonalFabulousFailed?.setFailedType(FailedView.V2_NET_FAIL)
                }
                activity?.toast("网络不可用，请稍后再试")
            }
        }
    }

    override fun onDestroyView() {
        binding = null
        super.onDestroyView()
    }
}