package com.sisyphe.gaea.pojo.response

import android.os.Parcelable
import com.gaea.ext.exec.entity.SuperResponse
import com.gaea.ext.response.PageEntity
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable

@Serializable
data class EverydayGalleryResponseText(var data: PageEntity<GalleryTextEntity> = PageEntity()) : SuperResponse() {

    @Parcelize
    @Serializable
    data class GalleryTextEntity(
            var copywriting: String = "",
    ) : Parcelable

}