package com.sisyphe.comments.view

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Color
import android.graphics.Rect
import android.text.Editable
import android.text.TextUtils
import android.text.TextWatcher
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import android.view.animation.AccelerateDecelerateInterpolator
import android.view.inputmethod.InputMethodManager
import android.widget.EditText
import androidx.appcompat.app.AppCompatActivity
import androidx.constraintlayout.widget.ConstraintLayout
import com.gaea.mixin.ViewModelAccessor
import com.gaea.mixin.ViewModelInjector
import com.sisyphe.comments.adapter.AllCommentAdapterX
import com.sisyphe.framework.LoginJumpUtils
import com.sisyphe.framework.R
import com.sisyphe.framework.UserBehaviorUtil
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.databinding.LibFrameworkViewCommentInputBinding
import com.sisyphe.framework.utils.SoftKeyBoardListener
import com.sisyphe.gaea.entity.CommentEntity
import com.sisyphe.gaea.entity.CommentRefType
import com.sisyphe.gaea.pojo.request.AddCommentRequest
import com.sisyphe.toolkit.hideIME
import com.sisyphe.toolkit.toast


/**
 * 评论输入框
 * 说明：需要在所在activity的清单文件中设置：android:windowSoftInputMode="adjustResize|stateHidden"
 */
class CommentInputView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs), ViewModelAccessor by ViewModelInjector(context) {

    private val binding = LibFrameworkViewCommentInputBinding.inflate(LayoutInflater.from(context), this, true)

    private var showTheme: AllCommentAdapterX.ShowTheme = AllCommentAdapterX.ShowTheme.THEME_WHITE

    // 当前评论的评论
    private var nowCommentEntity: CommentEntity? = null

    // 当前一级评论的评论（评论详情中的一级评论）
    private var oneCommentEntity: CommentEntity? = null

    // 评论主题ID
    private var refId: String? = ""

    // 关联类型 1文章2阅历3商品4天地千问5文化活动6作家详情,7视频详情
    private var refType: CommentRefType = CommentRefType.REF_ARTICLE

    private var block: ((backComment: CommentEntity, byComment: CommentEntity?) -> Unit)? = null
    private var keyboardShowBlock: ((isShow: Boolean) -> Unit)? = null

    // 禁止输入弹框内容
    private var prohibitStr = ""

    // 是否动态修改控件位置（输入法弹起以后）
    private var isModifyInputViewPosition: Boolean = false

    private var defaultHint: String = "说点什么吧"

    init {
        binding.libCommentsIncludeInputContent.isFocusableInTouchMode = false
        SoftKeyBoardListener.setListener(activity, object : SoftKeyBoardListener.OnSoftKeyBoardChangeListener {
            override fun keyBoardShow(height: Int) {
                keyboardShowBlock?.invoke(true)
                //弹出软键盘
                binding.libCommentsIncludeInputContent.apply {
                    isCursorVisible = LoginJumpUtils.isLoginJump(context, true)
                }
                if (isModifyInputViewPosition) {
                    modifyView(true, height)
                }
            }

            override fun keyBoardHide(height: Int) {
                keyboardShowBlock?.invoke(false)
                inputCommentHintContent()
                if (isModifyInputViewPosition) {
                    modifyView(false, height)
                }
            }
        })

        binding.libCommentsIncludeInputContent.apply {
            addTextChangedListener(object : TextWatcher {
                override fun beforeTextChanged(s: CharSequence, start: Int, count: Int, after: Int) {}

                override fun onTextChanged(s: CharSequence, start: Int, before: Int, count: Int) {}

                override fun afterTextChanged(s: Editable) {
                    val keyWord = s.toString()
                    if (!TextUtils.isEmpty(keyWord)) {
                        binding.libCommentsIncludeInputContentHint.visibility = View.GONE
                        if (keyWord.length > 800) {
                            context.toast("你的输入已超过800个字，请修改后发送")
                            text = s.subSequence(0, 800) as Editable?
                            setSelection(800)//将光标移至文字末尾
                        }
                    } else {
                        binding.libCommentsIncludeInputContentHint.visibility = View.VISIBLE
                    }
                }
            })
        }

        binding.libCommentsIncludeInputCommit.setRepeatClickListener {
            if (LoginJumpUtils.isLoginJump(context, true)) {
                val commentContent = binding.libCommentsIncludeInputContent.text.toString().trim()
                isWriteOk(commentContent, refType)?.let {
                    //---------------------
                    refId?.let { it1 -> requestReply(it1, refType, it, nowCommentEntity) }
                }
            }
        }

        binding.libCommentsIncludeInputProhibit.setRepeatClickListener {
            if (LoginJumpUtils.isLoginJump(context, true)) {
                context.toast(prohibitStr)
            }
        }
    }

