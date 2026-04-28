package com.sisyphe.indoormap.library.listener

interface OnMapViewLoadListener {
    /**
     * 地图图片加载完成
     */
    fun onMapViewLoadSuccess()

    /**
     * 地图图片加载失败
     */
    fun onMapViewLoadFailure()
}