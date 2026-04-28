package com.sisyphe.gaea.entity

import android.os.Parcelable
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient

/**
 * 物流信息实体
 *
 *
 */
@Serializable
@Parcelize
data class LogisticsEntity(
    /**
     * 物流公司编码
     */
    var logisticsCompanyCode: String? = null,
    /**
     * 配货单号
     */
    var distributionCode: String = "",
    /**
     * 物流公司名称
     */
    var logisticsCompanyName: String? = null,
    /**
     * 物流公司联系电话
     */
    var logisticsCompanyPhone: String? = null,
    /**
     * 包裹名称
     */
    var packageInfoName: String? = null,
    /**
     * 物流运单号
     */
    var packageInfoNo: String? = null,
    /**
     * 发货时间
     */
    var deliverTime: String? = null,
    /**
     * 预计到达时间
     */
    var expectArriveTime: String? = null,
    /**
     * 物流包裹id
     */
    var id: String? = null,
    /**
     * 包裹商品信息
     */
    var packageGoodsInfoDTOList: MutableList<OrderProductEntity>? = mutableListOf(),
    /**
     * 包裹物流跟踪信息
     */
    var logisticsPackageTraceList: MutableList<LogisticsTrackEntity>? = mutableListOf(),
    /**
     * 包裹状态 DELIVERED=已发货、TRANSPORTING=运输中、SIGNED=已签收、RETURN=退件中、RETURN_SIGNED=退件签收、EXCEPTION=异常
     * (1=已发货、2=运输中、3=已签收、4=退件中、5=退件签收、6=异常)
     */
    var logisticsTrackingStatus: String = "DELIVERED",

    /**
     * 物流追踪状态描述
     */
    var logisticsTrackingStatusDesc: String? = null,

    /**
     * 物流状态描述
     */
    var deliveryTypeDesc: String? = null,

    /**
     * V1版本数据
     */
    var logisticsPackageId: String? = null,

    var logisticsCompany: String? = null,

    var logisticsCode: String? = null,

    var detailList: ArrayList<SkuEntity> = arrayListOf(),

    var logisticsTrackingDetails: MutableMap<String, MutableList<LogisticsTrackEntity>>? = mutableMapOf(),

    /**
     *是否改签,可用值:YES,NO
     */
    var isChange: String = "",

    /**
     * 配送方式
     */
    var deliveryMode: DeliveryMode = DeliveryMode.EXPRESS,
    /**
     * 配送方式描述
     */
    var deliveryModeDesc: String? = null,

    /**
     * -----------------------------------------非接口字段-----------------------------------------
     * // 包裹类型 1已发货 2未发货未取消 3未发货已取消
     */
    @Transient
    var packageType: Int? = 0
) : Parcelable
