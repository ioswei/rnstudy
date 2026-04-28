package com.sisyphe.toolkit

import java.math.BigDecimal

/**
 * BigDecimalUtils
 */
object BigDecimalUtils {
    /**
     * 提供精确的除法运算。当发生除不尽的情况时，由scale参数指定精度，以后的数字四舍五入
     *
     * @param v1    被除数
     * @param v2    除数
     * @param scale 表示需要精确到小数点以后几位
     * @return 两个参数的商
     */
    fun div(v1: String?, v2: String?, scale: Int): String {
        require(scale >= 0) { "保留的小数位数必须大于零" }
        val b1 = BigDecimal(v1)
        val b2 = BigDecimal(v2)
        return b1.divide(b2, scale, BigDecimal.ROUND_HALF_UP).toString()
    }

    /**
     * 提供精确的小数位四舍五入处理
     *
     * @param v     需要四舍五入的数字
     * @param scale 小数点后保留几位
     * @return 四舍五入后的结果
     */
    fun round(v: String?, scale: Int): String {
        if (v == null || "null" == v || "" == v) {
            return "0.00"
        }
        require(scale >= 0) { "保留的小数位数必须大于零" }
        val b = BigDecimal(v)
        return b.setScale(scale, BigDecimal.ROUND_HALF_UP).toString()
    }

    /**
     * 格式化价格
     * 如果价格出现小数，则保留两位小数，
     * 一位小数，自动补全两位消失
     * 如果后面小数为=0，或者是 =00
     * 则保留整数数
     *
     * @param v1
     * @return
     */
    fun formatPrice(v1: String?): String {
        if (v1 == null) {
            return ""
        }
        var str = ""
        if (v1.contains(".")) {
            str = v1.split("\\.".toRegex()).dropLastWhile { it.isEmpty() }.toTypedArray()[1]
            if (str.length == 1) {
                str = if (str == "0") {
                    v1.split("\\.".toRegex()).dropLastWhile { it.isEmpty() }.toTypedArray()[0] + ".00"
                } else {
                    v1.split("\\.".toRegex()).dropLastWhile { it.isEmpty() }.toTypedArray()[0] + "." + v1.split("\\.".toRegex()).dropLastWhile { it.isEmpty() }.toTypedArray()[1] + "0"
                }
            } else if (str.length == 2) {
                str = v1
            } else if (str.length > 2) {
                str = str.substring(0, 2)
                str = v1.split("\\.".toRegex()).dropLastWhile { it.isEmpty() }.toTypedArray()[0] + "." + str
            } else {
                str = v1
            }
        } else {
            str = "$v1.00"
        }
        return str
    }
}

/**
 * 自动省略 Double 类型的小数位
 */
fun Double.automaticallyOmitDecimalPlaces(): String {
    return if (this % 1 == 0.0) {
        this.toInt().toString()
    } else {
        this.toString()
    }
}