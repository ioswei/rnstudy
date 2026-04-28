package com.sisyphe.framework.event

/**
 * 请求权限事件
 * */
data class PermissionsResultEvent(val requestCode: Int, val permissions: Array<String>, val grantResults: IntArray) {
    companion object {
        /**
         * 写入存储权限
         * */
        const val WRITE_EXTERNAL_STORAGE = 1
    }
}