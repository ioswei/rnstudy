package com.sisyphe.ui

import android.content.Context
import com.sisyphe.authorization.Authorization
import com.sisyphe.authorization.ThirdPartCode
import com.sisyphe.authorization.api.IThirdPartApi
import com.sisyphe.authorization.impl.ThirdPartApiImpl
import com.sisyphe.authorization.response.ThirdPartInfoResponse
import com.tencent.mm.opensdk.modelmsg.SendAuth
import com.tencent.mm.opensdk.openapi.IWXAPI
import com.tencent.mm.opensdk.openapi.WXAPIFactory
import com.troy.Trojan

/**
 * 三方登录类
 */
object ThirdPartUtils : IThirdPartApi by ThirdPartApiImpl() {

    private val trojan by lazy { Trojan.getFactory(this::class.java) }

    internal var THIRD_PART_TYPE: ThirdPartOperation? = null

    private var api: IWXAPI? = null

    @JvmOverloads
    fun init(context: Context, debug: Boolean = false) {
        api = WXAPIFactory.createWXAPI(context, Authorization.WECHAT_APPID, debug)
    }

    /**
     * 第三方登录
     *
     * @return 未安装第三方
     */
    fun thirdPartLogin(failure: (String, String) -> Unit = { _, _ -> }) {
        getThirdPartCode(
            success = {
                THIRD_PART_TYPE = ThirdPartOperation.LOGIN
                wakeThirdPart(it, failure)
            },
            failure = { code, message ->
                THIRD_PART_TYPE = null
                failure.invoke(code, message)
            }
        )
    }

    /**
     * 第三方绑定
     *
     * @return 未安装第三方
     */
    fun thirdPartBind(failure: ((String, String) -> Unit)? = null) {
        getThirdPartCode(
            success = {
                THIRD_PART_TYPE = ThirdPartOperation.BIND
                wakeThirdPart(it, failure)
            },
            failure = { code, message ->
                THIRD_PART_TYPE = null
                failure?.invoke(code, message)
            }
        )
    }

    /**
     * 第三方解绑
     */
    fun thirdPartUnbind(success: () -> Unit, failure: (String, String) -> Unit) {
        unbind(ThirdPartCode.WE_CHAT, success, failure)
    }

    /**
     * 拉起第三方授权
     *
     * @return 未安装第三方
     */
    private fun wakeThirdPart(thirdPartInfo: ThirdPartInfoResponse, failure: ((String, String) -> Unit)? = null) {
        val req = SendAuth.Req().apply {
            scope = thirdPartInfo.scope
            state = thirdPartInfo.state
        }
        val mApi = api
        if (null != mApi) {
            if (mApi.isWXAppInstalled) {
                mApi.sendReq(req)
            } else {
                failure?.invoke("404", "未安装微信")
            }
        } else {
            trojan.warn("请先调用ThirdPartUtils.init初始化！")
        }
    }

}