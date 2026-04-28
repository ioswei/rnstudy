package com.sisyphe.framework.web

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import com.alibaba.android.arouter.facade.annotation.Route
import com.sisyphe.framework.view.hybrid.SisypheX5WebView
import com.sisyphe.toolkit.Router
import com.sisyphe.webview.api.SISWeb
import com.sisyphe.webview.x5.webview.DefaultSISX5WebView
import com.tencent.smtt.sdk.WebView


@Route(path = Router.ActivityScope.webContainer)
class WebContainerActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            Scaffold {
                MainBody(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(it)
                )
            }
        }
    }
}

@Composable
private fun MainBody(modifier: Modifier) {
    var webView by remember { mutableStateOf<WebView?>(null) }

    Box(modifier = modifier) {
        AndroidView(
            factory = {
                val x5WebView = SisypheX5WebView(it)
                SISWeb.withX5(it as AppCompatActivity)
                    .setWebView(DefaultSISX5WebView(x5WebView))
                    .setWebViewClient(x5WebView.webViewClient as SisypheX5WebView.SisypheWebViewClient)
                    .setWebChromeClient(x5WebView.webChromeClient as SisypheX5WebView.SisypheWebChromeClient)
                    .build().webViewHolder.webView as WebView
            },
            modifier = Modifier.fillMaxSize()
        ) {
            webView = it
        }
    }

    LaunchedEffect(Unit) {
        webView?.loadUrl("http://172.16.13.92:8001/h5/app-debug/api-detail?name=action&title=未归类方法")
    }
}