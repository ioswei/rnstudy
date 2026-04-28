package com.sisyphe.market.jsBridge

import androidx.appcompat.app.AppCompatActivity
import com.sisyphe.framework.share.Type
import com.sisyphe.market.jsBridge.impl.IMarketJsImpl
import com.sisyphe.share.entity.poster.ActivityBlockbusterShareEntity
import com.sisyphe.toolkit.jsonInit
import com.sisyphe.toolkit.toast
import com.sisyphe.toolkit.urlDecode
import com.totoro.Totoro
import com.totoro.config.doPosterChannelInvoke
import com.totoro.config.doToggle
import com.totoro.entity.PosterShareChannel
import com.totoro.tracker.LinkShareTracker
import com.totoro.tracker.moment.impl.MomentWebPageShareEntityImpl
import com.totoro.tracker.setLinkShareEntityWrapper
import com.totoro.tracker.sina.impl.SinaWebPageShareEntityImpl
import com.totoro.tracker.wechat.impl.WechatWebPageShareEntityImpl
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable

/**
 * 2.0重磅活动分享
 */
class JsToBlockbusterDetailShare(
    private var activity: AppCompatActivity,
    private var currentUrl: String,
) : IMarketJsImpl, CoroutineScope by MainScope() {
    override fun getJsParams(content: String?) {
        if (true == content?.isNotEmpty()) {
            launch(Dispatchers.IO) {
                val decodeContent = content.urlDecode()
                val shareEntity = jsonInit().decodeFromString<ShareBlockbusterDetailShareEntity>(decodeContent)
                withContext(Dispatchers.Main) {
                    blockbusterEventShare(shareEntity)
                }
            }
        }
    }

    /**
     * 2.0重磅分享
     * 使用新版分享
     */
    private fun blockbusterEventShare(shareBlockbusterDetailShareEntity: ShareBlockbusterDetailShareEntity) {
        val shareUrl = currentUrl.substringBefore("?token").substringBefore("&token")
        Totoro.openLink<LinkShareTracker>(context = activity) {
            setLinkShareEntityWrapper(
                wechatWrapper = {
                    WechatWebPageShareEntityImpl(
                        webPageUrl = shareUrl,
                        webPageTitle = shareBlockbusterDetailShareEntity.title,
                        webPageDescription = shareBlockbusterDetailShareEntity.subtitle,
                        webPageThumbLink = shareBlockbusterDetailShareEntity.thumbUrl,
                    )
                },
                momentWrapper = {
                    MomentWebPageShareEntityImpl(
                        webPageUrl = shareUrl,
                        webPageTitle = shareBlockbusterDetailShareEntity.title,
                        webPageDescription = shareBlockbusterDetailShareEntity.subtitle,
                        webPageThumbLink = shareBlockbusterDetailShareEntity.thumbUrl,
                    )
                },
                sinaWrapper = {
                    SinaWebPageShareEntityImpl(
                        webPageUrl = shareUrl,
                        webPageTitle = shareBlockbusterDetailShareEntity.title,
                        webPageDescription = shareBlockbusterDetailShareEntity.subtitle,
                        webPageThumbLink = shareBlockbusterDetailShareEntity.thumbUrl
                    )
                }
            )

            doToggle {
                Totoro.openPoster(context = activity, posterType = Type.PosterType.BLOCKBUSTER) {
                    setPosterEntity(
                        ActivityBlockbusterShareEntity(
                            title = shareBlockbusterDetailShareEntity.title,
                            subtitle = shareBlockbusterDetailShareEntity.subtitle,
                            posterDesc = shareBlockbusterDetailShareEntity.posterDesc,
                            posterImageUrl = shareBlockbusterDetailShareEntity.posterImageUrl,
                            thumbUrl = shareBlockbusterDetailShareEntity.thumbUrl,
                            url = shareUrl,
                        )
                    )

                    doPosterChannelInvoke {
                        if (PosterShareChannel.DOWNLOAD == it) {
                            activity.toast("保存到相册成功")
                        }
                    }
                }
            }
        }
    }


    /**
     * 2.0重磅活动分享
     */
    @Serializable
    data class ShareBlockbusterDetailShareEntity(
        /** 标题 */
        var title: String = "",
        /** 副标题 */
        var subtitle: String = "",
        /** 分享缩略图 */
        var thumbUrl: String = "",
        /** 海报描述 */
        var posterDesc: String = "",
        /** 海报书图 */
        var posterImageUrl: String = "",
    )
}