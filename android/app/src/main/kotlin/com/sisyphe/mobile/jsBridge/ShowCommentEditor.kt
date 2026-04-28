package com.sisyphe.mobile.jsBridge

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.js.register.annotation.JsRegister
import com.lego.LegoCommentEditor
import com.sisyphe.toolkit.urlDecode
import com.sisyphe.webview.api.JsApi
import com.sisyphe.webview.api.base.BaseSISWeb
import com.sisyphe.webview.api.param.JsCallParam
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.json.JSONObject

/**
 * 弹起评论编辑器，选输入完成后返回选择值
 */
@JsRegister
class ShowCommentEditor : JsApi() {

    override fun <T : View, S> handle(webView: BaseSISWeb<T, S>, jsCallParam: JsCallParam) {
        val jsonObject = JSONObject(jsCallParam.paramStr.urlDecode())
        val maxLength = jsonObject.optInt("maxLength")
        val placeHolder = jsonObject.optString("placeHolder")
        val inputText = jsonObject.optString("inputText")

        //show LegoCommentEditorActivity
        val intent = LegoCommentEditorActivity.newIntent(
            webView.context,
            maxLength,
            placeHolder,
            inputText
        )

        LegoCommentEditorActivity.commitBlock = { input ->
            val data = mapOf("data" to input)
            jsCallParam.mCallback.callback(webView, Json.encodeToString(data))
        }

        webView.context.startActivity(intent)
    }

    override fun method(): String {
        return this::class.java.simpleName.replaceFirstChar { it.lowercase() }
    }
}

class LegoCommentEditorActivity : ComponentActivity() {

    companion object {
        fun newIntent(
            context: Context,
            maxLength: Int,
            placeHolder: String,
            inputText: String
        ): Intent {
            return Intent(context, LegoCommentEditorActivity::class.java).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
                putExtra("maxLength", maxLength)
                putExtra("placeHolder", placeHolder)
                putExtra("inputText", inputText)
            }
        }

        var commitBlock: ((String) -> Unit)? = null
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val maxLength = intent.getIntExtra("maxLength", 0)
        val placeHolder = intent.getStringExtra("placeHolder") ?: ""
        val inputText = intent.getStringExtra("inputText") ?: ""

        //make background transparent
        window.setBackgroundDrawableResource(android.R.color.transparent)
        setContent {
            LegoCommentEditor(
                maxLength = maxLength,
                hintText = placeHolder,
                inputText = inputText,
                commitBlock = { input ->
                    commitBlock?.invoke(input)
                    finish()
                },
            )
        }
        //dismiss activity on background click
        findViewById<View>(android.R.id.content).setOnClickListener {
            finish()
        }
    }
}