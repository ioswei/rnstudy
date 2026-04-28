package com.sisyphe.mobile.alipay

import android.net.Uri
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.sisyphe.framework.event.AlipayMiniEvent
import org.greenrobot.eventbus.EventBus

/**
 * 支付宝小程序支付回调
 */
class AlipayMiniProgramCallbackActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        getCallbackState()
    }

    private fun getCallbackState() {
        if (intent != null) {
            try {
                val uri: Uri? = intent.data
                /* 银联支付回调 */
                val payUnifyErrCode: String = uri?.getQueryParameter("errCode") ?: ""
                val payUnifyErrStr: String = uri?.getQueryParameter("errStr") ?: ""
                /* 易宝支付回调 */
                val ybErrStatus: String = uri?.getQueryParameter("status") ?: ""
                val ybErrStr: String = uri?.getQueryParameter("message") ?: ""

                val alipayMiniEvent = AlipayMiniEvent(
                    payResult = if (payUnifyErrCode.isNotEmpty()) {
                        /* 银联支付回调 */
                        when (payUnifyErrCode) {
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
                    } else {
                        /* 易宝支付回调 */
                        when (ybErrStatus) {
                            "success" -> AlipayMiniEvent.PayResultState.RESULT_SUCCESS
                            "cancel" -> AlipayMiniEvent.PayResultState.RESULT_CANCEL
                            else -> AlipayMiniEvent.PayResultState.RESULT_OTHER_ERROR
                        }
                    }
                )
                EventBus.getDefault().post(alipayMiniEvent)
                finish()
            } catch (e: Exception) {
                e.stackTrace
            }
        } else {
            return
        }
    }
}