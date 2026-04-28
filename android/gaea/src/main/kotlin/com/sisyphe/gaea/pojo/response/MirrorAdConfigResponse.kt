package com.sisyphe.gaea.pojo.response

import android.os.Parcelable
import com.gaea.ext.exec.entity.SuperResponse
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable

@Serializable
@Parcelize
data class MirrorAdConfigResponse(var data: MirrorAdEntity = MirrorAdEntity()) : SuperResponse(), Parcelable {
    @Serializable
    @Parcelize
    data class MirrorAdEntity(
        var id: String = "",
        var linkType: String = "",
        var operationPositionName: String = "",
        var operationPositionPatternUrl: String = "",
        var skipName: String = "",
        var skipValue: String = "",
        var subSkipType: String = "",
        var subSkipValue: String = "",
    ) : Parcelable
}

