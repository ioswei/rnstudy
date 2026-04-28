package com.sisyphe.framework.event

/**
 * 银联支付宝支付回调
 */
class AlipayMiniEvent(
    var payResult: PayResultState = PayResultState.RESULT_ERROR
) {
    enum class PayResultState(val code: String, val describe: String) {
        RESULT_SUCCESS("0000", "支付请求发送成功。商户订单是否成功支付应该以商户后台收到支付结果。"),
        RESULT_CANCEL("1000", "用户取消支付"),
        RESULT_PARAMETER_ERROR("1001", "参数错误"),
        RESULT_NETWORK_ERROR("1002", "网络连接错误"),
        RESULT_NOT_INSTALLED_ERROR("1003", "支付客户端未安装"),
        RESULT_WAITING_ERROR("2001", "订单处理中，支付结果未知(有可能已经支付成功)，请通过后台接口查询订单状态"),
        RESULT_ORDER_REPEAT_ERROR("2002", "订单号重复"),
        RESULT_ERROR("2003", "订单支付失败"),
        RESULT_OTHER_ERROR("9999", "其他支付错误"),
    }
}