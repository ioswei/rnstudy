package com.sisyphe.mirror.view

import android.content.Context
import android.util.AttributeSet
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import com.sisyphe.mobile.R
import com.sisyphe.toolkit.roundDp
import kotlin.math.pow

/**
 * 数字图片控件
 */
class NumberImageView @JvmOverloads constructor(context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0) : LinearLayout(context, attrs, defStyleAttr) {
    private var numberValue: Int
    private var numberSize: Float
    private var numberColor: Int

    init {
        orientation = HORIZONTAL//设置横向排列
        val ta = context.obtainStyledAttributes(attrs, R.styleable.NumberImageView)
        numberValue = ta.getInteger(R.styleable.NumberImageView_number_value, -1)
        numberSize = ta.getDimension(R.styleable.NumberImageView_number_size, 20f)
        numberColor = ta.getColor(R.styleable.NumberImageView_number_color, 0)
        // 回收资源
        ta.recycle()

        if (numberValue >= 0) setNumber(numberValue)
    }

    // 设置数字值
    fun setNumber(number: Int) {
        removeAllViews()
        if (number.toString().length == 1) {
            // 个位-->补全百十位
            addView(getImageView(0))
            addView(getImageView(0))
        } else if (number.toString().length == 2) {
            // 十位-->补全百位
            addView(getImageView(0))
        }
        for (index in number.toString().length downTo 1) {
            val value = number / 10.0.pow(index - 1).toInt() % 10
            addView(getImageView(value))
        }
    }

    private fun getImageView(index: Int): ImageView {
        val imageView = ImageView(context)
        when (index) {
            0 -> {
                imageView.setImageResource(R.mipmap.lib_mirror_ic_win_will_number0)
            }

            1 -> {
                imageView.setImageResource(R.mipmap.lib_mirror_ic_win_will_number1)
            }

            2 -> {
                imageView.setImageResource(R.mipmap.lib_mirror_ic_win_will_number2)
            }

            3 -> {
                imageView.setImageResource(R.mipmap.lib_mirror_ic_win_will_number3)
            }

            4 -> {
                imageView.setImageResource(R.mipmap.lib_mirror_ic_win_will_number4)
            }

            5 -> {
                imageView.setImageResource(R.mipmap.lib_mirror_ic_win_will_number5)
            }

            6 -> {
                imageView.setImageResource(R.mipmap.lib_mirror_ic_win_will_number6)
            }

            7 -> {
                imageView.setImageResource(R.mipmap.lib_mirror_ic_win_will_number7)
            }

            8 -> {
                imageView.setImageResource(R.mipmap.lib_mirror_ic_win_will_number8)
            }

            9 -> {
                imageView.setImageResource(R.mipmap.lib_mirror_ic_win_will_number9)
            }
        }
        if (numberColor != 0) imageView.setColorFilter(numberColor)
        val layoutParams = LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        layoutParams.leftMargin = 2f.roundDp()
        layoutParams.rightMargin = 2f.roundDp()
        layoutParams.width = numberSize.toInt()
        layoutParams.height = (layoutParams.width * 48f / 30f).toInt()
        imageView.layoutParams = layoutParams
        imageView.scaleType = ImageView.ScaleType.FIT_CENTER
        return imageView
    }
}