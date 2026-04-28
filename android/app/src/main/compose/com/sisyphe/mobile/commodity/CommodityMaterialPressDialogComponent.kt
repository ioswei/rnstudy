package com.sisyphe.mobile.commodity

import android.view.ViewGroup
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.lego.design.lego_design_color_line_gray_1
import com.sisyphe.framework.view.hybrid.SisypheX5WebView
import com.sisyphe.toolkit.urlDecode
import com.sisyphe.webview.api.SISWeb
import com.sisyphe.webview.x5.webclient.DefaultSISX5WebChromeClient
import com.sisyphe.webview.x5.webclient.DefaultSISX5WebViewClient
import com.sisyphe.webview.x5.webview.DefaultSISX5WebView
import com.tencent.smtt.sdk.WebView
import java.net.URLDecoder

/**
 * 出版社弹窗
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CommodityMaterialPressDialogComponent(
    activity: AppCompatActivity,
    modifier: Modifier = Modifier,
    commodityMaterialViewModel: CommodityMaterialViewModel
) {
    ModalBottomSheet(
        shape = RoundedCornerShape(12.dp),
        onDismissRequest = {
            commodityMaterialViewModel.hidePressDialog()
        },
        dragHandle = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(24.dp)
                    .background(color = Color.White),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .width(36.dp)
                        .height(5.dp)
                        .background(color = lego_design_color_line_gray_1, shape = CircleShape)
                )
            }
        },
        modifier = modifier
            .fillMaxWidth()
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.8f)
                .background(color = Color.White)
        ) {
            item {
                val pressUrl by remember { commodityMaterialViewModel.pressUrl }

                AndroidView(
                    factory = { context ->
                        SisypheX5WebView(context).apply {
                            layoutParams = ViewGroup.LayoutParams(
                                ViewGroup.LayoutParams.MATCH_PARENT,
                                ViewGroup.LayoutParams.MATCH_PARENT
                            )
                            isFocusable = true
                            isFocusableInTouchMode = true
                            requestFocus()
                        }
                    },
                    modifier = Modifier
                ) { webView ->
                    wrapWebContainer(activity = activity, webView = webView)
                    webView.loadUrl(pressUrl.urlDecode())
                }
            }
        }
    }
}

/**
 * 将 WebView 放入 Web 容器
 */
private fun wrapWebContainer(activity: AppCompatActivity, webView: SisypheX5WebView) {
    SISWeb.withX5(activity)
        .setWebView(DefaultSISX5WebView(webView))
        .setWebViewClient(webView.webViewClient as DefaultSISX5WebViewClient)
        .setWebChromeClient(webView.webChromeClient as DefaultSISX5WebChromeClient)
        .build().webViewHolder.webView as WebView
}