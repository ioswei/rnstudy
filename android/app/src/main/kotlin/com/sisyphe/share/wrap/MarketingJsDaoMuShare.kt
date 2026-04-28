package com.sisyphe.share.wrap

import android.content.Context
import com.sisyphe.config.SisypheConfig
import com.sisyphe.framework.share.Type
import com.sisyphe.share.entity.poster.RobTombScorePosterShareEntity
import com.sisyphe.share.entity.poster.RobTombSubscribePosterShareEntity
import com.sisyphe.share.entity.poster.RobTombSubscribeShareEntity
import com.sisyphe.share.entity.poster.ShareRobTombScoreEntity
import com.sisyphe.toolkit.toast
import com.totoro.Totoro
import com.totoro.config.doPosterChannelInvoke
import com.totoro.config.doToggle
import com.totoro.entity.PosterShareChannel
import com.totoro.tracker.LinkShareTracker
import com.totoro.tracker.moment.impl.MomentWebPageShareEntityImpl
import com.totoro.tracker.setLinkShareEntityWrapper
import com.totoro.tracker.sina.impl.SinaWebPageShareEntityImpl
import com.totoro.tracker.wechat.impl.WechatWebPageShareEntityImpl

/**
 * 盗墓笔记得分分享
 */
object MarketingJsDaoMuShare {


    /**
     * 盗墓笔记排名页面分享
     */
    fun shareDaoMuScoreActivity(shareUrl: String = "", context: Context, shareEntity: ShareRobTombScoreEntity) {
        Totoro.openPoster(context = context, posterType = Type.PosterType.ROB_TOMB_SCORE) {
            setPosterEntity(
                RobTombScorePosterShareEntity(
                    score = shareEntity.score,
                    shareUrl = shareUrl
                )
            )

            doPosterChannelInvoke {
                if (PosterShareChannel.DOWNLOAD == it) {
                    context.toast("保存到相册成功")
                }
            }
        }
    }


    /**
     * 盗墓笔记订阅
     */
    fun shareDaoMuSubscribeActivity(shareUrl: String = "", context: Context, shareEntity: RobTombSubscribeShareEntity) {
        val daoMuMainUrl = "${SisypheConfig.H5_URL}/h5/activity/2024/dm01.html"
        Totoro.openLink<LinkShareTracker>(context = context) {
            setLinkShareEntityWrapper(wechatWrapper = {
                WechatWebPageShareEntityImpl(
                    webPageUrl = daoMuMainUrl,
                    webPageTitle = shareEntity.title,
                    webPageDescription = shareEntity.subtitle,
                    webPageThumbLink = shareEntity.thumbUrl,
                )
            }, momentWrapper = {
                MomentWebPageShareEntityImpl(
                    webPageUrl = daoMuMainUrl,
                    webPageTitle = shareEntity.title,
                    webPageDescription = shareEntity.subtitle,
                    webPageThumbLink = shareEntity.thumbUrl,
                )
            }, sinaWrapper = {
                SinaWebPageShareEntityImpl(
                    webPageUrl = daoMuMainUrl, webPageTitle = shareEntity.title, webPageDescription = shareEntity.subtitle, webPageThumbLink = shareEntity.thumbUrl
                )
            })

            doToggle {
                Totoro.openPoster(context = context, posterType = Type.PosterType.ROB_TOMB_SUBSCRIBE) {
                    setPosterEntity(
                        RobTombSubscribePosterShareEntity(
                            title = shareEntity.title,
                            subtitle = shareEntity.subtitle,
                            introduce = shareEntity.subtitle,
                            productImg = shareEntity.productImg,
                            status = shareEntity.status,
                            stationName = shareEntity.stationName,
                            shareUrl = shareUrl,
                            productName = shareEntity.productName,
                            productDesc = shareEntity.productDesc
                        )
                    )

                    doPosterChannelInvoke {
                        if (PosterShareChannel.DOWNLOAD == it) {
                            context.toast("保存到相册成功")
                        }
                    }
                }
            }
        }
    }
}



