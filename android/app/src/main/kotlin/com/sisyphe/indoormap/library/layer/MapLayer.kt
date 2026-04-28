package com.sisyphe.indoormap.library.layer

import android.graphics.Canvas
import android.graphics.Matrix
import android.graphics.Picture

import com.sisyphe.indoormap.library.MapView
import com.troy.Trojan
import java.lang.ref.WeakReference

/**
 * 门店图层
 */
class MapLayer(mapView: MapView) : ILayer {

    private val trojan by lazy { Trojan.getFactory(this::class.java) }

    private val mapViewReference = WeakReference(mapView)

    private val mapList = arrayListOf<Picture>()

    private var hasMeasured = false

    fun setImage(image: Picture) {
        mapList.apply {
            clear()
            add(image)
        }
        val mapView = mapViewReference.get()
        if (mapView?.width == 0) {
            mapView.viewTreeObserver?.addOnPreDrawListener {
                if (!hasMeasured) {
                    hasMeasured = true
                    initMapLayer()
                }
                true
            }
        } else {
            initMapLayer()
        }
    }

    fun getImage(): Picture? {
        return if (mapList.isNotEmpty()) {
            mapList[0]
        } else {
            null
        }
    }

    private var initZoom = 1f

    fun getInitZoom() = initZoom

    /**
     * 初始化地图图层
     */
    private fun initMapLayer() {
        val mapView = mapViewReference.get()
        if (null != mapView) {
            val zoom = if (mapList.isNotEmpty()) {
                getInitZoom(mapView.width.toFloat(), mapView.height.toFloat(), mapList[0].width.toFloat(), mapList[0].height.toFloat())
            } else {
                getInitZoom(mapView.width.toFloat(), mapView.height.toFloat(), 1F, 1F)
            }

            this.initZoom = zoom

            val floor = mapView.getCurrentFloor()
            //由于图片和手机屏幕比例问题，这里是自动计算，zoom为1倍值，需要将currentZoom与minZoom计算转换率
            val minZoom = zoom / mapView.zoomRate()

            trojan.debug("zoom: $zoom - minZoom: $minZoom")

            mapView.setCurrentZoom(zoom, 0f, 0f)
            mapView.setMinZoom(minZoom)

            //平移距离（注意切换后距离会累加，需要清零）
            //float width = mapView.getWidth() - zoom * image.getWidth();
            //float height = mapView.getHeight() - zoom * image.getHeight();
            //mapView.translate(width / 2, height / 2);
        }
    }

    /**
     * 计算缩放比
     */
    private fun getInitZoom(viewWidth: Float, viewHeight: Float, imageWidth: Float, imageHeight: Float): Float {
        val widthRatio = viewWidth / imageWidth
        val heightRatio = viewHeight / imageHeight
        if (widthRatio * imageHeight <= viewHeight) {
            return widthRatio
        } else if (heightRatio * imageWidth <= viewWidth) {
            return heightRatio
        }
        return 0f
    }

    override fun draw(canvas: Canvas, currentMatrix: Matrix) {
//        canvas.save()
        canvas.setMatrix(currentMatrix)
        mapList.forEach {
            canvas.drawPicture(it)
        }
//        canvas.restore()
    }

}