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
import com.sisyphe.framework.BaseDialog
import com.sisyphe.framework.databinding.LibFrameworkViewCommentOneBinding
import com.sisyphe.framework.view.FailedView
import com.sisyphe.gaea.entity.CommentEntity
import com.sisyphe.gaea.entity.CommentObjEntity
import com.sisyphe.gaea.entity.CommentRefType
import com.sisyphe.gaea.entity.getCommentRefType
import com.sisyphe.gaea.pojo.request.CommentThumbUpRequest
import com.sisyphe.gaea.pojo.request.GetTwoLevelCommentByParentCodeRequest
import com.sisyphe.gaea.pojo.response.GetTwoLevelCommentByParentCodeResponse
import com.sisyphe.toolkit.toast
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

/**
 * 评论详情模块View
 */
@AndroidEntryPoint
class CommentOneView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs), ViewModelAccessor by ViewModelInjector(context) {

    private val binding = LibFrameworkViewCommentOneBinding.inflate(LayoutInflater.from(context), this)

    private var showTheme: AllCommentAdapterX.ShowTheme = AllCommentAdapterX.ShowTheme.THEME_WHITE

    // 评论主题ID
    private var refId: String = ""
    // 关联类型 1文章2阅历3商品4天地千问5文化活动6作家详情,7视频详情
    private var refType: CommentRefType = CommentRefType.REF_ARTICLE

    private var block: ((CommentEntity) -> Unit)? = null
    private var commentTotalNumBlock: ((commentTotalNum: Int) -> Unit)? = null
    private var failedBlock: ((failedView: Int) -> Unit)? = null
    private var mFragmentManager: FragmentManager? = null
    private var commentCode: String = "0"
    private var isKeyboard: Boolean? = false
    // 是否显示评论主题
    private var isShowCommentObject: Boolean? = true

    private var mAdapter: AllCommentAdapterX? = null
    // 当前操作的评论
    private var nowUseCommentEntity: CommentEntity? = null

    // 是否是刷新数据
    private var isRefreshData = false

    // 一级评论code
    private var oneLevelCommentCode: String = "0"

    // 评论总条数
    private var commentTotalNum = 0

    // 传入的评论id是否是一级评论
    private var isOneLevelCommentCode = false


    // 获取被评论成功
    private var getByOk = false

    // 获取全部评论中折叠顶部数据成功
    private var getTopOk = false

    // 获取全部评论中折叠底部数据上半部分成功
    private var getBottomUpOk = false

    // 获取全部评论中折叠底部数据下半部分成功
    private var getBottomDownOk = false

    // 是否没有更多数据
    private var isNotMoreData = false

    // 当前评论的评论
    private var nowCommentEntity: CommentEntity? = null

    @Inject
    lateinit var moreDialog: CommentMoreDialog

    // 是否需要高亮传入的评论
    private var isLightComment = true

    // 是否要滚动到最新评论的第一条
    private var isScrollNewFirst = false

    private var commentInputView: CommentInputView? = null

    // 评论主体
    private var commentObjectEntity: CommentObjEntity? = null

    init {
        binding.libFrameworkViewCommentOneRefresh.apply {
            setEnableRefresh(false)
            setEnableLoadMore(false)
            setOnRefreshListener {
                isRefreshData = true
                getByComments()
            }
            setOnLoadMoreListener {
                val nowCommentCode = if (mAdapter?.singleCommentTwoFoldBottomItems.isNullOrEmpty()) {
                    ""
                } else {
                    mAdapter?.singleCommentTwoFoldBottomItems?.last()?.commentCode
                }
                if (isOneLevelCommentCode) {
                    getAllCommentsType(2, nowCommentCode, 10)
                } else {
                    getAllCommentsType(5, nowCommentCode, 10)
                }
            }
        }
    }

