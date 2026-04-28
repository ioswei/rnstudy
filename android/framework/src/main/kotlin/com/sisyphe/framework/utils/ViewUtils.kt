@file:JvmName("ViewUtil")
@file:JvmMultifileClass

package com.sisyphe.framework.utils

import android.graphics.drawable.Drawable
import android.widget.TextView
import androidx.core.content.res.ResourcesCompat
import com.sisyphe.toolkit.roundPx


/**
 * 简化设置drawable流程
 */
fun TextView.setDrawable(
    leftDrawable: Drawable? = null,
    topDrawable: Drawable? = null,
    rightDrawable: Drawable? = null,
    bottomDrawable: Drawable? = null,
    drawablePadding: Float? = null
) {

    leftDrawable?.setBounds(0, 0, leftDrawable.minimumWidth, leftDrawable.minimumHeight)
    topDrawable?.setBounds(0, 0, topDrawable.minimumWidth, topDrawable.minimumHeight)
    rightDrawable?.setBounds(0, 0, rightDrawable.minimumWidth, rightDrawable.minimumHeight)
    bottomDrawable?.setBounds(0, 0, bottomDrawable.minimumWidth, bottomDrawable.minimumHeight)

    setCompoundDrawables(leftDrawable, topDrawable, rightDrawable, bottomDrawable)
    drawablePadding?.let { compoundDrawablePadding = it.roundPx() }
}

/**
 * 简化设置drawable流程
 */
fun TextView.setDrawableRes(
    leftDrawableRes: Int? = null,
    topDrawableRes: Int? = null,
    rightDrawableRes: Int? = null,
    bottomDrawableRes: Int? = null,
    drawablePadding: Float? = null
) {

    val leftDrawable = leftDrawableRes?.let { ResourcesCompat.getDrawable(context.resources, it, null) }
    leftDrawable?.setBounds(0, 0, leftDrawable.minimumWidth, leftDrawable.minimumHeight)

    val topDrawable = topDrawableRes?.let { ResourcesCompat.getDrawable(context.resources, it, null) }
    topDrawable?.setBounds(0, 0, topDrawable.minimumWidth, topDrawable.minimumHeight)

    val rightDrawable = rightDrawableRes?.let { ResourcesCompat.getDrawable(context.resources, it, null) }
    rightDrawable?.setBounds(0, 0, rightDrawable.minimumWidth, rightDrawable.minimumHeight)

    val bottomDrawable = bottomDrawableRes?.let { ResourcesCompat.getDrawable(context.resources, it, null) }
    bottomDrawable?.setBounds(0, 0, bottomDrawable.minimumWidth, bottomDrawable.minimumHeight)

    setCompoundDrawables(leftDrawable, topDrawable, rightDrawable, bottomDrawable)
    drawablePadding?.let { compoundDrawablePadding = it.roundPx() }
}
