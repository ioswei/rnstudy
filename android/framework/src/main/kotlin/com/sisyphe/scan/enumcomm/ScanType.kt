package com.sisyphe.scan.enumcomm

enum class ScanType(var alias: String) {
    SCAN("扫描"),
    INPUT("输入"),
    SWITCH_SCAN("扫码"),
    SWITCH_INPUT("输入"),
    SEARCH("搜索"),
    SWITCH_RESULT("搜索结果列表"),
    SEARCH_GOOD("搜索商品详情")
}