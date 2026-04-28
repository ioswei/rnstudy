package com.sisyphe.framework.view

import android.content.Context
import android.content.res.ColorStateList
import android.content.res.Resources
import android.graphics.Color
import android.graphics.PorterDuff
import android.graphics.PorterDuffColorFilter
import android.graphics.drawable.Drawable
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
import androidx.core.content.res.ResourcesCompat
import com.pocket.doraemon.statusBarHeight
import com.sisyphe.framework.InputMethodTool
import com.sisyphe.framework.R
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.databinding.LibFrameworkLayoutTitleSearchXBinding
import com.sisyphe.toolkit.numberTipsChange
import com.sisyphe.toolkit.roundPx
import com.sisyphe.toolkit.toast
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.MainScope
import kotlin.math.roundToInt

/**
 * 搜索标题
 */
class SearchTitleXView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs), CoroutineScope by MainScope() {

    private var clickBlock: ((Int, String) -> Unit)? = null
    private var focusBlock: ((Boolean, String) -> Unit)? = null
    private var binding = LibFrameworkLayoutTitleSearchXBinding.inflate(LayoutInflater.from(context), this, true)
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

        binding.libFrameworkTitleSearchStatusBar.apply {
            layoutParams.height = statusBarHeight()
        }

        binding.libFrameworkIvTitleXRight.setRepeatClickListener {
            clickBlock?.invoke(CLICK_BACK, "right")
        }
        binding.libFrameworkIvTitleXLeft.setRepeatClickListener {
            clickBlock?.invoke(CLICK_BACK, "left")
        }
        binding.libFrameworkIvTitleXClear.setRepeatClickListener {
            binding.libFrameworkEtTitleXContent.setText("")
            binding.libFrameworkIvTitleXClear.visibility = View.GONE
        }
        binding.libFrameworkEtTitleXContentView.setRepeatClickListener {
            clickBlock?.invoke(CLICK_CONTENT, "")
        }
        binding.libFrameworkIvTitleXRightIcon.setRepeatClickListener {
            clickBlock?.invoke(CLICK_RIGHT, "")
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

    private fun hideKeyboard() {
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

    private fun hideIME() {
        val imeManager = context.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
        // 强制隐藏键盘
        imeManager.hideSoftInputFromWindow(binding.libFrameworkEtTitleXContent.windowToken, 0)
//        如果输入法在窗口上已经显示，则隐藏，反之则显示
//        imeManager.toggleSoftInput(0, InputMethodManager.HIDE_NOT_ALWAYS)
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

    fun getContentStr(): String {
        return binding.libFrameworkEtTitleXContent.text.toString()
    }

    /**
     * 设置搜索热词
     *
     * @param hotStr 搜索热词
     * @param isShowKeyBoard 是否显示软键盘
     */
    fun setHotStr(hotStr: String, isShowKeyBoard: Boolean? = null) {
        hotSearchStr = hotStr.trim()
        binding.libFrameworkEtTitleXContent.hint = hotSearchStr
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
     * 设置搜索内容字体大小
     */
    fun setContentTextSize(size: Float = 14f) {
        binding.libFrameworkEtTitleXContent.textSize = size
    }

    /**
     * 设置是否只是展示功能
     */
    fun isOnlyShow(isOnlyShow: Boolean) {
        binding.libFrameworkEtTitleXContentView.visibility = if (isOnlyShow) {
            binding.libFrameworkEtTitleXContent.isEnabled = false
            View.VISIBLE
        } else {
            binding.libFrameworkEtTitleXContent.isEnabled = true
            View.GONE
        }
    }

    /**
     * 设置那是的主题样式
     *
     *  @param styleType
     */
    fun setThemeStyle(styleType: IconColor) {
        when (styleType) {
            IconColor.Black -> {
                binding.root.setBackgroundColor(Color.parseColor("#FFFFFFFF"))
                binding.libFrameworkIvTitleXLeft.setImageDrawable(ResourcesCompat.getDrawable(resources, R.drawable.lib_framework_ic_title_back_dark, null))
                binding.libFrameworkEtTitleXContent.apply {
                    setBackgroundResource(R.drawable.lib_framework_shape_title_search_x_bg)
                    setHintTextColor(Color.parseColor("#FF999999"))
                    setTextColor(Color.parseColor("#FF000000"))
                    val drawableLeft = ResourcesCompat.getDrawable(resources, R.drawable.lib_framework_ic_title_search_gray, null)
                    drawableLeft?.setBounds(0, 0, drawableLeft.minimumWidth, drawableLeft.minimumHeight)
                    setCompoundDrawables(drawableLeft, null, null, null)
                }
                binding.libFrameworkIvTitleXRightIcon.setColor(ShoppingCartImageView.ParamsType.COLOR_BLACK)
            }
            IconColor.White -> {
                binding.root.setBackgroundColor(Color.parseColor("#00000000"))
                binding.libFrameworkIvTitleXLeft.setImageDrawable(ResourcesCompat.getDrawable(resources, R.drawable.lib_framework_ic_title_back_light, null))
                binding.libFrameworkEtTitleXContent.apply {
                    setBackgroundResource(R.drawable.lib_framework_shape_title_search_x_bg_white)
                    setHintTextColor(Color.parseColor("#FFFFFFFF"))
                    setTextColor(Color.parseColor("#FFFFFFFF"))
                    val drawableLeft = ResourcesCompat.getDrawable(resources, R.drawable.lib_framework_ic_title_search_white, null)
                    drawableLeft?.setBounds(0, 0, drawableLeft.minimumWidth, drawableLeft.minimumHeight)
                    setCompoundDrawables(drawableLeft, null, null, null)
                }
                binding.libFrameworkIvTitleXRightIcon.setColor(ShoppingCartImageView.ParamsType.COLOR_WHITE)
            }
            IconColor.WinWill -> {
                binding.root.setBackgroundColor(Color.parseColor("#00000000"))
                binding.libFrameworkIvTitleXLeft.setImageDrawable(ResourcesCompat.getDrawable(resources, R.drawable.lib_framework_ic_title_back_light, null))
                binding.libFrameworkIvTitleXLeft.setColorFilter(Color.parseColor("#FFF8DD"))
                binding.libFrameworkEtTitleXContent.apply {
                    setBackgroundResource(R.drawable.lib_framework_shape_title_search_x_bg_white)
                    setHintTextColor(Color.parseColor("#7FFFFFFF"))
                    setTextColor(Color.parseColor("#7FFFFFFF"))
                    val drawableLeft = ResourcesCompat.getDrawable(resources, R.drawable.lib_framework_ic_title_search_white, null)
                    drawableLeft?.setBounds(0, 0, drawableLeft.minimumWidth, drawableLeft.minimumHeight)
                    drawableLeft?.colorFilter = PorterDuffColorFilter(Color.parseColor("#FFF8DD"), PorterDuff.Mode.SRC_IN)
                    setCompoundDrawables(drawableLeft, null, null, null)
                }
                binding.libFrameworkIvTitleXRightIcon.setColor(ShoppingCartImageView.ParamsType.CUSTOM)
                binding.libFrameworkIvTitleXRightIcon.setColorFilter(Color.parseColor("#FFF8DD"))
            }
            IconColor.Orange -> {
                binding.root.setBackgroundColor(Color.parseColor("#00000000"))
                binding.libFrameworkIvTitleXLeft.setImageDrawable(ResourcesCompat.getDrawable(resources, R.drawable.lib_framework_ic_title_back_orange, null))
                binding.libFrameworkIvTitleXLeft.imageTintList = ColorStateList.valueOf(Color.parseColor("#FFF8DD"))
                binding.libFrameworkEtTitleXContent.apply {
                    setBackgroundResource(R.drawable.lib_framework_shape_title_search_x_bg_white)
                    setHintTextColor(Color.parseColor("#FF999999"))
                    setTextColor(Color.parseColor("#FFFFFFFF"))
                    val drawableLeft = ResourcesCompat.getDrawable(resources, R.drawable.lib_framework_ic_title_search_white, null)
                    drawableLeft?.setBounds(0, 0, drawableLeft.minimumWidth, drawableLeft.minimumHeight)
                    setCompoundDrawables(drawableLeft, null, null, null)
                }
                binding.libFrameworkIvTitleXRightIcon.setColor(ShoppingCartImageView.ParamsType.CUSTOM)
                binding.libFrameworkIvTitleXRightIcon.setColorFilter(Color.parseColor("#FFF8DD"))
            }
            IconColor.White1 -> {
                binding.root.setBackgroundColor(Color.parseColor("#111010"))
                binding.libFrameworkIvTitleXLeft.setImageDrawable(ResourcesCompat.getDrawable(resources, R.drawable.lib_framework_ic_title_back_light, null))
                binding.libFrameworkEtTitleXContent.apply {
                    setBackgroundResource(R.drawable.lib_framework_shape_title_search_x_bg_white)
                    setHintTextColor(Color.parseColor("#7FFFFFFF"))
                    setTextColor(Color.parseColor("#FFFFFFFF"))
                    val drawableLeft = ResourcesCompat.getDrawable(resources, R.drawable.lib_framework_ic_title_search_white, null)
                    drawableLeft?.setBounds(0, 0, drawableLeft.minimumWidth, drawableLeft.minimumHeight)
                    setCompoundDrawables(drawableLeft, null, null, null)
                }
                binding.libFrameworkIvTitleXRightIcon.setColor(ShoppingCartImageView.ParamsType.COLOR_WHITE)
                binding.libMirrorStoreTitleContainer.layoutParams.height = 60f.roundPx()
            }
        }
    }

    /**
     * 设置右边图标，与右边文字冲突，调用该方法后设置返回按钮样式 setBackState() 只能显示左边
     *
     * @param isShow 是否显示
     */
    fun setRightIcon(isShow: Boolean) {
        binding.libFrameworkIvTitleXRightIcon.apply {
            visibility = if (isShow) {
                setContentMarginRight(0f)
                View.VISIBLE
            } else {
                View.GONE
            }
        }
    }

    /**
     * 设置右边按钮数字按钮
     *
     * @param rightNum 数量
     * @param isShowAnimal 是否显示动画
     */
    fun setRightNum(rightNum: Int, isShowAnimal: Boolean? = false) {
        binding.libFrameworkIvTitleXRightNum.apply {
            visibility = if (rightNum > 0) {
                View.VISIBLE
            } else {
                View.GONE
            }
            text = String.format("%s", if (99 < rightNum) "99+" else "$rightNum")
        }
        if (isShowAnimal == true && rightNum > 0) {
            binding.libFrameworkIvTitleXRightNum.startAnimation(numberTipsChange())
        }
    }

    /**
     * 设置返回按钮是否显示
     */
    fun setBackIsShow(isShow: Boolean) {
        binding.libFrameworkIvTitleXLeft.visibility = if (isShow) {
            View.VISIBLE
        } else {
            View.GONE
        }
    }

    /**
     * 设置返回按钮显示位置
     *
     * @param isShowLeft true显示左边 false显示右边
     */
    fun setBackState(isShowLeft: Boolean? = true) {
        when {
            isShowLeft == null -> {
                binding.libFrameworkIvTitleXLeft.visibility = View.GONE
                binding.libFrameworkIvTitleXRight.visibility = View.GONE
                setContentMarginRight(16f)
                setContentMarginLeft(16f)
            }
            isShowLeft -> {
                binding.libFrameworkIvTitleXLeft.visibility = View.VISIBLE
                binding.libFrameworkIvTitleXRight.visibility = View.GONE
                setContentMarginRight(16f)
                setContentMarginLeft(0f)
            }
            else -> {
                binding.libFrameworkIvTitleXLeft.visibility = View.GONE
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
        lpEtContent.rightMargin = TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, rightMargin, Resources.getSystem().displayMetrics).roundToInt()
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

        /**
         * 点击右边按钮
         */
        const val CLICK_RIGHT = 4

    }

    /**
     * 按钮图片主题颜色
     */
    enum class IconColor {
        // 黑色按钮
        Black,

        // 白色按钮
        White,

        // 橙色按钮
        Orange,

        // 白色按钮主题店样式
        White1,

        // 问闻书店样式
        WinWill,
    }

}