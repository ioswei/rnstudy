package com.sisyphe.authorization.api

import com.sisyphe.authorization.PhoneAreaCode
import com.sisyphe.authorization.ThirdPartCode
import com.sisyphe.authorization.response.OneKeyInfoResponse
import com.sisyphe.authorization.response.ThirdPartInfoResponse

interface IThirdPartApi {

    /**
     * 获取第三方Code
     */
    fun getThirdPartCode(success: (ThirdPartInfoResponse) -> Unit, failure: (String, String) -> Unit)

    /**
     * 获取一键登录Code
     */
    fun getOneKeyCode(success: (OneKeyInfoResponse) -> Unit, failure: (String, String) -> Unit)

    /**
     * 短信验证码方式第三方绑定
     * @param phone 手机号
     * @param phoneAreaCode 手机区号 [com.sisyphe.authorization.PhoneAreaCode]
     * @param smsCode 短信验证码
     * @param thirdPartCode 第三方Code
     */
    fun smsBind(phone: String, phoneAreaCode: PhoneAreaCode, smsCode: String, thirdPartCode: String, success: () -> Unit, failure: (String, String) -> Unit)

    /**
     * 登录后第三方绑定
     * @param thirdPartCode 第三方Code
     * @param thirdPartState 第三方State
     */
    fun bind(thirdPartCode: String, thirdPartState: String, success: () -> Unit, failure: (String, String) -> Unit)

    /**
     * 解绑第三方
     * @param thirdPartCode 第三方类型 [com.sisyphe.authorization.ThirdPartCode]
     */
    fun unbind(thirdPartCode: ThirdPartCode, success: () -> Unit, failure: (String, String) -> Unit)

}