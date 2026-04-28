package com.sisyphe.authorization.core

import com.sisyphe.authorization.Authorization

@Deprecated("")
internal object Api {

    private val HOST = Authorization.host

    private const val PATH = "/user-center-web"
    internal val ONE_KEY_LOGIN = "$HOST$PATH/fast/signon"
    internal val UNBIND_THIRD_PART = "$HOST$PATH/third-part/signup/unbinding"
    internal val SMS_BIND = "$HOST$PATH/third-part/sigon/sms-code/with-binding-third-part"
    internal val THIRD_PART_BIND = "$HOST$PATH/third-part/weixin/signup/binding"
    internal val GET_THIRD_PART_CODE = "$HOST$PATH/third-part/weixin/sigon/code-params"
    internal val GET_ONE_KEY_CODE = "$HOST$PATH/fast/queryAppInfo"
    internal val LOGIN_LAST_INFO_CHECK = "$HOST$PATH/account/account-login/info"
    internal val GEETTEST_SENSEBOOT_PARAMS = "$HOST/sensebot-web/register"

}