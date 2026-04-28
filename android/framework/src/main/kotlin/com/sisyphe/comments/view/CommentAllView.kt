package com.sisyphe.comments.view

import android.annotation.SuppressLint
import android.content.Context
import android.os.Bundle
import android.util.AttributeSet
import android.view.LayoutInflater
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.fragment.app.FragmentManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.gaea.mixin.ViewModelAccessor
import com.gaea.mixin.ViewModelInjector
import com.sisyphe.comments.adapter.AllCommentAdapterX
import com.sisyphe.comments.dialog.CommentMoreDialog
import com.sisyphe.comments.viewModel.CommentViewModel
import com.sisyphe.framework.BaseDialog
import com.sisyphe.framework.LoginJumpUtils
import com.sisyphe.framework.databinding.LibFrameworkViewCommentAllBinding
import com.sisyphe.framework.view.FailedView
import com.sisyphe.gaea.entity.BookExtractCommentEntity
import com.sisyphe.gaea.entity.CommentEntity
import com.sisyphe.gaea.entity.CommentObjEntity
import com.sisyphe.gaea.entity.CommentRefType
import com.sisyphe.gaea.pojo.request.CommentThumbUpRequest
import com.sisyphe.gaea.pojo.request.GetOneLevelCommentPageRequest
import com.sisyphe.toolkit.toast
import dagger.hilt.android.AndroidEntryPoint
import java.util.UUID
import javax.inject.Inject

/**
 * 全部评论模块View
 */
@AndroidEntryPoint
class CommentAllView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs), ViewModelAccessor by ViewModelInjector(context) {

    private var tag: String = UUID.randomUUID().toString()

    private val binding = LibFrameworkViewCommentAllBinding.inflate(LayoutInflater.from(context), this)

    private var showTheme: AllCommentAdapterX.ShowTheme = AllCommentAdapterX.ShowTheme.THEME_WHITE

    // 当前评论的评论
    private var nowCommentEntity: CommentEntity? = null

    // 评论主题ID
    private var refId: String = ""

    // 关联类型 1文章2阅历3商品4天地千问5文化活动6作家详情,7视频详情
    private var refType: CommentRefType = CommentRefType.REF_ARTICLE

    // 是否搜索精选
    private var isSelectTop: Boolean = false

    private var goDetailBlock: ((refId: String, refType: CommentRefType, commentCode: String) -> Unit)? = null
    private var commentTotalNumBlock: ((commentTotalNum: Int) -> Unit)? = null
    private var addCommentLocation: ((locationPx: Int) -> Unit)? = null
    private var failedBlock: ((failedView: Int) -> Unit)? = null
    private var mFragmentManager: FragmentManager? = null
    private var isKeyboard: Boolean? = false

    // 是否显示评论主题
    private var isShowCommentObject: Boolean? = true

    private var mAdapter: AllCommentAdapterX? = null

    // 当前操作的评论
    private var nowUseCommentEntity: CommentEntity? = null

    // 列表排序方式 1：默认 2：最新
    private var orderType = 1
    private var pageNum = 1

    // 全部评论列表
    private var allComments = mutableListOf<CommentEntity>()

    // 一级评论总条数
    private var oneLevelCommentTotalNum = 0

    // 是否是刷新数据
    private var isRefreshData = false

    // 评论总条数
    private var commentTotalNum = 0

    private var commentInputView: CommentInputView? = null

    // 评论主体
    private var commentObjectEntity: CommentObjEntity? = null

    @Inject
    lateinit var moreDialog: CommentMoreDialog

    @Inject
    lateinit var commentViewModel: CommentViewModel

    init {
        binding.libFrameworkViewCommentAllRefresh.apply {
            setEnableRefresh(false)
            setEnableLoadMore(false)
            setOnRefreshListener {
                getData()
            }
            setOnLoadMoreListener {
                getCommentList(objectId = refId, objectType = refType.type)
            }
        }
    }

