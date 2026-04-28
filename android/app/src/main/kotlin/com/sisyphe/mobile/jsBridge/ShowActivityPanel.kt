package com.sisyphe.mobile.jsBridge

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import com.js.register.annotation.JsRegister
import com.lego.LegoTimePicker
import com.sisyphe.webview.api.JsApi
import com.sisyphe.webview.api.base.BaseSISWeb
import com.sisyphe.webview.api.param.JsCallParam
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

/**
 * 弹起活动视图，选择后返回选择值
 */
@JsRegister
class ShowActivityPanel : JsApi() {

    override fun <T : View, S> handle(webView: BaseSISWeb<T, S>, jsCallParam: JsCallParam) {
        val intent = LegoActivityPageActivity.newIntent(webView.context as AppCompatActivity)
        LegoActivityPageActivity.commitBlock = { input ->
            val data = mapOf("data" to input)
            jsCallParam.mCallback.callback(webView, Json.encodeToString(data))
        }
        webView.context.startActivity(intent)
    }

    override fun method(): String {
        return this::class.java.simpleName.replaceFirstChar { it.lowercase() }
    }
}

class LegoActivityPageActivity : ComponentActivity() {

    companion object {
        fun newIntent(
            context: AppCompatActivity,
        ): Intent {
            return Intent(context, LegoActivityPageActivity::class.java).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
            }
        }

        var commitBlock: ((String) -> Unit)? = null
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.setBackgroundDrawableResource(android.R.color.transparent)
        setContent {

            val scope = rememberCoroutineScope()

            val showSheet = remember {
                mutableStateOf(false)
            }

            LegoTimePicker(
                isExpanded = showSheet,
                cancelBlock = {
                    finish()
                },
                confirmBlock = { year, month, day, time ->
                    val data = year.title + "-" + month.title + "-" + day.title + "_" + time.title
                    commitBlock?.invoke(data)
                }
            )

            LaunchedEffect(key1 = Unit) {
                scope.launch {
                    delay(200)
                    showSheet.value = true
                }
            }
        }
        findViewById<View>(android.R.id.content).setOnClickListener {
            finish()
        }
    }
}