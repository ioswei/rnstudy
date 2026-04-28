package com.sisyphe.comments.view

import android.graphics.Paint
import android.graphics.Typeface
import android.os.Parcel
import android.text.TextPaint
import android.text.style.TypefaceSpan


class CustomTypefaceSpan(family: String?, private val newType: Typeface?) : TypefaceSpan(family) {


    override fun updateDrawState(ds: TextPaint) {
        applyCustomTypeFace(ds, newType)
    }

    override fun updateMeasureState(paint: TextPaint) {
        applyCustomTypeFace(paint, newType)
    }

    private fun applyCustomTypeFace(paint: Paint, tf: Typeface?) {
        val oldStyle: Int
        val old: Typeface = paint.typeface
        oldStyle = old.style
        val fake = oldStyle and (tf?.style ?: 0).inv()
        if ((fake and Typeface.BOLD) != 0) {
            paint.isFakeBoldText = true
        }
        if ((fake and Typeface.ITALIC) != 0) {
            paint.textSkewX = -0.25f
        }
        paint.typeface = tf
    }

    override fun writeToParcel(parcel: Parcel, flags: Int) {
        super.writeToParcel(parcel, flags)
    }

    override fun describeContents(): Int {
        return 0
    }

}