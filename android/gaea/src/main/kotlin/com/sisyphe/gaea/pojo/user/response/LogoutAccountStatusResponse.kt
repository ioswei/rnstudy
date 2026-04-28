package com.sisyphe.gaea.pojo.user.response

import com.gaea.ext.exec.entity.SuperResponse
import kotlinx.serialization.Serializable

@Serializable
class LogoutAccountStatusResponse(var `data`: LogoutStatus) : SuperResponse() {
    /**
     * 用户优惠券信息
     */
    @Serializable
    data class LogoutStatus(
        /**
         * 申请状态(1-等待处理中;2-通过;3-不通过;4-撤回;),可用值:WAIT_PROCESS,PASS,NOT_PASS,CANCEL
         */
        var applyStatus: String? = null,
        /**
         * 西西弗AppId
         */
        var applyXxfAppId: String? = null,
        /**
         * 申请时间
         */
        var createTime: String? = null,
        /**
         * id
         */
        var id: String? = null,
        /**
         * 驳回时间
         */
        var notPassTime: String? = null,
        /**
         * 通过时间
         */
        var passTime: String? = null,
        /**
         * 用户注销原因
         */
        var reason: String? = null,
        /**
         * 备注
         */
        var remark: String? = null,

        )

}