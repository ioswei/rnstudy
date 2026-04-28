package com.sisyphe.market.view.themebook

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.DashPathEffect
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PathMeasure
import android.util.AttributeSet

import android.view.View
import com.sisyphe.market.view.themebook.enity.PointLeo
import com.sisyphe.toolkit.px
import com.troy.Trojan


/***
 * 所有的线逻辑
 * 画线开始的位置为父类的中心点
 * 画线的连接位置永远为新增加的item的实时位置
 * 中心文字画线的实线为假的实线，其实现逻辑为画一条文字长度的虚线
 * 画线的id为其开始画位置view的id，也就是父类的categoryId
 * 复制出来的画线id为父类的categoryId拼接_copy
 * 回收动画就是value值倒序
 */
class LineImageView @JvmOverloads constructor(context: Context?, attrs: AttributeSet? = null, defStyleAttr: Int = 0) : View(context, attrs, defStyleAttr) {

    private val trojan by lazy { Trojan.getFactory(this::class.java) }

    //实线绘制
    private val mPaint: Paint = Paint(Paint.ANTI_ALIAS_FLAG)

    //文案绘制
    private val mTextPaint: Paint = Paint(Paint.ANTI_ALIAS_FLAG)

    //虚线
    private val mDashPathPaint: Paint = Paint(Paint.ANTI_ALIAS_FLAG)

    //垂直的虚线
    private val mDashPathVerticalPaint: Paint = Paint(Paint.ANTI_ALIAS_FLAG)

    private var mPoints: ArrayList<PointLeo> = ArrayList()
    private var mLinePath: Path
    private var mLinePathAnim: Path
    private var mPathMeasure: PathMeasure
    private var mAnimValue = 1f
    private var mPos = FloatArray(2)
    private var mTan = FloatArray(2)

    /**
     * 数据依据后端返回的层级依次展示的
     */
    private var mTextList = arrayOf(
        "为人父母的我",
        "感性的我",
        "爱情中的我",
        "乐活的我",
        "职场中的我",
        "理性的我",
    )

    //画线线头id
    private var mStartViewId: String = ""
    private val mCloseItemPointLeoList = mutableListOf<PointLeo>()

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        for (i in mPoints.indices) {
            val pointLeo: PointLeo = mPoints[i]
            val id: String = pointLeo.parentId
            mLinePathAnim.reset()
            mLinePath.reset()

            mLinePath.moveTo(pointLeo.x.toFloat(), pointLeo.y.toFloat())
            mLinePath.lineTo(pointLeo.x1.toFloat(), pointLeo.y1.toFloat())
            mPathMeasure.setPath(mLinePath, false)
            val length = mPathMeasure.length
            if (mStartViewId != id) {
                mPathMeasure.getPosTan(length, mPos, mTan)
            } else {
                mPathMeasure.getPosTan(length * mAnimValue, mPos, mTan)
            }
            val x = mPos[0]
            val y = mPos[1]

            if (i == 2 || i == 3) {
                mLinePathAnim.moveTo(x, y)
                mLinePathAnim.lineTo(pointLeo.x.toFloat(), pointLeo.y.toFloat())
            } else {
                mLinePathAnim.moveTo(pointLeo.x.toFloat(), pointLeo.y.toFloat())
                mLinePathAnim.lineTo(x, y)
            }

            //前6条线有文案效果
            if (i < 6) {
                val lineText = getLineText(pointLeo.categoryId)

                //2和3对对应的位置在图形的左边，文案需要上下颠倒，更好看
                if (i == 2 || i == 3) {
                    canvas.drawTextOnPath(lineText, mLinePathAnim, 6.px(), 5.px(), mTextPaint)
                } else {
                    canvas.drawTextOnPath(lineText, mLinePathAnim, (-6).px(), 4.px(), mTextPaint)
                }
                //1,4表示垂直的2条线，它的线要长一些
                canvas.drawLine(pointLeo.x.toFloat(), pointLeo.y.toFloat(), x, y, mDashPathVerticalPaint)

            } else {
                canvas.drawPath(mLinePathAnim, mPaint)
            }
        }
    }

    fun setLines(points: ArrayList<PointLeo>) {
        this.mPoints = points
    }

    init {
        mPaint.color = Color.parseColor("#C8C8C8")
        mPaint.style = Paint.Style.STROKE
        mPaint.strokeWidth = 3f
        mPaint.textAlign = (Paint.Align.CENTER)

        mTextPaint.textSize = 35f
        mTextPaint.color = Color.parseColor("#7A7A7A")
        mTextPaint.strokeWidth = 2f
        mTextPaint.textAlign = (Paint.Align.CENTER)

        //DashPathEffect 一参为实线  二参为虚线
        mDashPathPaint.color = Color.parseColor("#C8C8C8")
        mDashPathPaint.strokeWidth = 3f
        mDashPathPaint.pathEffect = DashPathEffect(floatArrayOf(40.px(), 67.px()), 0f)

        mDashPathVerticalPaint.color = Color.parseColor("#C8C8C8")
        mDashPathVerticalPaint.strokeWidth = 3f
        mDashPathVerticalPaint.pathEffect = DashPathEffect(floatArrayOf(40.px(), 83.px()), 0f)

        mPathMeasure = PathMeasure()
        mLinePath = Path()
        mLinePathAnim = Path()
    }


    /**
     * 关闭单个文字动画
     */
    fun closeSingleItemView(parentId: String) {
        trojan.debug("closeSingleItemView= parentId==${parentId}")
        mCloseItemPointLeoList.clear()
        mPoints.forEach {

            if (it.parentId == parentId) {
                mCloseItemPointLeoList.add(it)
            }
        }
        mCloseItemPointLeoList.forEach {
            mPoints.remove(it)
        }
        invalidate()
    }


    fun setAnimValue(value: Float, id: String) {
        trojan.debug("id= $id ")
        mAnimValue = value
        mStartViewId = id
        invalidate()
    }


    /**
     *通过id得到文案
     */
    private fun getLineText(categoryCode: String): String {
        val title = when (categoryCode) {
            "TC00000900" -> {
                //陪伴与养育
                mTextList[0]
            }

            "TC00000369" -> {
                //探索与思考
                mTextList[5]
            }

            "TC00000115" -> {
                //文学与想象
                mTextList[1]
            }

            "TC00000188" -> {
                //恋爱与家庭
                mTextList[2]
            }

            "TC00000208" -> {
                //生活与休闲
                mTextList[3]
            }

            "TC00000312" -> {
                //职业与发展
                mTextList[4]
            }

            else ->
                mTextList[4]
        }
        return title
    }


}