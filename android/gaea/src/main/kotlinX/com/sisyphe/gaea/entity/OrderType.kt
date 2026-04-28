package com.sisyphe.gaea.entity

enum class OrderType(val describe: String) {
    ONLINE_RETAIL("线上零售"),
    STORE_LIGHT_FOOD("门店轻餐饮"),
    STORE_REAL_TIME_TRADING("门店即时交易"),
    VIRTUAL_GOODS_TRADING("虚拟商品交易"),
    ONLINE_PRE_SALES("线上预售"),
    PAY_DIFFERENCE("补差价订单"),
    PRE_SALE_SELF_PICKUP("预售自提"),
    FLASH_KILLING("秒杀订单"),
}