package com.sisyphe.mobile.jsBridge

import android.content.Context
import android.os.Parcelable
import com.sisyphe.framework.jsBridge.JsBridgeAbsResponse
import com.sisyphe.framework.share.Type
import com.sisyphe.mobile.jsBridge.ShareInfo.PageType
import com.sisyphe.share.entity.poster.BadgePosterShareEntity
import com.sisyphe.share.entity.poster.DefaultPosterShareEntity
import com.sisyphe.share.entity.poster.PosterBlueLockPartnerShareData
import com.sisyphe.share.entity.poster.PosterBlueLockPartnerShareData.BluePartner
import com.sisyphe.share.entity.poster.PosterBlueLockPartnerShareData.PartnerData
import com.sisyphe.share.entity.poster.PosterBlueLockRankShareData
import com.sisyphe.share.entity.remote.BadgeInfo
import com.sisyphe.share.entity.remote.RankData
import com.totoro.Totoro
import com.totoro.config.doDismiss
import com.totoro.config.doPosterChannelInvoke
import com.totoro.config.doToggle
import com.totoro.config.setOnChannelInvokeListener
import com.totoro.tracker.LinkShareTracker
import com.totoro.tracker.moment.impl.MomentWebPageShareEntityImpl
import com.totoro.tracker.setLinkShareEntityWrapper
import com.totoro.tracker.sina.impl.SinaWebPageShareEntityImpl
import com.totoro.tracker.wechat.impl.WechatWebPageShareEntityImpl
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable

object Share {

    fun <T> show(
        context: Context,
        shareData: AppShareInfo<T>,
        onChannelClick: (ShareChannel) -> Unit = {},
        onDismissListener: () -> Unit = {}
    ) {
        when (val pageType = shareData.pageType) {
            PageType.BLUE_LOCK_RANK -> {
                openPoster(context, pageType, shareData)
            }

            PageType.BLUE_LOCK_PARTNER -> {
                openPoster(context, pageType, shareData)
            }

            PageType.BADGE -> {
                val badgeInfo = shareData.renderData.badgeInfo
                if (badgeInfo is BadgeInfo) {
                    Totoro.openLink<LinkShareTracker>(context) {
                        setLinkShareEntityWrapper(
                            wechatWrapper = {
                                WechatWebPageShareEntityImpl(
                                    webPageUrl = shareData.shareUrl,
                                    webPageTitle = shareData.shareTitle,
                                    webPageDescription = shareData.shareDescribe,
                                    webPageThumbLink = shareData.shareImg
                                )
                            },
                            momentWrapper = {
                                MomentWebPageShareEntityImpl(
                                    webPageUrl = shareData.shareUrl,
                                    webPageTitle = shareData.shareTitle,
                                    webPageDescription = shareData.shareDescribe,
                                    webPageThumbLink = shareData.shareImg,
                                )
                            },
                            sinaWrapper = {
                                SinaWebPageShareEntityImpl(
                                    webPageUrl = shareData.shareUrl,
                                    webPageTitle = shareData.shareTitle,
                                    webPageDescription = shareData.shareDescribe,
                                    webPageThumbLink = shareData.shareImg
                                )
                            }
                        )

                        setOnChannelInvokeListener {
                            onChannelClick(ShareChannel(channel = it.name))
                        }

                        doToggle {
                            openPoster(context, pageType, shareData)
                        }
                    }
                }
            }

            else -> {}
        }
    }

    fun showDefault(
        context: Context,
        shareData: ShareBaseInfo,
        onChannelClick: (ShareChannel) -> Unit = {},
        onDismissListener: () -> Unit = {},
    ) {
        when (val pageType = shareData.pageType) {
            PageType.DEFAULT -> {
                Totoro.openLink<LinkShareTracker>(context) {
                    setLinkShareEntityWrapper(
                        wechatWrapper = {
                            WechatWebPageShareEntityImpl(
                                webPageUrl = shareData.shareUrl,
                                webPageTitle = shareData.shareTitle,
                                webPageDescription = shareData.shareDescribe,
                                webPageThumbLink = shareData.shareSquareImg
                            )
                        },
                        momentWrapper = {
                            MomentWebPageShareEntityImpl(
                                webPageUrl = shareData.shareUrl,
                                webPageTitle = shareData.shareTitle,
                                webPageDescription = shareData.shareDescribe,
                                webPageThumbLink = shareData.shareSquareImg,
                            )
                        },
                        sinaWrapper = {
                            SinaWebPageShareEntityImpl(
                                webPageUrl = shareData.shareUrl,
                                webPageTitle = shareData.shareTitle,
                                webPageDescription = shareData.shareDescribe,
                                webPageThumbLink = shareData.shareSquareImg
                            )
                        }
                    )

                    setOnChannelInvokeListener {
                        onChannelClick(ShareChannel(channel = it.name))
                    }

                    doToggle {
                        Totoro.openPoster(context, Type.PosterType.DEFAULT) {
                            setPosterEntity(
                                DefaultPosterShareEntity(
                                    title = shareData.shareTitle,
                                    subtitle = shareData.shareTitle,
                                    introduce = shareData.shareDescribe,
                                    bookList = arrayListOf(),
                                    postImageUrl = shareData.posterImg,
                                    shareUrl = shareData.shareUrl,
                                )
                            )

                            doPosterChannelInvoke {
                                onChannelClick(ShareChannel(channel = it.name))
                            }

                            doDismiss {
                                onDismissListener()
                            }
                        }
                    }

                    doDismiss {
                        onDismissListener()
                    }
                }
            }

            else -> {}
        }
    }

