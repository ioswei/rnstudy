package com.sisyphe.comments.view

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.text.*
import android.text.style.AlignmentSpan
import android.text.style.ClickableSpan
import android.text.style.StyleSpan
import android.util.AttributeSet
import android.view.View
import android.view.animation.Animation
import android.view.animation.Transformation
import androidx.annotation.ColorInt
import androidx.appcompat.widget.AppCompatTextView
import androidx.core.content.ContextCompat
import com.sisyphe.framework.R
import com.sisyphe.toolkit.roundPx

/**
 * 评论组件(展开,收起,一级,二级,三级评论)
 */
class CommentTextView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0
) : AppCompatTextView(context, attrs, defStyleAttr) {
    @Volatile
    var animating = false
    var isClosed = false
    private var mMaxLines = DEFAULT_MAX_LINE

    companion object {
        const val ELLIPSIS_STRING = '\u2026'.toString()
        private const val DEFAULT_MAX_LINE = 5
        private const val DEFAULT_OPEN_SUFFIX = "展开"


        private const val DEFAULT_CLOSE_SUFFIX = "收起"
        private const val DEFAULT_SPACE_SUFFIX = '\t'.toString()
        private const val DEFAULT_USER_WRITE_OFF_SUFFIX = "用户注销"
    }

    private var mOpenSpannableStr: SpannableStringBuilder = SpannableStringBuilder()
    private var mCloseSpannableStr: SpannableStringBuilder = SpannableStringBuilder()
    private var hasAnimation = false
    private var mOpenAnim: Animation? = null
    private var mCloseAnim: Animation? = null
    private var mOpenHeight = 0
    private var mCLoseHeight = 0
    private var mExpandable = false
    private var mClickHandled = false
    private var mCloseInNewLine = false
    private var mOpenSuffixSpan: SpannableString? = null
    private var mCloseSuffixSpan: SpannableString? = null
    private var mOpenSuffixStr = DEFAULT_OPEN_SUFFIX
    private var mOpenSuffixStyle = StyleSpan(Typeface.NORMAL)
    private var mCloseSuffixStr = DEFAULT_CLOSE_SUFFIX
    private var mSuffixColor = 0
    private var mUserColor = 0
    private var mOnClickListener: OnClickSpanListener? = null
    private var mOpenCloseCallback: OpenAndCloseCallback? = null
    private var mOnSuffixAddListener: OnSuffixAddListener? = null

    // 防止在换行后面加入空格无效的处理办法
    private var times = 0

    init {
        initialize()
    }

    /**
     * 初始化
     */
    private fun initialize() {
        // 禁止点击ClickSpan出现背景色
        highlightColor = Color.TRANSPARENT
        mSuffixColor = Color.parseColor("#D7A462")
        mUserColor = Color.parseColor("#048726")
        movementMethod = OverLinkMovementMethod.instance
        includeFontPadding = false
        updateOpenSuffixSpan()
        updateCloseSuffixSpan()
    }

    override fun hasOverlappingRendering(): Boolean {
        return false
    }

    fun setContentStr(originalText: CharSequence, fromUser: String = "", toUser: String = "") {
        post {
            mExpandable = false
            val maxLines = mMaxLines
            val originTextSpan = assembleHeaderSpan(originalText, fromUser, toUser)
            mOpenSpannableStr = assembleHeaderSpan(originalText, fromUser, toUser)
            if (maxLines != -1) {
                val layout: Layout = createStaticLayout(originTextSpan)
                mExpandable = layout.lineCount > maxLines
                if (mExpandable) {
                    mOnSuffixAddListener?.needSuffix(true)
                    //拼接展开内容
                    appendExpandTail(originTextSpan)
                    //计算原文截取位置
                    val endPos = layout.getLineEnd(maxLines - 1)
                    mCloseSpannableStr = if (originTextSpan.length <= endPos) {
                        assembleHeaderSpan(originalText, fromUser, toUser)
                    } else {
                        assembleHeaderSpan(originalText, fromUser, toUser).delete(endPos, originTextSpan.length)
                    }
                    var tempText = SpannableStringBuilder(mCloseSpannableStr).append(ELLIPSIS_STRING)
                    if (mOpenSuffixSpan != null) {
                        tempText.append(mOpenSuffixSpan)
                    }
                    //循环判断，添加展开后缀后的内容是否超过最大行,超过就一个字符一个字符的减
                    var tempLayout: Layout = createStaticLayout(tempText)
                    while (tempLayout.lineCount > maxLines) {
                        val lastSpace = mCloseSpannableStr.length - 1
                        if (lastSpace == -1) {
                            break
                        }
                        mCloseSpannableStr = if (originTextSpan.length <= lastSpace) {
                            assembleHeaderSpan(originalText, fromUser, toUser)
                        } else {
                            assembleHeaderSpan(originalText, fromUser, toUser).delete(lastSpace, originTextSpan.length)
                        }
                        tempText = SpannableStringBuilder(mCloseSpannableStr).append(ELLIPSIS_STRING)
                        if (mOpenSuffixSpan != null) {
                            tempText.append(mOpenSuffixSpan)
                        }
                        tempLayout = createStaticLayout(tempText)
                    }
                    // 展开按钮固定居右(利用空格填冲)
                    mCloseSpannableStr.append(ELLIPSIS_STRING) // 省略文字跟在内容后面
                    while (tempLayout.lineCount <= maxLines) {
                        mCloseSpannableStr.append(DEFAULT_SPACE_SUFFIX)
                        tempText = SpannableStringBuilder(mCloseSpannableStr)
                        if (mOpenSuffixSpan != null) {
                            tempText.append(mOpenSuffixSpan)
                        }
                        tempLayout = createStaticLayout(tempText)
                    }
                    if (tempLayout.lineCount > maxLines && mCloseSpannableStr.length > 1) {
                        mCloseSpannableStr.delete(mCloseSpannableStr.length - 1, mCloseSpannableStr.length)
                    }

                    //计算收起的文本高度
                    mCLoseHeight = tempLayout.height + paddingTop + paddingBottom
                    if (mOpenSuffixSpan != null) {
                        mCloseSpannableStr.append(mOpenSuffixSpan)
                    }
                } else {
                    mOnSuffixAddListener?.needSuffix(false)
                }
            }
//            findUserWriteOff(mCloseSpannableStr)
//            findUserWriteOff(mOpenSpannableStr)
            isClosed = mExpandable
            text = if (mExpandable) {
                mCloseSpannableStr
            } else {
                mOpenSpannableStr
            }
            //设置监听
            super.setOnClickListener {
                if (mClickHandled) {
                    mClickHandled = false
                } else {
                    mOnClickListener?.onClickContent()
                }
            }
        }
    }

    /**
     * 处理展开文字
     */
    private fun appendExpandTail(originTextSpan: SpannableStringBuilder) {
        if (mCloseInNewLine) {
            mOpenSpannableStr.append("\n")
        }
        val tempSpan = SpannableStringBuilder(originTextSpan.toString()).append(mCloseSuffixSpan)
        // 收起按钮固定居右(利用空格填冲)
        var tempLayout: Layout = createStaticLayout(tempSpan)
        val lineCount = tempLayout.lineCount
        var tempText2: SpannableStringBuilder?
        times = 0
        while (tempLayout.lineCount <= lineCount && times < 50) {
            times++
            mOpenSpannableStr.append(DEFAULT_SPACE_SUFFIX)
            tempText2 = SpannableStringBuilder(mOpenSpannableStr).append(mCloseSuffixSpan)
            tempLayout = createStaticLayout(tempText2)
        }
        if (tempLayout.lineCount > lineCount && mOpenSpannableStr.length > 1) {
            mOpenSpannableStr.delete(mOpenSpannableStr.length - 1, mOpenSpannableStr.length)
        }
        if (mCloseSuffixSpan != null) {
            mOpenSpannableStr.append(mCloseSuffixSpan)
        }
    }

    /**
     * 内容头部拼接用户回复用户
     * @param charSequence 内容
     */
    private fun assembleHeaderSpan(charSequence: CharSequence, fromUser: String = "", toUser: String = ""): SpannableStringBuilder {
        val spannableStringBuilder = SpannableStringBuilder()
        if (fromUser.isNotEmpty()) {
            spannableStringBuilder.append(fromUser).append(" 回复 ")
            val clickableSpan: ClickableSpan = object : ClickableSpan() {
                override fun updateDrawState(ds: TextPaint) {
                    super.updateDrawState(ds)
                    ds.color = mUserColor //设置颜色
                    ds.isUnderlineText = false //去掉下划线
                }

                override fun onClick(widget: View) {
                    mClickHandled = true
                    mOnClickListener?.onClickUser(fromUser)
                }
            }
            spannableStringBuilder.setSpan(clickableSpan, 0, fromUser.length, Spannable.SPAN_EXCLUSIVE_INCLUSIVE)
        }
        if (toUser.isNotEmpty()) {
            val startIndex = spannableStringBuilder.length
            spannableStringBuilder.append(toUser).append(":").append(DEFAULT_SPACE_SUFFIX)
            val clickableSpan: ClickableSpan = object : ClickableSpan() {
                override fun updateDrawState(ds: TextPaint) {
                    super.updateDrawState(ds)
                    ds.color = mUserColor //设置颜色
                    ds.isUnderlineText = false //去掉下划线
                }

                override fun onClick(widget: View) {
                    mClickHandled = true
                    mOnClickListener?.onClickUser(toUser)
                }
            }
            spannableStringBuilder.setSpan(clickableSpan, startIndex, startIndex + toUser.length + 1, Spannable.SPAN_EXCLUSIVE_INCLUSIVE)
        }
        spannableStringBuilder.append(charSequence)
        return spannableStringBuilder
    }

    private fun switchOpenClose() {
        if (mExpandable) {
            isClosed = !isClosed
            if (isClosed) {
                close()
            } else {
                open()
            }
        }
    }

    /**
     * 展开
     */
    private fun open() {
        if (hasAnimation) {
            val layout = createStaticLayout(mOpenSpannableStr)
            mOpenHeight = layout.height + paddingTop + paddingBottom
            executeOpenAnim()
        } else {
            super@CommentTextView.setMaxLines(Int.MAX_VALUE)
            text = mOpenSpannableStr
            if (mOpenCloseCallback != null) {
                mOpenCloseCallback!!.onOpen()
            }
        }
    }

    /**
     * 收起
     */
    private fun close() {
        if (hasAnimation) {
            executeCloseAnim()
        } else {
            super@CommentTextView.setMaxLines(mMaxLines)
            text = mCloseSpannableStr
            if (mOpenCloseCallback != null) {
                mOpenCloseCallback!!.onClose()
            }
        }
    }

    /**
     * 执行展开动画
     */
    private fun executeOpenAnim() {
        //创建展开动画
        if (mOpenAnim == null) {
            mOpenAnim = ExpandCollapseAnimation(this, mCLoseHeight, mOpenHeight)
            mOpenAnim?.fillAfter = true
            mOpenAnim?.setAnimationListener(object : Animation.AnimationListener {
                override fun onAnimationStart(animation: Animation) {
                    super@CommentTextView.setMaxLines(Int.MAX_VALUE)
                    text = mOpenSpannableStr
                }

                override fun onAnimationEnd(animation: Animation) {
                    //  动画结束后textview设置展开的状态
                    layoutParams.height = mOpenHeight
                    requestLayout()
                    animating = false
                }

                override fun onAnimationRepeat(animation: Animation) {}
            })
        }
        if (animating) {
            return
        }
        animating = true
        clearAnimation()
        //  执行动画
        startAnimation(mOpenAnim)
    }

    /**
     * 执行收起动画
     */
    private fun executeCloseAnim() {
        //创建收起动画
        if (mCloseAnim == null) {
            mCloseAnim = ExpandCollapseAnimation(this, mOpenHeight, mCLoseHeight)
            mCloseAnim?.fillAfter = true
            mCloseAnim?.setAnimationListener(object : Animation.AnimationListener {
                override fun onAnimationStart(animation: Animation) {}
                override fun onAnimationEnd(animation: Animation) {
                    animating = false
                    super@CommentTextView.setMaxLines(mMaxLines)
                    text = mCloseSpannableStr
                    layoutParams.height = mCLoseHeight
                    requestLayout()
                }

                override fun onAnimationRepeat(animation: Animation) {}
            })
        }
        if (animating) {
            return
        }
        animating = true
        clearAnimation()
        //  执行动画
        startAnimation(mCloseAnim)
    }

    private var builder: StaticLayout.Builder? = null

    /**
     * 获取文本layout,用于计算当前文本的宽高行数等
     */
    private fun createStaticLayout(spannable: SpannableStringBuilder?): StaticLayout {
        val contentWidth = measuredWidth - paddingLeft - paddingRight
        builder = StaticLayout.Builder.obtain(spannable!!, 0, spannable.length, paint, contentWidth)
        builder!!.setAlignment(Layout.Alignment.ALIGN_NORMAL)
        builder!!.setIncludePad(includeFontPadding)
        builder!!.setLineSpacing(lineSpacingExtra, lineSpacingMultiplier)
        return builder!!.build()
    }

    /**
     * 更新展开后缀Spannable
     */
    private fun updateOpenSuffixSpan() {
        if (TextUtils.isEmpty(mOpenSuffixStr)) {
            mOpenSuffixSpan = null
            return
        }
        mOpenSuffixSpan = SpannableString(mOpenSuffixStr)
        mOpenSuffixSpan?.setSpan(mOpenSuffixStyle, 0, mOpenSuffixStr.length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
        mOpenSuffixSpan?.setSpan(object : ClickableSpan() {
            override fun onClick(widget: View) {
                mClickHandled = true

                if (mOnClickListener?.onClickExpandAndColl(true) == true) {
                    switchOpenClose()
                }
            }

            override fun updateDrawState(ds: TextPaint) {
                super.updateDrawState(ds)
                ds.color = mSuffixColor
                ds.isUnderlineText = false
            }
        }, 0, mOpenSuffixStr.length, Spanned.SPAN_EXCLUSIVE_INCLUSIVE)
    }

    /**
     * 更新收起后缀Spannable
     */
    private fun updateCloseSuffixSpan() {
        if (TextUtils.isEmpty(mCloseSuffixStr)) {
            mCloseSuffixSpan = null
            return
        }
        mCloseSuffixSpan = SpannableString(mCloseSuffixStr)
        mCloseSuffixSpan?.setSpan(StyleSpan(Typeface.NORMAL), 0, mCloseSuffixStr.length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
        if (mCloseInNewLine) {
            val alignmentSpan: AlignmentSpan = AlignmentSpan.Standard(Layout.Alignment.ALIGN_OPPOSITE)
            mCloseSuffixSpan?.setSpan(alignmentSpan, 0, 1, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
        }
        mCloseSuffixSpan?.setSpan(object : ClickableSpan() {
            override fun onClick(widget: View) {
                mClickHandled = true
                if (mOnClickListener?.onClickExpandAndColl(false) == true) switchOpenClose()
            }

            override fun updateDrawState(ds: TextPaint) {
                super.updateDrawState(ds)
                ds.color = mSuffixColor
                ds.isUnderlineText = false
            }
        }, 0, mCloseSuffixStr.length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
    }

    override fun setMaxLines(maxLines: Int) {
        mMaxLines = maxLines
        super.setMaxLines(maxLines)
    }

    /**
     * 设置是否有动画
     *
     * @param hasAnimation
     */
    fun setHasAnimation(hasAnimation: Boolean) {
        this.hasAnimation = hasAnimation
    }

    /**
     * 设置后缀文本颜色
     * @param openSuffixColor
     */
    fun setSuffixColor(@ColorInt openSuffixColor: Int) {
        mSuffixColor = openSuffixColor
        updateOpenSuffixSpan()
    }

    /**
     * 设置用户名称文本颜色
     * @param mSuffixColor
     */
    fun setUserColor(@ColorInt mSuffixColor: Int) {
        mUserColor = mSuffixColor
        updateCloseSuffixSpan()
    }

    /**
     * 设置展开后缀text
     *
     * @param openSuffix
     */
    fun setOpenSuffix(openSuffix: String) {
        mOpenSuffixStr = openSuffix
        updateOpenSuffixSpan()
    }

    /**
     * 设置展开后缀text是否加粗
     *
     * @param typeFace Typeface.BOLD：加粗
     */
    fun setOpenSuffixStyle(typeFace: Int = Typeface.NORMAL) {
        mOpenSuffixStyle = StyleSpan(typeFace)
        updateOpenSuffixSpan()
    }

    /**
     * 设置收起后缀text
     * @param closeSuffix
     */
    fun setCloseSuffix(closeSuffix: String) {
        mCloseSuffixStr = closeSuffix
        updateCloseSuffixSpan()
    }

    /**
     * 收起后缀是否另起一行
     * @param closeInNewLine
     */
    fun setCloseInNewLine(closeInNewLine: Boolean) {
        mCloseInNewLine = closeInNewLine
        updateCloseSuffixSpan()
    }

    fun setOnClickSpanListener(onClickListener: OnClickSpanListener?) {
        mOnClickListener = onClickListener
    }

    fun setOpenAndCloseCallback(callback: OpenAndCloseCallback?) {
        mOpenCloseCallback = callback
    }

    interface OpenAndCloseCallback {
        fun onOpen()
        fun onClose()
    }

    internal class ExpandCollapseAnimation(//动画执行view
        private val mTargetView: View, //动画执行的开始高度
        private val mStartHeight: Int, //动画结束后的高度
        private val mEndHeight: Int
    ) : Animation() {
        override fun applyTransformation(interpolatedTime: Float, t: Transformation) {
            mTargetView.scrollY = 0
            //计算出每次应该显示的高度,改变执行view的高度，实现动画
            mTargetView.layoutParams.height = ((mEndHeight - mStartHeight) * interpolatedTime + mStartHeight).toInt()
            mTargetView.requestLayout()
        }

        init {
            duration = 400
        }
    }

    interface OnClickSpanListener {
        /**
         * 点击内容
         */
        fun onClickContent()

        /**
         * 点击用户
         */
        fun onClickUser(user: String)

        /**
         * 点击展开收起
         * @param isExpand true:执行展开 false: 执行收起
         * @return 是否执行展开收起
         */
        fun onClickExpandAndColl(isExpand: Boolean): Boolean
    }

    interface OnSuffixAddListener {
        /**
         * 点击内容
         */
        fun needSuffix(hasSuffix: Boolean)

    }


    /**
     * 是否触发了展开显示
     */
    fun setSuffixAddListener(onSuffixAddListener: OnSuffixAddListener) {
        mOnSuffixAddListener = onSuffixAddListener
    }


}