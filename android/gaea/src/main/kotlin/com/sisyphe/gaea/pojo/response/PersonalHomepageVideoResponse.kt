package com.sisyphe.gaea.pojo.response

import com.gaea.ext.exec.entity.SuperResponse
import com.gaea.ext.response.PageEntity
import com.sisyphe.gaea.pojo.read.entity.VideoBaseBean
import kotlinx.serialization.Serializable


/**
 * 用户主页-视频
 */
@Serializable
data class PersonalHomepageVideoResponse(var data: PageEntity<VideoBaseBean> = PageEntity()) : SuperResponse()