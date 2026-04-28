package com.sisyphe.mobile.jsBridge

import android.net.Uri
import android.view.View
import com.alibaba.android.arouter.launcher.ARouter
import com.js.register.annotation.JsRegister
import com.sisyphe.framework.jsBridge.JsBridgeAbsRequest
import com.sisyphe.framework.jsBridge.JsBridgeAbsResponse
import com.sisyphe.framework.jsBridge.fail
import com.sisyphe.framework.jsBridge.finish
import com.sisyphe.framework.jsBridge.toJsonString
import com.sisyphe.share.entity.remote.BadgeInfo
import com.sisyphe.share.entity.remote.RankData
import com.sisyphe.toolkit.jsonInit
import com.sisyphe.webview.api.JsApi
import com.sisyphe.webview.api.base.BaseSISWeb
import com.sisyphe.webview.api.param.JsCallParam
import kotlinx.serialization.Serializable

@JsRegister
class NavigateTo : JsApi() {

    private companion object {
        const val SCHEME = "sisyphe"
        const val ROUTER_SHARE = "/share"
    }

    override fun method(): String {
        return this::class.java.simpleName.replaceFirstChar { it.lowercase() }
    }

    override fun <T : View, S> handle(webView: BaseSISWeb<T, S>, jsCallParam: JsCallParam) {
        val params = jsCallParam.paramStr

        if (params.isNotEmpty()) {
            val navigateToUri = jsonInit().decodeFromString<NavigateToUri<ShareBaseInfo>>(params)
            val uri = Uri.parse(navigateToUri.url)
            if (SCHEME == uri.scheme) {
                when (uri.path) {
                    ROUTER_SHARE -> {
                        val shareBaseInfo = navigateToUri.params
                        shareBaseInfo.apply {
                            if (null != this) {
                                try {
                                    when (this.pageType) {
                                        ShareInfo.PageType.DEFAULT -> {
                                            val shareData = jsonInit().decodeFromString<NavigateToUri<ShareBaseInfo>>(params)
                                            Share.showDefault(
                                                context = webView.context,
                                                shareData = shareData.params!!,
                                                onChannelClick = {
                                                    jsCallParam.finish(webView = webView, callBackData = JsBridgeAbsRequest(data = it).toJsonString())
                                                },
                                                onDismissListener = {
                                                    jsCallParam.finish(webView = webView)
                                                }
                                            )
                                        }

                                        ShareInfo.PageType.BLUE_LOCK_RANK -> {
                                            val shareData = jsonInit().decodeFromString<NavigateToUri<AppShareInfo<RankData>>>(params)

                                            Share.show(
                                                context = webView.context,
                                                shareData = shareData.params!!,
                                                onChannelClick = {
                                                    jsCallParam.finish(webView = webView, callBackData = JsBridgeAbsRequest(data = it).toJsonString())
                                                },
                                                onDismissListener = {
                                                    jsCallParam.finish(webView = webView)
                                                }
                                            )
                                        }

                                        ShareInfo.PageType.BLUE_LOCK_PARTNER -> {
                                            val shareData = jsonInit().decodeFromString<NavigateToUri<AppShareInfo<RankData>>>(params)
                                            Share.show(
                                                context = webView.context,
                                                shareData = shareData.params!!,
                                                onChannelClick = {
                                                    jsCallParam.finish(webView = webView, callBackData = JsBridgeAbsRequest(data = it).toJsonString())
                                                },
                                                onDismissListener = {
                                                    jsCallParam.finish(webView = webView)
                                                }
                                            )
                                        }

                                        ShareInfo.PageType.BADGE -> {
                                            val shareData = jsonInit().decodeFromString<NavigateToUri<AppShareInfo<BadgeInfo>>>(params)
                                            Share.show(
                                                context = webView.context,
                                                shareData = shareData.params!!,
                                                onChannelClick = {
                                                    jsCallParam.finish(webView = webView, callBackData = JsBridgeAbsRequest(data = it).toJsonString())
                                                },
                                                onDismissListener = {
                                                    jsCallParam.finish(webView = webView)
                                                }
                                            )
                                        }
                                    }
                                } catch (e: Exception) {
                                    jsCallParam.fail(webView = webView, errorMessage = "${e.message}")
                                }
                            } else {
                                jsCallParam.fail(webView = webView, errorMessage = "params 不能为空")
                            }
                        }
                    }

                    else -> {
                        ARouter.getInstance().build(uri).navigation()
                        jsCallParam.finish(webView = webView)
                    }
                }
            }
        } else {
            jsCallParam.fail(webView = webView, errorMessage = "params 不能为空")
        }
    }

    @Serializable
    internal data class NavigateToUri<T>(
        val url: String = "",
        var params: T? = null
    ) : JsBridgeAbsResponse()
}