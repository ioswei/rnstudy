package com.sisyphe.indoormap.library.utils

import android.graphics.Bitmap
import android.graphics.Picture
import android.graphics.PointF
import android.graphics.Rect
import kotlin.math.atan2
import kotlin.math.pow
import kotlin.math.sqrt

/**
 * the distance between two points
 */
internal fun getDistanceBetweenTwoPoints(x1: Float, y1: Float, x2: Float, y2: Float): Float {
    return sqrt((x2 - x1).pow(2f) + (y2 - y1).pow(2f))
}

/**
 * get degree between two points
 */
internal fun getDegreeBetweenTwoPoints(x1: Float, y1: Float, x2: Float, y2: Float): Float {
    val radians = atan2((y1 - y2), (x1 - x2))
    return Math.toDegrees(radians.toDouble()).toFloat()
}

/**
 * The coordinates of the midpoint between two points are obtained
 */
internal fun getMidPointBetweenTwoPoints(x1: Float, y1: Float, x2: Float, y2: Float): PointF {
    return PointF((x1 + x2) / 2, (y1 + y2) / 2)
}

/**
 * bitmap to picture
 */
internal fun getPictureFromBitmap(bitmap: Bitmap): Picture {
    val picture = Picture()
    val canvas = picture.beginRecording(bitmap.width, bitmap.height)
    val dstRect = Rect(0, 0, bitmap.width, bitmap.height)
    canvas.drawBitmap(bitmap, null, dstRect, null)
    picture.endRecording()
    return picture
}