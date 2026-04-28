package com.sisyphe.login.widget

import android.content.Context
import android.view.KeyEvent
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputConnection
import android.view.inputmethod.InputConnectionWrapper
import androidx.appcompat.widget.AppCompatEditText
import com.troy.Trojan

class SmsEditText(context: Context) : AppCompatEditText(context) {

    private val trojan by lazy { Trojan.getFactory(this::class.java) }

    /**
     * 输入内容数量
     * */
    private var inputCount = 0

    /**
     * 允许输入复制的最大值
     * */
    private var inputMax = 6

    /**
     * 监听输入内容
     * */
    private var mInputContentListener: InputContentListener? = null

    /**
     * 输入法
     */
    override fun onCreateInputConnection(outAttrs: EditorInfo): InputConnection {
        return SmsInputConnection(super.onCreateInputConnection(outAttrs), false)
    }

    fun setInputContentListener(inputContentListener: InputContentListener?) {
        mInputContentListener = inputContentListener
    }


    inner class SmsInputConnection(target: InputConnection?, mutable: Boolean) : InputConnectionWrapper(target, mutable), InputConnection {
        /**
         * 对输入的内容进行拦截
         */
        override fun commitText(text: CharSequence, newCursorPosition: Int): Boolean {
            val append = text.toString()
            tips(append)
            trojan.debug("inputCount:$inputCount append:$append")
            if (mInputContentListener != null) {
                mInputContentListener?.onInputContent(append, inputCount)
            }
            return super<InputConnectionWrapper>.commitText(text, newCursorPosition)
        }

        private fun tips(append: String) {
            inputCount = 0
            val text: String = text.toString()
            for (element in text) {
                val charVal = element.toString()
                val regex = Regex("[\u4e00-\u9fa5]+")
                inputCount += if (charVal.matches(regex)) {
                    2
                } else {
                    1
                }
            }
            for (element in append) {
                val charVal = element.toString()
                val regex = Regex("[\u4e00-\u9fa5]+")
                inputCount += if (charVal.matches(regex)) {
                    2
                } else {
                    1
                }
            }
        }

        override fun sendKeyEvent(event: KeyEvent): Boolean {
            return super.sendKeyEvent(event)
        }

        override fun setSelection(start: Int, end: Int): Boolean {
            return super.setSelection(start, end)
        }
    }

    interface InputContentListener {
        fun onInputContent(content: String?, count: Int)
    }
}