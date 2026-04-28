package com.sisyphe.authorization.retrofit.response

import com.sisyphe.authorization.GenderCode
import com.sisyphe.authorization.PhoneAreaCode
import com.sisyphe.authorization.response.UserInfoResponse
import com.gaea.ext.exec.entity.SuperResponse
import kotlinx.serialization.Serializable
import java.text.SimpleDateFormat
import java.util.*

private val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.CHINA)

@Serializable
data class AuthorizationUserInfoResponse(var data: AuthorizationUserInfo = AuthorizationUserInfo()) : SuperResponse() {

    @Serializable
    data class AuthorizationUserInfo(
        var id: String = "",
        var userCode: String = "",
        var cardCode: String = "",
        var avatarUrl: String = "",
        var nickName: String = "",
        var accountResponse: AccountResponse = AccountResponse(),
        var accountThirdPartRelResponses: ArrayList<AuthorizationThirdPartInfo> = arrayListOf(),
        var freezeDurationval: Int = 0,
        var freezeEndTime: String = "",
        var memo: String = "",
        var registerTime: String = "",
        var remainFreezeDuration: Int = 0,
        var status: String = "",
        var businessDTO: BusinessDTO = BusinessDTO(),
        var userIdentityInfoDtos: ArrayList<UserIdentityInfoDtos> = arrayListOf(),
    ) {

        @Serializable
        data class AccountResponse(
            var id: String = "",
            var xxfId: String = "",
            var cityCode: String = "",
            var cityName: String = "",
            var phone: String = "",
            var name: String = "",
            var gender: String = "",
            var phoneAreaCode: String = "",
            var realNameAuth: String = "",
            var birthDate: String = "",
            var passwordState: String = "",
            var registerTime: String = "",
            var status: String = ""
        )


        @Serializable
        data class BusinessDTO(
            var addTime: String = "",
            var businessCode: String = "",
            var businessName: String = "",
            var businessPrefix: String = "",
            var defaultAvatarUrl: String = "",
            var description: String = "",
        )

        @Serializable
        data class AuthorizationThirdPartInfo(
            var thirdPartType: String = "",
            var avatarUrl: String = "",
            var id: String = "",
            var nickName: String = "",
            var openId: String = "",
            var thirdPartId: String = "",
            var xxfId: String = "",
        )

        @Serializable
        data class UserIdentityInfoDtos(
            var id: Int = 0,
            var identityCode: String = "",
            var identityDesc: String = "",
            var identityIconUrl: String = "",
            var identityId: String = "",
            var identityName: String = "",
            var userCode: String = "",
        )
    }
}

fun AuthorizationUserInfoResponse.AuthorizationUserInfo.convert(): UserInfoResponse {
    val userInfoResponse = UserInfoResponse()
    userInfoResponse.id = this.id
    userInfoResponse.xxfId = this.accountResponse.xxfId
    userInfoResponse.userCode = this.userCode
    userInfoResponse.cardCode = this.cardCode
    userInfoResponse.avatarUrl = this.avatarUrl
    userInfoResponse.nickName = this.nickName
    userInfoResponse.phone = this.accountResponse.phone
    userInfoResponse.gender = if ("MALE" == this.accountResponse.gender) GenderCode.MALE else if ("FEMALE" == this.accountResponse.gender) GenderCode.FEMALE else GenderCode.UNKNOWN
    userInfoResponse.name = this.accountResponse.name
    try {
        userInfoResponse.birthDate = sdf.parse(this.accountResponse.birthDate)
    } catch (e: Exception) {
        userInfoResponse.birthDate = null
    }

    userInfoResponse.phoneAreaCode =
        when (this.accountResponse.phoneAreaCode) {
            "0086" -> {
                PhoneAreaCode.MAINLAND
            }

            "0852" -> {
                PhoneAreaCode.HK
            }

            "0853" -> {
                PhoneAreaCode.MACAO
            }

            "0886" -> {
                PhoneAreaCode.TAIWAN
            }

            else -> {
                PhoneAreaCode.MAINLAND
            }
        }
    userInfoResponse.cityCode = this.accountResponse.cityCode
    userInfoResponse.cityName = this.accountResponse.cityName
    userInfoResponse.hasPassword = "SETTED" == this.accountResponse.passwordState
    userInfoResponse.hasThirdPart = this.accountThirdPartRelResponses.any { "WEIXIN" == it.thirdPartType }
    userInfoResponse.realNameAuth = "YES" == this.accountResponse.realNameAuth

    return userInfoResponse
}