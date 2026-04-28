package com.sisyphe.gaea.pojo.response

import com.gaea.ext.exec.entity.SuperResponse
import kotlinx.serialization.Serializable

/**
 * 隐私信息
 */
@Serializable
data class UserPrivacyResponse(var data: MutableList<Checkbox>? = null) : SuperResponse() {
    @Serializable
    data class Checkbox(
        var privacyId: Int?,
        var able: Boolean = false,
        var name: String?,
        var type: Int?,
        var optionType: String? = null,
        var description: String? = null,
    )
}