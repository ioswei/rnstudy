package com.sisyphe.comments.activities

import android.annotation.SuppressLint
import android.graphics.Rect
import android.os.Bundle
import android.view.inputmethod.InputMethodManager
import android.widget.EditText
import androidx.appcompat.app.AppCompatActivity
import com.alibaba.android.arouter.launcher.ARouter
import com.poseidon.Poseidon
import com.sisyphe.comments.adapter.AllCommentAdapterX
import com.sisyphe.comments.dialog.CommentMoreDialog
import com.sisyphe.comments.viewModel.CommentViewModel
import com.sisyphe.framework.BaseDialog
import com.sisyphe.framework.LoginJumpUtils
import com.sisyphe.framework.UserBehaviorUtil
import com.sisyphe.framework.view.FailedView
import com.sisyphe.gaea.entity.BookExtractCommentEntity
import com.sisyphe.gaea.entity.CommentEntity
import com.sisyphe.gaea.entity.CommentObjEntity
import com.sisyphe.gaea.entity.CommentRefType
import com.sisyphe.gaea.entity.UserEntity
import com.sisyphe.gaea.pojo.request.AddCommentRequest
import com.sisyphe.gaea.pojo.request.CommentThumbUpRequest
import com.sisyphe.gaea.pojo.request.GetOneLevelCommentPageRequest
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.hideIME
import com.sisyphe.toolkit.toast
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
abstract class BaseCommentActivity : AppCompatActivity() {

    @Inject
    lateinit var viewModel: CommentViewModel

    // 全部评论列表
    private var allComments = mutableListOf<CommentEntity>()

    // 评论总条数
    protected var commentTotalNum = 0

    // 一级评论总条数
    private var oneLevelCommentTotalNum = 0

    // 当前评论的评论
    protected var nowCommentEntity: CommentEntity? = null

    // 当前操作的评论
    private var nowUseCommentEntity: CommentEntity? = null

    // 列表排序方式 1：默认 2：最新
    protected var orderType = 1
    protected var pageNum = 1

    protected var mAdapter: AllCommentAdapterX? = null

    protected abstract fun getRefId(): String?

