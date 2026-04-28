package com.sisyphe.gaea.pojo.mirror.response

import com.sisyphe.gaea.entity.WinWillHotThemeEntity
import com.gaea.ext.exec.entity.SuperResponse
import kotlinx.serialization.Serializable

@Serializable
class MirrorWinWillHotThemeResponse(var data: MutableList<WinWillHotThemeEntity> = mutableListOf()) : SuperResponse()