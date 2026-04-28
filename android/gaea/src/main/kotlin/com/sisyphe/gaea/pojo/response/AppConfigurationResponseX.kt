package com.sisyphe.gaea.pojo.response

import com.gaea.ext.exec.entity.SuperResponse
import kotlinx.serialization.Serializable

@Serializable
data class AppConfigurationResponseX(var data: DataBean = DataBean()) : SuperResponse() {

    @Serializable
    data class DataBean(
        var enabledGreyStyle: Boolean = false,
        var prepaidCardConfig: PrepaidCardConfig? = null,
        val productQueryConfig: ProductQueryConfig = ProductQueryConfig(),
        val aiConfig: BetaUserConfig = BetaUserConfig(),
    )

    /**
     * 卡包配置
     */
    @Serializable
    data class PrepaidCardConfig(
        /**
         * 是否开启实名认证配置
         */
        var enableRealNameAuthn: Boolean = false
    )

    @Serializable
    data class ProductQueryConfig(
        /**
         * 是否跳转新商详页
         */
        val enableBookNewProductDetail: Boolean = true
    )

    @Serializable
    data class BetaUserConfig(
        /**
         * 是否是灰度用户
         */
        val isBetaUser: Boolean = false
    )

}