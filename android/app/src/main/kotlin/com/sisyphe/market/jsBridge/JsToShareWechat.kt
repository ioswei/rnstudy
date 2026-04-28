package com.sisyphe.market.jsBridge

import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.FragmentManager
import com.sisyphe.market.jsBridge.impl.IMarketJsImpl
import com.sisyphe.mobile.wxapi.WxShareUtil
import com.sisyphe.toolkit.urlDecode
import com.tencent.mm.opensdk.modelmsg.SendMessageToWX
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.URLDecoder

/**
 * 分享链接到微信
 */
class JsToShareLinkWechat(
    private var activity: AppCompatActivity,
    var mFragmentManager: FragmentManager? = null,
) : IMarketJsImpl, CoroutineScope by MainScope() {
    override fun getJsParams(content: String?) {
        launch(Dispatchers.IO) {
            try {
                val jsonObject = JSONObject(content.urlDecode())
                /** 分享地址，如果传了端上会用传递的值作为分享链接 */
                val shareUrl = jsonObject.optString("shareUrl")
                /** 分享标题 */
                val shareTitle = jsonObject.optString("shareTitle")
                /** 分享简介 */
                val shareDescribe = jsonObject.optString("shareDescribe")
                /** 分享图链接 */
                val shareImg = jsonObject.optString("shareImg")
                /** 分享正方形图链接 */
                val shareSquareImg = jsonObject.optString("shareSquareImg")
                withContext(Dispatchers.Main) {
                    //分享链接
                    WxShareUtil.getInstance(activity).shareUrlToWx(shareUrl, shareTitle, shareDescribe, shareSquareImg, SendMessageToWX.Req.WXSceneSession, shareImg)
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}