    override fun onVisibilityAggregated(isVisible: Boolean) {
        super.onVisibilityAggregated(isVisible)
        if (isVisible) {
            if (LoginJumpUtils.isLoginJump(context, false)) {//判断登录
                binding.libCommentsIncludeInputContent.isFocusableInTouchMode = true
                binding.libCommentsIncludeInputContent.setRepeatClickListener {}
            } else {
                binding.libCommentsIncludeInputContent.isFocusableInTouchMode = false
                binding.libCommentsIncludeInputContent.setRepeatClickListener { LoginJumpUtils.oneKeyLogin(context) }
            }
        }
    }

    fun bindData(
        refId: String,
        refType: CommentRefType,
        showTheme: AllCommentAdapterX.ShowTheme,
        isModifyInputViewPosition: Boolean = false,
    ) {
        this.refId = refId
        this.refType = refType
        this.showTheme = showTheme
        this.isModifyInputViewPosition = isModifyInputViewPosition
        getCommitProhibit()
        setShowThemeView()
    }

    /**
     * 设置主评论
     */
    fun showMainCommentEntity(entity: CommentEntity?) {
        oneCommentEntity = entity
    }

    fun showReplyView(entity: CommentEntity?) {
        //回复某人
        if (LoginJumpUtils.isLoginJump(context, true)) {//判断登录
            if (isSHowKeyboard()) {//软键盘弹出，关闭软键盘
                context.hideIME(getInputView())
            } else {
                inputCommentHintContent(entity)
                //弹出软键盘
                showInput(getInputView())
            }
            getInputView().isCursorVisible = true
        }
    }

    fun showKeyboard() {
        binding.libCommentsIncludeInputContent.apply {
            isFocusable = true
            isFocusableInTouchMode = true
            requestFocus()
            val imeManager = context.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
            imeManager.showSoftInput(this, InputMethodManager.SHOW_IMPLICIT)
            isCursorVisible = true
        }
    }

    /**
     * 隐藏键盘
     */
    fun hideKeyboard() {
        binding.libCommentsIncludeInputContent.apply {
            context.hideIME(this)
            isCursorVisible = false
        }
        inputCommentHintContent()
    }

    /**
     * 设置评论回调
     */
    fun setReportBlock(block: ((backComment: CommentEntity, byComment: CommentEntity?) -> Unit)) {
        this.block = block
    }


    /**
     * 设置输入框提示内容
     */
    fun setDefaultHintContent(hintStr: String) {
        this.defaultHint = hintStr
        inputCommentHintContent()
    }

    /**
     * 设置展示主题布局
     */
    private fun setShowThemeView() {
        if (showTheme == AllCommentAdapterX.ShowTheme.THEME_BLACK) {
            binding.root.setBackgroundColor(Color.parseColor("#262626"))
            binding.libCommentsIncludeInputContentHint.apply {
                setTextColor(Color.parseColor("#80FFF8DD"))
                setHintTextColor(Color.parseColor("#80FFF8DD"))
            }
            binding.libCommentsIncludeInputCommit.setBackgroundResource(R.drawable.lib_framework_shape_orange_radius_20)
            binding.libCommentsIncludeInputContent.setTextColor(Color.parseColor("#80FFF8DD"))
        } else {
            binding.root.setBackgroundColor(Color.parseColor("#FFFFFF"))
            binding.libCommentsIncludeInputContentHint.apply {
                setTextColor(Color.parseColor("#000000"))
                setHintTextColor(Color.parseColor("#C4C4C4"))
            }
            binding.libCommentsIncludeInputCommit.setBackgroundResource(R.drawable.lib_framework_shape_green_radius_20)
            binding.libCommentsIncludeInputContent.setTextColor(Color.parseColor("#000000"))
        }
    }

    /**
     * 判断评论输入完成否
     */
    private fun isWriteOk(commentContent: String, objectType: CommentRefType): String? {
        if (UserBehaviorUtil.getForbiddenBehavior(UserBehaviorUtil.BEHAVIOR_COMMENT)) {
            UserBehaviorUtil.showCenterBlackToast("当前帐号已被禁用${getShowCommentStr(objectType)}功能", context)
            return null
        }
        if ("" == commentContent) {
            context.toast("${getShowCommentStr(objectType)}内容不能为空")
            inputContentFocus(getInputView())
            return null
        } else {
            if (commentContent.length > 800) {
                context.toast("你的输入已超过800个字，请修改后发送")
                inputContentFocus(getInputView())
                return null
            }
            if (UserBehaviorUtil.getForbiddenBehavior(UserBehaviorUtil.BEHAVIOR_COMMENT)) {
                UserBehaviorUtil.showCenterBlackToast("当前帐户已被禁用${getShowCommentStr(objectType)}功能", context)
                return null
            }
        }
        return commentContent
    }

