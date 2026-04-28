package com.sisyphe.framework

import android.content.Context
import com.alibaba.android.arouter.facade.annotation.Route
import com.sisyphe.toolkit.IEventInject
import kotlinx.serialization.json.JsonObject

//@Tenon(name = "/framework/trackLambdaEvent")
@Route(path = "/framework/trackLambdaEvent")
class EventInjectImpl : IEventInject {

    override fun init(context: Context?) {

    }

    override fun trackLambda(eventName: String, builder: () -> JsonObject) {
        com.sisyphe.framework.trackLambda(eventName) {
            builder.invoke()
        }
    }
}