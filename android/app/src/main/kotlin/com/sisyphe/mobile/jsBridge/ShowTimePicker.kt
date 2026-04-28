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
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeFormatterBuilder
import java.util.Locale

/**
 * 弹起时间选择器
 */
@JsRegister
class ShowTimePicker : JsApi() {
    override fun <T : View, S> handle(webView: BaseSISWeb<T, S>, jsCallParam: JsCallParam) {
        val intent = LegoTimePickerActivity.newIntent(webView.context as AppCompatActivity)
        LegoTimePickerActivity.commitBlock = { input ->
            val data = mapOf("date" to input)
            jsCallParam.mCallback.callback(webView, Json.encodeToString(data))
        }
        webView.context.startActivity(intent)
    }

    override fun method(): String {
        return this::class.java.simpleName.replaceFirstChar { it.lowercase() }
    }
}

class LegoTimePickerActivity : ComponentActivity() {

    companion object {
        fun newIntent(
            context: AppCompatActivity,
        ): Intent {
            return Intent(context, LegoTimePickerActivity::class.java).apply {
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
                    val data = year.title + "-" + month.title + "-" + day.title + "-" + time.title
                    val formatter = DateTimeFormatterBuilder()
                        .appendPattern("yyyy-M月-d日-H:mm")
                        .toFormatter(Locale.CHINA)
                    val dateTime = LocalDateTime.parse(data, formatter)
                    val outputFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")
                    val outputString = dateTime.format(outputFormatter)
                    commitBlock?.invoke(outputString)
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