package com.sisyphe.market.activity.view

import android.content.Context
import android.content.res.Resources
import android.text.Editable
import android.text.TextWatcher
import android.util.AttributeSet
import android.util.TypedValue
import android.view.KeyEvent
import android.view.LayoutInflater
import android.view.View
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.widget.TextView
import androidx.constraintlayout.widget.ConstraintLayout
import com.sisyphe.framework.InputMethodTool
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.databinding.LibFrameworkLayoutThemeSearchBookBinding
import com.sisyphe.toolkit.toast
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.MainScope
import kotlin.math.roundToInt

/**
 * 新版主题找书顶部搜索
 */
class ThemeSearchBookSearchTitleXView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs), CoroutineScope by MainScope() {

    private var clickBlock: ((Int, String) -> Unit)? = null
    private var focusBlock: ((Boolean, String) -> Unit)? = null
    private var binding = LibFrameworkLayoutThemeSearchBookBinding.inflate(LayoutInflater.from(context), this, true)
    private var hotSearchStr: String = ""

    init {
        binding.libFrameworkEtTitleXContent.apply {
            setOnFocusChangeListener { _, b ->
                if (b && text.toString().trim().isNotEmpty()) {
                    binding.libFrameworkIvTitleXClear.visibility = VISIBLE
                } else {
                    binding.libFrameworkIvTitleXClear.visibility = GONE
                }
                focusBlock?.invoke(b, binding.libFrameworkEtTitleXContent.text.toString().trim())
            }

            addTextChangedListener(object : TextWatcher {
                override fun afterTextChanged(s: Editable?) {
                    clickBlock?.invoke(INPUT_CONTENT, s.toString().trim())
                    if (isFocusable && s.toString().trim().isNotEmpty()) {
                        binding.libFrameworkIvTitleXClear.visibility = VISIBLE
                    } else {
                        binding.libFrameworkIvTitleXClear.visibility = GONE
                    }
                }

                override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            })

            setOnEditorActionListener { _: TextView?, actionId: Int, _: KeyEvent? ->
                if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                    var contentStr = binding.libFrameworkEtTitleXContent.text.toString().trim { it <= ' ' }
                    if (contentStr.isEmpty()) {
                        contentStr = hotSearchStr.trim()
                    }
                    if (contentStr.isEmpty()) {
                        context.toast("关键字不能为空")
                    } else {
                        //关闭软键盘
                        InputMethodTool.hideSoftInput(context, binding.libFrameworkEtTitleXContent)
                        binding.libFrameworkEtTitleXContent.clearFocus()
                        clickBlock?.invoke(CLICK_SEARCH, contentStr)
                    }
                    true
                } else
                    false
            }
        }

        binding.libFrameworkIvTitleXRight.setRepeatClickListener {
            val contentStr = binding.libFrameworkEtTitleXContent.text.toString().trim { it <= ' ' }
            if (contentStr.isEmpty()) {
                clickBlock?.invoke(CLICK_BACK, "right")
            } else {
                clickBlock?.invoke(CLICK_SEARCH, contentStr)
            }
        }
        binding.libFrameworkIvTitleXClear.setRepeatClickListener {
            binding.libFrameworkEtTitleXContent.setText("")
            binding.libFrameworkIvTitleXClear.visibility = View.GONE
        }
        binding.libFrameworkEtTitleXContentView.setRepeatClickListener {
            clickBlock?.invoke(CLICK_CONTENT, "")
        }
        setBackState()
    }

    private fun showKeyboard() {
        binding.libFrameworkEtTitleXContent.post {
            binding.libFrameworkEtTitleXContent.apply {
                isFocusable = true
                isFocusableInTouchMode = true
                requestFocus()
                showIME()
            }
        }
    }

    fun hideKeyboard() {
        binding.root.apply {
            isFocusable = true
            isFocusableInTouchMode = true
        }
        binding.libFrameworkEtTitleXContent.apply {
            binding.libFrameworkIvTitleXClear.visibility = GONE
            clearFocus()
            hideIME()
        }
    }


    fun setSearchText(text: String) {
        binding.libFrameworkIvTitleXRight.text = text
    }

    private fun hideIME() {
        val imeManager = context.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
        // 强制隐藏键盘
        imeManager.hideSoftInputFromWindow(binding.libFrameworkEtTitleXContent.windowToken, 0)
    }

    private fun showIME() {
        val imeManager = context.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
        imeManager.toggleSoftInput(0, InputMethodManager.SHOW_IMPLICIT)
    }

    /**
     * 设置回调监听
     */
    fun setClickBlock(clickBlock: ((Int, String) -> Unit)) {
        this.clickBlock = clickBlock
    }


    /**
     * 设置搜索内容
     *
     * @param contentStr 搜索内容
     * @param isShowKeyBoard 是否显示软键盘
     */
    fun setContentStr(contentStr: String, isShowKeyBoard: Boolean? = null) {
        binding.libFrameworkEtTitleXContent.apply {
            setText(contentStr.trim())
            setSelection(length())
        }
        isShowKeyBoard?.let {
            if (it) {
                showKeyboard()
            } else {
                hideKeyboard()
            }
        }
    }


    fun setHintStr(hintStr: String) {
        binding.libFrameworkEtTitleXContent.hint = hintStr
    }


    /**
     * 设置返回按钮显示位置
     *
     * @param isShowLeft true显示左边 false显示右边
     */
    fun setBackState(isShowLeft: Boolean? = true) {
        when {
            isShowLeft == null -> {
                binding.libFrameworkIvTitleXRight.visibility = View.GONE
                setContentMarginRight(16f)
                setContentMarginLeft(16f)
            }

            isShowLeft -> {
                binding.libFrameworkIvTitleXRight.visibility = View.GONE
                setContentMarginRight(16f)
                setContentMarginLeft(0f)
            }

            else -> {
                binding.libFrameworkIvTitleXRight.visibility = View.VISIBLE
                setContentMarginRight(0f)
                setContentMarginLeft(16f)
            }
        }
    }

    /**
     * 设置搜索框距离左边距离
     *
     * @param leftMargin 距离左边（单位：dp）
     */
    private fun setContentMarginLeft(leftMargin: Float) {
        val lpEtContent = binding.libFrameworkEtTitleXContent.layoutParams as LayoutParams
        lpEtContent.leftMargin = TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, leftMargin, Resources.getSystem().displayMetrics).roundToInt()
        binding.libFrameworkEtTitleXContent.layoutParams = lpEtContent
    }

    /**
     * 设置搜索框距离右边距离
     *
     * @param rightMargin 距离右边（单位：dp）
     */
    private fun setContentMarginRight(rightMargin: Float) {
        val lpEtContent = binding.libFrameworkEtTitleXContent.layoutParams as LayoutParams
        lpEtContent.rightMargin =
            TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, rightMargin, Resources.getSystem().displayMetrics).roundToInt()
        binding.libFrameworkEtTitleXContent.layoutParams = lpEtContent
    }

    companion object {
        /**
         * 返回
         */
        const val CLICK_BACK = 0

        /**
         * 点击搜索
         */
        const val CLICK_SEARCH = 1

        /**
         * 输入提示
         */
        const val INPUT_CONTENT = 2

        /**
         * 点击搜索框（仅展示情况）
         */
        const val CLICK_CONTENT = 3

    }


}