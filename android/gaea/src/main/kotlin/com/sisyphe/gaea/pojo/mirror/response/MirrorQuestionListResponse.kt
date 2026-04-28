package com.sisyphe.gaea.pojo.mirror.response

import com.sisyphe.gaea.entity.QuestionEntity
import com.gaea.ext.exec.entity.SuperResponse
import kotlinx.serialization.Serializable

@Serializable
class MirrorQuestionListResponse(var data: MutableList<QuestionEntity> = mutableListOf()) : SuperResponse()