package com.sisyphe.market.view.themebook.utils

import kotlin.math.cos
import kotlin.math.sin

class PositionUtil {

    fun getPositionSize(x_center: Int, y_center: Int, diameter: Int, currentAngle: Int): ItemPosition {
        val X: Int
        val Y: Int
        if (currentAngle != 0 && currentAngle != 180 && currentAngle != 360) {
            val cosData = cos(Math.PI * currentAngle / 180)
            val sinData = sin(Math.PI * currentAngle / 180)
            //算直径X
            X = x_center + (diameter * cosData).toInt()
            //算直径Y
            Y = y_center + (diameter * sinData).toInt()
        } else {
            if (currentAngle == 0 || currentAngle == 360) {
                X = x_center + diameter
                Y = y_center
            } else {
                Y = y_center
                X = x_center - diameter
            }
        }
        return ItemPosition(X, Y)
    }

    class ItemPosition(var x: Int, var y: Int)




}