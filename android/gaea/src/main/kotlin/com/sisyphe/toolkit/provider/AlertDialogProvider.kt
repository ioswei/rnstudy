package com.sisyphe.toolkit.provider

import com.alibaba.android.arouter.facade.template.IProvider

interface AlertDialogProvider : IProvider {

    fun alert(alertEntity: AlertEntity, onNegativeClick: () -> Unit = {}, onPositiveClick: () -> Unit)
}

data class AlertEntity(
    val title: String,
    val message: String,
    val positiveButtonName: String = "确定",
    val negativeButtonName: String = "",
)