    fun bindData(
        refId: String,
        refType: CommentRefType,
        showTheme: AllCommentAdapterX.ShowTheme,
        fragmentManager: FragmentManager,
        commentCode: String,
        commentInputView: CommentInputView? = null,
        isKeyboard: Boolean? = false,
        isShowCommentObject: Boolean? = true,
        usePage: AllCommentAdapterX.UsePage = AllCommentAdapterX.UsePage.OTHER_PAGE,
        block: ((CommentEntity) -> Unit)? = null,
        commentTotalNumBlock: ((commentTotalNum: Int) -> Unit)? = null,
        failedBlock: ((failedView: Int) -> Unit)? = null
    ) {
        this.refId = refId
        this.refType = refType
        this.block = block
        this.showTheme = showTheme
        this.commentCode = commentCode
        this.commentTotalNumBlock = commentTotalNumBlock
        this.failedBlock = failedBlock
        this.mFragmentManager = fragmentManager
        this.commentInputView = commentInputView
        this.isKeyboard = isKeyboard
        this.isShowCommentObject = isShowCommentObject

        mAdapter = AllCommentAdapterX(
            styleType = AllCommentAdapterX.ShowStyle.COMMENT_DETAILS,
            themeType = if (refType == CommentRefType.REF_ASKED) AllCommentAdapterX.ShowTheme.THEME_BLACK else AllCommentAdapterX.ShowTheme.THEME_WHITE,
            objectType = refType,
            sourceName = "评论详情页",
            refId = refId,
            usePage = usePage
        )
        setAdapterBack()
        binding.libFrameworkViewCommentOneContent.apply {
            layoutManager = LinearLayoutManager(context, RecyclerView.VERTICAL, false)
            adapter = mAdapter
            itemAnimator?.changeDuration = 0
        }

        this.commentInputView?.setReportBlock { backComment, _ ->
            addCommentOk(backComment)
        }

        getByComments()
        getCommentObject()
    }

    /**
     * 设置下拉刷新和上拉加载更多是否开启
     */
    fun setRefreshState(isOpenRefresh: Boolean, isOpenLoadMore: Boolean) {
        binding.libFrameworkViewCommentOneRefresh.apply {
            setEnableRefresh(isOpenRefresh)
            setEnableLoadMore(isOpenLoadMore)
        }
    }

