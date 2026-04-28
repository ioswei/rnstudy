package com.sisyphe.gaea.pojo.mirror.request

import android.os.Parcelable
import com.gaea.ext.exec.entity.SuperResponse
import com.gaea.ext.response.PageEntity
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable

@Serializable
data class AiRequestHistoryEntity(
    var pageNum: Int = 1,
    var pageSize: Int = 100
)


@Serializable
data class AiRequestHistoryDetailEntity(
    var conversationId: String = ""
)


@Serializable
data class AiRequestHistoryResponse(var data: PageEntity<AiRequestHistoryItem> = PageEntity()) : SuperResponse() {

    @Serializable
    data class AiRequestHistoryItem(
        var conversationId: String = "",
        var createTime: String = "",
        var identification: String = "",
        var title: String = ""
    )
}


@Parcelize
@Serializable
data class AiRequestHistoryDetailResponse(var data: ArrayList<AiRequestHistoryDetailItem>) : SuperResponse(), Parcelable {

    @Parcelize
    @Serializable
    data class AiRequestHistoryDetailItem(
        var conversationId: String = "",
        var identification: String = "",
        var messageContentList: ArrayList<MessageContentListItem>? = null,
        var messageType: String = "",
        var taskId: String = "",
        var orderNo: Int = 0
    ) : Parcelable
}

@Parcelize
@Serializable
data class MessageContentListItem(
    var messageContent: String = "",
    var messageType: String = "",
    var startTime: String = "",
    var endTime: String = "",
): Parcelable


