package com.sisyphe.market.view.themebook

import android.annotation.SuppressLint
import android.content.Context
import android.util.AttributeSet

import android.view.MotionEvent
import android.view.View
import com.troy.Trojan
import kotlin.math.sqrt

/**
 * 主要用来手势位置记录
 * 目前已经废弃，暂时保留
 */

class GestureView @JvmOverloads constructor(context: Context?, attrs: AttributeSet? = null, defStyleAttr: Int = 0) : View(context, attrs, defStyleAttr) {

    private val trojan by lazy { Trojan.getFactory(this::class.java) }

    private lateinit var mViewStateChangeCallback: ViewStateChangeCallback

    // 0=未选择，1=拖动，2=缩放
    private var moveType = 0
    private var mActionX = 0f
    private var mLastActionX = 0f
    private var mLastActionY = 0f
    private var mActionY = 0f
    private var mSpacing = 0f
    private var mScale = 1f

    //当前已经移动的位置
    private var mTranslationX = 0f
    private var mTranslationY = 0f
    private var mLastX = 0f
    private var mLastY = 0f
    private var mNowX = 0f
    private var mNowY = 0f
    private var mLastScale = 0f

    @SuppressLint("ClickableViewAccessibility")
    override fun onTouchEvent(event: MotionEvent): Boolean {
        when (event.action and MotionEvent.ACTION_MASK) {
            MotionEvent.ACTION_DOWN -> {
                moveType = 1
                mActionX = event.rawX
                mActionY = event.rawY
                mLastX = event.x
                mLastY = event.y
            }

            MotionEvent.ACTION_POINTER_DOWN -> {
                moveType = 2
                mSpacing = getSpacing(event)
                mNowX = event.x
                mNowY = event.y
            }

            MotionEvent.ACTION_MOVE -> {
                if (moveType == 2) {
                    val px = (mLastX + mNowX) / 2
                    val py = (mLastY + mNowY) / 2
                    if (mNowX > 0 && mNowY > 0 && px > 0 && py > 0 && mScale > 0) {
                        mScale = mScale * getSpacing(event) / mSpacing
                        if (mLastScale != mScale) {
                            mViewStateChangeCallback.scale(mScale, mScale, px, py)
                            mLastScale = mScale
                        }
                    }
                }
                if (moveType == 1) {
                    transfer(event)
                }
            }

            MotionEvent.ACTION_UP, MotionEvent.ACTION_POINTER_UP -> {
                moveType = 0
                mLastX = 0f
                mLastY = 0f
            }
        }
        return super.onTouchEvent(event)
    }

    private fun transfer(event: MotionEvent) {
        if (event.rawX - mActionX == 0f && event.rawY - mActionY == 0f) {
            return
        }
        val rx = event.rawX
        trojan.debug("mTranslationX=$mTranslationX event.rawX=$rx mActionX=$mActionX  mTranslationY=$mTranslationY mActionY=$mActionY")
        mTranslationX = mTranslationX + event.rawX - mActionX
        mTranslationY = mTranslationY + event.rawY - mActionY
        mViewStateChangeCallback.transfer(mTranslationX, mTranslationY)
        mActionX = event.rawX
        mLastActionX = event.rawX
        mActionY = event.rawY
        mLastActionY = event.rawY

    }

    // 触碰两点间距离
    private fun getSpacing(event: MotionEvent): Float {
        //通过三角函数得到两点间的距离
        val x = event.getX(0) - event.getX(1)
        val y = event.getY(0) - event.getY(1)
        return sqrt((x * x + y * y).toDouble()).toFloat()
    }


    interface ViewStateChangeCallback {
        fun transfer(x: Float, y: Float)
        fun scale(x: Float, y: Float, px: Float, py: Float)
    }

    /**
     * 缩放位移状态监听
     */
    fun setViewStateListener(viewStateChangeCallback: ViewStateChangeCallback) {
        mViewStateChangeCallback = viewStateChangeCallback
    }

}