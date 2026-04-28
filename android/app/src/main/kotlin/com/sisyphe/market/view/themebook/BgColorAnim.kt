package com.sisyphe.market.view.themebook

import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.util.AttributeSet
import android.view.View
import android.view.animation.DecelerateInterpolator
import com.sisyphe.gaea.pojo.topic.TopicAnimEntity
import com.sisyphe.market.view.themebook.anim.AnimConfig
import com.sisyphe.market.view.themebook.utils.DataUtil

/**
 * 背景扩散view
 */
class BgColorAnim : View {
    private var mPaint: Paint? = null
    private var mRadius = 0
    private var mCenterX = 0
    private var mCenterY = 0
    private var mMaxWHSize = 0
    private var mNowChooseColorType = 0
    private var mLastChooseColor = Color.parseColor("#FBF8F0")

    /**
     * 使用set 保证集合唯一性
     */
    private var mHistoryRecord = mutableSetOf(ClickLocationData())

    /**
     * 当前是新开还是回收
     */
    private var mIsOpen = true

    //恋爱与家庭0  探索与思考1 职业与发展2 生活与休闲3 文学与想象4 陪伴与养育5
    private var mBackColorList = arrayOf(
        "#F3E7D7",
        "#E9E9E9",
        "#E1EFF6",
        "#FFF7D7",
        "#F1E6E6",
        "#EEF7ED",
    )

    constructor(context: Context?) : super(context) {
        initPaint()
    }

    constructor(context: Context?, attrs: AttributeSet?) : this(context, attrs, 0) {
        initPaint()
    }

    constructor(context: Context?, attrs: AttributeSet?, defStyleAttr: Int) : super(context, attrs, defStyleAttr) {
        initPaint()
    }

    private fun initPaint() {
        mPaint = Paint(Paint.ANTI_ALIAS_FLAG)
        mPaint!!.color = Color.parseColor("#000000")
        mPaint!!.style = Paint.Style.FILL //设置填充样式
        mPaint!!.strokeWidth = 1f //设置画笔宽度
    }