    /**
     * 设置adapter回调
     */
    private fun setAdapterBack() {
        mAdapter?.setClickBlock { type, entity, position ->
            if (entity is CommentEntity) {
                nowUseCommentEntity = entity
            }
            when (type) {
                AllCommentAdapterX.COMMENT_ADD_FABULOUS, AllCommentAdapterX.COMMENT_DEL_FABULOUS -> {
                    /*点赞*/ /*取消点赞*/
                    if (entity is CommentEntity) {
                        requestFabulous(entity, position)
                    }
                }

                AllCommentAdapterX.COMMENT_REPLY -> {
                    /*回复*/
                    if (entity is CommentEntity) {
                        showReplyView(entity)
                    }
                }

                AllCommentAdapterX.COMMENT_SHOW_MORE -> {
                    /*显示更多弹框*/
                    if (entity is CommentEntity) {
                        if ((mAdapter?.commentObject?.size ?: 0) > 0) {
                            showMore(refId, refType.type, mAdapter?.commentObject?.get(0), entity)
                        } else if (commentObjectEntity != null) {
                            showMore(refId, refType.type, commentObjectEntity, entity)
                        } else {
                            showMore(refId, refType.type, null, entity)
                        }
                    }
                }

                AllCommentAdapterX.COMMENT_LOAD_MORE -> {
                    /*查看更多*/
                    if (entity is CommentEntity) {
                        entity.commentCode?.let { goDetailBlock?.invoke(refId, refType, it) }
                    }
                }

                AllCommentAdapterX.COMMENT_SORT_ORDER -> {
                    if (entity is Int) {
                        orderType = entity
                        getCommentList(true, refId, refType.type)
                        getAppMainCommentCount(refId, refType.type)
                    }
                }
            }
        }
    }

    /**
     * @param isSelectTop 是否搜索置顶和精选
     */
    fun bindData(
        refId: String,
        refType: CommentRefType,
        isSelectTop: Boolean = false,
        showTheme: AllCommentAdapterX.ShowTheme,
        fragmentManager: FragmentManager,
        commentInputView: CommentInputView? = null,
        isKeyboard: Boolean? = false,
        isShowCommentObject: Boolean? = true,
        usePage: AllCommentAdapterX.UsePage = AllCommentAdapterX.UsePage.OTHER_PAGE,
        goDetailBlock: ((refId: String, refType: CommentRefType, commentCode: String) -> Unit)? = null,
        commentTotalNumBlock: ((commentTotalNum: Int) -> Unit)? = null,
        failedBlock: ((failedView: Int) -> Unit)? = null
    ) {
        this.refId = refId
        this.refType = refType
        this.isSelectTop = isSelectTop
        this.goDetailBlock = goDetailBlock
        this.showTheme = showTheme
        this.commentTotalNumBlock = commentTotalNumBlock
        this.failedBlock = failedBlock
        this.mFragmentManager = fragmentManager
        this.commentInputView = commentInputView
        this.isKeyboard = isKeyboard
        this.isShowCommentObject = isShowCommentObject

        tag = UUID.randomUUID().toString()

        mAdapter?.let {
            it.themeType = if (refType == CommentRefType.REF_ASKED) AllCommentAdapterX.ShowTheme.THEME_BLACK else AllCommentAdapterX.ShowTheme.THEME_WHITE
            it.objectType = refType
            it.sourceName = "评论列表页"
            it.refId = refId
            it.usePage = usePage
        } ?: run {
            mAdapter = AllCommentAdapterX(
                themeType = if (refType == CommentRefType.REF_ASKED) AllCommentAdapterX.ShowTheme.THEME_BLACK else AllCommentAdapterX.ShowTheme.THEME_WHITE,
                objectType = refType,
                sourceName = "评论列表页",
                refId = refId,
                usePage = usePage
            )
            setAdapterBack()
            binding.libFrameworkViewCommentAllContent.apply {
                layoutManager = LinearLayoutManager(context, RecyclerView.VERTICAL, false)
                adapter = mAdapter
                itemAnimator = null
            }
        }

//        mAdapter = AllCommentAdapterX(
//            themeType = if (refType == CommentRefType.REF_ASKED) AllCommentAdapterX.ShowTheme.THEME_BLACK else AllCommentAdapterX.ShowTheme.THEME_WHITE,
//            objectType = refType,
//            sourceName = "评论列表页",
//            refId = refId,
//            usePage = usePage
//        )
//        setAdapterBack()
//        binding.libFrameworkViewCommentAllContent.apply {
//            layoutManager = LinearLayoutManager(context, RecyclerView.VERTICAL, false)
//            adapter = mAdapter
//            itemAnimator = null
//        }

        isRefreshData = true

        this.commentInputView?.setReportBlock { backComment, byComment ->
            addCommentOk(backComment, byComment)
        }

        getData()
    }

    fun setAddCommentLocationBlock(addCommentLocation: ((locationPx: Int) -> Unit)) {
        this.addCommentLocation = addCommentLocation
    }

    /**
     * 设置筛选条件
     * @param orderType 列表排序方式 1：默认 2：最新
     */
    fun setFilters(orderType: Int) {
        this.orderType = orderType
        getCommentList(true, refId, refType.type)
        getAppMainCommentCount(refId, refType.type)
    }

    /**
     * 设置下拉刷新和上拉加载更多是否开启
     */
    fun setRefreshState(isOpenRefresh: Boolean, isOpenLoadMore: Boolean) {
        binding.libFrameworkViewCommentAllRefresh.apply {
            setEnableRefresh(isOpenRefresh)
            setEnableLoadMore(isOpenLoadMore)
        }
    }

