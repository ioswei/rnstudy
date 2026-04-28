package com.sisyphe.indoormap.library.layer

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Typeface
import android.text.TextPaint
import com.pocket.doraemon.screenDpi
import com.poseidon.Poseidon
import com.sisyphe.framework.MirrorStoreType
import com.sisyphe.indoormap.library.MapView
import com.sisyphe.indoormap.library.bean.MarkBean
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.px
import java.io.File
import java.lang.ref.WeakReference

/**
 * 道具图层
 */
class PropLayer(mapView: MapView, storeType: MirrorStoreType) : ILayer {

    private val mapViewReference = WeakReference(mapView)

    private var mStoreType: MirrorStoreType? = null

    private val propList = arrayListOf<MarkBean>()

    private var radiusMark = 0f

    private val icoPaint by lazy { Paint() }

    private val textPaint by lazy { TextPaint() }

    private val markTextPaint by lazy { TextPaint() }

    init {
        this.mStoreType = storeType
        initLayer()
    }

    private fun initLayer() {
        radiusMark = 10f.px()

        //文字画笔
        textPaint.isAntiAlias = true
        textPaint.isDither = true
        textPaint.style = Paint.Style.FILL_AND_STROKE
        textPaint.color = if (mStoreType == MirrorStoreType.WinWill) {
            Color.parseColor("#E6FFFFFF")
        } else {
            Color.BLACK
        }
        when {
            screenDpi > 600 -> {
                textPaint.textSize = 7f.px()
            }

            screenDpi > 520 -> {
                textPaint.textSize = 8f.px()
            }

            else -> {
                textPaint.textSize = radiusMark
            }
        }

        //描点画笔
        icoPaint.isAntiAlias = true
        icoPaint.isDither = true
        icoPaint.style = Paint.Style.FILL_AND_STROKE

        //描点文字画笔
        markTextPaint.isAntiAlias = true
        markTextPaint.isDither = true
        markTextPaint.style = Paint.Style.FILL_AND_STROKE
        markTextPaint.textAlign = Paint.Align.CENTER
        markTextPaint.color = Color.WHITE
        markTextPaint.isFakeBoldText = true
//        markTextPaint.typeface = mapViewReference.get()?.context?.resources?.getFont(R.font.lego_internal_source_han_serif_cn_bold)
        val fontPath = Poseidon.getString(CommonConstant.SpKey.NotoSerifSC_Bold, "")
        if (fontPath.isNotEmpty() && File(fontPath).exists() && File(fontPath).isFile) {
            markTextPaint.typeface = Typeface.createFromFile(fontPath)
        }
    }

    fun insertPropList(propList: List<MarkBean>) {
        this.propList.apply {
            clear()
            addAll(propList)
        }
    }

    override fun draw(canvas: Canvas, currentMatrix: Matrix) {
        canvas.save()
        propList.forEach {
            val goal = floatArrayOf(it.pointF.x, it.pointF.y)
            currentMatrix.mapPoints(goal)
            val x = goal[0]
            val y = goal[1]

            if ((mapViewReference.get()?.getCurrentZoom() ?: 1f) > 2.0f && 1 != it.type) {
                /* 只渲染道具，并且缩放大于1.3时才显示 */
                it.propCode?.let { name ->
                    canvas.drawText(name, x - radiusMark, y + radiusMark / 4, textPaint)
                }
            }
        }
        canvas.restore()

//            canvas.save()
//            for (i in marks.indices) {
//                val markBean = marks[i]
//                val type = markBean.type
//                val markName = if (type == 1) {
//                    markBean.zonesName
//                } else {
//                    markBean.propCode
//                }
//
        //注意：此处需要使用锚点对象，因为在多个道具号或者区位的时候这里需要取第一个值，而锚点对象就是取的第一个
//                val zonesName = markPointBean?.zonesName
//                val propCode = markPointBean?.propCode
        //解析需要锚点的坐标
//                val pointF = markPointBean?.pointF
//                val goal = floatArrayOf(pointF?.x ?: 0f, pointF?.y ?: 0f)
//                currentMatrix.mapPoints(goal)
//                val x = goal[0]
//                val y = goal[1]
//
//                if (
//                    (1 == type && true == markName?.isNotEmpty() && true == zonesName?.isNotEmpty() && markName == zonesName)
//                    || (2 == type && true == markName?.isNotEmpty() && true == propCode?.isNotEmpty() && markName == propCode)
//                ) {
//                    drawLocation(canvas, x, y, markName)
//                }


//                if (
//                    (1 == type && true == markName?.isNotEmpty() && true == zonesName?.isNotEmpty() && markName == zonesName)
//                    || (2 == type && true == markName?.isNotEmpty() && true == propCode?.isNotEmpty() && markName == propCode)
//                ) {
////                    bmpMark?.let { bmp ->
////                        canvas?.drawBitmap(bmp, x - (bmpMark?.width?.div(2) ?: 0), y - (bmpMark?.height ?: 0) + 4.roundPx(), icoPaint)
////                    }
//
//                    //区位不用绘制文字
//                    if (type == 1) {
//                        markTextPaint.textSize = 7f.px()
//                    } else {
//                        markTextPaint.textSize = 10f.px()
//                    }
//
//                    //处理文字绘制到表情图片中间显示
//                    val bmpMarkWidth = bmpMark?.width ?: 0
//                    val leftVal = x - (radiusMark + radiusMark / 2)
//                    val rightVal = leftVal + bmpMarkWidth
//                    val rectF = Rect(leftVal.toInt(), 0, rightVal.toInt(), 0)
//                    val offsetX = rectF.centerX().toFloat() - 3.roundPx()
//                    val offsetY = (y + radiusMark / 4) - 26.roundPx()
//
////                    markName.let { name ->
////                        canvas?.drawText(name, offsetX, offsetY, markTextPaint)
////                    }
//                }
//            }
//            canvas.restore()
    }

}