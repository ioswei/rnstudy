package com.sisyphe.gaea.pojo.response

import com.gaea.ext.exec.entity.SuperResponse
import com.gaea.ext.response.PageEntity
import com.sisyphe.gaea.pojo.read.entity.VideoBaseBean
import kotlinx.serialization.Serializable

/**
 * 我的收藏-视频列表收藏
 */
@Serializable
data class CollectionVideoListResponse(var data: PageEntity<VideoBaseBean> = PageEntity()) : SuperResponse()