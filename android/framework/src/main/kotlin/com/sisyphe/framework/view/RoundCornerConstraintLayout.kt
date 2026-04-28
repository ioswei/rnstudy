package com.sisyphe.framework.view

import android.content.Context
import android.graphics.Canvas
import android.graphics.Path
import android.graphics.RectF
import android.util.AttributeSet
import androidx.constraintlayout.widget.ConstraintLayout
import com.sisyphe.framework.R

open class RoundCornerConstraintLayout @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0
) : ConstraintLayout(context, attrs, defStyleAttr) {

    private val path by lazy { Path() }

    private var cornerSize = 0f

    private var isTopNormal = false

    private var isBottomNormal = false

    private val mRect = RectF()

    init {
        val a = context.theme.obtainStyledAttributes(attrs, R.styleable.RoundCornerConstraintLayout, defStyleAttr, 0)
        cornerSize = a.getDimension(R.styleable.RoundCornerConstraintLayout_corners, 0f)
        isTopNormal = a.getBoolean(R.styleable.RoundCornerConstraintLayout_topNormal, false)
        isBottomNormal = a.getBoolean(R.styleable.RoundCornerConstraintLayout_bottomNormal, false)
        a.recycle()
    }

    override fun onSizeChanged(w: Int, h: Int, oldW: Int, oldH: Int) {
        super.onSizeChanged(w, h, oldW, oldH)
        path.reset()
        mRect.right = w.toFloat()
        mRect.bottom = h.toFloat()
        if (!isTopNormal && !isBottomNormal) {
            path.addRoundRect(mRect, cornerSize, cornerSize, Path.Direction.CW)
        } else {
            if (isTopNormal) {
                val cornerRadii = floatArrayOf(0f, 0f, 0f, 0f, cornerSize, cornerSize, cornerSize, cornerSize)
                path.addRoundRect(mRect, cornerRadii, Path.Direction.CW)
            }
            if (isBottomNormal) {
                val cornerRadii = floatArrayOf(cornerSize, cornerSize, cornerSize, cornerSize, 0f, 0f, 0f, 0f)
                path.addRoundRect(mRect, cornerRadii, Path.Direction.CW)
            }
        }
    }

    override fun dispatchDraw(canvas: Canvas) {
        canvas.save()
        canvas.clipPath(path)
        super.dispatchDraw(canvas)
        canvas.restore()
    }

}