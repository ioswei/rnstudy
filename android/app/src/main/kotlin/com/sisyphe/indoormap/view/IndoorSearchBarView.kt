package com.sisyphe.indoormap.view

import android.animation.ValueAnimator
import android.content.Context
import android.text.Editable
import android.text.TextWatcher
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import android.view.View.OnFocusChangeListener
import android.widget.EditText
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.animation.doOnEnd
import androidx.core.animation.doOnStart
import com.sisyphe.mobile.databinding.LibIndoorLayoutSearchBarBinding
import com.sisyphe.toolkit.hideIME
import com.sisyphe.toolkit.showIME
import com.troy.Trojan
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.lang.ref.WeakReference

/**
 * 门店找书搜索-搜索栏
 */
class IndoorSearchBarView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs), CoroutineScope by MainScope() {

    private val trojan by lazy { Trojan.getFactory(this::class.java) }

    private var searchHistoryReference: WeakReference<IndoorSearchHistoryView>? = null

    private var searchRelatedReference: WeakReference<IndoorSearchRelatedWordsView>? = null

    private var searchResultReference: WeakReference<IndoorSearchResultView>? = null

    private val binding = LibIndoorLayoutSearchBarBinding.inflate(LayoutInflater.from(context), this, true)

    private var canRequestFocus = true

    init {
        binding.libIndoorLayoutSearchBarSearchInputViewClearButton.setOnClickListener {
            binding.libIndoorLayoutSearchBarMapSearchInputView.setText("")
            searchResultReference?.get()?.getOnTextChangeListener()?.onTextChanged(null)
            searchRelatedReference?.get()?.getOnTextChangeListener()?.onTextChanged(null)

            searchRelatedReference?.get()?.release()
        }
    }

    fun bindListener() {
        with(binding.libIndoorLayoutSearchBarMapSearchInputView) {
            onFocusChangeListener = focusChangeListener

            addTextChangedListener(onTextWatcher)

            setOnEditorActionListener { _, _, _ ->
                binding.libIndoorLayoutSearchBarSearchButton.performClick()
                true
            }
        }

        binding.libIndoorLayoutSearchBarSearchButton.setOnClickListener {
            val searchKeyWords = binding.libIndoorLayoutSearchBarMapSearchInputView.text?.toString()
            searchResultReference?.get()?.getOnTextChangeListener()?.onTextChanged(searchKeyWords)

            it.requestFocus()
            clearEditTextFocus()

            launch(Dispatchers.IO) {
                delay(500)
                withContext(Dispatchers.Main) {
                    context.hideIME(this@IndoorSearchBarView)
                }
            }
        }
    }

    private val onTextWatcher = object : TextWatcher {

        override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {

        }

        override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {

        }

        override fun afterTextChanged(s: Editable?) {
            if (true == s?.isNotEmpty()) {
                slideFromRightOutside(binding.libIndoorLayoutSearchBarSearchButton)
                binding.libIndoorLayoutSearchBarSearchInputViewClearButton.visibility = View.VISIBLE
            } else {
                slideToRightOutside(binding.libIndoorLayoutSearchBarSearchButton)
                binding.libIndoorLayoutSearchBarSearchInputViewClearButton.visibility = View.GONE
            }

            onTriggerRelated()
        }

    }

    private val focusChangeListener = OnFocusChangeListener { view, hasFocus ->
        val editText = view as EditText
        if (!hasFocus) {
            editText.isCursorVisible = false
        } else {
            launch(Dispatchers.IO) {
                delay(500)
                withContext(Dispatchers.Main) {
                    context.showIME(this@IndoorSearchBarView)
                }
            }
            editText.isCursorVisible = true
            searchResultReference?.get()?.visibility = View.GONE
            onTriggerRelated()
        }
    }

    fun setupWith(searchHistoryView: IndoorSearchHistoryView, searchRelatedView: IndoorSearchRelatedWordsView, searchResultView: IndoorSearchResultView) {
        searchHistoryReference = WeakReference(searchHistoryView)
        searchRelatedReference = WeakReference(searchRelatedView)
        searchResultReference = WeakReference(searchResultView)

        searchHistoryReference?.get()?.setOnItemClickListener {
            setEditText(it)
            onTriggerSearch()
        }

        searchRelatedReference?.get()?.setOnRelatedWordClickListener {
            searchResultReference?.get()?.onTextChanged(it)

            binding.libIndoorLayoutSearchBarSearchButton.requestFocus()
            clearEditTextFocus()
            context.hideIME(binding.libIndoorLayoutSearchBarMapSearchInputView)

            setEditTextButNotTriggerRelatedWordRequest(it)
        }
    }

