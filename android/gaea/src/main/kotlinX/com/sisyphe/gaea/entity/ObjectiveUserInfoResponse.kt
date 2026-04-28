package com.sisyphe.gaea.entity

import com.gaea.ext.exec.entity.SuperResponse
import kotlinx.serialization.Serializable

@Serializable
data class ObjectiveUserInfoResponse(
    var data: ObjectiveUserInfoEntity = ObjectiveUserInfoEntity()
) : SuperResponse() {

    @Serializable
    data class ObjectiveUserInfoEntity(
        var accountResponse: AccountResponse = AccountResponse()
    ) {

        @Serializable
        data class AccountResponse(
            var birthDate: String = "",
            var cityCode: String = "",
            var cityName: String = "",
        )
    }
}