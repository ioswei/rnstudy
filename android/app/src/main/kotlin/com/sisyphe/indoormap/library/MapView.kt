package com.sisyphe.indoormap.library

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.Matrix
import android.graphics.Picture
import android.graphics.PointF
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.SurfaceHolder
import android.view.SurfaceView
import android.view.View
import com.pocket.doraemon.statusBarHeight
import com.sisyphe.indoormap.library.layer.ILayer
import com.sisyphe.indoormap.library.layer.MapLayer
import com.sisyphe.indoormap.library.layer.MarkerLayer
import com.sisyphe.indoormap.library.listener.OnMapViewLoadListener
import com.sisyphe.indoormap.library.utils.getDegreeBetweenTwoPoints
import com.sisyphe.indoormap.library.utils.getDistanceBetweenTwoPoints
import com.sisyphe.indoormap.library.utils.getMidPointBetweenTwoPoints
import com.sisyphe.indoormap.library.utils.getPictureFromBitmap
import kotlin.math.acos

/**
 * 地图 View
 */
class MapView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : SurfaceView(context, attrs), Runnable, SurfaceHolder.Callback {

    private companion object {
        /**
         * no touch
         */
        private const val TOUCH_STATE_NO = 0

        /**
         * one point scroll
         */
        private const val TOUCH_STATE_SCROLL = 1

        /**
         * two points scale
         */
        private const val TOUCH_STATE_SCALE = 2

        /**
         * two points rotate
         */
        private const val TOUCH_STATE_ROTATE = 3

        /**
         * two points touch
         */
        private const val TOUCH_STATE_TWO_POINTED = 4

        /**
         * max zoom
         */
        private const val ZOOM_MAX = 5f

        /**
         * min zoom
         */
        private const val ZOOM_MIN = .5f

        /**
         * current zoom
         */
        private const val ZOOM_CURRENT = 1.0f
    }

    /**
     * 画布背景颜色
     */
    private var mBackgroundColor = Color.parseColor("#25262D")

    /**
     * 图层最小缩放倍数
     */
    private var minZoom = ZOOM_MIN

    /**
     * 图层最大缩放倍数
     */
    private var maxZoom = ZOOM_MAX

    /**
     * 图层当前缩放倍数
     */
    private var currentZoom = ZOOM_CURRENT

    /**
     * 图层集合
     */
    val layers = linkedMapOf<ILayer.Layer, ILayer>()

    private var onMapViewLoadListener: OnMapViewLoadListener? = null

    private var onMapViewStateChangeListener: () -> Unit = {}

    private var onClickListener: () -> Unit = {}

    /**
     * 默认触摸状态
     */
    private var currentTouchState: Int = TOUCH_STATE_NO

    private var isMapLoadFinish = false

    /**
     * 手指按下的点
     */
    private val startTouch = PointF()

    /**
     * 手指抬起的点
     */
    private val lastMove = PointF()

    private var mid = PointF()

    private val saveMatrix by lazy { Matrix() }

    private val currentMatrix by lazy { Matrix() }

    private var saveZoom = 0f

    private var currentRotateDegrees = 0.0f

    private var saveRotateDegrees = 0.0f

    private var oldDist = 0f

    private var oldDegree = 0f

    private var isScaleAndRotateTogether = true

    /**
     * 当前楼层
     */
    private var currentFloor: Int = 1

    init {
        holder.addCallback(this)
    }

    override fun surfaceCreated(holder: SurfaceHolder) {
        refresh()
    }

    override fun surfaceChanged(holder: SurfaceHolder, format: Int, width: Int, height: Int) {
    }

    override fun surfaceDestroyed(holder: SurfaceHolder) {
    }

    fun setBackgroundColor(colorVal: String) {
        mBackgroundColor = Color.parseColor(colorVal)
    }

    fun resetMatrix() {
        currentMatrix.reset()
    }

