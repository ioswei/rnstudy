package com.sisyphe.ui

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject

internal fun JSONObject.convert(block: (OneKeyLoginResponse?) -> Unit) {
    GlobalScope.launch(Dispatchers.IO) {
        val response = try {
            OneKeyLoginResponse(
                this@convert.optString("token"),
                this@convert.optString("authcode"),
                this@convert.optString("process_id"),
            )
        } catch (e: Exception) {
            null
        }
        withContext(Dispatchers.Main) {
            block.invoke(response)
        }
    }
}