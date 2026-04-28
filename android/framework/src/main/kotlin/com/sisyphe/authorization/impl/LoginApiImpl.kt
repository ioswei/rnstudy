package com.sisyphe.authorization.impl

import com.sisyphe.authorization.api.ILoginApi
import com.sisyphe.authorization.core.HttpClientInterface
import com.sisyphe.authorization.request.BaseRequest
import com.sisyphe.authorization.request.OneKeyLoginRequest
import com.sisyphe.authorization.response.UserLoginInfoResponse

class LoginApiImpl : ILoginApi {

    override fun oneKeySignIn(authCode: String, processId: String, token: String, success: () -> Unit, failure: (String, String) -> Unit) {
        HttpClientInterface.login(OneKeyLoginRequest(authCode, processId, token), success, failure)
    }

    override fun loginInfoCheck(success: (UserLoginInfoResponse) -> Unit, failure: (String, String) -> Unit) {
        HttpClientInterface.loginInfoCheck(BaseRequest(), success, failure)
    }
}