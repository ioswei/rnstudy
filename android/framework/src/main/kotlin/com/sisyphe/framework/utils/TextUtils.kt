package com.sisyphe.framework.utils

/**
 *
 */
object TextUtils {

    /**
     * 处理文字异常换行
     */
    fun getLineFeedStr(contentStr: String? = null): String? {
        contentStr?.let {
            val arr: CharArray = contentStr.toCharArray()
            for (i in arr.indices) {
                if (arr[i] == ' ') {
                    arr[i] = '\u3000'
                } else if (arr[i] < '\u007f') {
                    arr[i] = arr[i] + 65248
                }
            }
            return String(arr)
        }
        return contentStr
    }

}