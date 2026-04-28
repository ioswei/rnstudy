package com.sisyphe.gaea.pojo.request

import kotlinx.serialization.Serializable

@Serializable
data class UserPrivacyRequest(var list: MutableList<CheckBox>? = null) {

    @Serializable
    data class CheckBox(var privacyId: Int? = null, var able: Boolean = true, var type: Int? = null)
}