    /**
     * 设置adapter回调
     */
    private fun setAdapterBack() {
        mAdapter?.styleType = AllCommentAdapterX.ShowStyle.COMMENT_DETAILS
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
                            showMore(mAdapter?.commentObject?.getOrNull(0) as CommentObjEntity?, entity, position)
                        } else if (commentObjectEntity != null) {
                            showMore(commentObjectEntity, entity, position)
                        } else {
                            showMore(null, entity, position)
                        }
                    }
                }
                AllCommentAdapterX.COMMENT_LOAD_MORE -> {
                    /*展开更多*/
                    val mCommentCode = mAdapter?.singleCommentTwoFoldBottomItems?.first()?.commentCode ?: ""
                    getAllCommentsType(6, mCommentCode, 5)
                }
            }
        }
    }

    private fun getCommentObject() {
        commentsViewModel.getAppCommentMainInfo(refType.type, refId).observeForever { it1 ->
            it1.response?.let { response ->
                commentObjectEntity = response.data
            }
        }
    }

    /**
     * 获取被评论的评论
     */
    private fun getByComments(isOnlyRequest: Boolean = false) {
        oneLevelCommentCode = commentCode.split("-")[0]
        oneLevelCommentCode.let { oneLevelCommentCode ->
            commentsViewModel.commentOneDetailListGet(oneLevelCommentCode).observeForever {
                it.response?.let { response ->
                    refId = response.data?.refId ?: ""
                    refType = response.data?.refType?.getCommentRefType() ?: refType
                    commentTotalNum = response.data?.allReply ?: 0
                    response.data?.let { mComment ->
                        mAdapter?.objectType = mComment.refType?.getCommentRefType() ?: refType
                        mAdapter?.commentObject?.apply {
                            clear()
                            if (isShowCommentObject == true) {
                                add(response.data?.appCommentMainDTO)
                            }
                        }
                        mAdapter?.singleCommentOneItems?.apply {
                            clear()
                            add(mComment)
                        }
                        commentInputView?.showMainCommentEntity(mComment)
                    }
                    inputCommentHintContent()
                    getByOk = true
                    getDataOk()
                    if (!isOnlyRequest) {
                        getAllCommentsType(1, commentCode, 11)
                    }
                } ?: it.errorResponse?.let {
                    failedBlock?.invoke(FailedView.V2_FAILED_FAIL)
                }
            }
        }
    }

    /**
     * 获取评论列表，组织参数
     *
     * @param requestType 请求类型 1：判断是否折叠 2：不需要折叠，从第一条或某一条开始向下取数据 3：需要折叠，从第一条取n数据 4：需要折叠，从给定id向上去n条数据（包含自己）
     * 5：需要折叠，从给定id向下去n条数据（不包含自己） 6：需要折叠，从给定id向上去n条数据（不包含自己）
     */
    private fun getAllCommentsType(requestType: Int, mCommentCode: String? = null, pageSize: Int = 10) {
        val request = GetTwoLevelCommentByParentCodeRequest()
        when (requestType) {
            1 -> if (isOneLevelCommentCode) {
                getAllCommentsType(2, pageSize = 10)
                return
            } else {
                request.apply {
                    contains = true
                    parentCommentCode = if (mAdapter?.singleCommentOneItems?.isNotEmpty() == true) {
                        mAdapter?.singleCommentOneItems?.getOrNull(0)?.commentCode ?: ""
                    } else ""
                    stepLength = 11
                }
            }
            2 -> request.apply {
                commentCode = mCommentCode
                parentCommentCode = if (mAdapter?.singleCommentOneItems?.isNotEmpty() == true) {
                    mAdapter?.singleCommentOneItems?.getOrNull(0)?.commentCode ?: ""
                } else ""
                stepLength = pageSize
            }
            3 -> request.apply {
                parentCommentCode = if (mAdapter?.singleCommentOneItems?.isNotEmpty() == true) {
                    mAdapter?.singleCommentOneItems?.getOrNull(0)?.commentCode ?: ""
                } else ""
                stepLength = 2
            }
            4 -> request.apply {
                contains = true
                direction = "UP"
                commentCode = mCommentCode
                parentCommentCode = if (mAdapter?.singleCommentOneItems?.isNotEmpty() == true) {
                    mAdapter?.singleCommentOneItems?.getOrNull(0)?.commentCode ?: ""
                } else ""
                stepLength = pageSize
            }
            5 -> request.apply {
                commentCode = mCommentCode
                parentCommentCode = if (mAdapter?.singleCommentOneItems?.isNotEmpty() == true) {
                    mAdapter?.singleCommentOneItems?.getOrNull(0)?.commentCode ?: ""
                } else ""
                stepLength = pageSize
            }
            6 -> request.apply {
                direction = "UP"
                commentCode = mCommentCode
                parentCommentCode = if (mAdapter?.singleCommentOneItems?.isNotEmpty() == true) {
                    mAdapter?.singleCommentOneItems?.getOrNull(0)?.commentCode ?: ""
                } else ""
                stepLength = pageSize

                val topIds = mutableListOf<String>()
                mAdapter?.singleCommentTwoFoldTopItems?.forEach {
                    it.id?.let { it1 -> topIds.add(it1) }
                }
                ids = topIds
            }
        }
        getAllComments(requestType, request)
    }

    /**
     * 获取评论列表，请求数据
     *
     * @param requestType 请求类型 1：判断是否折叠 2：不需要折叠，从第一条或某一条开始向下取数据 3：需要折叠，从第一条取n数据 4：需要折叠，从给定id向上去n条数据（包含自己）
     * 5：需要折叠，从给定id向下去n条数据（不包含自己） 6：需要折叠，从给定id向上去n条数据（不包含自己）
     */
    private fun getAllComments(requestType: Int, request: GetTwoLevelCommentByParentCodeRequest) {
        commentsViewModel.getTwoLevelCommentByParentCode(request).observeForever {
            it.response?.let { response ->
                getAllCommentsOk(requestType, response, request)
            } ?: it.errorResponse?.let { response ->
                val errorMsg = response.errorMessage
                context.toast(errorMsg)
                failedBlock?.invoke(FailedView.V2_FAILED_FAIL)
            }
        }
    }

    /**
     * 获取评论列表，处理数据
     *
     * @param requestType 请求类型 1：判断是否折叠 2：不需要折叠，从第一条或某一条开始向下取数据 3：需要折叠，从第一条取n数据 4：需要折叠，从给定id向上去n条数据（包含自己）
     * 5：需要折叠，从给定id向下去n条数据（不包含自己） 6：需要折叠，从给定id向上去n条数据（不包含自己）
     */
    private fun getAllCommentsOk(requestType: Int, response: GetTwoLevelCommentByParentCodeResponse, request: GetTwoLevelCommentByParentCodeRequest) {
        var startPosition: Int? = null
        var newDataSize: Int? = null
        when (requestType) {
            // 1：判断是否折叠
            1 -> {
                binding.libFrameworkViewCommentOneRefresh.setEnableLoadMore(true)
                setShowFold()
                when {
                    commentTotalNum <= 10 ||
                        (response.data?.filterIndexed { index, _ -> index < 8 }?.any { entity -> entity.commentCode == commentCode } == true) -> {
                        /*二级评论数≤10时*/
                        /*若二级评论数>10，且目标评论在第1-7时*/
                        val iterator = response.data?.iterator()
                        var index = 0
                        while (iterator?.hasNext() == true) {
                            iterator.next()
                            if (index >= 10) {
                                iterator.remove()
                            }
                            index += 1
                        }
                        request.apply {
                            stepLength = 10
                            commentCode = ""
                        }
                        getAllCommentsOk(2, response, request)
                    }
                    else -> {
                        val iterator = response.data?.iterator()
                        var index = 0
                        while (iterator?.hasNext() == true) {
                            iterator.next()
                            if (index >= 3) {
                                iterator.remove()
                            }
                            index += 1
                        }
                        request.apply {
                            stepLength = 2
                            commentCode = ""
                        }
                        getAllCommentsOk(3, response, request)
                        getAllCommentsType(4, mCommentCode = commentCode, pageSize = 6)
                        getAllCommentsType(5, mCommentCode = commentCode, pageSize = 5)
                    }
                }
            }
            // 2：不需要折叠，从第一条开始向下取数据
            2 -> {
                mAdapter?.singleCommentTwoFoldTopItems?.clear()
                mAdapter?.singleCommentFoldItems?.clear()
                mAdapter?.singleCommentTwoFoldBottomItems?.apply {
                    if (request.commentCode.isNullOrEmpty()) {
                        /*如果请求的评论id为空，说明请求的第一页*/
                        clear()
                    }
                    startPosition = size
                    response.data?.let { it1 ->
                        if (it1.isNotEmpty()) {
                            addAll(it1)
                        }
                        if (it1.isEmpty() || it1.size < (request.stepLength ?: 0)) {
                            binding.libFrameworkViewCommentOneRefresh.setEnableLoadMore(false)
                        }
                        newDataSize = it1.size
                    }
                    getTopOk = true
                    getBottomUpOk = true
                    getBottomDownOk = true
                }
            }
            // 3：需要折叠，从第一条取n数据
            3 -> {
                mAdapter?.singleCommentTwoFoldTopItems?.apply {
                    clear()
                    response.data?.let { it1 -> addAll(it1.filterIndexed { index, _ -> index < 2 }) }
                    getTopOk = true
                }
            }
            // 4：需要折叠，从给定id向上去n条数据（包含自己）
            4 -> {
                mAdapter?.singleCommentTwoFoldBottomItems?.apply {
                    startPosition = mAdapter?.singleCommentTwoFoldTopItems?.size ?: 0
                    newDataSize = response.data?.size ?: 0
                    response.data?.let { it1 -> addAll(0, it1) }
                    setShowFold(true)
                    getBottomUpOk = true
                }
            }
            // 5：需要折叠，从给定id向下去n条数据（不包含自己）
            5 -> {
                mAdapter?.singleCommentTwoFoldBottomItems?.apply {
                    response.data?.let { it1 ->
                        newDataSize = it1.size
                        if (it1.isNotEmpty()) {
                            addAll(it1)
                        }
                        if (it1.isEmpty() || it1.size < (request.stepLength ?: 0)) {
                            binding.libFrameworkViewCommentOneRefresh.setEnableLoadMore(false)
                        }
                    }
                    getBottomDownOk = true
                }
            }
            // 6：需要折叠，从给定id向上去n条数据（不包含自己）
            6 -> {
                mAdapter?.singleCommentTwoFoldBottomItems?.apply {
                    startPosition = mAdapter?.singleCommentTwoFoldTopItems?.size ?: 0
                    newDataSize = response.data?.size ?: 0
                    response.data?.let { it1 ->
                        if (it1.isNotEmpty()) {
                            addAll(0, it1)
                        }
                        if (it1.isEmpty() || it1.size < (request.stepLength ?: 0)) {
                            setShowFold()
                        } else {
                            setShowFold(true)
                        }
                    }
                    getBottomUpOk = true
                }
            }
        }
        getDataOk(startPosition = startPosition, newDataSize = newDataSize)
    }

    /**
     * 根据数据设置折叠是否显示
     */
    private fun setShowFold(isShow: Boolean = false) {
        if (isShow) {
            mAdapter?.singleCommentFoldItems?.apply {
                clear()
                add(CommentEntity())
            }
        } else {
            mAdapter?.singleCommentFoldItems?.clear()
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
                mAdapter?.notifyItemChanged(position)
            } else {
                val errorMessage = it1.errorResponse?.errorMessage ?: "点赞失败"
                context.toast(errorMessage)
            }
        }
    }

    /**
     * 回复某人
     */
    private fun showReplyView(entity: CommentEntity?) {
        entity?.let {
            nowCommentEntity = it
            block?.invoke(it)
            commentInputView?.showReplyView(nowCommentEntity)
        }
    }

    /**
     * 显示更多弹框
     */
    private fun showMore(objEntity: CommentObjEntity?, entity: CommentEntity, position: Int) {
//        val moreDialog = CommentMoreDialog(this)
        val commentBean: CommentEntity = entity
        commentBean.appCommentMainDTO = objEntity
        val data = Bundle()
        data.putParcelable("commentEntity", commentBean)
        moreDialog.backOff = object : BaseDialog.BackOff {
            override fun callback(data: Bundle?) {
                when (data?.getString("index")) {
                    "3" -> {
                        // 删除成功
                        if (!mAdapter?.singleCommentOneItems.isNullOrEmpty()) {
                            mAdapter?.singleCommentOneItems?.getOrNull(0)?.apply {
                                if ((allReply ?: 0) > 0) {
                                    allReply = (allReply ?: 0) - 1
                                }
                            }
                        }
                        if ((entity.commentLevel ?: "1") != "1") {
                            if (mAdapter?.singleCommentTwoFoldTopItems?.any { topComment -> topComment.commentCode == entity.commentCode } == true) {
                                /*如果删除的是折叠的顶部，删除后，直接移除显示，不补新的进行展示*/
                                mAdapter?.singleCommentTwoFoldTopItems?.removeIf { topComment -> topComment.commentCode == entity.commentCode }
                                getDataOk()
                            } else {
                                /*如果删除的是折叠的底部，删除后，此列表不足10条时，则往下面加载5条新内容*/
                                mAdapter?.singleCommentTwoFoldBottomItems?.removeIf { bottomComment -> bottomComment.commentCode == entity.commentCode }
                                if ((mAdapter?.singleCommentTwoFoldBottomItems?.size ?: 0) < 10 && !isNotMoreData) {
                                    val nowCommentCode = if (mAdapter?.singleCommentTwoFoldBottomItems?.isEmpty() == true) {
                                        ""
                                    } else {
                                        mAdapter?.singleCommentTwoFoldBottomItems?.last()?.commentCode
                                    }
                                    if (isOneLevelCommentCode) {
                                        getAllCommentsType(2, nowCommentCode, 5)
                                    } else {
                                        getAllCommentsType(5, nowCommentCode, 5)
                                    }
                                } else {
                                    getDataOk()
                                }
                            }
                        } else if (!mAdapter?.singleCommentOneItems.isNullOrEmpty() && mAdapter?.singleCommentOneItems?.getOrNull(0)?.commentCode == entity.commentCode) {
                            getByComments(true)
                        }
                        failedBlock?.invoke(FailedView.FAILED_NORMAL)
                    }
                }
            }
        }
        moreDialog.arguments = data
        mFragmentManager?.let { moreDialog.show(it, "CommentMoreDialog") }
    }

    /**
     * 获取数据成功
     * @param startPosition 刷新数据起始位置
     * @param newDataSize 刷新数据个数
     */
    @SuppressLint("NotifyDataSetChanged")
    private fun getDataOk(startPosition: Int? = null, newDataSize: Int? = null) {
        if (getByOk || (getTopOk && getBottomUpOk && getBottomDownOk)) {
            mAdapter?.itemCount
            var lightPosition: Int? = null
            if (getByOk && getTopOk && getBottomUpOk && getBottomDownOk) {
                // 如果传入的评论需要高亮，则计算出高亮位置，并传入到adapter内部。否则将高亮位置设置为null。
                lightPosition = mAdapter?.calculationLightLocation(isLightComment, commentCode)
                if (isLightComment) {
                    isLightComment = false
                }
            }
            if (newDataSize != null && newDataSize != 0) {
                val mStartPosition = startPosition ?: ((mAdapter?.itemCount ?: 0) - newDataSize)
                mAdapter?.notifyItemRangeChanged(mStartPosition, newDataSize)
            } else {
                mAdapter?.notifyDataSetChanged()
            }
            lightPosition?.let {
                binding.libFrameworkViewCommentOneContent.scrollToPosition(it)
            }
            binding.libFrameworkViewCommentOneRefresh.apply {
                finishRefresh()
                finishLoadMore()
            }
            if (isScrollNewFirst) {
                isScrollNewFirst = false
                binding.libFrameworkViewCommentOneContent.scrollToPosition((mAdapter?.commentObject?.size ?: 0) + (mAdapter?.singleCommentOneItems?.size ?: 0))
            }
            if (isRefreshData) {
                isRefreshData = false
                binding.libFrameworkViewCommentOneContent.scrollToPosition(0)
            }
            failedBlock?.invoke(FailedView.FAILED_NORMAL)
        }
    }

    /**
     * 评论输入框设置内容
     */
    private fun inputCommentHintContent(entity: CommentEntity? = null) {
        nowCommentEntity = entity
        nowCommentEntity?.let { block?.invoke(it) }
    }

    /**
     * 评论成功后处理数据
     */
    private fun addCommentOk(backComment: CommentEntity) {
        mAdapter?.singleCommentTwoFoldTopItems?.let {
            var lastTopPosition = 0
            it.forEachIndexed { index, commentEntity ->
                if (commentEntity.top == 1) {
                    lastTopPosition = index + 1
                }
            }
            it.add(lastTopPosition, backComment)
            if (it.isNotEmpty()) {
                it.getOrNull(0)?.allReply = (it.getOrNull(0)?.allReply ?: 0) + 1
            }
        }
        mAdapter?.singleCommentOneItems?.getOrNull(0)?.apply {
            if ((allReply ?: 0) > 0) {
                allReply = (allReply ?: 0) + 1
            }
        }

        getDataOk()
    }

}