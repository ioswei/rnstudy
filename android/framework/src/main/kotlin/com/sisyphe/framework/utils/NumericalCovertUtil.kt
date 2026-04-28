package com.sisyphe.framework.utils

@Deprecated(
    message = "避免重复的工具类被过度使用，后期替换困难，新功能不使用该工具方法",
    replaceWith = ReplaceWith(expression = "", imports = arrayOf()),
    level = DeprecationLevel.WARNING
)
class NumericalCovertUtil {
    companion object {

        /**
         * 返回字符串类型：双精度转字符串，有小数时保留x位，否则返回整型字符串
         * @param double 双精度原始数值
         * @param decimalNum 返回值精确位（当存在小数时）
         * @param isZeroRetainDecimal 小数为0时，是否保留decimalNum位
         */
        @Deprecated(
            message = "避免重复的工具类被过度使用，后期替换困难，新功能不使用该工具方法",
            replaceWith = ReplaceWith(
                expression = "String.format(\"%.2f\", double)", imports = arrayOf("kotlin.String", "kotlin.text")
            ),
            level = DeprecationLevel.WARNING
        )
        fun dealDecimalAndIntegerString2Double(double: Double, decimalNum: Int, isZeroRetainDecimal: Boolean? = true): String {
            //转换格式模板
            val formatVal = "%." + decimalNum + "f"
            val tempDealVal = String.format(formatVal, double)
            val arr = tempDealVal.split(".")
            val resultVal = if (isZeroRetainDecimal == true) {
                tempDealVal
            } else {
                if (arr.size > 1 && arr[1].toInt() > 0) {
                    tempDealVal
                } else {
                    val integer = arr[0]
                    integer
                }
            }

            return resultVal
        }
    }
}