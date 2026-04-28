package com.sisyphe.indoormap.library.layer

import android.graphics.Canvas
import android.graphics.Matrix

/**
 * Layer抽象层
 */
interface ILayer {

    enum class Layer {
        MAP_LAYER,
        PROP_LAYER,
        MARKER_LAYER
    }

    fun draw(canvas: Canvas, currentMatrix: Matrix)

}