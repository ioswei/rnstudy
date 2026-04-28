package com.sisyphe.framework.utils


/**
 * 金额逻辑处理
 * 如果是整数，则显示为整数
 * 否则显示为double类型
 */
fun Double.toMoneyFormattedString(): String {
    return if (this == this.toInt().toDouble()) {
        val showData = this.toInt().toString()
        String.format("%s", showData)
    } else {
        String.format("%s", this)
    }
}