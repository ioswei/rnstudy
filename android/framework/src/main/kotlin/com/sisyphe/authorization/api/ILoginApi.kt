package com.sisyphe.authorization.api

import com.sisyphe.authorization.response.UserLoginInfoResponse


interface ILoginApi {

    /**
     * 一键登录
     * @param authCode
     * @param processId
     * @param token
     *
     * @return success
     *
     * @return failure [code: String, message: String]
     */
    fun oneKeySignIn(authCode: String, processId: String, token: String, success: () -> Unit, failure: (String, String) -> Unit)

    /**
     * 登录信息（最后一次登录/是否第一次登录）
     *
     * @return success
     *
     * @return failure [code: String, message: String]
     */
    fun loginInfoCheck(success: (UserLoginInfoResponse) -> Unit, failure: (String, String) -> Unit)

}