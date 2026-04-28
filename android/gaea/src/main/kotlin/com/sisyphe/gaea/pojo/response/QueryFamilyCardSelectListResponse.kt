package com.sisyphe.gaea.pojo.response

import android.os.Parcelable
import com.sisyphe.gaea.entity.StoredValueCardEntity
import com.gaea.ext.exec.entity.SuperResponse
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable

/**
 * 亲情卡,选卡卡片列表
 */
@Serializable
@Parcelize
data class QueryFamilyCardSelectListResponse(var data: MutableList<StoredValueCardEntity> = mutableListOf()) : SuperResponse(), Parcelable