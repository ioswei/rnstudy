package com.sisyphe.login.widget

import android.content.Context
import android.text.Editable
import android.text.TextWatcher
import android.util.AttributeSet
import androidx.appcompat.widget.AppCompatEditText
import com.troy.Trojan

/**
 * 电话号码格式化
 * +86格式或者其他
 */
class PhoneNumberEditText(context: Context, attrs: AttributeSet) : AppCompatEditText(context, attrs) {

    private var textWatcher: TextWatcher? = null
    private var lastText = ""
    private var isChinaNum = true
    private val trojan by lazy { Trojan.getFactory(this::class.java) }

    init {
        textWatcher = object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence, start: Int, count: Int, after: Int) {
                lastText = s.toString()
            }

            override fun onTextChanged(s: CharSequence, start: Int, before: Int, count: Int) {
                if (!isChinaNum || s.isEmpty()) {
                    return
                }

                // 去掉所有的空格，防止重新格式化
                val nonSpaceStr = s.toString().replace(" ", "")

                // 如果超过 11 位，则回滚到上一个状态
                if (nonSpaceStr.length > 11) {
                    setTextSafely(lastText)
                    setSelectionSafely(lastText.length)
                    return
                }

                val sb = StringBuilder()
                for (i in nonSpaceStr.indices) {
                    sb.append(nonSpaceStr[i])
                    if ((i == 2 || i == 6) && i < nonSpaceStr.length - 1) {
                        sb.append(' ')
                    }
                }

                val formattedText = sb.toString()

                // 只在格式化的内容和当前内容不同时才进行更新，避免递归调用
                if (formattedText != s.toString()) {
                    post {
                        setTextSafely(formattedText)
                        val newIndex = calculateCursorPosition(start, before, formattedText)
                        setSelectionSafely(newIndex)
                    }
                }
            }

            override fun afterTextChanged(s: Editable) {}
        }

        this.addTextChangedListener(textWatcher)
    }

    /**
     * 设置是否是中国手机号码
     */
    fun setIsChinaPhoneType(isChinaNum: Boolean) {
        this.isChinaNum = isChinaNum
    }

    /**
     * 计算新的光标位置，确保光标不越界
     */
    private fun calculateCursorPosition(start: Int, before: Int, formattedText: String): Int {
        var index = start + 1
        if (start < formattedText.length && formattedText[start] == ' ') {
            if (before == 0) index++ else index--
        } else if (before == 1) {
            index--
        }
        // 边界保护，防止光标越界
        return index.coerceIn(0, formattedText.length)
    }

    /**
     * 安全设置 setText，避免循环调用 onTextChanged
     */
    private fun setTextSafely(text: String) {
        try {
            if (text != this.text.toString()) {
                setText(text)
            }
        } catch (e: Exception) {
            trojan.exception(e) // 记录异常
        }
    }

    /**
     * 安全设置 setSelection，确保索引在有效范围内
     */
    private fun setSelectionSafely(index: Int) {
        try {
            val safeIndex = index.coerceIn(0, text?.length ?: 0)
            setSelection(safeIndex)
        } catch (e: Exception) {
            trojan.exception(e) // 记录异常
        }
    }
}