    private fun slideFromRightOutside(view: View) {
        if (!binding.libIndoorLayoutSearchBarSearchButton.isShown) {
            view.visibility = View.VISIBLE
//            view.startAnimation(TranslateAnimation(
//                Animation.RELATIVE_TO_SELF, 1.5f, Animation.RELATIVE_TO_SELF, 0f,
//                Animation.RELATIVE_TO_SELF, 0f, Animation.RELATIVE_TO_SELF, 0f,
//            ).apply {
//                duration = 500
//                interpolator = AccelerateDecelerateInterpolator()
//                fillBefore = true
//                fillAfter = true
//                setAnimationListener(object : Animation.AnimationListener {
//                    override fun onAnimationStart(animation: Animation?) {
//                        view.visibility = View.VISIBLE
//                    }
//
//                    override fun onAnimationEnd(animation: Animation?) {
//                    }
//
//                    override fun onAnimationRepeat(animation: Animation?) {
//                    }
//                })
//            })
        }
    }

    private fun slideToRightOutside(view: View) {
        if (binding.libIndoorLayoutSearchBarSearchButton.isShown) {
            view.visibility = View.GONE
//            view.startAnimation(TranslateAnimation(
//                Animation.RELATIVE_TO_SELF, 0f, Animation.RELATIVE_TO_SELF, 1.5f,
//                Animation.RELATIVE_TO_SELF, 0f, Animation.RELATIVE_TO_SELF, 0f,
//            ).apply {
//                duration = 500
//                interpolator = AccelerateDecelerateInterpolator()
//                fillBefore = true
//                fillAfter = true
//                setAnimationListener(object : Animation.AnimationListener {
//                    override fun onAnimationStart(animation: Animation?) {
//
//                    }
//
//                    override fun onAnimationEnd(animation: Animation?) {
//                        view.visibility = View.GONE
//                    }
//
//                    override fun onAnimationRepeat(animation: Animation?) {
//                    }
//                })
//            })
        }
    }

    private fun animateShowSearchButton() {
        ValueAnimator.ofFloat(0f, 100f).apply {
            duration = 3000
            addUpdateListener {
                trojan.debug("animateShowSearchButton: ${it.animatedValue}")
            }

            doOnStart {

            }
            doOnEnd {

            }
        }.start()
    }

    private fun animateHideSearchButton() {
        ValueAnimator.ofFloat(100f, 0f).apply {
            duration = 3000
            addUpdateListener {
                trojan.debug("animateHideSearchButton: ${it.animatedValue}")
            }
        }.start()
    }

    /**
     * 清空内容
     */
    fun clearText() {
        binding.libIndoorLayoutSearchBarMapSearchInputView.setText("")
    }

    /**
     * 设置内容
     *
     * @param charSequence 搜索词
     */
    private fun setEditText(charSequence: CharSequence) {
        binding.libIndoorLayoutSearchBarMapSearchInputView.setText(charSequence)
        binding.libIndoorLayoutSearchBarMapSearchInputView.setSelection(charSequence.length)

        slideFromRightOutside(binding.libIndoorLayoutSearchBarSearchButton)
        binding.libIndoorLayoutSearchBarSearchInputViewClearButton.visibility = View.VISIBLE
    }

    /**
     * 将内容设置进输入框但不触发关联词搜索
     */
    fun setEditTextButNotTriggerRelatedWordRequest(charSequence: CharSequence) {
        binding.libIndoorLayoutSearchBarMapSearchInputView.removeTextChangedListener(onTextWatcher)
        binding.libIndoorLayoutSearchBarMapSearchInputView.onFocusChangeListener = null

        setEditText(charSequence)
        binding.libIndoorLayoutSearchBarMapSearchInputView.addTextChangedListener(onTextWatcher)
        binding.libIndoorLayoutSearchBarMapSearchInputView.onFocusChangeListener = focusChangeListener

        canRequestFocus = false
        onTriggerSearch()
    }

    /**
     * 触发搜索请求
     */
    private fun onTriggerSearch() {
        binding.libIndoorLayoutSearchBarSearchButton.performClick()
    }

    /**
     * 触发关联词请求
     */
    private fun onTriggerRelated() {
        val content = binding.libIndoorLayoutSearchBarMapSearchInputView.text.toString().trim()
        if (content.isNotEmpty()) {
            searchRelatedReference?.get()?.visibility = View.VISIBLE
//            searchRelatedReference?.get()?.getOnTextChangeListener()?.onTextChanged(content)
        }
        searchRelatedReference?.get()?.getOnTextChangeListener()?.onTextChanged(content)
    }

    /**
     * 清除 EditText 焦点
     */
    fun clearEditTextFocus() {
        binding.libIndoorLayoutSearchBarMapSearchInputView.clearFocus()
    }

    /**
     * EditText 请求焦点
     */
    fun requestEditTextFocus() {
        if (canRequestFocus) {
            binding.libIndoorLayoutSearchBarMapSearchInputView.requestFocus()
        } else {
            canRequestFocus = true
        }
    }

    fun openIME(context: Context) {
        binding.libIndoorLayoutSearchBarMapSearchInputView.requestFocus()

        launch(Dispatchers.IO) {
            delay(500)
            withContext(Dispatchers.Main) {
                context.showIME(binding.libIndoorLayoutSearchBarMapSearchInputView)
            }
        }
    }

    override fun onDetachedFromWindow() {
        super.onDetachedFromWindow()
        cancel()
    }

    fun release() {
        setEditText("")
    }
}