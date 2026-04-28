package com.sisyphe.framework

import androidx.appcompat.app.AppCompatActivity
import com.alibaba.android.arouter.facade.template.IProvider
import com.gaea.ext.exec.entity.RemoteWrapResponse
import com.sisyphe.gaea.pojo.response.CheckUpdateResponseX
import com.sisyphe.gaea.pojo.response.ProtocolUpdateResponseX

interface IPreferenceInterface : IProvider {

    /**
     * 提取版本更新
     */
    fun extractVersionUpdate(activity: AppCompatActivity, response: RemoteWrapResponse<CheckUpdateResponseX>, versionUpdateType: VersionUpdateType, block: (isNew: Boolean) -> Unit)

    /**
     * 提取功能级别的版本更新
     */
    fun extractVersionUpdateForFunction(activity: AppCompatActivity, response: CheckUpdateResponseX, block: (isNew: Boolean) -> Unit)

    /**
     * 提取协议更新
     */
    fun extractProtocolUpdate(activity: AppCompatActivity, isFirstOpen: Boolean, response: RemoteWrapResponse<ProtocolUpdateResponseX>, block: (isAgree: Boolean) -> Unit)

    enum class VersionUpdateType(val describe: String) {
        MANUAL_UPDATE("手动更新"),
        AUTOMATIC_UPDATE("自动更新"),
    }

}