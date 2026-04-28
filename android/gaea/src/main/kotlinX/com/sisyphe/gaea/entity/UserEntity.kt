package com.sisyphe.gaea.entity

import kotlinx.serialization.Serializable

/**
 * 用户信息实体
 */
@Serializable
data class UserEntity(
    /**
     * 性别 UNKNOWN 未知| MALE 男| FEMALE女
     */
    var gender: String? = "",
    /**
     * 电话
     */
    var phone: String? = "",
    /**
     * 电话区号
     */
    var phoneAreaCode: String? = "",
    /***
     * 动态数量
     */
    var reviewCount: String = "0",
    /**
     * 头像
     */
    var avatarUrl: String? = "",
    /**
     * 用户认证说明
     */
    var authDesc: String? = "",
    /**
     * 背景图
     */
    var backgroundImg: String? = "",
    /**
     * 个性签名
     */
    var displayMessage: String = "",
    /**
     * 主人态返回null/0,客人态-关注状态(1+关注,2已关注,3互相关注),未登录返回-1
     */
    var focusStatus: Int? = 0,
    /**
     * 背景图ID
     */
    var imgId: String? = "",
    /**
     * 用户编码
     */
    var userCode: String = "",

    var focusAmount: FollowBean = FollowBean(),
    /**
     * 0:未读   1：已读
     */
    var isRead: Int? = 1,
    /**
     * 状态：1-正常（NORMAL）,2-冻结（DISABLE）， 0-注销（WRITE_OFF）
     */
    var status: String = "NORMAL",
    /**
     * 用户身份认证信息
     */
    var userIdentityInfoResponses: MutableList<UserIdentityInfoEntity>? = null,
    /**
     * 分享地址
     */
    var shareUrl: String? = "",
    /**
     * 获赞数
     */
    var gainThumbUpQuantity: Int = 0,
    /**
     * 勋章数
     */
    var medalCount: Int = 0,

    var birthDate: String = "",
    var cityCode: String = "",
    var cityName: String = "",
) : java.io.Serializable {

    /**
     * 昵称
     */
    var name: String = ""
        get() {
            if (field.isEmpty()) {
                return nickName
            }
            return field
        }

    /**
     * 昵称
     */
    var nickName: String = ""


    /**
     * 是否官方认证账号
     */
    val isAttestation: Boolean
        get() {
            return (((userIdentityInfoResponses?.filter { it.identityCode == "SF001" })?.size ?: 0) > 0)
        }

    /**
     * 用户关注与被关注数
     */
    @Serializable
    data class FollowBean(
        /**
         * 关注数量
         */
        var activeAmount: Int = 0,
        /**
         * 被关注数量
         */
        var passtiveAmount: Int = 0
    ) : java.io.Serializable


    /**
     * 官方认证图标地址
     */
    var attestationIconUrl: String? = null
        get() {
            return userIdentityInfoResponses?.find { info -> info.identityCode == "SF001" }?.identityIconUrl
        }
}
