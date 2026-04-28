package com.sisyphe.market.jsBridge

import androidx.appcompat.app.AppCompatActivity
import com.sisyphe.market.jsBridge.impl.IMarketJsImpl
import com.sisyphe.share.entity.poster.RobTombSubscribeShareEntity
import com.sisyphe.share.wrap.MarketingJsDaoMuShare
import com.sisyphe.toolkit.jsonInit
import com.sisyphe.toolkit.urlDecode
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.net.URLDecoder


/**
 * 盗墓笔记预约分享
 */
class JsToShareDm01ReservationDetail(
    private var activity: AppCompatActivity,
    private var currentUrl: String,
) : IMarketJsImpl, CoroutineScope by MainScope() {
    override fun getJsParams(content: String?) {
        if (true == content?.isNotEmpty()) {
            launch(Dispatchers.IO) {
                val decodeContent = content.urlDecode()
                val shareEntity = jsonInit().decodeFromString<RobTombSubscribeShareEntity>(decodeContent)
                withContext(Dispatchers.Main) {
                    val shareUrl = currentUrl.substringBefore("?token").substringBefore("&token")
                    MarketingJsDaoMuShare.shareDaoMuSubscribeActivity(shareUrl, activity, shareEntity)
                }
            }
        }
    }
}