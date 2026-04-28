package com.sisyphe.framework.animation

import android.graphics.Camera
import android.view.animation.Animation
import android.view.animation.Transformation

class RotateAnimation : Animation() {

    private var centerX = 0F

    private var centerY = 0F

    private val camera = Camera()

    var animationListener: (Float) -> Unit = { }

    override fun initialize(width: Int, height: Int, parentWidth: Int, parentHeight: Int) {
        super.initialize(width, height, parentWidth, parentHeight)
        centerX = width / 2F
        centerY = height / 2F
    }

    override fun applyTransformation(interpolatedTime: Float, t: Transformation?) {
        super.applyTransformation(interpolatedTime, t)
        animationListener.invoke(interpolatedTime)
        val matrix = t?.matrix
        with(camera) {
            save()
            setLocation(0F, 0F, 360F)
            rotateY(180 * interpolatedTime)
            translate(0F, 0F, 0F)
            getMatrix(matrix)

            val floatArray = FloatArray(9)
            matrix?.getValues(floatArray)

            val scale = if (.5F < interpolatedTime) {
                1.5F - interpolatedTime / 2
            } else {
                1F + interpolatedTime / 2
            }

            floatArray[6] = 0F
            floatArray[7] = 0F
            floatArray[8] = scale

            matrix?.setValues(floatArray)

            matrix?.preTranslate(-centerX, -centerY)
            matrix?.postTranslate(centerX, centerY)

            restore()
        }
    }

}