    /**
     * 打开海报分享
     */
    private fun <T> openPoster(
        context: Context,
        pageType: PageType,
        shareData: AppShareInfo<T>,
        onChannelClick: (ShareChannel) -> Unit = {},
        onDismissListener: () -> Unit = {}
    ) {
        when (pageType) {
            PageType.BLUE_LOCK_RANK -> {
                Totoro.openPoster(context, Type.PosterType.BLUE_LOCK_RANK) {
                    if (shareData.renderData.rankList.all { it is RankData }) {
                        setPosterEntity(
                            PosterBlueLockRankShareData(
                                data = shareData.renderData.rankList as List<RankData>,
                                shareUrl = shareData.shareUrl
                            )
                        )
                    }

                    doPosterChannelInvoke {
                        onChannelClick(ShareChannel(channel = it.name))
                    }

                    setOnChannelInvokeListener {
                        onChannelClick(ShareChannel(channel = it.name))
                    }

                    doDismiss {
                        onDismissListener()
                    }
                }
            }

            PageType.BLUE_LOCK_PARTNER -> {
                Totoro.openPoster(context, Type.PosterType.BLUE_LOCK_PARTNER) {
                    //搭档数据
                    val dataStr = shareData.renderData.rankData as RankData
                    val copiedList: MutableList<PartnerData.RoleInfo> = arrayListOf()
                    val roleInfo = dataStr.roleInfo
                    roleInfo.forEach {
                        val data = PartnerData.RoleInfo(img = it.img, name = it.name)
                        copiedList.add(data)
                    }
                    val partnerData = PartnerData(
                        comboRoleCode = dataStr.comboRoleCode,
                        num = dataStr.num,
                        rankNum = dataStr.rankNum,
                        myRankNum = dataStr.myRankNum,
                        percentage = dataStr.percentage,
                        roleInfo = copiedList,
                    )

                    //搭档排名前三
                    val copiedRankList: MutableList<RankData> = arrayListOf()
                    if (shareData.renderData.rankList.all { it is RankData }) {
                        copiedRankList.addAll(shareData.renderData.rankList as List<RankData>)
                    }

                    //排行数据
                    setPosterEntity(PosterBlueLockPartnerShareData(BluePartner(copiedRankList, partnerData, shareUrl = shareData.shareUrl)))

                    doPosterChannelInvoke {
                        onChannelClick(ShareChannel(channel = it.name))
                    }

                    doDismiss {
                        onDismissListener()
                    }
                }
            }

            PageType.BADGE -> {
                val badgeInfo = shareData.renderData.badgeInfo
                if (badgeInfo is BadgeInfo) {
                    Totoro.openPoster(context, Type.PosterType.BADGE) {
                        setPosterEntity(BadgePosterShareEntity(badgeInfo = badgeInfo, url = shareData.shareUrl))

                        doPosterChannelInvoke {
                            onChannelClick(ShareChannel(channel = it.name))
                        }
                    }
                }
            }

            else -> {}
        }
    }
}

@Parcelize
class LinkShareData : LinkShareTracker, Parcelable

@Serializable
data class ShareChannel(val channel: String)

@Serializable
data class AppShareInfo<out T>(
    /**
     * 如果 channels 为空，默认分享全部，如果传一个则直接打开该分享
     */
    val channels: List<String> = arrayListOf(),
    /**
     * 站内分享数据
     */
    val innerApp: ShareInfo<T> = ShareInfo(),
    /**
     * 微信好友
     */
    val wechat: ShareInfo<T> = ShareInfo(),
    /**
     * 微信朋友圈
     */
    val moments: ShareInfo<T> = ShareInfo(),
    /**
     * 新浪微博
     */
    val weibo: ShareInfo<T> = ShareInfo(),
) : ShareInfo<T>()

@Serializable
open class ShareInfo<out T>(
    /**
     * 不渲染底部二维码
     */
    val noBottom: Boolean = false,
    /**
     * 是否需要展示海报
     */
    val needPoster: Boolean = false,
    /**
     * 自定义渲染数据
     */
    val renderData: RenderData<T> = RenderData(),
    /**
     * 埋点数据
     */
    val eventTrackingData: EventTrackingData = EventTrackingData(),
    /**
     * 其余数据
     */
    val extraData: ExtraData = ExtraData(),

    ) : ShareBaseInfo() {

    enum class PageType {
        /**
         * 默认值
         */
        DEFAULT,

        /**
         * 蓝色禁区投票
         */
        BLUE_LOCK_RANK,

        /**
         * 蓝色禁区搭档
         */
        BLUE_LOCK_PARTNER,

        /**
         * 蓝色禁区勋章
         */
        BADGE,
    }

    @Serializable
    data class RenderData<out T>(
        /**
         * 蓝色禁区搭档
         */
        val rankData: T? = null,
        /**
         * 蓝色禁区排行榜
         */
        val rankList: List<T> = arrayListOf(),
        /**
         * 勋章
         */
        val badgeInfo: T? = null,
    )

    @Serializable
    data class EventTrackingData(
        val name: String = ""
    )

    @Serializable
    data class ExtraData(
        val name: String = ""
    )
}

@Serializable
open class ShareBaseInfo(

    /**
     * 分享类型
     */
    val pageType: PageType = PageType.DEFAULT,
    /**
     * 分享地址
     */
    val shareUrl: String = "",
    /**
     * 分享标题
     */
    val shareTitle: String = "",
    /**
     * 分享简介
     */
    val shareDescribe: String = "",
    /**
     * 分享图链接
     */
    val shareImg: String = "",
    /**
     * 分享图链接（方形图）
     */
    val shareSquareImg: String = "",
    /**
     * 分享图链接（海报图）
     */
    val posterImg: String = "",

    ) : JsBridgeAbsResponse()