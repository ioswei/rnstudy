package com.sisyphe.authorization.api

import com.sisyphe.authorization.response.GeettestParamsResponse


interface IGeettestApi {

    /**
     * 短信场景验证服务-登录/忘记密码，获取极验证初始化参数
     * @param app Android/IOS
     * @param clientType App/WEB
     * @param scene 场景 LOGIN/RETRIEVE_PASSWORD
     *
     * @return success GeettestParamsResponse
     *
     * @return failure [code: String, message: String]
     */
    fun geettestParams(app: String = "Android", clientType: String = "App", scene: String, success: (GeettestParamsResponse) -> Unit, failure: (String, String) -> Unit)

}