    /**
     * 刷新 MapView
     */
    fun refresh() {
        val canvas = holder.lockCanvas()
        if (canvas != null) {
            canvas.drawColor(mBackgroundColor)
            if (isMapLoadFinish) {
                layers.forEach { (_, layer) ->
                    canvas.save()
                    layer.draw(canvas, currentMatrix)
                    canvas.restore()
                }
            }
            holder.unlockCanvasAndPost(canvas)
        }
    }

    /**
     * 加载地图图片
     */
    fun loadMap(bitmap: Bitmap) {
        loadMap(getPictureFromBitmap(bitmap))
    }

    /**
     * 加载地图图片
     */
    private fun loadMap(picture: Picture) {
        isMapLoadFinish = false
        val mapLayer = layers[ILayer.Layer.MAP_LAYER] as MapLayer?
        mapLayer?.setImage(picture)
        onMapViewLoadListener?.onMapViewLoadSuccess()
        isMapLoadFinish = true

        animateMapView()

        resetMapToCenter()

        refresh()
    }

    fun clearMarker() {
        val markerLayer = layers[ILayer.Layer.MARKER_LAYER] as MarkerLayer?
        markerLayer?.clearMarker()
        refresh()
    }

    override fun run() {

    }

    /**
     * 将地图坐标转换为屏幕坐标
     */
    private fun convertMapXYToScreenXY(x: Float, y: Float): FloatArray {
        val invertMatrix = Matrix()
        val value = floatArrayOf(x, y)
        currentMatrix.invert(invertMatrix)
        invertMatrix.mapPoints(value)
        return value
    }

    override fun setVisibility(visibility: Int) {
        super.setVisibility(visibility)
        when (visibility) {
            View.VISIBLE -> {
                refresh()
            }

            View.INVISIBLE -> {

            }

            View.GONE -> {

            }
        }
    }

    /**
     * 添加图层
     */
    fun addLayer(layerType: ILayer.Layer, layer: ILayer) {
        layers[layerType] = layer
    }

    inline fun <reified T> getLayer(layer: ILayer.Layer): T? {
        return layers[layer] as T?
    }

    fun translate(x: Float, y: Float) {
        currentMatrix.postTranslate(x, y)
    }

    /**
     * 设置地图中心点
     */
    fun mapCenterWithPoint(x: Float, y: Float) {
        val goal = floatArrayOf(x, y)
        currentMatrix.mapPoints(goal)
        val deltaX = width / 2 - goal[0]
        val deltaY = height / 2 - goal[1]
        currentMatrix.postTranslate(deltaX, deltaY)
    }

    fun resetMapToCenter() {
        mapCenterWithPoint(1720F, 2600F + statusBarHeight())
        refresh()
    }

    fun animateMapView() {
        currentMatrix.setRotate(0F, width / 2F, height / 2F)
        currentMatrix.postTranslate(0F, 0F)
        currentMatrix.postScale(.3F, .3F, width / 4F, height / 4F)
        currentZoom = .3F
//        setCurrentZoom(.3F, width / 4F, height / 4F)
        resetMapToCenter()
        refresh()

        isActionChange = false
    }

    fun getCurrentRotateDegrees(): Float {
        return currentRotateDegrees
    }

    /**
     * 设置旋转角度
     */
    private fun setCurrentRotateDegrees(degrees: Float) {
        mapCenterWithPoint(getMapWidth() / 2, getMapHeight() / 2)
        setCurrentRotateDegrees(degrees, (width / 2).toFloat(), (height / 2).toFloat())
    }

    /**
     * 设置旋转角度
     */
    private fun setCurrentRotateDegrees(degrees: Float, x: Float, y: Float) {
        currentMatrix.postRotate(degrees - currentRotateDegrees, x, y)
        currentRotateDegrees = degrees % 360
        currentRotateDegrees = if (currentRotateDegrees > 0) currentRotateDegrees else currentRotateDegrees + 360
    }

    fun getCurrentFloor(): Int {
        return currentFloor
    }

    fun setCurrentFloor(floor: Int) {
        currentFloor = floor
    }

    fun getCurrentZoom(): Float {
        return currentZoom
    }

