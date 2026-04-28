package com.sisyphe.framework

import com.sensorsdata.analytics.android.sdk.SensorsDataAPI
import com.sisyphe.toolkit.trojan
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import org.json.JSONArray
import org.json.JSONObject

@Deprecated(
    message = "旧版埋点已经不使用了，但是代码仍然需要存在，使用新版埋点不需要传eventName",
    replaceWith = ReplaceWith(
        expression = "track(block)",
        imports = arrayOf("com.sisyphe.framework.track")
    ),
    level = DeprecationLevel.WARNING
)
fun trackLambda(eventName: String, block: () -> JsonObject = { buildJsonObject { } }) {
    runCatching {
        SensorsDataAPI.sharedInstance().track(eventName, block.invoke().toOrgJsonObject().apply {
            trojan.warn("$eventName: $this")
        })
    }
}

/**
 * 新版埋点函数（通常情况下使用[clickTrack]和[viewTrack]就能满足需求）
 */
fun track(block: () -> JsonObject = { buildJsonObject { } }) {
    runCatching {
        SensorsDataAPI.sharedInstance().track("GeneralEvent", block.invoke().toOrgJsonObject().apply {
            trojan.warn("新版埋点参数： $this")
        })
    }
}

/**
 * 新版点击事件埋点
 */
fun clickTrack(block: () -> JsonObject = { buildJsonObject { } }) {
    runCatching {
        SensorsDataAPI.sharedInstance().track("GeneralEvent", block.invoke().toOrgJsonObject()
            .also {
                it.put("EventType", "Click")
            }.apply {
                trojan.warn("新版埋点参数： $this")
            })
    }
}

/**
 * 新版曝光事件埋点
 */
fun viewTrack(block: () -> JsonObject = { buildJsonObject { } }) {
    runCatching {
        SensorsDataAPI.sharedInstance().track("GeneralEvent", block.invoke().toOrgJsonObject()
            .also {
                it.put("EventType", "View")
            }
            .apply {
                trojan.warn("新版埋点参数： $this")
            }
        )
    }
}

private fun JsonObject.toOrgJsonObject(): JSONObject {
    val orgJsonObject = JSONObject()
    for ((key, jsonElement) in this) {
        when (jsonElement) {
            is JsonPrimitive -> orgJsonObject.put(key, jsonElement.content)
            is JsonObject -> orgJsonObject.put(key, jsonElement.toOrgJsonObject())
            is JsonArray -> orgJsonObject.put(key, jsonElement.toOrgJsonArray())
        }
    }
    return orgJsonObject
}

private fun List<JsonElement>.toOrgJsonArray(): JSONArray {
    val orgJsonArray = JSONArray()
    for (jsonElement in this) {
        when (jsonElement) {
            is JsonPrimitive -> orgJsonArray.put(jsonElement.content)
            is JsonObject -> orgJsonArray.put(jsonElement.toOrgJsonObject())
            is JsonArray -> orgJsonArray.put(jsonElement.toOrgJsonArray())
        }
    }
    return orgJsonArray
}