    fun initViewData(objectId: String, objectType: CommentRefType) {
        mAdapter = AllCommentAdapterX(
            themeType = if (objectType == CommentRefType.REF_ASKED) {
                AllCommentAdapterX.ShowTheme.THEME_BLACK
            } else {
                AllCommentAdapterX.ShowTheme.THEME_WHITE
            },
            objectType = objectType,
            sourceName = "评论列表页",
            refId = getRefId()
        )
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
                            showMore(objectId, objectType, mAdapter?.commentObject?.get(0), entity)
                        } else {
                            showMore(objectId, objectType, null, entity)
                        }
                    }
                }

                AllCommentAdapterX.COMMENT_LOAD_MORE -> {
                    /*查看更多*/
                    if (entity is CommentEntity) {
                        ARouter.getInstance().build(Router.ActivityScope.oneCommentX)
                            .withString(CommonConstant.BundleKey.CATEGORY_ID, objectId)
                            .withInt(CommonConstant.BundleKey.COMMENT_REFTYPE, objectType.type)
                            .withString(CommonConstant.BundleKey.COMMENT_ID, entity.commentCode)
                            .navigation()
                    }
                }

                AllCommentAdapterX.COMMENT_SORT_ORDER -> {
                    if (entity is Int) {
                        orderType = entity
                        getCommentList(true, objectId, objectType)
                        getAppMainCommentCount(objectId, objectType)
                    }
                }
            }
        }
    }

    fun getData(objectId: String, objectType: CommentRefType) {
        getCommitProhibit()
        getCommentObject(objectId, objectType)
        getAppMainCommentCount(objectId, objectType)
        getCommentList(true, objectId, objectType)
    }

    /**
     * 获取发布评论是否被管控
     */
    private fun getCommitProhibit() {
        viewModel.getCommitProhibit("1").observe(this) { it1 ->
            var isProhibit = false
            var prohibitStr = ""
            it1.response?.let { response ->
                if (response.data?.toggle == "1") {
                    isProhibit = true
                    prohibitStr = response.data?.toast ?: ""
                }
            }
            getCommitProhibitOk(isProhibit, prohibitStr)
        }
    }

    // 获取评论主体成功
    protected var getObjectOk = false

    // 获取评论列表成功
    protected var getCommentListOk = false

    /**
     * 获取评论主题
     */
    open fun getCommentObject(objectId: String, objectType: CommentRefType) {
        getObjectOk = false
        getCommentListOk = false

        viewModel.getAppCommentMainInfo(objectType.type, objectId).observe(this) { it1 ->
            it1.response?.let { response ->
                getObjectDataOk(response.data)
                getObjectOk = true
                getDataOk()
            } ?: it1.errorResponse?.let {
                onFailed(FailedView.V2_FAILED_FAIL)
            }
        }
    }


    /**
     * 获取评论列表
     */
    fun getCommentList(isFirstPage: Boolean = false, objectId: String, objectType: CommentRefType) {
        val request = GetOneLevelCommentPageRequest()
        if (isFirstPage) {
            pageNum = 1
        } else {
            pageNum += 1
        }
        request.pageNum = pageNum
        request.pageSize = 10
        request.refId = objectId
        request.refType = objectType.type
        request.type = "$orderType"
        viewModel.getOneLevelCommentPage(request).observe(this) {
            it.response?.let { response ->
                allComments.apply {
                    if (isFirstPage) {
                        clear()
                    }
                    addAll(response.data.records)
                }
                getCommentListOk = true
                oneLevelCommentTotalNum = response.data.total
                getDataOk(response.data.hasNextPage)
            }
        }
    }

    private var currentHasNextPage: Boolean = true

    /**
     * 获取数据成功
     */
    @SuppressLint("NotifyDataSetChanged")
    protected fun getDataOk(hasNextPage: Boolean? = null) {
        hasNextPage?.let {
            currentHasNextPage = it
        }
        if (getObjectOk && getCommentListOk) {
            onFailed(FailedView.FAILED_NORMAL)
            getListDataOk(allComments, oneLevelCommentTotalNum, currentHasNextPage)
        }
    }

    /**
     * 获取主体评论数
     */
    protected fun getAppMainCommentCount(objectId: String, objectType: CommentRefType) {
        viewModel.getAppMainCommentCount(refType = objectType.type, refId = objectId).observe(this) {
            it.response?.let { response ->
                commentTotalNum = response.data.toInt()
            } ?: it.errorResponse?.let {
                commentTotalNum = 0
            }
            getObjectCommentCount(commentTotalNum)
        }
    }

    /**
     * 请求点赞操作
     */
    protected fun requestFabulous(entity: CommentEntity, position: Int) {
        val params = CommentThumbUpRequest(
            entity.commentCode ?: "", if (entity.hasThumbsUp == 0) "2" else "1"
        )
        viewModel.thumbUpComment(params).observe(this) { it1 ->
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
                toast(errorMessage)
            }
        }
    }

    /**
     * 提交回复内容
     */
    protected fun requestReply(objectId: String, objectType: Int, replyContent: String, entity: CommentEntity?) {
        //发表评论
        val request = AddCommentRequest()
        request.content = replyContent.replace("\n+".toRegex(), "\n")
        request.parentCode = entity?.commentCode ?: "0"
        request.refId = if (entity == null) {
            objectId
        } else {
            entity.refId ?: ""
        }
        request.refType = if (entity == null) {
            objectType
        } else {
            entity.refType ?: 1
        }
        viewModel.addComment(request).observe(this) {
            it.response?.let { response ->
                toast("${getShowCommentStr(objectType)}成功")
                inputCommentHintContent(isCommentSuccess = true)
                hideIME(getInputView())

                response.data?.let { backComment ->
                    // 新增一级评论
                    if (backComment.commentLevel == "1") {
                        allComments.add(0, backComment)
                    } else {
                        backComment.isNewAdd = true
                        // 设置当前评论的一级评论的评论总数
                        allComments.filter { commentEntity ->
                            commentEntity.commentCode == (entity?.oneLevelDTO?.commentCode ?: entity?.commentCode)
                        }.let { comments ->
                            if (comments.isNotEmpty()) {
                                comments[0].allReply = (comments[0].allReply ?: 0) + 1
                            }
                        }
                        allComments.forEach { oneComment ->
                            if (if (entity?.commentLevel == "1") {
                                    entity.commentCode
                                } else {
                                    entity?.oneLevelDTO?.commentCode
                                } == oneComment.commentCode
                            ) {
                                oneComment.allReply = oneComment.allReply ?: 1
                                if (oneComment.childComments.isNullOrEmpty()) {
                                    oneComment.childComments = mutableListOf(backComment)
                                } else {
                                    oneComment.childComments?.add(0, backComment)
                                }
                            }
                        }
                    }
                    commentTotalNum += 1
                    getDataOk()
//                    addDataOk(backComment, allComments, commentTotalNum)
                }
            } ?: it.errorResponse?.let { response ->
                val errorMsg = response.errorMessage
                toast(errorMsg)
                inputContentFocus(getInputView())
            }
        }
    }

    /**
     * 评论输入框设置内容
     */
    protected fun inputCommentHintContent(entity: CommentEntity? = null, isCommentSuccess: Boolean? = false) {
        if (isCommentSuccess == true) {
            setInputContentStr("")
        }
        // 如果评论对象为空并且输入框有内容不为空，不重置评论对象
        if (entity == null && getInputView().text.toString().isNotEmpty()) {
            return
        }
        nowCommentEntity = entity
        if (nowCommentEntity?.name.isNullOrEmpty()) {
            setInputContentHint("说点什么吧")
        } else {
            var userName = nowCommentEntity?.name
            if (nowCommentEntity?.status == "WRITE_OFF") {
                userName = nowCommentEntity?.userCode
            }
            setInputContentHint("回复${userName}:")
        }
    }

    /**
     * 判断评论输入完成否
     */
    protected fun isWriteOk(commentContent: String, objectType: Int): String? {
        if (UserBehaviorUtil.getForbiddenBehavior(UserBehaviorUtil.BEHAVIOR_COMMENT)) {
            UserBehaviorUtil.showCenterBlackToast("当前帐号已被禁用${getShowCommentStr(objectType)}功能", this)
            return null
        }
        if ("" == commentContent) {
            toast("${getShowCommentStr(objectType)}内容不能为空")
            inputContentFocus(getInputView())
            return null
        } else {
            if (commentContent.length > 800) {
                toast("你的输入已超过800个字，请修改后发送")
                inputContentFocus(getInputView())
                return null
            }
            if (UserBehaviorUtil.getForbiddenBehavior(UserBehaviorUtil.BEHAVIOR_COMMENT)) {
                UserBehaviorUtil.showCenterBlackToast("当前帐户已被禁用${getShowCommentStr(objectType)}功能", this)
                return null
            }
        }
        return commentContent
    }

    open fun showReplyView(entity: CommentEntity?) {
        //回复某人
        val token = Poseidon.getString(CommonConstant.SpKey.AUTHORIZATION)
        if (token.isNotEmpty()) {//判断登录
            if (isSHowKeyboard()) {//软键盘弹出，关闭软键盘
                hideIME(getInputView())
            } else {
                inputCommentHintContent(entity)
                //弹出软键盘
                showInput(getInputView())
            }
            getInputView().isCursorVisible = true
        } else {
            getInputView().isCursorVisible = false
            LoginJumpUtils.oneKeyLogin(this)
        }
    }

    @Inject
    lateinit var moreDialog: CommentMoreDialog

    /**
     * 显示更多弹框
     */
    protected fun showMore(objectId: String, objectType: CommentRefType, objEntity: Any?, entity: CommentEntity) {
        val commentBean: CommentEntity = entity
        if (objEntity is CommentObjEntity) {
            commentBean.appCommentMainDTO = objEntity
        } else if (objEntity is BookExtractCommentEntity) {
            commentBean.appCommentMainDTO = CommentObjEntity(
                refId = objEntity.getId() ?: "",
                refType = objEntity.getCommentObjectRefType(),
                review = objEntity
            )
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
        moreDialog.show(supportFragmentManager, "CommentMoreDialog")
    }


    /**
     * 获取评论显示
     */
    abstract fun getCommitProhibitOk(isProhibit: Boolean, prohibitStr: String)

    /**
     * 获取评论列表数据成功（包括对象和评论列表）
     */
    abstract fun getObjectDataOk(objEntity: Any?)

    /**
     * 获取评论列表数据成功（包括对象和评论列表）
     */
    abstract fun getListDataOk(allComments: MutableList<CommentEntity>, oneLevelCommentTotalNum: Int, hasNextPage: Boolean? = null)

    /**
     * 获取主体评论数成功
     */
    abstract fun getObjectCommentCount(commentCount: Int)

    /**
     * 点赞完成
     */
    abstract fun requestFabulousOk(position: Int)

    /**
     * 获取输入控件
     */
    abstract fun getInputView(): EditText

    /**
     * 设置请求状态
     */
    abstract fun onFailed(failedState: Int)

    /**
     * 设置输入框内容
     */
    abstract fun setInputContentStr(contentStr: String)

    /**
     * 设置输入框提示内容
     */
    abstract fun setInputContentHint(hintStr: String)

    /**
     * 点击加关注
     */
    open fun clickFallow(entity: UserEntity) {}

    protected fun getShowCommentStr(objectType: Int): String {
        return if (objectType == 6) {
            "留言"
        } else {
            "评论"
        }
    }

    /**
     * 评论输入框获取焦点
     */
    private fun inputContentFocus(inputView: EditText) {
        inputView.let {
            if (!it.hasFocus()) {
                it.requestFocus()
            }
        }
    }

    /**
     * 判断软键盘是否弹出
     */
    private fun isSHowKeyboard(): Boolean {
        //获取当前屏幕内容的高度
        val screenHeight = window.decorView.height
        //获取View可见区域的bottom
        val rect = Rect()
        //DecorView即为activity的顶级view
        window.decorView.getWindowVisibleDisplayFrame(rect)
        //考虑到虚拟导航栏的情况（虚拟导航栏情况下：screenHeight = rect.bottom + 虚拟导航栏高度）
        //选取screenHeight*2/3进行判断
        return screenHeight * 2 / 3 > rect.bottom
    }

    /**
     * 显示键盘
     * @param
     */
    private fun showInput(view: EditText) {
        inputContentFocus(view)
        val imm = getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager
        imm.showSoftInput(view, InputMethodManager.SHOW_IMPLICIT)
    }

}