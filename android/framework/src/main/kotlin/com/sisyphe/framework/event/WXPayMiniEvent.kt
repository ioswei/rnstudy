package com.sisyphe.framework.event

/**
 * 银联微信支付回调
 */
class WXPayMiniEvent(
    var payResult: AlipayMiniEvent.PayResultState = AlipayMiniEvent.PayResultState.RESULT_ERROR
)