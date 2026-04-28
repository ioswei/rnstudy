package com.sisyphe.mirror.fragment.util.overlay

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color
import android.os.SystemClock
import android.view.animation.LinearInterpolator
import com.amap.api.maps.AMap
import com.amap.api.maps.model.BitmapDescriptorFactory
import com.amap.api.maps.model.Circle
import com.amap.api.maps.model.CircleOptions
import com.amap.api.maps.model.LatLng
import com.amap.api.maps.model.Marker
import com.amap.api.maps.model.MarkerOptions
import com.sisyphe.framework.Cache
import com.sisyphe.framework.location
import com.sisyphe.mirror.fragment.view.MirrorStoreAvatarMarkerView
import com.sisyphe.toolkit.convertToBitmap
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.math.BigDecimal
import java.math.RoundingMode
import java.util.Timer
import java.util.TimerTask

/**
 * 头像覆盖物工具
 *
 * 头像地图气泡 @see [com.sisyphe.mirror.fragment.view.MirrorStoreAvatarMarkerView]
 */
class AvatarOverlay(private val context: Context, private val aMap: AMap) : CoroutineScope by MainScope() {

    /**
     * 地图头像气泡
     */
    private var avatarMarker: Marker? = null

    /**
     * 用户定位经纬度
     */
    private var latLng: LatLng? = null

    private var start = 0L

    private val interpolator by lazy { LinearInterpolator() }

    private var circleTask: TimerTask? = null

    private val mTimer = Timer()

    private var ac: Circle? = null

    private var c: Circle? = null

    fun getLatLng(): LatLng? {
        return latLng
    }

    /**
     * 启动定位
     */
    private fun startUpLocation() {
        context.location {
            latLng = LatLng(it.latitude, it.longitude, true)
            pinAvatarToMap(latLng!!)
        }
    }

    /**
     * 在定位头像层渲染头像光环
     */
    private fun pinHaloToMap(latLng: LatLng, accuracy: Float) {
        val insideRadius = 200.0
        val outSideRadius = 200.0
        if (null == ac) {
            ac = aMap.addCircle(
                CircleOptions().center(latLng)
                    .fillColor(Color.argb(72, 129, 196, 151))
//                    .radius(accuracy.toDouble() / 2)
                    .radius(insideRadius)
                    .strokeWidth(0f)
            )
        } else {
            ac?.center = latLng
//            ac?.radius = accuracy.toDouble() / 2
            ac?.radius = insideRadius
        }

        if (null == c) {
            c = aMap.addCircle(
                CircleOptions().center(latLng)
                    .fillColor(Color.argb(80, 129, 196, 151))
//                    .radius(accuracy.toDouble() / 2)
                    .radius(outSideRadius)
                    .strokeWidth(0f)
            )
        } else {
            c?.center = latLng
//            c?.radius = accuracy.toDouble() / 2
            c?.radius = outSideRadius
        }

        scaleCircle(c!!)
    }

    private fun pinAvatarToMap(latLng: LatLng) {
        getAvatarFromUrl {
            avatarMarker?.remove()
            avatarMarker?.destroy()

            avatarMarker = aMap.addMarker(
                MarkerOptions().apply {
                    position(LatLng(latLng.latitude, latLng.longitude))
                    draggable(false)
                    isFlat = false
                    anchor(0.5f, 0.5f)
                    icon(BitmapDescriptorFactory.fromView(MirrorStoreAvatarMarkerView(context).apply {
                        setData(it)
                    }))
                })

            avatarMarker?.setToTop()
        }
    }

    /**
     * 将头像地址转换成 Bitmap
     */
    private fun getAvatarFromUrl(block: (Bitmap?) -> Unit) {
        launch(Dispatchers.IO) {
            val avatarBitmap = Cache.userInfo?.avatarUrl?.convertToBitmap()
            withContext(Dispatchers.Main) {
                block(avatarBitmap)
            }
        }
    }

    /**
     * 刷新头像位置
     */
    fun refreshAvatarPosition() {
        startUpLocation()
    }

    /**
     * 释放资源
     */
    fun destroy() {
        avatarMarker?.remove()
        avatarMarker?.destroy()
        avatarMarker = null

        circleTask?.cancel()
        circleTask = null

        mTimer.cancel()
        mTimer.purge()
    }

    private fun scaleCircle(circle: Circle) {
        start = SystemClock.uptimeMillis()
        circleTask = CircleTask(circle, 2000L)
        mTimer.schedule(circleTask, 0, 30)
    }

    inner class CircleTask(private val circle: Circle, rate: Long) : TimerTask() {

        private var r = 0.0

        private var duration = 1000L

        init {
            r = circle.radius
            if (0 < rate) {
                this.duration = rate
            }
        }

        override fun run() {
            try {
                val elapsed = SystemClock.uptimeMillis() - start
                val input = BigDecimal(elapsed).divide(BigDecimal(duration), 2, RoundingMode.HALF_EVEN).toFloat()
                val t = interpolator.getInterpolation(input)
                val r1 = (t + 1) * r
                circle.radius = r1
                if (2 < input) {
                    start = SystemClock.uptimeMillis()
                }
            } catch (ignore: Exception) {
            }
        }
    }

}