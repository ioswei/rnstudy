package com.sisyphe.user.util

import com.sisyphe.authorization.GenderCode

class CoverUtil {
    companion object {
        //转换用户性别
        fun covertSex(genderCode: GenderCode): String {
            return when (genderCode) {
                GenderCode.MALE -> {
                    "0"
                }
                GenderCode.FEMALE -> {
                    "1"
                }
                GenderCode.UNKNOWN -> {
                    "-1"
                }
            }
        }
    }
}