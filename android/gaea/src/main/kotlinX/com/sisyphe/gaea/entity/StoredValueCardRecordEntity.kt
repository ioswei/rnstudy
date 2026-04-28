package com.sisyphe.gaea.entity

import android.os.Parcelable
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable

/**
 * 储值卡记录
 */
@Serializable
@Parcelize
data class StoredValueCardRecordEntity(
    /**
     * 记录标题
     */
    var titleName: String? = "",
    /**
     * 金额（码洋）
     */
    var amount: String? = "",
    /**
     * 创建时间 (调账： 充值调整增加 充值调整减少 消费调整增加 消费调整减少)
     */
    var externalReasonStr: String? = "",
    /**
     * 交易操作类型：(RECHARGE=充值\n" +
    "CANCEL_RECHARGE=取消充值\n" +
    "BACK_RECHARGE=充值撤单\n" +
    "CANCEL_BACK_RECHARGE=取消充值撤单\n" +
    "CONSUME=消费\n" +
    "CANCEL_CONSUME=取消消费|全部退款\n" +
    "CONSUMER_REFUND=消费退款|部分退款\n" +
    "RETURN_CARD_BALANCE=退卡余额\n" +
    "RECHARGE_ADJUSTMENT_INCREASED=充值调整增加\n" +
    "RECHARGE_ADJUSTMENT_REDUCED=充值调整减少\n" +
    "CONSUME_ADJUSTMENT_INCREASED=消费调整增加\n" +
    "CONSUME_ADJUSTMENT_REDUCED=消费调整减少\n" +
    "DUPLICATE_CARD_BALANCE_IN=重复卡余额转入)
     */
    var jobOperationType: String? = "",
    /**
     * 时间
     */
    var createTime: String? = "",
    /**
     * 余额
     */
    var balance: String? = "",
    /**
     * 凭证编码
     */
    var certificateCode: String? = "",
    /**
     * 交易流水编码
     */
    var tradeFlowCode: String? = "",
    /**
     * 流水方向,可用值:FLOW_IN,FLOW_OUT
     */
    var flowDirection: String? = "",
) : Parcelable