package com.sisyphe.framework.jsBridge

import android.graphics.Bitmap
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.bumptech.glide.request.target.SimpleTarget
import com.bumptech.glide.request.transition.Transition
import com.js.register.annotation.JsRegister
import com.sisyphe.toolkit.urlDecode
import com.sisyphe.webview.api.JsApi
import com.sisyphe.webview.api.base.BaseSISWeb
import com.sisyphe.webview.api.param.JsCallParam
import org.json.JSONObject

@JsRegister
class PreLoadImages : JsApi() {
    override fun <T : View, S> handle(webView: BaseSISWeb<T, S>, jsCallParam: JsCallParam) {
        val params = jsCallParam.paramStr
        if (params.isNotEmpty()) {
            val jsonObject = JSONObject(params.urlDecode())
            val urls = jsonObject.getJSONArray("urls")
            if (webView.context is AppCompatActivity && urls.length() > 0) {
                for (index in 0 until urls.length()) {
                    loadImage(jsonObject.getString(urls.getString(index)), webView.context as AppCompatActivity)
                }
            }
        }
    }

    override fun method(): String {
        return this::class.java.simpleName.replaceFirstChar { it.lowercase() }
    }


    private fun loadImage(url: String, activity: AppCompatActivity) {
        Glide.with(activity).asBitmap().load(url).dontAnimate().into(object : SimpleTarget<Bitmap>() {
            override fun onResourceReady(resource: Bitmap, transition: Transition<in Bitmap>?) {
            }
        })
    }

}