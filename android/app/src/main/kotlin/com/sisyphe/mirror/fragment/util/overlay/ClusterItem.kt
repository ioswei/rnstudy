package com.sisyphe.mirror.fragment.util.overlay

import com.amap.api.maps.model.LatLng

/**
 * 气泡集群扩展口
 */
internal interface ClusterItem {

    /**
     * 获取气泡集群经纬度
     */
    fun getPosition(): LatLng
}