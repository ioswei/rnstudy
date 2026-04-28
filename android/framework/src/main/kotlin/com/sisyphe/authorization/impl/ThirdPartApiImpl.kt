package com.sisyphe.authorization.impl

import com.sisyphe.authorization.PhoneAreaCode
import com.sisyphe.authorization.ThirdPartCode
import com.sisyphe.authorization.api.IThirdPartApi
import com.sisyphe.authorization.core.HttpClientInterface
import com.sisyphe.authorization.request.BaseRequest
import com.sisyphe.authorization.request.SmsBindRequest
import com.sisyphe.authorization.request.ThirdPartBindRequest
import com.sisyphe.authorization.request.UnBindThirdPartRequest
import com.sisyphe.authorization.response.OneKeyInfoResponse
import com.sisyphe.authorization.response.ThirdPartInfoResponse

class ThirdPartApiImpl : IThirdPartApi {

    override fun getThirdPartCode(success: (ThirdPartInfoResponse) -> Unit, failure: (String, String) -> Unit) {
        HttpClientInterface.getThirdPartCode(BaseRequest(), success, failure)
    }

    override fun getOneKeyCode(success: (OneKeyInfoResponse) -> Unit, failure: (String, String) -> Unit) {
        HttpClientInterface.getOneKeyCode(BaseRequest(), success, failure)
    }

    override fun smsBind(phone: String, phoneAreaCode: PhoneAreaCode, smsCode: String, thirdPartCode: String, success: () -> Unit, failure: (String, String) -> Unit) {
        HttpClientInterface.smsBind(SmsBindRequest(phone, phoneAreaCode.code, smsCode, thirdPartCode), success, failure)
    }

    override fun bind(thirdPartCode: String, thirdPartState: String, success: () -> Unit, failure: (String, String) -> Unit) {
        HttpClientInterface.bind(ThirdPartBindRequest(thirdPartCode, thirdPartState), success, failure)
    }

    override fun unbind(thirdPartCode: ThirdPartCode, success: () -> Unit, failure: (String, String) -> Unit) {
        HttpClientInterface.unbind(UnBindThirdPartRequest(thirdPartCode.code), success, failure)
    }
}