    private fun getShowCommentStr(objectType: CommentRefType): String {
        return if (objectType == CommentRefType.REF_WRITER) {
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

    private fun getInputView(): EditText {
        return binding.libCommentsIncludeInputContent
    }

    /**
     * 评论输入框设置内容
     */
    private fun inputCommentHintContent(entity: CommentEntity? = null, isCommentSuccess: Boolean? = false) {
        if (isCommentSuccess == true) {
            setInputContentStr("")
        }
        // 如果评论对象为空并且输入框有内容不为空，不重置评论对象
        if (entity == null && getInputView().text.toString().isNotEmpty()) {
            return
        }
        nowCommentEntity = entity
        if (nowCommentEntity?.name.isNullOrEmpty()) {
            setInputContentHint(defaultHint)
        } else {
            var userName = nowCommentEntity?.name
            if (nowCommentEntity?.status == "WRITE_OFF") {
                userName = nowCommentEntity?.userCode
            }
            setInputContentHint("回复${userName}:")
        }
    }

    private fun setInputContentStr(contentStr: String) {
        binding.libCommentsIncludeInputContent.setText(contentStr)
    }

    private fun setInputContentHint(hintStr: String) {
        binding.libCommentsIncludeInputContentHint.hint = hintStr
    }

    /**
     * 提交回复内容
     */
    private fun requestReply(objectId: String, objectType: CommentRefType, replyContent: String, entity: CommentEntity?) {
        //发表评论
        val request = AddCommentRequest()
        request.content = replyContent.replace("\n+".toRegex(), "\n")
        request.parentCode = entity?.commentCode ?: oneCommentEntity?.commentCode ?: "0"
        request.refId = if (entity == null) {
            objectId
        } else {
            entity.refId ?: ""
        }
        request.refType = if (entity == null) {
            objectType.type
        } else {
            entity.refType ?: 1
        }
        commentsViewModel.addComment(request).observeForever {
            it.response?.let { response ->
                context.toast("${getShowCommentStr(objectType)}成功")
                inputCommentHintContent(isCommentSuccess = true)
                context.hideIME(getInputView())

                response.data?.let { backComment ->
                    block?.invoke(backComment, entity)
//                    addDataOk(backComment, allComments, commentTotalNum)
                }
            } ?: it.errorResponse?.let { response ->
                val errorMsg = response.errorMessage
                context.toast(errorMsg)
                inputContentFocus(getInputView())
            }
        }
    }

    /**
     * 获取发布评论是否被管控
     */
    private fun getCommitProhibit() {
        focusCardViewViewModel.getCommitProhibit("1").observeForever { it1 ->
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

    private fun getCommitProhibitOk(isProhibit: Boolean, prohibitStr: String) {
        if (isProhibit) {
            this.prohibitStr = prohibitStr
            binding.libCommentsIncludeInputProhibit.visibility = View.VISIBLE
        } else {
            binding.libCommentsIncludeInputProhibit.visibility = View.GONE
        }
    }

    /**
     * 判断软键盘是否弹出
     */
    private fun isSHowKeyboard(): Boolean {
        //获取当前屏幕内容的高度
        val screenHeight = activity.window.decorView.height
        //获取View可见区域的bottom
        val rect = Rect()
        //DecorView即为activity的顶级view
        activity.window.decorView.getWindowVisibleDisplayFrame(rect)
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
        val imm = context.getSystemService(AppCompatActivity.INPUT_METHOD_SERVICE) as InputMethodManager
        imm.showSoftInput(view, InputMethodManager.SHOW_IMPLICIT)
    }

    private fun modifyView(keyBoardShow: Boolean, keyBoardHeight: Int) {
        if (keyBoardShow) {
            startValueAnimator(object : ValueAnimatorListener {
                val mLayoutParams = layoutParams
                val oldHeight = height
                var newHeight = oldHeight
                override fun value(value: Float) {
                    newHeight = (oldHeight + (keyBoardHeight * value)).toInt()
                    mLayoutParams.height = newHeight
                    layoutParams = mLayoutParams
                    requestLayout()
                }
            }, 200)
//            val mLayoutParams = layoutParams
//            mLayoutParams.height = height + keyBoardHeight
//            layoutParams = mLayoutParams
        } else {
            startValueAnimator(object : ValueAnimatorListener {
                val mLayoutParams = layoutParams
                val oldHeight = height
                var newHeight = oldHeight
                override fun value(value: Float) {
                    newHeight = if (value == 1f) {
                        LayoutParams.WRAP_CONTENT
                    } else {
                        (oldHeight - (keyBoardHeight * value)).toInt()
                    }
                    mLayoutParams.height = newHeight
                    layoutParams = mLayoutParams
                    requestLayout()
                }
            }, 200)
        }

    }

    companion object {
        // 评论输入框高度
        const val COMMENT_INPUT_VIEW_HEIGHT = 60
    }

    /**
     * 0-1  3000 插值器
     */
    private fun startValueAnimator(valueAnimatorListener: ValueAnimatorListener, duration: Long = 200) {
        val valueAnimator = ValueAnimator.ofFloat(0f, 1f)
        valueAnimator.interpolator = AccelerateDecelerateInterpolator()
        valueAnimator.addUpdateListener {
            val value = valueAnimator.animatedValue as Float
            valueAnimatorListener.value(value)
        }
        valueAnimator.duration = duration
        valueAnimator.start()
    }


    interface ValueAnimatorListener {
        fun value(value: Float)
    }

}