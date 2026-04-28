package com.sisyphe.gaea.pojo.response

import android.os.Parcelable
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable

@Serializable
@Parcelize
data class CardLogBean(
    /**
     * 凭证编码
     */
    var certificateCode: String? = "",
    /**
     * 操作类型
     * SET_PASSWORD("设置密码"),
     * PAUSE_ACTIVE("暂停激活"),
     * CANCEL_PAUSE_ACTIVE("取消暂停激活"),
     * BLOCK("冻结"),
     * CANCEL_BLOCK("解冻"),
     * INVALID("作废"),
     * CREATE("创建"),
     * BUNDLE("绑卡"),
     * UNBUNDLE("解绑"),
     * ACTIVE("激活"),
     * RESET_PASSWORD("重置密码"),
     * CHANGE_PASSWORD("修改密码"),
     * LOSS("挂失"),
     * CANCEL_LOSS("解除挂失"),
     * LOCK("锁定"),
     * CANCEL_LOCK("解锁"),
     * EXCHANGE_OUT("换卡转出"),
     * EXCHANGE_IN("换卡转入");
     *
     * 可用值:SET_PASSWORD,PAUSE_ACTIVE,CANCEL_PAUSE_ACTIVE,BLOCK,CANCEL_BLOCK,INVALID,CREATE,
     * BUNDLE,UNBUNDLE,ACTIVE,RESET_PASSWORD,CHANGE_PASSWORD,LOSS,CANCEL_LOSS,LOCK,
     * CANCEL_LOCK,EXCHANGE_OUT,EXCHANGE_IN
     */
    var certificateOperationType: String? = "",
    /**
     * 操作时间
     */
    var createTime: String? = "",

    /**
     *日志内容(亲情卡使用)
     */
    var logContent:String= "",
    /**
     * 日志内容(副卡或阅读课详情修改每日限额取当前值)
     */
    var memo:String = ""
) : Parcelable {
    enum class OperationType(val operateType: String, val operateMessage: String) {
        SET_PASSWORD("SET_PASSWORD", "设置密码"),
        PAUSE_ACTIVE("PAUSE_ACTIVE", "暂停激活"),
        CANCEL_PAUSE_ACTIVE("CANCEL_PAUSE_ACTIVE", "取消暂停激活"),
        BLOCK("BLOCK", "冻结"),
        CANCEL_BLOCK("CANCEL_BLOCK", "解冻"),
        INVALID("INVALID", "作废"),
        CREATE("CREATE", "创建"),
        BUNDLE("BUNDLE", "绑卡"),
        UNBUNDLE("UNBUNDLE", "解绑"),
        ACTIVE("ACTIVE", "激活"),
        RESET_PASSWORD("RESET_PASSWORD", "重置密码"),
        SEND_SMS_RESET_PASSWORD("SEND_SMS_RESET_PASSWORD", "发送重置密码短信"),
        CHANGE_PASSWORD("CHANGE_PASSWORD", "修改密码"),
        LOSS("LOSS", "挂失"),
        CANCEL_LOSS("CANCEL_LOSS", "解除挂失"),
        LOCK("LOCK", "锁定"),
        CANCEL_LOCK("CANCEL_LOCK", "解锁"),
        EXCHANGE_OUT("EXCHANGE_OUT", "换卡转出"),
        EXCHANGE_IN("EXCHANGE_IN", "换卡转入"),
        MODIFY_SUB_ACCOUNT_LIMIT("MODIFY_SUB_ACCOUNT_LIMIT", "修改每日限额"),
    }
}