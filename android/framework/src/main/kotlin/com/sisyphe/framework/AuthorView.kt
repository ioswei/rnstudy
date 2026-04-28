package com.sisyphe.framework

import android.content.Context
import android.graphics.BitmapFactory
import android.graphics.Color
import android.text.Spannable
import android.text.SpannableStringBuilder
import android.text.SpannedString
import android.text.TextPaint
import android.text.TextUtils
import android.text.method.LinkMovementMethod
import android.text.style.ClickableSpan
import android.util.AttributeSet
import android.util.TypedValue
import android.view.View
import android.widget.HorizontalScrollView
import android.widget.LinearLayout
import androidx.annotation.ColorInt
import androidx.core.text.buildSpannedString
import com.sisyphe.framework.view.CenterImageSpan
import com.sisyphe.framework.widget.SongTypefaceTextView
import com.sisyphe.framework.widget.fonts.enumetation.ConstantEnum
import com.sisyphe.gaea.entity.AuthorBean
import com.sisyphe.toolkit.roundPx

/**
 * 作者展示控件
 */
class AuthorView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : LinearLayout(context, attrs) {

    private var space = 6.roundPx()

    private var titleSpace = 0.roundPx()

    private var isShowTitle = true

    /**
     * 是否可以滑动
     */
    private var isScorll = true

    private var authorTitleColor = Color.parseColor("#FF7A7A7A")

    private var authorNameColor = Color.parseColor("#FF7A7A7A")

    private var linkedAuthorNameColor = Color.parseColor("#FF007BFF")

    /**
     * 设置多作者之间的间隔
     */
    fun setSpace(space: Int) {
        this.space = space
    }

    /**
     * 设置标题与作者之间的间隔
     */
    fun setTitleSpace(space: Int) {
        this.titleSpace = space
    }

    /**
     * 设置作者是否可以滑动
     */
    fun isScroll(isScrollAuthorName: Boolean) {
        this.isScorll = isScrollAuthorName
    }

    /**
     * 是否显示标题
     */
    fun isShowTitle(isShow: Boolean) {
        this.isShowTitle = isShow
    }

    fun setAuthorTitleColor(@ColorInt color: Int) {
        this.authorTitleColor = color
    }

    fun setAuthorNameColor(@ColorInt color: Int) {
        this.authorNameColor = color
    }

    fun setLinkedAuthorNameColor(@ColorInt color: Int) {
        this.linkedAuthorNameColor = color
    }

    private var setOnClickCallbackListener: (AuthorBean) -> Unit = {}

    fun setOnItemClickListener(listener: (AuthorBean) -> Unit) {
        this.setOnClickCallbackListener = listener
    }

    init {
        orientation = HORIZONTAL
    }

