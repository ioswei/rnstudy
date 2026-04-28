package com.sisyphe.framework.event

/**
 * 统一切换事件
 */
data class CommonSwitchEvent(var switchType: SwitchType)

enum class SwitchType(val type: Int, val desc: String) {

    FRAGMENT_BOOK_SHOP(0, "门店找书"),

    DIALOG_SCAN(1, "扫一扫"),

    DIALOG_TODAYBOOK(2, "每日荐书"),

    DIALOG_REQUEST_ACT_CARD_PACKAGE(3, "卡包"),
}