    /**
     * 获取数据
     */
    private fun getData() {
        getCommentObject(refId, refType.type)
        getAppMainCommentCount(refId, refType.type)
        getCommentList(true, refId, refType.type)
    }

    // 获取评论主体成功
    private var getObjectOk = false

    // 获取评论列表成功
    private var getCommentListOk = false

    /**
     * 获取评论主题
     */
    private fun getCommentObject(objectId: String, objectType: Int) {
        getObjectOk = false
        getCommentListOk = false

        commentViewModel._getAppCommentMainInfo(objectType, objectId, tag).observeForever { it1 ->
            it1.response?.let { response ->
                if (response.data?.tag == tag) {
                    if (isShowCommentObject == true) {
                        getObjectDataOk(response.data)
                    }
                    commentObjectEntity = response.data

                    response.data?.tag

                    getObjectOk = true
                    getDataOk()
                }
            } ?: it1.errorResponse?.let {
                failedBlock?.invoke(FailedView.V2_FAILED_FAIL)
            }
        }
    }

    /**
     * 获取评论列表数据成功（包括对象和评论列表）
     */
    private fun getObjectDataOk(objEntity: Any?) {
        mAdapter?.commentObject?.apply {
            clear()
            add(objEntity)
        }
    }


    /**
     * 获取评论列表
     */
    private fun getCommentList(isFirstPage: Boolean = false, objectId: String, objectType: Int) {
        val request = GetOneLevelCommentPageRequest()
        if (isFirstPage) {
            pageNum = 1
        } else {
            pageNum += 1
        }
        request.pageNum = pageNum
        request.pageSize = 10
        request.refId = objectId
        request.top = if (isSelectTop) 1 else 0
        request.refType = objectType
        request.type = "$orderType"
        commentViewModel._getOneLevelCommentPage(request, tag).observeForever {
            it.response?.let { response ->
                if (response.tag == tag) {
                    allComments.apply {
                        if (isFirstPage) {
                            clear()
                        }
                        addAll(response.data.records)
                    }
                    getCommentListOk = true
                    oneLevelCommentTotalNum = response.data.total
                    getDataOk(response.data.hasNextPage, response.data.records.size)
                }
            }
        }
    }

    private var currentHasNextPage: Boolean = true

    /**
     * 获取数据成功
     */
    @SuppressLint("NotifyDataSetChanged")
    private fun getDataOk(hasNextPage: Boolean? = null, newDataSize: Int? = null) {
        hasNextPage?.let {
            currentHasNextPage = it
        }
        if (getObjectOk && getCommentListOk) {
            failedBlock?.invoke(FailedView.FAILED_NORMAL)
            getListDataOk(allComments, oneLevelCommentTotalNum, currentHasNextPage, newDataSize)
        }
    }

    /**
     * 获取主体评论数
     */
    private fun getAppMainCommentCount(objectId: String, objectType: Int) {
        commentViewModel._getAppMainCommentCount(objectType, objectId, tag).observeForever {
            it.response?.let { response ->
                commentTotalNum = if (response.tag == tag) {
                    response.data
                } else {
                    0
                }
            } ?: it.errorResponse?.let {
                commentTotalNum = 0
            }
            commentTotalNumBlock?.invoke(commentTotalNum)
        }
    }

    /**
     * 获取评论列表数据成功（包括对象和评论列表）
     */
    @SuppressLint("NotifyDataSetChanged")
    private fun getListDataOk(allComments: MutableList<CommentEntity>, oneLevelCommentTotalNum: Int, hasNextPage: Boolean?, newDataSize: Int? = null) {
        mAdapter?.organizeCommentData(allComments, oneLevelCommentTotalNum)
        newDataSize?.let {
            if (allComments.size > newDataSize) {
                mAdapter?.notifyItemChanged(allComments.size - newDataSize, newDataSize)
            } else {
                mAdapter?.notifyItemRangeChanged(0, mAdapter?.itemCount ?: 0)
            }
        } ?: run {
            mAdapter?.notifyItemRangeChanged(0, mAdapter?.itemCount ?: 0)
        }
        binding.libFrameworkViewCommentAllRefresh.apply {
            finishRefresh()
            finishLoadMore()
            setEnableLoadMore(hasNextPage == true)
        }
        if (isRefreshData) {
            isRefreshData = false
            binding.libFrameworkViewCommentAllContent.scrollToPosition(0)
        }
        failedBlock?.invoke(FailedView.FAILED_NORMAL)
        if (isKeyboard == true && LoginJumpUtils.isLoginJump(context, true)) {
            commentInputView?.showKeyboard()
        }
    }

