package com.sisyphe.gaea.pojo.response

import android.os.Parcelable
import com.sisyphe.gaea.entity.StoreInfoEntity
import com.gaea.ext.exec.entity.SuperResponse
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable

@Serializable
@Parcelize
data class StoreListResponse(var data: MutableList<StoreInfoEntity> = mutableListOf()) : SuperResponse(), Parcelable