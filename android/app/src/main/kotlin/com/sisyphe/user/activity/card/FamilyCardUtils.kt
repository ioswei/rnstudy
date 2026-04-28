package com.sisyphe.user.activity.card

enum class ViewType(val index: Int, val type: String, val nick: String) {
    DescCard(0, "DESC", "亲情卡介绍页"),
    NoCard(1, "NO_CARD", "没有阅读卡"),
    SelectCard(2, "SELECT_CARD", "选卡"),
    WriteCard(3, "WRITE_CARD", "填写赠送信息"),
    VerifyPayPassword(4, "VERIFY_PAY_PASSWORD", "验证支付密码"),
    CommitPassword(5, "COMMIT_PASSWORD", "验证密码"),
    SHARE(6, "SHARE", "分享"),
}

enum class SourceType(val index: Int, val type: String, val nick: String) {
    CARD_PACKAGE(1, "CARD_PACKAGE", "我的卡包"),
    CARD_DETAIL(2, "CARD_DETAIL", "储值卡详情"),
    CARD_RECORD(3, "CARD_RECORD", "卡片记录"),
}


/**
 * 可变透传数据
 */
data class TransparentData(
    //开卡前校验和提交
    /**
     * 阅读卡卡号
     */
    var certificateCode: String = "",
    /**
     * 每日消费限额,没有设置就不传!
     */
    var dailyLimitAmount: String? = null,
    /**
     * 校验密码
     */
    var password: String = "",
    /**
     * 被赠送人手机号
     */
    var phone: String = "",
    /**
     * 电话区号
     */
    var phoneAreaCode: String = "",

    //分享内容
    /**
     * 失效时间戳
     */
    var expirationTimeStamp: Long = 0L,
    /**
     * 分享链接
     */
    var shareUrl: String = "",
    /**
     * 开片封面
     */
    var cardCoverUrl: String = "",

    /**
     * 是否回显数据(目前处理，重新赠送)
     */
    var isEchoShow: Boolean = false,
    /**
     *用户脱敏实名
     */
    var name: String = "",
    /**
     *用户昵称
     */
    var nickName: String = "",
)