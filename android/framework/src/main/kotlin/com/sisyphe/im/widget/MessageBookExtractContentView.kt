package com.sisyphe.im.widget

import android.content.Context
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.text.Spannable
import android.text.SpannableStringBuilder
import android.text.Spanned
import android.text.style.ForegroundColorSpan
import android.text.style.StyleSpan
import android.util.AttributeSet
import android.widget.TextView
import androidx.appcompat.widget.AppCompatTextView


/**
 * 我的书评-书评内容控件
 */
class MessageBookExtractContentView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : AppCompatTextView(context, attrs) {

    private var contentStr: String = ""
    private var contentMaxLine: Int = maxLines
    private var headBoldNum: Int = 0

    /**
     * @param content 内容
     * @param contentMaxLine 最大行数
     * @param headBoldNum 开始加粗文字个数
     */
    fun setContent(content: String, contentMaxLine: Int, headBoldNum: Int = 0) {
        this.contentStr = content
        this.contentMaxLine = contentMaxLine
        this.headBoldNum = if (content.length >= headBoldNum) headBoldNum else content.length
        post {
            if (measuredWidth > 0) {
                val newText: CharSequence = autoSplitText(this)
                if (newText.isNotEmpty()) {
                    text = newText
                }
            }
        }
    }

    private fun autoSplitText(tv: TextView): CharSequence {
        val rawText = contentStr //原始文本
        val tvPaint: Paint = tv.paint //paint，包含字体等信息
        val tvWidth = measuredWidth - paddingLeft - paddingRight //控件可用宽度
        val lastLineContentWidth = tvWidth - tvPaint.measureText("... 全部")
        val lastLineContentWidthTwo = tvWidth - tvPaint.measureText(" 全部")

        var contentLineNum = 0

        //将原始文本按行拆分
        val rawTextLines = rawText.replace("\r".toRegex(), "").split("\n").toTypedArray()
        val sbNewText = SpannableStringBuilder()
        for (rawTextLine in rawTextLines) {
            //如果整行宽度超过控件可用宽度，则按字符测量，在超过可用宽度的前一个字符处手动换行
            var lineWidth = 0f
            if (tvPaint.measureText(rawTextLine) <= tvWidth
                    && ((contentLineNum + 1 == contentMaxLine) && tvPaint.measureText(rawTextLine) <= lastLineContentWidth)
            ) {
                //如果整行宽度在控件可用宽度之内，就不处理了
                sbNewText.append(rawTextLine)
                lineWidth = tvPaint.measureText(rawTextLine)
            } else {
                run {
                    var cnt = 0
                    while (cnt != rawTextLine.length) {
                        val ch = rawTextLine[cnt]
                        val nowCharWidth = if (getIsEmoji(ch)) {
                            textSize * 0.62f
                        } else {
                            tvPaint.measureText(ch.toString())
                        }
                        lineWidth += nowCharWidth
                        lineWidth += (letterSpacing * textSize * 1.02f)
                        val nowWidth = (if (contentLineNum == (contentMaxLine - 1)) {
                            lastLineContentWidth
                        } else {
                            tvWidth
                        }).toFloat()
                        if (lineWidth <= nowWidth) {
                            sbNewText.append(ch)
                        } else {
                            lineWidth = 0f
                            --cnt
                            contentLineNum += 1
                            if (contentLineNum == contentMaxLine) {
                                sbNewText.append("...")
                                sbNewText.append(" 全部", ForegroundColorSpan(Color.parseColor("#D7A462")), Spannable.SPAN_INCLUSIVE_EXCLUSIVE)
                                sbNewText.setSpan(StyleSpan(Typeface.BOLD), 0, headBoldNum, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
                                return sbNewText
                            }
                            sbNewText.append("\n")
                        }
                        ++cnt
                    }
                }
            }
            contentLineNum += 1
            if (contentLineNum == contentMaxLine) {
                var hasNextSpace = true
                while (hasNextSpace) {
                    val ch = " "
                    lineWidth += tvPaint.measureText(ch)
                    if (lineWidth <= lastLineContentWidthTwo) {
                        sbNewText.append(ch)
                    } else {
                        hasNextSpace = false
                        lineWidth = 0f
                        contentLineNum += 1
                        sbNewText.append(" 全部", ForegroundColorSpan(Color.parseColor("#D7A462")), Spannable.SPAN_INCLUSIVE_EXCLUSIVE)
                        sbNewText.setSpan(StyleSpan(Typeface.BOLD), 0, headBoldNum, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
                        return sbNewText
                    }
                }
            }
            sbNewText.append("\n")
        }
        //把结尾多余的\n去掉
        if (sbNewText.endsWith("\n")) {
            sbNewText.delete(sbNewText.length - 1, sbNewText.length)
        }
        sbNewText.setSpan(StyleSpan(Typeface.BOLD), 0, headBoldNum, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
        return sbNewText
    }

    /**
     * 判断Emoji
     */
    private fun getIsEmoji(codePoint: Char): Boolean {
        return !(codePoint.code == 0x0 || codePoint.code == 0x9 || codePoint.code == 0xA
                || codePoint.code == 0xD
                || codePoint.code in 0x20..0x29
                || codePoint.code in 0x2A..0x3A
                || codePoint.code in 0x40..0xA8
                || codePoint.code in 0xAF..0x203B
                || codePoint.code in 0x203D..0x2048
                || codePoint.code in 0x2050..0x20e2
                || codePoint.code in 0x20e4..0x2100
                || codePoint.code in 0x21AF..0x2300
                || codePoint.code in 0x23FF..0X24C1
                || codePoint.code in 0X24C3..0x2500
                || codePoint.code in 0x2800..0x2933
                || codePoint.code in 0x2936..0x2AFF
                || codePoint.code in 0x2C00..0x3029
                || codePoint.code in 0x3031..0x303C
                || codePoint.code in 0x303E..0x3296
                || codePoint.code in 0x32A0..0xD7FF
                || codePoint.code in 0xE000..0xFE0E
                || codePoint.code in 0xFE10..0xFFFD
                || codePoint.code in 0x10000..0x10FFFF)
    }

}