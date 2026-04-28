package com.sisyphe.framework.view

import android.content.Context
import android.graphics.Color
import android.graphics.drawable.Drawable
import android.util.AttributeSet
import android.view.LayoutInflater
import androidx.constraintlayout.widget.ConstraintLayout
import com.sisyphe.framework.databinding.LibFrameworkViewNoDataBinding

/**
 * 无数据界面样式
 */
class NoDataView : ConstraintLayout {

    private val binding = LibFrameworkViewNoDataBinding.inflate(LayoutInflater.from(context), this, true)

    // 点击监听
    private var clickBlock: ((Int) -> Unit)? = null

    init {
        binding.libFrameworkIncludeNoDataTitle.onClickListener = object : NormalTitleView.OnClickListener {
            override fun onClick(type: Int) {
                when (type) {
                    NormalTitleView.CLICK_LEFT -> {
                        clickBlock?.invoke(CLICK_BACK)
                    }
                }
            }
        }
        binding.libFrameworkIncludeNoDataTitle.setBgColor(Color.parseColor("#FFFAFAFA"))
    }

    constructor(context: Context) : super(context)

    constructor(context: Context, attrs: AttributeSet?) : super(context, attrs)

    constructor(context: Context, attrs: AttributeSet?, defStyleAttr: Int) : super(context, attrs, defStyleAttr)

    /**
     * 设置提示内容
     */
    fun setContent(str: String? = null, drawableTop: Drawable? = null) {
        binding.libFrameworkIncludeNoDataContent.apply {
            drawableTop?.let {
                it.setBounds(0, 0, it.minimumWidth, it.minimumHeight)
                setCompoundDrawables(null, it, null, null)
            }
            str?.let {
                text = it
            }
        }
    }

    /**
     * 是否显示状态栏占位高度
     */
    fun isShowStateBar(visible: Int) {
        binding.libFrameworkIncludeNoDataTitle.setStateBarVisible(visible)
    }

    /**
     * 设置点击监听
     */
    fun setClickBlock(clickBlock: ((Int) -> Unit)) {
        this.clickBlock = clickBlock
    }

    companion object {
        const val CLICK_BACK = 0
    }

}