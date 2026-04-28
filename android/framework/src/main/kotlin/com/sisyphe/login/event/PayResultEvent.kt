package com.sisyphe.login.event


/**
 * 是否支付成功
 * @param isPaySuccess：true:成功，false：失败
 * */
data class PayResultEvent(val isPaySuccess:Boolean)