    fun setCurrentZoom(zoom: Float) {
        setCurrentZoom(zoom, (width / 2).toFloat(), (height / 2).toFloat())
    }

    fun setCurrentZoom(zoom: Float, x: Float, y: Float) {
        currentMatrix.postScale(zoom / currentZoom, zoom / currentZoom, x, y)
        currentZoom = zoom
        refresh()
    }

    /**
     * 触摸时设置缩放和旋转是否在一起
     */
    fun setScaleAndRotateTogether(scaleAndRotateTogether: Boolean) {
        isScaleAndRotateTogether = scaleAndRotateTogether
    }

    fun setMaxZoom(maxZoom: Float) {
        this.maxZoom = maxZoom
    }

    fun setMinZoom(minZoom: Float) {
        this.minZoom = minZoom
    }

    fun setCurrentTranslate(x: Float, y: Float) {
        currentMatrix.postTranslate(x, y)
    }

    private fun midPoint(event: MotionEvent): PointF {
        return getMidPointBetweenTwoPoints(
            event.getX(0), event.getY(0), event.getX(1), event.getY(1)
        )
    }

    private fun distance(event: MotionEvent, mid: PointF): Float {
        return getDistanceBetweenTwoPoints(
            event.getX(0), event.getY(0), mid.x, mid.y
        )
    }

    private fun rotation(event: MotionEvent, mid: PointF): Float {
        return getDegreeBetweenTwoPoints(
            event.getX(0), event.getY(0), mid.x, mid.y
        )
    }

    private fun getMapWidth(): Float {
        return (layers[ILayer.Layer.MAP_LAYER] as MapLayer).getImage()?.width?.toFloat() ?: 0f
    }

    private fun getMapHeight(): Float {
        return (layers[ILayer.Layer.MAP_LAYER] as MapLayer).getImage()?.height?.toFloat() ?: 0f
    }

    /**
     *重置地图图层
     */
    fun restMapLayer() {
//        mapLayer = null
        layers.remove(ILayer.Layer.MAP_LAYER)
        layers.clear()
        isMapLoadFinish = false
        minZoom = ZOOM_MIN
        maxZoom = ZOOM_MAX
//        startTouch = PointF()
//        lastMove = PointF()
        mid = PointF()
//        saveMatrix = Matrix()
        saveMatrix.reset()
//        currentMatrix = Matrix()
        currentMatrix.reset()
        currentZoom = ZOOM_CURRENT
        saveZoom = 0f
        currentRotateDegrees = 0.0f
        saveRotateDegrees = 0.0f
        currentTouchState = TOUCH_STATE_NO
        oldDist = 0f
        oldDegree = 0f
        isScaleAndRotateTogether = true
    }

    fun zoomRate(): Float {
        return ZOOM_CURRENT / ZOOM_MIN
    }

    fun setMapViewListener(onMapViewLoadListener: OnMapViewLoadListener?) {
        this.onMapViewLoadListener = onMapViewLoadListener
    }

    fun setOnMapViewRefreshListener(onMapViewRefreshListener: (Boolean) -> Unit) {
//        this.onMapViewRefreshListener = onMapViewRefreshListener
    }

    fun setOnMapViewStateChangeListener(onMapViewStateChangeListener: () -> Unit) {
        this.onMapViewStateChangeListener = onMapViewStateChangeListener
    }

    fun setOnClickListener(onClickListener: () -> Unit) {
        this.onClickListener = onClickListener
    }

    override fun performClick(): Boolean {
        onClickListener()
        return super.performClick()
    }

