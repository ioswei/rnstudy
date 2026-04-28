package com.sisyphe.framework.view

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.util.AttributeSet
 
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import androidx.constraintlayout.widget.ConstraintLayout
import com.sisyphe.framework.R


class AnimatorView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs) {

    private var mView: View? = null
    private var mLayout: LinearLayout? = null
    private var mTextView: TextView? = null
    private var mMove = 0
    private var mPath: Path? = null
    private var mBackPaint: Paint? = null
    private var mHeight = 0
    private var mLayoutHeight = 0
    private var mLayoutWidth = 0
    var stickyNavLayouts: StickyNavLayouts? = null

    init {
        layoutParams = LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.MATCH_PARENT)
        mPath = Path()
        mBackPaint = Paint()
        mBackPaint?.isAntiAlias = true
        mBackPaint?.style = Paint.Style.FILL
//        mBackPaint?.color = -0xc0c0d
        mBackPaint?.color = -0x00ffffff

        mView = inflate(context, R.layout.lib_framework_animator_hot, null)
        mView?.layoutParams = LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.MATCH_PARENT)
        mLayout = mView?.findViewById<View>(R.id.animator_ll) as LinearLayout
        mTextView = mView?.findViewById<View>(R.id.animator_text) as TextView
        addView(mView)
    }

    override fun onLayout(changed: Boolean, left: Int, top: Int, right: Int, bottom: Int) {
        super.onLayout(changed, left, top, right, bottom)
        mHeight = height
        mLayoutHeight = mLayout?.height ?: 0
        mLayoutWidth = mLayout?.width ?: 0
    }

    fun setRefresh(width: Int) {
        mMove += width
        if (mMove < 0) {
            mMove = 0
        } else if (mMove > (stickyNavLayouts?.footMaxWidth ?: 0)) {
            mMove = (stickyNavLayouts?.footMaxWidth ?: 0)
        }
        mView?.layoutParams?.width = mMove
        mView?.layoutParams?.height = LayoutParams.MATCH_PARENT
        if (mMove > (stickyNavLayouts?.footMaxWidth ?: 0) / 2) {
            // 释放查看
            mTextView?.text = "查看更多"
        } else {
            // 查看更多
            mTextView?.text = "查看更多"
        }
        requestLayout()
    }

    fun setRelease() {
        mMove = 0
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        mPath?.reset()
        val marginTop = ((mHeight - mLayoutHeight) / 2).toFloat()
        // 右上角x坐标、右上角y坐标
        mPath?.moveTo((mMove - mLayoutWidth).toFloat(), marginTop)
        // 左边弧形x坐标、左边弧形y坐标、右下角x坐标、右下角y坐标
        mPath?.quadTo(0f, (mHeight / 2).toFloat(), (mMove - mLayoutWidth).toFloat(), mLayoutHeight + marginTop)
        canvas.drawPath(mPath!!, mBackPaint!!)
    }

}