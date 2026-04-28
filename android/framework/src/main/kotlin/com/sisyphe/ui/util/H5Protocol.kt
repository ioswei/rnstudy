package com.sisyphe.ui.util

import android.content.Context
import com.sisyphe.authorization.Authorization
import com.sisyphe.config.SisypheConfig
import com.sisyphe.toolkit.versionName

/**
 * 用户协议H5地址
 */
internal fun Context.getUserProtocol() = "${Authorization.hostH5}/h5/${versionName().replace(".", "_")}/agreement.html?type=1"

/**
 * 隐私政策H5地址
 */
internal fun Context.getUserPrivacy() = "${Authorization.hostH5}/h5/${versionName().replace(".", "_")}/agreement.html?type=2"

/**
 * 25版会员协议地址
 */
fun Context.get25VipProtocol() = "${Authorization.hostH5}/h5/${versionName().replace(".", "_")}/agreement.html?type=24"




/**
 * 确认订单页商品预览弹窗地址
 */
fun Context.getProductPreview(skuCode: String, spuCode: String) = "${Authorization.hostH5}/h5/${versionName().replace(".", "_")}/exchange.html?skuCode=$skuCode&spuCode=$spuCode"

/**
 * 重磅详情页
 */
fun getHeavyDetail(id: Int, commentCode: String? = null): String {
    return if (commentCode.isNullOrEmpty()) {
        "${SisypheConfig.H5_URL}/h5/sale-calendar/detail.html?id=$id"
    } else {
        "${SisypheConfig.H5_URL}/h5/sale-calendar/detail.html?id=${id}&commentCode=${commentCode}"
    }
}

/**
 * 重磅聚合页
 */
fun getHeavyGroup() = "${SisypheConfig.H5_URL}/h5/sale-calendar.html"

/**
 * 新人专区页面
 */
fun getNewUserZone() = "${SisypheConfig.H5_URL}/h5/new-user-activity.html"

/**
 * 批量采购
 */
fun getBulkPurchasing() = "${SisypheConfig.H5_URL}/h5/custom.html?id=156"
