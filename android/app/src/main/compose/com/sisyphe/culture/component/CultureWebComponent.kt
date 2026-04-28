package com.sisyphe.culture.component

import android.app.Activity
import android.view.View
import android.view.ViewGroup.LayoutParams
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import com.lego.basic.LegoText
import com.lego.design.lego_design_color_text_icon_black_1
import com.lego.design.lego_design_title_serif_03_600
import com.sisyphe.framework.view.hybrid.SisypheX5WebView
import com.sisyphe.webview.api.SISWeb
import com.sisyphe.webview.x5.webclient.DefaultSISX5WebChromeClient
import com.sisyphe.webview.x5.webclient.DefaultSISX5WebViewClient
import com.sisyphe.webview.x5.webview.DefaultSISX5WebView
import com.tencent.smtt.export.external.interfaces.IX5WebChromeClient

@Composable
internal fun CultureWebComponent(modifier: Modifier = Modifier, cultureWebViewModel: CultureWebViewModel = viewModel(), activity: Activity) {
    val url by remember { cultureWebViewModel.url }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(color = Color.White, shape = RoundedCornerShape(4.dp))
            .clip(RoundedCornerShape(4.dp))
    ) {
        LegoText(
            text = "活动详情",
            attribute = lego_design_title_serif_03_600,
            color = lego_design_color_text_icon_black_1,
            modifier = Modifier
                .padding(start = 12.dp)
                .padding(vertical = 12.dp)
        )

        var webViewHeight by remember { mutableStateOf(0.dp) }
        val density = LocalDensity.current
        var customView by remember { mutableStateOf<View?>(null) }
        var callBack by remember { mutableStateOf<IX5WebChromeClient.CustomViewCallback?>(null) }
        var customVisible by remember { mutableStateOf(false) }

        Box(modifier = Modifier.fillMaxWidth()) {
            AndroidView(
                modifier = Modifier
                    .fillMaxWidth()
                    .onGloballyPositioned {
                        with(density) {
                            webViewHeight = it.size.height.toDp()
                        }
                    },
                factory = {
                    SisypheX5WebView(it).apply {
                        setOnShowCustomView { view, callback ->
                            if (null != customView) {
                                callback?.onCustomViewHidden()
                                return@setOnShowCustomView
                            }
                            customView = view
                            callBack = callback
                            customVisible = true
                        }
                        setOnHideCustomView {
                            if (null == customView) {
                                return@setOnHideCustomView
                            }
                            customVisible = false
                            callBack?.onCustomViewHidden()
                        }
                    }
                }
            ) { webView ->
                initWebView(webView)
                wrapWebContainer(activity, webView)

                webView.loadUrl(url)
            }

            if (customVisible) {
                AndroidView(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(webViewHeight),
                    factory = {
                        View(it).apply {
                            layoutParams = LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT)
                        }
                    }
                ) {
                    customView = it
                }
            }
        }
    }
}

private fun initWebView(webView: SisypheX5WebView) {
    with(webView) {
//        setJsInterface(
//            JsIntegration(
//                context = webView.context,
//                shoppingCartViewModel = shoppingCartViewModel,
//                productViewModel = productViewModel,
//                skuBottomSheetGlue = skuBottomSheetGlue,
//                supportFragmentManager = supportFragmentManager
//            )
//        )

//        setOnShowCustomView { view, callback ->
//            if (null != mCustomView) {
//                callback?.onCustomViewHidden()
//                return@setOnShowCustomView
//            }
//            mCustomView = view
//            mCallback = callback
//            binding.libCultureActivityCultureDetailVideoContainer.addView(
//                mCustomView,
//                FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT)
//            )
//            binding.libCultureActivityCultureDetailVideoContainer.visibility = View.VISIBLE
//            isFullPlay = true
//        }

//        setOnHideCustomView {
//            if (null == mCustomView) {
//                return@setOnHideCustomView
//            }
//            binding.libCultureActivityCultureDetailVideoContainer.visibility = View.GONE
//
//            binding.libCultureActivityCultureDetailVideoContainer.removeView(mCustomView)
//            mCallback?.onCustomViewHidden()
//            mCustomView = null
//            isFullPlay = false
//        }
    }
}

/**
 * 将 WebView 放入 Web 容器
 */
private fun wrapWebContainer(activity: Activity, webView: SisypheX5WebView) {
    SISWeb.withX5(activity)
        .setWebView(DefaultSISX5WebView(webView))
        .setWebViewClient(webView.webViewClient as DefaultSISX5WebViewClient)
        .setWebChromeClient(webView.webChromeClient as DefaultSISX5WebChromeClient)
        .build().webViewHolder.webView as com.tencent.smtt.sdk.WebView
}

internal class CultureWebViewModel : ViewModel() {

    var url = mutableStateOf("")

    fun updateUrl(url: String) {
        this.url.value = url
    }
}