    fun setData(arrayList: ArrayList<AuthorBean>?) {
        if (true == arrayList?.isNotEmpty() && arrayList.any { it.authorName != "" }) {
            removeAllViews()
            /* 添加标题 */
            if (isShowTitle) {
                addView(SongTypefaceTextView(context).apply {
                    val authorType = when (arrayList[0].authorType) {
                        1 -> "作\u3000者"
                        2 -> "译\u3000者"
                        3 -> "编\u3000者"
                        4 -> "绘\u3000者"
                        5 -> "责任编辑"
                        6 -> "编\u3000著"
                        7 -> "校\u3000注"
                        8 -> "注\u3000释"
                        else -> ""
                    }
                    text = String.format("%s：", authorType)
                    setTextSize(TypedValue.COMPLEX_UNIT_DIP, 12F)
                    setSingleLine()
                    maxLines = 1
                    setTextColor(authorTitleColor)
                }, LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT).apply {
                    setMargins(0, 0, titleSpace, 0)
                })
            }

            if (isScorll) {
                addView(HorizontalScrollView(context).apply {
                    isVerticalScrollBarEnabled = false
                    isHorizontalScrollBarEnabled = false
                    addView(LinearLayout(context).apply {
                        orientation = HORIZONTAL
                        addView(LinearLayout(context).apply {
                            orientation = HORIZONTAL

                            /* 循环添加作者 */
                            arrayList.forEachIndexed { index, authorBean ->
                                val authorName = StringBuffer()
                                val nationality = authorBean.nationality
                                if (nationality.isNotEmpty()) {
                                    authorName.append("[")
                                    authorName.append(nationality)
                                    authorName.append("]")
                                }
                                authorName.append(authorBean.authorName)

                                addView(SongTypefaceTextView(context).apply {
                                    text = String.format("%s", authorName)
                                    setTypeFace(ConstantEnum.TextTypeFaceEnum.MEDIUM)
                                    setTextSize(TypedValue.COMPLEX_UNIT_DIP, 12F)
                                    setSingleLine()
                                    maxLines = 1
                                    if (authorBean.authorCode.isNotEmpty() && 0 == authorBean.authorStatus) {
                                        setTextColor(linkedAuthorNameColor)
                                        setOnClickListener {
                                            setOnClickCallbackListener.invoke(authorBean)
                                        }
                                    } else {
                                        setTextColor(authorNameColor)
                                    }
                                }, LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT).apply {
                                    if (0 != index) {
                                        setMargins(space, 0, 0, 0)
                                    }
                                })
                            }
                        })
                    })
                })
            } else {
                val allAuthorName = SpannableStringBuilder()
                arrayList.forEachIndexed { _, authorBean ->
                    val authorName = StringBuffer()
                    val nationality = authorBean.nationality
                    if (nationality.isNotEmpty()) {
                        authorName.append("[")
                        authorName.append(nationality)
                        authorName.append("]")
                    }
                    authorName.append(authorBean.authorName)
                    val span = buildSpannedString {
                        append(authorName)
                        setSpan(object : ClickableSpan() {
                            override fun updateDrawState(ds: TextPaint) {
                                super.updateDrawState(ds)
                                if (authorBean.authorCode.isNotEmpty() && 0 == authorBean.authorStatus) {
                                    ds.color = linkedAuthorNameColor
                                } else {
                                    ds.color = authorNameColor
                                }
                                ds.isUnderlineText = false
                            }

                            override fun onClick(widget: View) {
                                if (authorBean.authorCode.isNotEmpty() && 0 == authorBean.authorStatus) {
                                    setOnClickCallbackListener.invoke(authorBean)
                                }
                            }
                        }, 0, authorName.length, Spannable.SPAN_INCLUSIVE_EXCLUSIVE)
                    }
                    allAuthorName.append(span)
                    allAuthorName.append(" ")
                }
                addView(SongTypefaceTextView(context).apply {
                    text = allAuthorName
                    setTypeFace(ConstantEnum.TextTypeFaceEnum.MEDIUM)
                    setTextSize(TypedValue.COMPLEX_UNIT_DIP, 12F)
                    setSingleLine()
                    maxLines = 1
                    ellipsize = TextUtils.TruncateAt.END
                    movementMethod = LinkMovementMethod.getInstance()
                })
            }
            visibility = View.VISIBLE
        } else {
            visibility = View.GONE
        }
    }

}

fun List<AuthorBean>?.appendAuthorName(): String {
    val authorName = StringBuffer()
    if (true == this?.isNotEmpty()) {
        this.forEach {
            if (it.nationality.isNotEmpty()) {
                authorName.append("[")
                authorName.append(it.nationality)
                authorName.append("]")
            }
            authorName.append(it.authorName)
            authorName.append(" ")
        }
        val authorType = when (this[0].authorType) {
            2 -> "译"
            3 -> "编"
            4 -> "绘"
            7 -> "校注"
            8 -> "注"
            else -> ""
        }
        if (authorType.isNotEmpty()) {
            authorName.append(authorType)
        }
    }
    return authorName.toString().trim()
}

/**
 * 分两段展示，每段只展示一个，优先级如下
 * 第一段展示：作者、绘者、编者
 * 第二段展示：译者、校注、注释
 */
