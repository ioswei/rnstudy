package com.sisyphe.im.bean

import com.sisyphe.im.adapter.MessageAdapterEnum

/**
 *Created by chm
 *on 2020/12/25
 */
data class MessageCenterContentBean(var enum: MessageAdapterEnum, var data: Any? = null)