package com.sisyphe.gaea.pojo.valuecard.bean

import android.os.Parcelable
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable

/**
 * 储值卡绑定返回结果实体
 */
@Serializable
@Parcelize
data class StoredValueCardCheckCardNoEntity(
    /**
     * 卡片状态 WAIT_ACTIVE=待激活、NORMAL=正常、INVALID=已作废,可用值:WAIT_ACTIVE,NORMAL,INVALID
     */
    var certificateStatusEnum: String? = "",
    /**
     * 储值卡错误消息
     */
    var valueCardErrorEnum: StoredValueCardErrorEntity? = null,

    ) : Parcelable