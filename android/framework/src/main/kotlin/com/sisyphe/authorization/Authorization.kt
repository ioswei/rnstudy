package com.sisyphe.authorization

import com.poseidon.Poseidon
import com.sisyphe.authorization.api.IThirdPartApi
import com.sisyphe.authorization.impl.ThirdPartApiImpl
import com.sisyphe.authorization.response.UserInfoResponse
import com.sisyphe.config.Env
import com.sisyphe.toolkit.CommonConstant

object Authorization : IThirdPartApi by ThirdPartApiImpl() {

    internal const val _TOKEN = "token"
    private const val _USER_INFO = "USER_INFO"
    private const val _WECHAT_APPID = "WECHAT_APPID"
    private const val _GEETEST_APPID = "GEETEST_APPID"

    var appId = "101"
        private set

    var channelId = "1000"
        private set

    var host = Environment.PRD.host
        private set

    var hostH5 = EnvironmentH5.PRD.host
        private set

    internal var timeout = 30L
        private set

    var token: String?
        internal set(value) {
            Poseidon.putString(CommonConstant.SpKey.AUTHORIZATION, value)
            Poseidon.putString(_TOKEN, value)
        }
        get() {
            return Poseidon.getString(_TOKEN, "")
        }

    /**
     * 用户信息对象
     */
    var userInfo: UserInfoResponse
        set(value) {
            Poseidon.putObject(_USER_INFO, value)
        }
        get() = Poseidon.getObject(_USER_INFO, UserInfoResponse::class.java) ?: UserInfoResponse()


    /**
     * 微信APPID
     */
    var WECHAT_APPID: String
        private set(value) {
            Poseidon.putString(_WECHAT_APPID, value)
        }
        get() {
            val value = Poseidon.getString(_WECHAT_APPID, "wxe40ca4c5e31d20d8")
            return value.ifEmpty {
                "wxe40ca4c5e31d20d8"
            }
        }

    /**
     * 极验APPID
     */
    var GEETEST_APPID: String
        private set(value) {
            Poseidon.putString(_GEETEST_APPID, value)
        }
        get() {
            val value = Poseidon.getString(_GEETEST_APPID, "624142538482ba9c41a03bfe7733b378")
            return value.ifEmpty {
                "624142538482ba9c41a03bfe7733b378"
            }
        }

    /**
     * 一键登录开关
     */
    var geetestEnable: Boolean
        private set(value) {
            Poseidon.putBoolean(_GEETEST_APPID, value)
        }
        get() {
            return Poseidon.getBoolean(_GEETEST_APPID, false)
        }

    /**
     * @param appId 用户中心分配的AppId
     * @param environment 请求环境地址 DEV TEST TEST-LARGE PRE-PROD PRD
     * @param timeout 请求超时时间
     * @param thirdPartBlock
     * @param oneKeyBlock
     */
    @JvmOverloads
    fun init(
        appId: String,
        environment: Env = Env.PRD,
        timeout: Long = 30L,
        thirdPartBlock: ((Boolean) -> Unit)? = null,
        oneKeyBlock: ((Boolean) -> Unit)? = null
    ) {
        this.appId = appId
        when (environment) {
            Env.DEV -> {
                this.host = Environment.DEV.host
                this.hostH5 = EnvironmentH5.DEV.host
            }

            Env.TEST -> {
                this.host = Environment.TEST.host
                this.hostH5 = EnvironmentH5.TEST.host
            }

            Env.PRE_PROD -> {
                this.host = Environment.PRE_PRD.host
                this.hostH5 = EnvironmentH5.PRE_PRD.host
            }

            Env.PRD -> {
                this.host = Environment.PRD.host
                this.hostH5 = EnvironmentH5.PRD.host
            }

            else -> {
                this.host = Environment.PRD.host
                this.hostH5 = EnvironmentH5.PRD.host
            }
        }
        this.timeout = timeout

        getThirdPartCode(
            success = {
                WECHAT_APPID = it.appId
                thirdPartBlock?.invoke(true)
            },
            failure = { _, _ ->
                thirdPartBlock?.invoke(false)
            }
        )

        getOneKeyCode(
            success = {
                GEETEST_APPID = it.appId
                geetestEnable = it.enabled
                oneKeyBlock?.invoke(true)
            },
            failure = { _, _ ->
                oneKeyBlock?.invoke(false)
            }
        )
    }

    internal fun clearToken() {
        Poseidon.putString(_TOKEN, null)
        Poseidon.putObject(_USER_INFO, UserInfoResponse())
    }

    /**
     * 强制清除认证信息，退出登录
     */
    fun exitForce() {
        clearToken()
    }

}