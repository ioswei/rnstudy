package com.sisyphe.search.entity

enum class BookFilterEnum(val type: Int, val value: BookFilterEntity, val alias: String) {
    DEFAULT(1, BookFilterEntity(orderByPublishTime = true, orderDesc = true), "默认"),
    PRICE_ASC(2, BookFilterEntity(orderByPrice = true, orderDesc = false), "价格升序"),
    PRICE_DESC(3, BookFilterEntity(orderByPrice = true, orderDesc = true), "价格降序"),
    SALES(4, BookFilterEntity(orderBySoldVolume = true, orderDesc = true), "销量"),
    GOODS_BOOK(5, BookFilterEntity(spuType = 1), "图书"),
    GOODS_OTHER(6, BookFilterEntity(spuType = 3), "文创"),
    GOODS_ALL(7, BookFilterEntity(orderByPublishTime = true, orderDesc = true), "全部"),
}