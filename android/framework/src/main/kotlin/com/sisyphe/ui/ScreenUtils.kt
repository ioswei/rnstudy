package com.sisyphe.ui

import android.content.res.Resources
import android.util.TypedValue

internal fun dp2px(dp: Float) = TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, dp, Resources.getSystem().displayMetrics).toInt()
