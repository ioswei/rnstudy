package com.sisyphe.read.view

import android.annotation.SuppressLint
import android.content.Context
import android.util.AttributeSet
import android.view.MotionEvent
import androidx.constraintlayout.widget.ConstraintLayout


/**
 * 新版阅历内容view
 * 共计2个版本
 */
class CustomConstraintInterceptView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs) {

    var mOnTouchListener: OnTouchListener? = null


    @SuppressLint("ClickableViewAccessibility")
    override fun onTouchEvent(event: MotionEvent): Boolean {


        when (event.action) {
            MotionEvent.ACTION_DOWN -> {
                mOnTouchListener?.down()
            }

            MotionEvent.ACTION_MOVE -> {

            }

            MotionEvent.ACTION_UP -> {

            }
        }
        return super.onTouchEvent(event)
    }


    interface OnTouchListener {
        fun down()
    }

    fun setTouchListener(onTouchListener: OnTouchListener) {
        mOnTouchListener = onTouchListener
    }

}

