package com.sisyphe.authorization.response

import android.os.Parcelable
import com.sisyphe.authorization.GenderCode
import com.sisyphe.authorization.PhoneAreaCode
import com.sisyphe.authorization.ThirdPartCode
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable
import java.util.*

@Parcelize
@Serializable
data class UserInfoResponse(
    /**
     * 用户临时身份唯一标识
     */
    var id: String? = "",
    /**
     * 西西弗唯一ID
     */
    var xxfId: String? = "",
    /**
     * 用户会员码
     */
    var userCode: String? = "",
    /**
     * 用户会员卡号
     */
    var cardCode: String? = "",
    /**
     * 用户头像
     */
    var avatarUrl: String? = "",
    /**
     * 用户昵称
     */
    var nickName: String? = "",
    /**
     * 用户手机号
     */
    var phone: String? = "",
    /**
     * 用户名称
     */
    var name: String? = "",
    /**
     * 性别
     */
    var gender: GenderCode = GenderCode.UNKNOWN,
    /**
     * 用户生日
     */
    @Serializable(with = DateAsLongSerializer::class) var birthDate: Date? = null,
    /**
     * 手机区号
     */
    var phoneAreaCode: PhoneAreaCode = PhoneAreaCode.MAINLAND,

    /**
     * 城市编码
     */
    var cityCode: String? = null,

    /**
     * 城市名称
     */
    var cityName: String? = null,

    /**
     * 是否设置密码
     */
    var hasPassword: Boolean = false,
    /**
     *  是否绑定第三方
     */
    var hasThirdPart: Boolean = false,
    /**
     * 第三方信息列表
     */
    var thirdPartList: ArrayList<ThirdPartInfo> = arrayListOf(),

    /**
     * 是否实名认证
     */
    var realNameAuth: Boolean = false,
) : Parcelable {

    @Parcelize
    @Serializable
    data class ThirdPartInfo(
        /**
         * 第三方类型
         */
        var thirdPartCode: ThirdPartCode?
    ) : Parcelable
}