    /**
     * 请求点赞操作
     */
    private fun requestFabulous(entity: CommentEntity, position: Int) {
        val params = CommentThumbUpRequest(
            entity.commentCode ?: "", if (entity.hasThumbsUp == 0) "2" else "1"
        )
        commentsViewModel.delOrAddFabulousComment(params).observeForever { it1 ->
            val response = it1.response
            if (response != null) {
                entity.hasThumbsUp = if (entity.hasThumbsUp == 0) 1 else 0
                if (entity.hasThumbsUp == 0) {
                    entity.thumbsUp?.let {
                        entity.thumbsUp = it + 1
                    }
                } else {
                    entity.thumbsUp?.let {
                        entity.thumbsUp = it - 1
                    }
                }
                requestFabulousOk(position)
            } else {
                val errorMessage = it1.errorResponse?.errorMessage ?: "点赞失败"
                context.toast(errorMessage)
            }
        }
    }

    /**
     * 点赞完成
     */
    private fun requestFabulousOk(position: Int) {
        mAdapter?.notifyItemChanged(position)
    }

    /**
     * 回复某人
     */
    private fun showReplyView(entity: CommentEntity?) {
        entity?.let {
            nowCommentEntity = it
            commentInputView?.showReplyView(nowCommentEntity)
        }
    }

    /**
     * 显示更多弹框
     */
    private fun showMore(objectId: String, objectType: Int, objEntity: Any?, entity: CommentEntity) {
        val commentBean: CommentEntity = entity
        when (objEntity) {
            is CommentObjEntity -> {
                commentBean.appCommentMainDTO = objEntity
            }

            is BookExtractCommentEntity -> {
                commentBean.appCommentMainDTO = CommentObjEntity(
                    refId = objEntity.getId() ?: "",
                    refType = objEntity.getCommentObjectRefType(),
                    review = objEntity
                )
            }
        }
        val data = Bundle()
        data.putParcelable("commentEntity", commentBean)
        moreDialog.backOff = object : BaseDialog.BackOff {
            override fun callback(data: Bundle?) {
                when (data?.getString("index")) {
                    "3" -> {
                        // 删除成功
                        getAppMainCommentCount(objectId, objectType)
                        if (entity.commentLevel == "1") {
                            allComments.removeIf { oneComment -> oneComment.commentCode == entity.commentCode }
                        } else {
                            allComments.filter { oneComment ->
                                oneComment.commentCode == entity.oneLevelDTO?.commentCode
                            }.let {
                                if (it.isNotEmpty()) {
                                    it[0].childComments?.removeIf { twoLevelComment -> twoLevelComment.commentCode == entity.commentCode }
                                    it[0].allReply = it[0].allReply?.minus(1)
                                }
                            }
                        }
                        getDataOk()
                    }
                }
            }
        }
        moreDialog.arguments = data
        mFragmentManager?.let { moreDialog.show(it, "CommentMoreDialog") }
    }

    /**
     * 评论成功后处理数据
     */
    private fun addCommentOk(backComment: CommentEntity, byComment: CommentEntity?) {
        var insertPosition = 0
        // 新增一级评论
        if (backComment.commentLevel == "1") {
            var lastTopPosition = 0
            allComments.forEachIndexed { index, commentEntity ->
                if (commentEntity.top == 1) {
                    lastTopPosition = index + 1
                }
            }
            allComments.add(lastTopPosition, backComment)
            insertPosition = lastTopPosition
        } else {
            backComment.isNewAdd = true
            // 设置当前评论的一级评论的评论总数
            allComments.filter { commentEntity ->
                commentEntity.commentCode == (byComment?.oneLevelDTO?.commentCode ?: byComment?.commentCode)
            }.let { comments ->
                if (comments.isNotEmpty()) {
                    comments[0].allReply = (comments[0].allReply ?: 0) + 1
                }
            }
            allComments.forEachIndexed { index, oneComment ->
                if (if (byComment?.commentLevel == "1") {
                        byComment.commentCode
                    } else {
                        byComment?.oneLevelDTO?.commentCode
                    } == oneComment.commentCode
                ) {
                    oneComment.allReply = oneComment.allReply ?: 1
                    if (oneComment.childComments.isNullOrEmpty()) {
                        oneComment.childComments = mutableListOf(backComment)
                    } else {
                        oneComment.childComments?.add(0, backComment)
                    }
                    insertPosition = index
                }
            }
        }
        commentTotalNum += 1
        commentTotalNumBlock?.invoke(commentTotalNum)
        getDataOk()
        val topHeight = binding.libFrameworkViewCommentAllContent.findViewHolderForAdapterPosition(insertPosition)?.itemView?.top
        addCommentLocation?.invoke(topHeight ?: 0)
    }

}