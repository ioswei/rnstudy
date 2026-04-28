package com.sisyphe.indoormap.library.layer

import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.text.TextPaint
import com.sisyphe.mobile.R
import com.sisyphe.indoormap.library.MapView
import com.sisyphe.indoormap.library.bean.MarkBean
import com.sisyphe.toolkit.px
import java.lang.ref.WeakReference

/**
 * 标记点图层
 */
class MarkerLayer(mapView: MapView, private val onMarkerLayerUpdateListener: OnMarkerLayerUpdateListener) : ILayer {

    interface OnMarkerLayerUpdateListener {
        fun onMarkerType(type: Int)
        fun onMarkerUpdate(propName: String, x: Float, y: Float)
    }

    private val mapViewReference = WeakReference(mapView)

    private val markerList = arrayListOf<MarkBean>()

    private val productLocationPaint by lazy {
        Paint().apply {
            isAntiAlias = true
        }
    }

    private val textPaint by lazy { TextPaint() }

    private val bitmap = BitmapFactory.decodeResource(mapViewReference.get()?.resources, R.drawable.lib_indoor_ic_empty_location)

    fun addMarkBean(markBean: MarkBean) {
        this.markerList.apply {
            clear()
            add(markBean)
        }
    }

    fun clearMarker() {
        markerList.clear()
    }

    override fun draw(canvas: Canvas, currentMatrix: Matrix) {
        if (markerList.isNotEmpty()) {
            markerList.forEach {
                val goal = floatArrayOf(it.pointF.x, it.pointF.y)
                currentMatrix.mapPoints(goal)
                val x = goal[0]
                val y = goal[1]

                if (0 == it.type) {
                    drawEmptyLocation(canvas, x, y)
                    onMarkerLayerUpdateListener.onMarkerType(0)
                } else {
                    val showName = if (true == it.propCode?.isNotEmpty()) {
                        it.propCode
                    } else {
                        it.zonesName
                    }
                    onMarkerLayerUpdateListener.onMarkerType(1)
                    onMarkerLayerUpdateListener.onMarkerUpdate(showName ?: "", x, y)
                }
            }
        } else {
            onMarkerLayerUpdateListener.onMarkerUpdate("", 0f, 0f)
        }
    }

    /**
     * 绘制商品定位点
     */
    private fun drawLocation(canvas: Canvas?, x: Float, y: Float, propName: String) {
        canvas?.apply {
            drawMarker(x, y, propName)
        }
    }

    private fun Canvas.drawMarker(x: Float, y: Float, propName: String) {
        drawCircle(x, y, 8.px(), productLocationPaint.apply {
            color = Color.WHITE
            style = Paint.Style.FILL
        })
        drawCircle(x, y, 6.px(), productLocationPaint.apply {
            color = Color.parseColor("#048726")
            style = Paint.Style.FILL
        })
        drawRoundRect(RectF(x - 52.px(), y - 80.px(), x + 52.px(), y - 16.px()), 6.px(), 6.px(), productLocationPaint.apply {
            color = Color.WHITE
            style = Paint.Style.FILL
        })
        drawRoundRect(RectF(x - 50.px(), y - 78.px(), x + 50.px(), y - 18.px()), 6.px(), 6.px(), productLocationPaint.apply {
            color = Color.parseColor("#048726")
            style = Paint.Style.FILL
        })
        drawRect(RectF(x - 1.5.px(), y - 78.px(), x + 1.5.px(), y), productLocationPaint.apply {
            color = Color.parseColor("#048726")
            style = Paint.Style.FILL
        })
        drawRoundRect(RectF(x - 46.px(), y - 50.px(), x + 46.px(), y - 22.px()), 4.px(), 4.px(), productLocationPaint.apply {
            color = Color.WHITE
            style = Paint.Style.FILL
        })
        drawTextOnPath("图书在这个位置", Path().apply {
            moveTo(x - 42.px(), y - 72.px())
            lineTo(x + 42.px(), y - 72.px())
            lineTo(x + 42.px(), y - 54.px())
            lineTo(x - 42.px(), y - 54.px())
            close()
        }, 0F, 12.px(), productLocationPaint.apply {
            color = Color.WHITE
            style = Paint.Style.FILL
            textSize = 12.px()
        })
        drawTextOnPath(propName, Path().apply {
            moveTo(x - 46.px(), y - 50.px())
            lineTo(x + 46.px(), y - 50.px())
            lineTo(x + 46.px(), y - 24.px())
            lineTo(x - 46.px(), y - 24.px())
            close()
        }, propName.length * 4.px(), 20.px(), productLocationPaint.apply {
            color = Color.parseColor("#333333")
            style = Paint.Style.FILL
            textSize = 16.px()
        })
    }

    /**
     * 绘制无落位信息定位点
     */
    private fun drawEmptyLocation(canvas: Canvas?, x: Float, y: Float) {
        canvas?.apply {
            drawBitmap(bitmap, x - (bitmap.width / 2), y - (bitmap.height / 2), textPaint)
        }
    }
}