    /**
     * 动画效果如下
     * 1：展开动画由中心点张开行的颜色
     * 2：回收动画由四周向内展示动画（周周展示的动画是老的的颜色，露出来的则是新的颜色）
     */
    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (mIsOpen) {
            canvas.drawCircle(mCenterX.toFloat(), mCenterY.toFloat(), mRadius.toFloat(), mPaint!!)
        } else {
            //绘制背景
            canvas.drawColor(mLastChooseColor)


            canvas.drawCircle(mCenterX.toFloat(), mCenterY.toFloat(), mRadius.toFloat(), mPaint!!)
        }
    }


    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        super.onMeasure(widthMeasureSpec, heightMeasureSpec)
        val widthSize = MeasureSpec.getSize(widthMeasureSpec)
        val heightSize = MeasureSpec.getSize(heightMeasureSpec)
        mMaxWHSize = widthSize.coerceAtLeast(heightSize)
    }

    /**
     * x 开始位置
     * y 开始位置
     * code 颜色类型
     * callback 颜色毁掉
     */
    fun startDrawAnimBg(bean: TopicAnimEntity, callback: DrawAnimBgCallback) {
        this.mCenterX = bean.x_center
        this.mCenterY = bean.y_center
        mIsOpen = !bean.isOpen

        var convertId: String = bean.categoryCode
        if (convertId.contains("_copy")) {
            convertId = bean.parentId

            //点击动画的中心位置应始终为第一层view的位置
            val parentBean = DataUtil.getInstance().allData[convertId]
            if (parentBean != null) {
                this.mCenterX = parentBean.x_center
                this.mCenterY = parentBean.y_center
            }
        }

        //点击展开效果
        if (mIsOpen) {
            mNowChooseColorType = getColorType(convertId)
            //只有5个大item 需要变化颜色，子item点击不做颜色变化
            if (mNowChooseColorType != -1) {
                mHistoryRecord.add(ClickLocationData(bean.x_center, bean.y_center, convertId))
                startValueAnimator(callback)
            }
        } else {

            //点击回收，清空背景色
            var clickLocationData = ClickLocationData()
            mHistoryRecord.forEach {
                if (it.id == convertId) {
                    clickLocationData = it
                }
            }
            mHistoryRecord.remove(clickLocationData)

            mNowChooseColorType = if (mHistoryRecord.size > 0) {
                val data = mHistoryRecord.elementAt(mHistoryRecord.size - 1)
                //注释保留，这里的意思是绘制的中线点为下一个坐标的中心点，目前产品还是要当前的点为中心点
//                mCenterX = data.x
//                mCenterY = data.y
                getColorType(data.id)
            } else {
                -1
            }

            startValueAnimator(callback)
        }
    }


    private fun getColorType(categoryCode: String): Int {
        var nowChooseColorType = -1
        when (categoryCode) {
            "TC00000188" -> {
                //恋爱与家庭
                nowChooseColorType = 4
            }

            "TC00000369" -> {
                //探索与思考
                nowChooseColorType = 1
            }

            "TC00000312" -> {
                //职业与发展"
                nowChooseColorType = 2
            }


            "TC00000208" -> {
                //生活与休闲
                nowChooseColorType = 3
            }

            "TC00000115" -> {
                //文学与想象
                nowChooseColorType = 0
            }

            "TC00000900" -> {
                //陪伴与养育
                nowChooseColorType = 5
            }

        }
        return nowChooseColorType
    }


    /***
     * 没有记录的颜色了就显示默认白色
     */
    private fun startValueAnimator(callback: DrawAnimBgCallback) {
        if (mNowChooseColorType == -1) {
            mPaint!!.color = mLastChooseColor
            mLastChooseColor = Color.parseColor("#FBF8F0")
        } else {
            //展开的时候显示最新的颜色，回收的时候用当前颜色做动画，背景设置为最新的背景
            if (mIsOpen) {
                mPaint!!.color = Color.parseColor(mBackColorList[mNowChooseColorType])
                mLastChooseColor = mPaint!!.color
            } else {
                mPaint!!.color = mLastChooseColor
                mLastChooseColor = Color.parseColor(mBackColorList[mNowChooseColorType])
            }
        }

        val valueAnimator = if (mIsOpen) {
            ValueAnimator.ofFloat(0f, 1f)
        } else {
            ValueAnimator.ofFloat(1f, 0f)
        }
        valueAnimator.interpolator = DecelerateInterpolator()
        valueAnimator.addUpdateListener { valueAnimator1: ValueAnimator ->
            val value = valueAnimator1.animatedValue as Float
            mRadius = (mMaxWHSize * value).toInt()
            invalidate()
        }
        valueAnimator.addListener(object : Animator.AnimatorListener {
            override fun onAnimationStart(animation: Animator) {
            }

            override fun onAnimationEnd(animation: Animator) {
                callback.done()
            }

            override fun onAnimationCancel(animation: Animator) {
            }

            override fun onAnimationRepeat(animation: Animator) {
            }
        })
        valueAnimator.addListener(object : AnimatorListenerAdapter() {})

        val duration = if (mIsOpen) {
            AnimConfig.BACKGROUND_SPEED
        } else {
            AnimConfig.BACKGROUND_BACK_SPEED
        }
        valueAnimator.duration = duration

        //变化的颜色
        val bgColor = if (mIsOpen) {
            mPaint!!.color
        } else {
            mLastChooseColor
        }
        callback.start(bgColor)
        valueAnimator.start()
    }


    /**
     * 保存点击位置
     */
    data class ClickLocationData(
        var x: Int = 0,
        var y: Int = 0,
        var id: String = ""
    )

    interface DrawAnimBgCallback {
        fun done()

        fun start(color: Int)
    }


}