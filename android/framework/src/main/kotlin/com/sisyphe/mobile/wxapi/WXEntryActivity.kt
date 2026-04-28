package com.sisyphe.mobile.wxapi

import android.content.Intent
import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.sisyphe.authorization.Authorization
import com.sisyphe.authorization.api.IThirdPartApi
import com.sisyphe.authorization.impl.ThirdPartApiImpl
import com.sisyphe.authorization.retrofit.AuthorizationViewModel
import com.sisyphe.authorization.retrofit.request.WechatLoginRequest
import com.sisyphe.framework.event.AlipayMiniEvent
import com.sisyphe.framework.event.WXPayMiniEvent
import com.sisyphe.ui.ThirdPartEvent
import com.sisyphe.ui.ThirdPartOperation
import com.sisyphe.ui.ThirdPartUtils
import com.tencent.mm.opensdk.constants.ConstantsAPI
import com.tencent.mm.opensdk.modelbase.BaseReq
import com.tencent.mm.opensdk.modelbase.BaseResp
import com.tencent.mm.opensdk.modelbiz.WXLaunchMiniProgram
import com.tencent.mm.opensdk.modelmsg.SendAuth
import com.tencent.mm.opensdk.openapi.IWXAPI
import com.tencent.mm.opensdk.openapi.IWXAPIEventHandler
import com.tencent.mm.opensdk.openapi.WXAPIFactory
import com.troy.Trojan
import org.greenrobot.eventbus.EventBus
import org.json.JSONObject


open class WXEntryActivity : AppCompatActivity(), IWXAPIEventHandler, IThirdPartApi by ThirdPartApiImpl() {

    private val trojan by lazy { Trojan.getFactory(this::class.java) }

    private val viewModel: AuthorizationViewModel by viewModels()

    private lateinit var api: IWXAPI

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        api = WXAPIFactory.createWXAPI(this, Authorization.WECHAT_APPID, false)
        api.handleIntent(intent, this)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        api.handleIntent(intent, this)
    }

    override fun onReq(p0: BaseReq?) {
    }

    override fun onResp(p0: BaseResp?) {
        if (null != p0) {
            if (p0.type == ConstantsAPI.COMMAND_LAUNCH_WX_MINIPROGRAM) {
                /* 银联微信支付回调 */
                val launchMiniProResp = p0 as WXLaunchMiniProgram.Resp
                try {
                    val wxPayMiniEvent: WXPayMiniEvent
                    if (launchMiniProResp.extMsg == "status=cancel" || launchMiniProResp.extMsg == "status=success") {
                        // 易宝小程序支付
                        wxPayMiniEvent = if (launchMiniProResp.extMsg == "status=success") { // 成功
                            WXPayMiniEvent(payResult = AlipayMiniEvent.PayResultState.RESULT_SUCCESS)
                        } else { // 失败
                            WXPayMiniEvent(payResult = AlipayMiniEvent.PayResultState.RESULT_CANCEL)
                        }
                    } else { // 银联小程序支付
                        val data = JSONObject(launchMiniProResp.extMsg)
                        wxPayMiniEvent = WXPayMiniEvent(
                            payResult = when (data.get("errCode")) {
                                AlipayMiniEvent.PayResultState.RESULT_SUCCESS.code -> AlipayMiniEvent.PayResultState.RESULT_SUCCESS
                                AlipayMiniEvent.PayResultState.RESULT_CANCEL.code -> AlipayMiniEvent.PayResultState.RESULT_CANCEL
                                AlipayMiniEvent.PayResultState.RESULT_PARAMETER_ERROR.code -> AlipayMiniEvent.PayResultState.RESULT_PARAMETER_ERROR
                                AlipayMiniEvent.PayResultState.RESULT_NETWORK_ERROR.code -> AlipayMiniEvent.PayResultState.RESULT_NETWORK_ERROR
                                AlipayMiniEvent.PayResultState.RESULT_NOT_INSTALLED_ERROR.code -> AlipayMiniEvent.PayResultState.RESULT_NOT_INSTALLED_ERROR
                                AlipayMiniEvent.PayResultState.RESULT_WAITING_ERROR.code -> AlipayMiniEvent.PayResultState.RESULT_WAITING_ERROR
                                AlipayMiniEvent.PayResultState.RESULT_ORDER_REPEAT_ERROR.code -> AlipayMiniEvent.PayResultState.RESULT_ORDER_REPEAT_ERROR
                                AlipayMiniEvent.PayResultState.RESULT_ERROR.code -> AlipayMiniEvent.PayResultState.RESULT_ERROR
                                else -> AlipayMiniEvent.PayResultState.RESULT_OTHER_ERROR
                            }
                        )
                    }
                    EventBus.getDefault().post(wxPayMiniEvent)
                } catch (e: Exception) {
                    trojan.exception(e)
                }
            } else {
                when (p0.errCode) {
                    BaseResp.ErrCode.ERR_OK -> {
                        when (ThirdPartUtils.THIRD_PART_TYPE) {
                            ThirdPartOperation.BIND -> {
                                bind((p0 as SendAuth.Resp).code, p0.state,
                                    success = {
                                        EventBus.getDefault().post(ThirdPartEvent("200", ""))
                                    },
                                    failure = { code, message ->
                                        EventBus.getDefault().post(ThirdPartEvent(code, message))
                                    })
                            }

                            ThirdPartOperation.LOGIN -> {
                                if (p0 is SendAuth.Resp) {
                                    viewModel.wechatLogin(WechatLoginRequest(code = p0.code, state = p0.state))
                                }
                            }

                            else -> {
                            }
                        }
                    }

                    BaseResp.ErrCode.ERR_USER_CANCEL -> {
                        EventBus.getDefault().post(ThirdPartEvent("401", "已取消"))
                    }

                    else -> {
                        EventBus.getDefault().post(ThirdPartEvent("500", "登录失败"))
                    }
                }
            }
        }
        finish()
//        onBackPressedDispatcher.onBackPressed()
    }
}