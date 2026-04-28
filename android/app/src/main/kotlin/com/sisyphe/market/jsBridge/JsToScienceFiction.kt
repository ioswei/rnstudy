package com.sisyphe.market.jsBridge

import androidx.appcompat.app.AppCompatActivity
import com.sisyphe.framework.share.Type
import com.sisyphe.market.jsBridge.impl.IMarketJsImpl
import com.sisyphe.share.entity.poster.ActivityPosterShareEntity
import com.sisyphe.toolkit.jsonInit
import com.sisyphe.toolkit.pick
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
import java.net.URLDecoder

/**
 * 科幻月分享
 */
class JsToScienceFiction(
    private var activity: AppCompatActivity,
    private var currentUrl: String,
) : IMarketJsImpl, CoroutineScope by MainScope() {
    override fun getJsParams(content: String?) {
        if (true == content?.isNotEmpty()) {
            launch(Dispatchers.IO) {
                val decodeContent = content.urlDecode()
                val shareEntity = jsonInit().decodeFromString<ShareScienceFictionEntity>(decodeContent)
                withContext(Dispatchers.Main) {
                    newShare(shareEntity)
                }
            }
        }
    }

    /**
     * 新版分享方法
     */
    private fun newShare(shareEntity: ShareScienceFictionEntity) {
        val shareUrl = currentUrl.substringBefore("?token").substringBefore("&token")
        Totoro.openLink<LinkShareTracker>(context = activity) {
            setLinkShareEntityWrapper(wechatWrapper = {
                WechatWebPageShareEntityImpl(
                    webPageUrl = shareUrl,
                    webPageTitle = shareEntity.title,
                    webPageDescription = shareEntity.subtitle,
                    webPageThumbLink = shareEntity.shareThumbnailsUrl,
                )
            }, momentWrapper = {
                MomentWebPageShareEntityImpl(
                    webPageUrl = shareUrl,
                    webPageTitle = shareEntity.title,
                    webPageDescription = shareEntity.subtitle,
                    webPageThumbLink = shareEntity.shareThumbnailsUrl,
                )
            }, sinaWrapper = {
                SinaWebPageShareEntityImpl(
                    webPageUrl = shareUrl, webPageTitle = shareEntity.title, webPageDescription = shareEntity.subtitle, webPageThumbLink = shareEntity.shareThumbnailsUrl
                )
            })

            doToggle {
                Totoro.openPoster(context = activity, posterType = Type.PosterType.ACTIVITY) {
                    setPosterEntity(
                        ActivityPosterShareEntity(
                            title = shareEntity.title,
                            subtitle = shareEntity.subtitle,
                            introduce = shareEntity.briefIntroduction,
                            bookList = shareEntity.spuCoverList.pick { it.appImgUrl },
                            postImageUrl = shareEntity.sharePosterIllustrationsUrl,
                            shareUrl = shareUrl,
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

    @Serializable
    data class ShareScienceFictionEntity(
        /**
         * 副标题
         */
        var subtitle: String = "",

        /**
         * 专题标题
         */
        var title: String = "",

        /**
         * 简介
         */
        var briefIntroduction: String = "",

        /**
         * 分享海报配图
         */
        var sharePosterIllustrationsUrl: String = "",

        /**
         * 分享缩略图
         */
        var shareThumbnailsUrl: String = "",

        /**
         * 分享书封面
         */
        var spuCoverList: List<CoverEntity> = arrayListOf(),

        ) {

        @Serializable
        data class CoverEntity(
            var spuCode: String = "",
            var spuType: Int = 0,
            var appShowName: String = "",
            var appImgUrl: String = "",
        )
    }


}