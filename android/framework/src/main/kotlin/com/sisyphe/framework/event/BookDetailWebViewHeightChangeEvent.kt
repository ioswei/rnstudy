package com.sisyphe.framework.event

import android.view.View

data class BookDetailWebViewHeightChangeEvent<out T : View>(val height: Float, val webView: T)