package com.sisyphe.mirror.fragment.util.overlay

import com.amap.api.maps.model.LatLng
import com.sisyphe.gaea.entity.StoreInfoEntity

/**
 * 单个气泡对象
 */
class RegionItem(private val latLng: LatLng, private var storeInfoEntity: StoreInfoEntity) : ClusterItem {

    override fun getPosition(): LatLng {
        return latLng
    }

    fun getStoreInfoEntity(): StoreInfoEntity {
        return storeInfoEntity
    }

}