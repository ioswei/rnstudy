package com.sisyphe.mirror.fragment.util.overlay

import com.amap.api.maps.model.LatLng
import com.amap.api.maps.model.Marker

/**
 * 集群对象
 */
internal class Cluster(private val latLng: LatLng) {

    private val clusterItemList = arrayListOf<RegionItem>()

    private var marker: Marker? = null

    /**
     * 添加一个气泡进集群
     */
    fun addClusterItem(clusterItem: RegionItem) {
        clusterItemList.add(clusterItem)
    }

    /**
     * 获取集群内部包含的气泡个数
     */
    fun getClusterCount(): Int {
        return clusterItemList.size
    }

    /**
     * 设置集群的 Marker 对象
     */
    fun setMarker(marker: Marker) {
        this.marker = marker
    }

    /**
     * 获取集群中所有气泡
     */
    fun getClusterList(): ArrayList<RegionItem> {
        return clusterItemList
    }

    /**
     * 获取集群的 Marker 对象
     */
    fun getMarker(): Marker? {
        return marker
    }

    /**
     * 获取集群的中心点
     */
    fun getClusterCenter(): LatLng {
        return latLng
    }
}