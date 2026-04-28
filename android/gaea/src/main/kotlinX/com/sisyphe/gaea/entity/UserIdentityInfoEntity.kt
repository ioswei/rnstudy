package com.sisyphe.gaea.entity

import android.os.Parcelable
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable

/**
 * 用户身份认证信息
 */
@Serializable
@Parcelize
data class UserIdentityInfoEntity(
    /**
     * 身份ID
     */
    var identityId: String? = "",
    /**
     * 身份名称
     */
    var identityName: String? = "",
    /**
     * 身份编码
     */
    var identityCode: String? = "",
    /**
     * 身份描述
     */
    var identityDesc: String? = "",
    /**
     * 身份图标
     */
    var identityIconUrl: String? = "",
) : Parcelable, java.io.Serializable
