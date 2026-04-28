package com.sisyphe.toolkit

import com.alibaba.android.arouter.facade.template.IProvider
import kotlinx.serialization.json.JsonObject

interface IEventInject : IProvider {

    fun trackLambda(eventName: String, builder: () -> JsonObject)
}