package com.sisyphe.framework.view

import android.animation.ValueAnimator
import android.content.Context
import android.text.Editable
import android.text.TextWatcher
import android.util.AttributeSet
import android.view.KeyEvent
import android.view.LayoutInflater
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.widget.TextView
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.animation.doOnEnd
import com.pocket.doraemon.statusBarHeight
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.databinding.LibFrameworkLayoutTitleSearchNewBinding
import com.sisyphe.framework.manager.MarqueeViewManager
import com.sisyphe.toolkit.toast
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.MainScope

class SearchTitleNewView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs), CoroutineScope by MainScope() {

    private var clickBlock: ((Int, String, String) -> Unit)? = null
    private var focusBlock: ((Boolean, String) -> Unit)? = null
    private var binding = LibFrameworkLayoutTitleSearchNewBinding.inflate(LayoutInflater.from(context), this, true)
    private var isShowSearch: Boolean = true
    private var isShowSan: Boolean = true

    init {
        binding.libFrameworkEtTitleXContent.apply {
            setOnFocusChangeListener { _, hasFocus ->
                focusBlock?.invoke(hasFocus, this.text.toString().trim())
                if (hasFocus) {
                    if (!isShowSearch) {
                        showHideSearch(true)
                    }
                } else {
                    if (isShowSearch) {
                        showHideSearch(false)
                    }
                }
            }

            addTextChangedListener(object : TextWatcher {
                override fun afterTextChanged(s: Editable?) {
                    clickBlock?.invoke(INPUT_CONTENT, s.toString().trim(), "")
                    if (isFocusable && s.toString().trim().isNotEmpty()) {
                        binding.libFrameworkIvTitleXClear.visibility = VISIBLE
                        binding.libFrameworkIvTitleXScan.visibility = GONE
                    } else {
                        binding.libFrameworkIvTitleXClear.visibility = GONE
                        if (isShowSan) binding.libFrameworkIvTitleXScan.visibility = VISIBLE
                    }
                }

                override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            })

            setOnEditorActionListener { _: TextView?, actionId: Int, _: KeyEvent? ->
                if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                    searchWord(text.toString().trim { it <= ' ' }, hint.toString())
                    true
                } else
                    false
            }
        }

        binding.libFrameworkTitleSearchStatusBar.apply {
            layoutParams.height = statusBarHeight()
        }

        binding.libFrameworkIvTitleXRight.setRepeatClickListener {
            searchWord(
                binding.libFrameworkEtTitleXContent.text.toString().trim { it <= ' ' },
                binding.libFrameworkEtTitleXContent.hint.toString()
            )
        }
        binding.libFrameworkIvTitleXLeft.setRepeatClickListener {
            clickBlock?.invoke(CLICK_BACK, "left", "")
        }
        binding.libFrameworkIvTitleXClear.setRepeatClickListener {
            setContentStr("", true)
        }
        binding.libFrameworkIvTitleXScan.setRepeatClickListener {
            clickBlock?.invoke(CLICK_SCAN, "", "")
        }
    }

    private fun searchWord(text: String, hint: String) {
        if (text.isEmpty() && hint.isEmpty()) {
            context.toast("关键字不能为空")
        } else {

            //自定义敏感词过滤
            if (text.isEmpty() && hint.isNotEmpty()) {
                if (sensitiveWordFiltering(hint)) {
                    context.toast("关键字不能为空")
                    return
                }
            }

            val isShader: String
            if (text.isEmpty()) {
                isShader = "是（默认）"
                setContentStr(hint, false)
            } else {
                isShader = if (text == hint) "是（用户输入）" else "否"
                hideKeyboard()
            }
            clearFocus()
            clickBlock?.invoke(CLICK_SEARCH, binding.libFrameworkEtTitleXContent.text.toString(), isShader)
        }
    }

    /**
     * 自定义敏感词过滤
     */
    private fun sensitiveWordFiltering(test: String): Boolean {
        val alertList = MarqueeViewManager.InstanceHelper.sSingle.getAllAlertList()
        alertList.forEach {
            if (it == test) {
                return true
            }
        }
        return false
    }


    fun showHideSearch(isShowSearch: Boolean) {
        val animator = if (isShowSearch) {
            ValueAnimator.ofFloat(100f, 0f)
        } else {
            ValueAnimator.ofFloat(0f, 100f)
        }
        animator.duration = 250
        animator.addUpdateListener { curValue ->
            binding.libMirrorStoreTitleContainer.progress = (curValue.animatedValue as Float) / 100f
        }
        animator.doOnEnd {
            this.isShowSearch = isShowSearch
        }
        animator.start()
    }

    fun showHideScan(isShowSan: Boolean) {
        this.isShowSan = isShowSan
        if (!isShowSan) binding.libFrameworkIvTitleXScan.visibility = GONE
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
            clearFocus()
            hideIME()
        }
    }

    private fun hideIME() {
        val imeManager = context.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
        // 强制隐藏键盘
        imeManager.hideSoftInputFromWindow(binding.libFrameworkEtTitleXContent.windowToken, 0)
//        如果输入法在窗口上已经显示，则隐藏，反之则显示
//        imeManager.toggleSoftInput(0, InputMethodManager.HIDE_NOT_ALWAYS)
    }

    private fun showIME() {
        val imeManager = context.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
        imeManager.showSoftInput(binding.libFrameworkEtTitleXContent, InputMethodManager.SHOW_IMPLICIT)
    }

    /**
     * 设置回调监听
     */
    fun setClickBlock(clickBlock: ((Int, String, String) -> Unit)) {
        this.clickBlock = clickBlock
    }

    /**
     * 设置回调监听
     */
    fun setFocusBlock(focusBlock: ((Boolean, String) -> Unit)) {
        this.focusBlock = focusBlock
    }

    /**
     * 设置是否显示标题栏中状态栏高度
     * @param visible
     */
    fun setStateBarVisible(visible: Int) {
        binding.libFrameworkTitleSearchStatusBar.visibility = visible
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

    /**
     * 设置搜索关键字
     *
     * @param keyWord 搜索关键字
     */
    fun setSearchKeyWord(keyWord: String) {
        binding.libFrameworkEtTitleXContent.apply {
            setText(keyWord.trim())
            setSelection(length())
        }
    }

    fun getContentStr(): String {
        return binding.libFrameworkEtTitleXContent.text.toString()
    }

    fun getContentHint(): String {
        return binding.libFrameworkEtTitleXContent.hint.toString()
    }

    /**
     * 设置搜索热词
     *
     * @param hotStr 搜索热词
     * @param isShowKeyBoard 是否显示软键盘
     */
    fun setHotStr(hotStr: String, isShowKeyBoard: Boolean? = null) {
        binding.libFrameworkEtTitleXContent.hint = hotStr.trim()
        isShowKeyBoard?.let {
            if (it) {
                showKeyboard()
            } else {
                hideKeyboard()
            }
        }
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

        /**
         * 点击右边按钮
         */
        const val CLICK_RIGHT = 4

        /**
         * 点击扫描
         */
        const val CLICK_SCAN = 5

    }

}