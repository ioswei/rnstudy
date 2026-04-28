package com.sisyphe.login.util

import android.content.Context
import com.sisyphe.authorization.Authorization
import com.sisyphe.toolkit.versionName

/**
 * 用户协议H5地址
 */
internal fun Context.getUserProtocol() = "${Authorization.hostH5}/h5/${versionName().replace(".", "_")}/agreement.html?type=1"

/**
 * 隐私政策H5地址
 */
internal fun Context.getUserPrivacy() = "${Authorization.hostH5}/h5/${versionName().replace(".", "_")}/agreement.html?type=2"
