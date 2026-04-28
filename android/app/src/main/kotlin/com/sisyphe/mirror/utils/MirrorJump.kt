package com.sisyphe.mirror.utils

import com.alibaba.android.arouter.launcher.ARouter
import com.sisyphe.gaea.entity.StoreInfoEntity
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router

object MirrorJump {
    /**
     * 跳转镜像店店铺首页
     * @param stationCode:镜像店店铺编码
     * @since注意：修改时请同步修改ExternalInjectImpl，JumpActionUtil（非同模块，不做跨模块处理）
     */
    fun jumpMirrorStoreHome(stationCode: String, stationType: StoreInfoEntity.StationType, mirrorFrom: StoreInfoEntity.MirrorFrom = StoreInfoEntity.MirrorFrom.NORMAL) {
        ARouter.getInstance().build(Router.ActivityScope.mirrorStoreHome)
            .withString(CommonConstant.BundleKey.STATION_CODE, stationCode)
            .withSerializable(CommonConstant.BundleKey.JUMP_MIRROR_FROM, mirrorFrom)
            .withSerializable(CommonConstant.BundleKey.STORE_CURRENT_TYPE, stationType)
            .navigation()
    }

    /**
     * 跳转问闻镜像店店铺首页
     * @param stationCode:镜像店店铺编码
     * @since 注意：修改时请同步修改ExternalInjectImpl，JumpActionUtil（非同模块，不做跨模块处理）
     */
    fun jumpMirrorWinWillStoreHome(stationCode: String, mirrorFrom: StoreInfoEntity.MirrorFrom = StoreInfoEntity.MirrorFrom.NORMAL) {
        ARouter.getInstance().build(Router.ActivityScope.winWillStoreHome)
            .withString(CommonConstant.BundleKey.STATION_CODE, stationCode)
            .withSerializable(CommonConstant.BundleKey.JUMP_MIRROR_FROM, mirrorFrom)
            .navigation()
    }

    /**
     * 跳转旅行店店铺首页
     * @param stationCode:旅行店店铺编码
     */
    fun jumpMirrorTravelStoreHome(stationCode: String, mirrorFrom: StoreInfoEntity.MirrorFrom = StoreInfoEntity.MirrorFrom.NORMAL) {
        ARouter.getInstance().build(Router.ActivityScope.travelStoreHome)
            .withString(CommonConstant.BundleKey.STATION_CODE, stationCode)
            .withSerializable(CommonConstant.BundleKey.JUMP_MIRROR_FROM, mirrorFrom)
            .navigation()
    }
}