    private var isActionChange = false

    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (!isMapLoadFinish) {
            return false
        }
        val newDist: Float
        val newDegree: Float
        when (event.action and MotionEvent.ACTION_MASK) {
            MotionEvent.ACTION_DOWN -> {
                performClick()

                saveMatrix.set(currentMatrix)
                startTouch[event.x] = event.y
                lastMove[event.x] = event.y
                currentTouchState = TOUCH_STATE_SCROLL
            }

            MotionEvent.ACTION_POINTER_DOWN -> {
                if (event.pointerCount == 2) {
                    saveMatrix.set(currentMatrix)
                    saveZoom = currentZoom
                    saveRotateDegrees = currentRotateDegrees
                    startTouch[event.getX(0)] = event.getY(0)
                    currentTouchState = TOUCH_STATE_TWO_POINTED
                    mid = midPoint(event)
                    oldDist = distance(event, mid)
                    oldDegree = rotation(event, mid)
                }
            }

            MotionEvent.ACTION_UP -> {
                currentTouchState = TOUCH_STATE_NO
            }

            MotionEvent.ACTION_POINTER_UP -> {
                currentTouchState = TOUCH_STATE_NO

                if (isActionChange) {
                    onMapViewStateChangeListener()
                }
            }

            MotionEvent.ACTION_MOVE -> {
//                if (abs(event.x - lastMove.x) > 0 && abs(event.y - lastMove.y) > 0) {
                if ((event.x != lastMove.x) || (event.y != lastMove.y)) {
                    isActionChange = true
                    when (currentTouchState) {
                        TOUCH_STATE_SCROLL -> {
                            currentMatrix.set(saveMatrix)
                            currentMatrix.postTranslate(event.x - startTouch.x, event.y - startTouch.y)
                            refresh()
                        }

                        TOUCH_STATE_TWO_POINTED -> {
                            if (!isScaleAndRotateTogether) {
                                val x = oldDist
                                val y = getDistanceBetweenTwoPoints(
                                    event.getX(0),
                                    event.getY(0), startTouch.x, startTouch.y
                                )
                                val z = distance(event, mid)
                                val cos = (x * x + y * y - z * z) / (2 * x * y)
                                val degree = Math.toDegrees(acos(cos.toDouble())).toFloat()
                                if (degree < 120 && degree > 45) {
                                    oldDegree = rotation(event, mid)
                                    currentTouchState = TOUCH_STATE_ROTATE
                                } else {
                                    oldDist = distance(event, mid)
                                    currentTouchState = TOUCH_STATE_SCALE
                                }
                            } else {
                                currentMatrix.set(saveMatrix)
                                newDist = distance(event, mid)
                                newDegree = rotation(event, mid)
                                val rotate = newDegree - oldDegree
                                var scale = newDist / oldDist
                                if (scale * saveZoom < minZoom) {
                                    scale = minZoom / saveZoom
                                } else if (scale * saveZoom > maxZoom) {
                                    scale = maxZoom / saveZoom
                                }
                                currentZoom = scale * saveZoom
                                currentRotateDegrees = ((newDegree - oldDegree + currentRotateDegrees) % 360)
                                currentMatrix.postScale(scale, scale, mid.x, mid.y)
                                currentMatrix.postRotate(rotate, mid.x, mid.y)
                                refresh()
                            }
                        }

//                        TOUCH_STATE_SCALE -> {
//                            currentMatrix.set(saveMatrix)
//                            newDist = distance(event, mid)
//                            var scale = newDist / oldDist
//
//                            if (scale * saveZoom < minZoom) {
//                                scale = minZoom / saveZoom
//                            } else if (scale * saveZoom > maxZoom) {
//                                scale = maxZoom / saveZoom
//                            }
//                            currentZoom = scale * saveZoom
//
//                            currentMatrix.postScale(scale, scale, mid.x, mid.y)
//                            refresh()
//                        }

//                        TOUCH_STATE_ROTATE -> {
//                            currentMatrix.set(saveMatrix)
//                            newDegree = rotation(event, mid)
//
//                            val rotate = newDegree - oldDegree
//
//                            currentRotateDegrees = (rotate + saveRotateDegrees) % 360
//                            currentRotateDegrees = if (currentRotateDegrees > 0) currentRotateDegrees else currentRotateDegrees + 360
//                            currentMatrix.postRotate(rotate, mid.x, mid.y)
//                            refresh()
//                        }

                        else -> {
                        }
                    }
                    lastMove[event.x] = event.y
                }
            }

            else -> {
            }
        }
        return true
    }
}