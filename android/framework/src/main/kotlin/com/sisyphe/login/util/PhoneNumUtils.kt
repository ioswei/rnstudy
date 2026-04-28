package com.sisyphe.login.util

import com.sisyphe.authorization.PhoneAreaCode

class PhoneNumUtils {
    companion object {
        /**
         * 获取不带空字符的手机号
         */
        fun trimPhoneNum(phoneNum: String?): String? {
            return if (phoneNum == null || "" == phoneNum.trim { it <= ' ' }) {
                ""
            } else phoneNum.replace(" ".toRegex(), "")
        }

        fun areaCode2Enum(areaCode: String): PhoneAreaCode? {
            return if ("+86" == areaCode) {
                PhoneAreaCode.MAINLAND
            } else if ("+852" == areaCode) {
                PhoneAreaCode.HK
            } else if ("+853" == areaCode) {
                PhoneAreaCode.MACAO
            } else if ("+886" == areaCode) {
                PhoneAreaCode.TAIWAN
            } else {
                PhoneAreaCode.MAINLAND
            }
        }
    }
}