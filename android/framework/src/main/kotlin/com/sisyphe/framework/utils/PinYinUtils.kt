package com.sisyphe.framework.utils

import com.github.promeg.pinyinhelper.Pinyin

/**
 *Created by chm
 *on 2020/11/16
 */
object PinYinUtils {
    fun tinyPinyin(src: String): String {

//        var t1 = src.toCharArray()
//        var t4 = ""
//        val t0 = t1.size
//        for (i in t1.indices) {
//            // 判断是否为汉字字符
//            t4 += if (Pinyin.isChinese(t1[i])) {
//                Pinyin.toPinyin(t1[i].toString(),",")
//            } else t1[i].toString()
//        }
        return Pinyin.toPinyin(src, ",")
    }

}