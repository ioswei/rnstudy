package com.sisyphe.gaea.pojo.valuecard.bean

import android.os.Parcelable
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable

/**
 * 储值卡绑定返回结果实体
 */
@Serializable
@Parcelize
data class StoredValueCardBindingEntity(
    /**
     * 是否是弱密码，true为弱密码
     */
    var badPassword: Boolean? = false,
    /**
     * 原因
     */
    var badPasswordReason: String? = "",
    /**
     * 是否绑定卡片失败，true为失败、false成功
     */
    var badValueCard: Boolean? = false,
    /**
     * 剩余可检查次数
     */
    var leftVerifyTimes: String? = "",
    /**
     * 密码校验是否通过
     */
    var verifyPassed: Boolean? = false,

    /**
     * 绑定卡片错误原因
     */
    var badValueCardReason: String? = "",

    /**
     *是否修改密码成功，false为失败、true为成功
     */
    var isModifyPassword: Boolean? = false,

    ) : Parcelable