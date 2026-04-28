package com.sisyphe.gaea.pojo.response

import android.os.Parcelable
import com.sisyphe.gaea.entity.UserEntity
import com.gaea.ext.exec.entity.SuperResponse
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable

/**
 * 用户信息
 */
@Serializable
@Parcelize
data class UserExtInfoResponse(var data: UserEntity?) : SuperResponse(), Parcelable