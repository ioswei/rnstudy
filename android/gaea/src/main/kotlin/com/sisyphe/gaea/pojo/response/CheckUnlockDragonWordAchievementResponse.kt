package com.sisyphe.gaea.pojo.response

import com.gaea.ext.exec.entity.SuperResponse
import kotlinx.serialization.Serializable

@Serializable
data class CheckUnlockDragonWordAchievementResponse(var data: CheckUnlockDragonWordAchievementEntity = CheckUnlockDragonWordAchievementEntity()) : SuperResponse() {

    @Serializable
    data class CheckUnlockDragonWordAchievementEntity(var isLitUp: Boolean = false)
}