fun ArrayList<AuthorBean>?.appendAuthorNameTwo(): String {
    val authorName = StringBuffer()
    if (!this?.filter { it.authorType == 1 }.isNullOrEmpty()) {
        this?.filter { it.authorType == 1 }?.forEach {
            authorName.append(getAuthorString(it))
            authorName.append(" ")
        }
    } else if (!this?.filter { it.authorType == 4 }.isNullOrEmpty()) {
        this?.filter { it.authorType == 4 }?.forEach {
            authorName.append(getAuthorString(it))
            authorName.append(" ")
        }
        authorName.append("绘")
    } else if (!this?.filter { it.authorType == 3 }.isNullOrEmpty()) {
        this?.filter { it.authorType == 3 }?.forEach {
            authorName.append(getAuthorString(it))
            authorName.append(" ")
        }
        authorName.append("编")
    }

    if (!this?.filter { it.authorType == 2 }.isNullOrEmpty()) {
        authorName.append(" |  ")
        this?.filter { it.authorType == 2 }?.forEach {
            authorName.append(getAuthorString(it))
            authorName.append(" ")
        }
        authorName.append("译")
    } else if (!this?.filter { it.authorType == 7 }.isNullOrEmpty()) {
        authorName.append(" |  ")
        this?.filter { it.authorType == 7 }?.forEach {
            authorName.append(getAuthorString(it))
            authorName.append(" ")
        }
        authorName.append("校注")
    } else if (!this?.filter { it.authorType == 8 }.isNullOrEmpty()) {
        authorName.append(" |  ")
        this?.filter { it.authorType == 8 }?.forEach {
            authorName.append(getAuthorString(it))
            authorName.append(" ")
        }
        authorName.append("注")
    }
    return authorName.toString().trim()
}

private fun getAuthorString(authorBean: AuthorBean): StringBuffer {
    val authorName = StringBuffer()
    if (authorBean.nationality.isNotEmpty()) {
        authorName.append("[")
        authorName.append(authorBean.nationality)
        authorName.append("]")
    }
    authorName.append(authorBean.authorName)
    return authorName
}

/**
 * 分享海报的作者拼接
 * 没1种类型的作者只展示一个人的名字
 * 作者：“著"
 */
fun ArrayList<AuthorBean>?.appendShareAuthorName(context: Context): SpannedString {
    var authorName = SpannedString("")
    if (true == this?.isNotEmpty()) {
        authorName = buildSpannedString {
            append(this@appendShareAuthorName.appendAuthor(context, 1))
            append(this@appendShareAuthorName.appendAuthor(context, 2))
            append(this@appendShareAuthorName.appendAuthor(context, 3))
            append(this@appendShareAuthorName.appendAuthor(context, 4))
            append(this@appendShareAuthorName.appendAuthor(context, 7))
            append(this@appendShareAuthorName.appendAuthor(context, 8))
        }
    }
    return authorName
}


/**
 * 拼接作者，每一种类型的作者只展示一个人的名字
 */
private fun ArrayList<AuthorBean>.appendAuthor(context: Context, type: Int): SpannedString {
    var authorName = SpannedString("")
    val curAuthors = this.filter { it.authorType == type }
    if (curAuthors.isNotEmpty()) {
        authorName = buildSpannedString {
            if (type != 1) {
                append(
                    " ",
                    CenterImageSpan(
                        context,
                        BitmapFactory.decodeResource(
                            context.resources,
                            R.drawable.lib_framework_ic_divide_gray_ugc,
                            BitmapFactory.Options()
                        )
                    ),
                    Spannable.SPAN_INCLUSIVE_EXCLUSIVE
                )
            }
            curAuthors[0].apply {
                if (nationality.isNotEmpty()) {
                    append("[")
                    append(nationality)
                    append("]")
                }
                append(this.authorName)
                if (curAuthors.size > 1) {
                    append("等")
                }
                append(" ")
                val authorType = when (type) {
                    1 -> "著"
                    2 -> "译"
                    3 -> "编"
                    4 -> "绘"
                    7 -> "校注"
                    8 -> "注"
                    else -> ""
                }
                append(authorType)
            }
        }
    }
    return authorName
}