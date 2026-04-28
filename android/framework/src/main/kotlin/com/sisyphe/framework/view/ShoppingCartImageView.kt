package com.sisyphe.framework.view

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Color
import android.util.AttributeSet
import androidx.appcompat.widget.AppCompatImageView
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.content.res.ResourcesCompat
import com.sisyphe.framework.R

/**
 * 购物车图标按钮
 */
@SuppressLint("Recycle")
class ShoppingCartImageView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs) {

    private var viewSize = ParamsType.SIZE_BIG.value
    private var viewColor: Int = ParamsType.COLOR_BLACK.value

    /**
     * 当viewColor的值未CUSTOM才起效
     */
    private var viewTintColor: Int = Color.parseColor("#000000")
    private var iconView = AppCompatImageView(context)

    init {
        addView(iconView, LayoutParams(0, 0).apply {
            leftToLeft = LayoutParams.PARENT_ID
            topToTop = LayoutParams.PARENT_ID
            rightToRight = LayoutParams.PARENT_ID
            bottomToBottom = LayoutParams.PARENT_ID
        })
        val typedArray = context.obtainStyledAttributes(attrs, R.styleable.ShoppingCartImageView)
        for (i in 0 until typedArray.indexCount) {
            when (val index = typedArray.getIndex(i)) {
                R.styleable.ShoppingCartImageView_shopping_cart_size -> {
                    viewSize = typedArray.getInt(index, ParamsType.SIZE_BIG.value)
                }

                R.styleable.ShoppingCartImageView_shopping_cart_color -> {
                    viewColor = typedArray.getColor(index, ParamsType.COLOR_BLACK.value)
                }

                R.styleable.ShoppingCartImageView_shopping_cart_tint_color -> {
                    viewTintColor = typedArray.getColor(index, Color.parseColor("#000000"))
                }
            }
        }
        iconView.apply {
            setImageDrawable(ResourcesCompat.getDrawable(resources, R.drawable.lib_framework_ic_shopping_cart_new, null))
        }
        setImageSize()
        setImageColor()
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        super.onMeasure(widthMeasureSpec, heightMeasureSpec)
        setImageSize()
        setImageColor()
    }

    private fun setImageColor() {
        // 设置颜色
        val imgColor = when (viewColor) {
            ParamsType.COLOR_GREEN.value -> Color.parseColor("#046626")
            ParamsType.COLOR_WHITE.value -> Color.parseColor("#FFFFFF")
            ParamsType.COLOR_BLACK.value -> Color.parseColor("#000000")
            ParamsType.CUSTOM.value -> viewTintColor
            else -> null
        }
        try {
            imgColor?.let { setTint(it) }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
    private fun setImageSize() {
        // 设置尺寸
        val mWidthMeasureSpec = when (viewSize) {
            ParamsType.SIZE_BIG.value -> dp2Px(context, 24f)
            ParamsType.SIZE_MEDIUM.value -> dp2Px(context, 20f)
            ParamsType.SIZE_SMALL.value -> dp2Px(context, 18f)
            else -> dp2Px(context, 24f)
        }
        val mHeightMeasureSpec = when (viewSize) {
            ParamsType.SIZE_BIG.value -> dp2Px(context, 24f)
            ParamsType.SIZE_MEDIUM.value -> dp2Px(context, 20f)
            ParamsType.SIZE_SMALL.value -> dp2Px(context, 18f)
            else -> dp2Px(context, 24f)
        }
        iconView.apply {
            val mLayoutParams = this.layoutParams
            mLayoutParams.width = mWidthMeasureSpec
            mLayoutParams.height = mHeightMeasureSpec
            this.layoutParams = mLayoutParams
        }
    }

    private fun setTint(color: Int) {
        iconView.setColorFilter(color)
    }

    /**
     * 当viewColor的值未CUSTOM才起效
     */
    fun setColorFilter(color: Int) {
        if (viewColor == ParamsType.CUSTOM.value) {
            viewTintColor = color
            setImageColor()
        }
    }

    /**
     * 设置大小
     * @param size
     */
    fun setSize(size: ParamsType) {
        this.viewSize = size.value
        requestLayout()
    }

    /**
     * 设置颜色
     * @param color
     */
    fun setColor(color: ParamsType) {
        this.viewColor = color.value
        requestLayout()
    }

    enum class ParamsType(val value: Int, val describe: String) {
        CUSTOM(0, "自定义"),
        SIZE_BIG(1, "图标尺寸-（24*24）"),
        SIZE_MEDIUM(2, "图标尺寸-（20*20）"),
        SIZE_SMALL(3, "图标尺寸-（18*18）"),
        COLOR_GREEN(-1, "图标颜色-绿色"),
        COLOR_WHITE(-2, "图标尺寸-白色"),
        COLOR_BLACK(-3, "图标尺寸-黑色"),
    }

    private fun dp2Px(context: Context, dp: Float): Int {
        val scale = context.resources.displayMetrics.density
        return (dp * scale + 0.5f).toInt()
    }

}