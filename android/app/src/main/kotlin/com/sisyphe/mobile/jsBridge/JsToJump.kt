package com.sisyphe.mobile.jsBridge

import androidx.appcompat.app.AppCompatActivity
import com.google.gson.annotations.SerializedName
import com.sisyphe.market.jsBridge.impl.IMarketJsImpl
import com.sisyphe.share.BasePosterShareDialog
import com.sisyphe.share.ShareNaviBarDialog
import com.sisyphe.share.bean.ShareEnum
import com.sisyphe.share.bean.ShareObject
import com.sisyphe.share.utils.PagePosterType
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.getPrinceHeader
import com.sisyphe.toolkit.getSecKillHeader
import com.sisyphe.toolkit.jsonInit
import com.sisyphe.toolkit.urlDecode
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable

/**
 * 分享
 */
class JsToShare(
    private var activity: AppCompatActivity,
    private var onInvokedCallbackListener: (functionType: com.sisyphe.mobile.MarketingJsBridgeImpl.FunctionType, functionName: String, functionParams: String?) -> Unit = { _, _, _ -> },
    private var scene: CommonConstant.Scene,
    private var currentUrl: String,
) : IMarketJsImpl, CoroutineScope by MainScope() {
    override fun getJsParams(content: String?) {
        if (true == content?.isNotEmpty()) {
            launch(Dispatchers.IO) {
                val decodeContent = content.urlDecode()
                val shareEntity = jsonInit().decodeFromString<ShareEntity>(decodeContent)

                withContext(Dispatchers.Main) {
                    showShareDialog(title = shareEntity.shareTitle,
                        desc = shareEntity.shareDescribe,
                        coverImageUrl = shareEntity.shareImg,
                        coverSquareImageUrl = shareEntity.shareSquareImg.ifEmpty { shareEntity.shareImg },
                        posterImg = shareEntity.posterImg,
                        needPoster = shareEntity.needPoster,
                        noBottom = shareEntity.noBottom,
                        webShareUrl = shareEntity.shareUrl,
                        onShareConfirmListener = {
                            onInvokedCallbackListener.invoke(
                                com.sisyphe.mobile.MarketingJsBridgeImpl.FunctionType.NO_PARAMS, "toShare", null
                            )
                        }) {
                        shareStatistics(it, shareEntity.pageType, shareEntity.pageName)
                    }
                }
            }
        }
    }


    /**
     * 分享
     */
    private fun showShareDialog(
        title: String,
        desc: String,
        coverImageUrl: String,
        coverSquareImageUrl: String,
        posterImg: String,
        needPoster: Boolean,
        noBottom: Boolean,
        webShareUrl: String,
        onShareConfirmListener: () -> Unit = {},
        block: (ShareEnum.DestType) -> Unit = {},
    ) {
        if (needPoster) {
            BasePosterShareDialog(
                if (noBottom) PagePosterType.PAGE_TYPE_POSTER_NO_BOTTOM else PagePosterType.PAGE_TYPE_POSTER_ANNIVERSARY_MEDAL, shareDataConverter(
                    title = title, desc = desc, coverImageUrl = coverImageUrl, coverSquareImageUrl = coverSquareImageUrl, posterImg = posterImg, webShareUrl = webShareUrl
                ), null, activity
            ) { destType ->
                when (destType) {
                    ShareEnum.DestType.LINK_WECHAT -> {
                    }

                    ShareEnum.DestType.LINK_MOMENTS -> {
                    }

                    ShareEnum.DestType.LINK_WEIBO -> {
                    }

                    ShareEnum.DestType.POSTER -> {
                    }

                    ShareEnum.DestType.POSTER_INSIDE -> {
                    }

                    ShareEnum.DestType.POSTER_WECHAT -> {
                    }

                    ShareEnum.DestType.POSTER_MOMENTS -> {
                    }

                    ShareEnum.DestType.POSTER_WEIBO -> {
                    }

                    ShareEnum.DestType.POSTER_DOWNLOAD -> {
                    }

                    else -> {
                    }
                }
            }.open(fragmentManager = activity.supportFragmentManager)
        } else {
            ShareNaviBarDialog(
                shareDataConverter(
                    title = title, desc = desc, coverImageUrl = coverImageUrl, coverSquareImageUrl = coverSquareImageUrl, posterImg = posterImg, noBottom = noBottom, webShareUrl = webShareUrl
                ), isCanceledOnTouchOutside = true, activity = activity, block = block
            ).apply {
                isPosterShow = posterImg.isNotEmpty()
                open()
            }
        }
    }


    private fun shareStatistics(destType: ShareEnum.DestType, pageType: String, pageName: String) {
        when (destType) {
            ShareEnum.DestType.LINK_WECHAT -> {
                thirtyYearStatistics("微信好友", pageType, pageName)
                onInvokedCallbackListener.invoke(com.sisyphe.mobile.MarketingJsBridgeImpl.FunctionType.NO_PARAMS, "toShare", null)
            }

            ShareEnum.DestType.LINK_MOMENTS -> {
                thirtyYearStatistics("朋友圈", pageType, pageName)
                onInvokedCallbackListener.invoke(com.sisyphe.mobile.MarketingJsBridgeImpl.FunctionType.NO_PARAMS, "toShare", null)
            }

            ShareEnum.DestType.LINK_WEIBO -> {
                thirtyYearStatistics("微博", pageType, pageName)
                onInvokedCallbackListener.invoke(com.sisyphe.mobile.MarketingJsBridgeImpl.FunctionType.NO_PARAMS, "toShare", null)
            }

            ShareEnum.DestType.POSTER_WECHAT, ShareEnum.DestType.POSTER_MOMENTS -> {
                thirtyYearStatistics("生成海报", pageType, pageName)
                onInvokedCallbackListener.invoke(com.sisyphe.mobile.MarketingJsBridgeImpl.FunctionType.NO_PARAMS, "toShare", null)
            }

            ShareEnum.DestType.POSTER_WEIBO -> {
                thirtyYearStatistics("生成海报", pageType, pageName)
                onInvokedCallbackListener.invoke(com.sisyphe.mobile.MarketingJsBridgeImpl.FunctionType.NO_PARAMS, "toShare", null)
            }

            ShareEnum.DestType.POSTER_INSIDE -> {
                thirtyYearStatistics("生成海报", pageType, pageName)
            }

            ShareEnum.DestType.POSTER_DOWNLOAD, ShareEnum.DestType.POSTER -> {
                thirtyYearStatistics("生成海报", pageType, pageName)
            }
        }
    }

    /**
     * 30周年
     * 分享按钮点击埋点
     */
    private fun thirtyYearStatistics(channel: String, pageType: String, pageName: String) {
        if (pageType.isEmpty() || pageType != "thirtyYears") {
            return
        }
    }


    /**
     * 处理分享数据
     */
    private fun shareDataConverter(
        title: String, desc: String, coverImageUrl: String, coverSquareImageUrl: String = "", posterImg: String = "", imageList: List<String?> = arrayListOf(), noBottom: Boolean = false,
        webShareUrl: String = "",
    ): ShareObject {

        val oldShareUrl =
            when (scene) {
                CommonConstant.Scene.ACTIVITY_LINK -> {
                    currentUrl.substringBefore("?token").substringBefore("&token")
                }

                else -> {
                    if (currentUrl.contains(getPrinceHeader())) {
                        "${getPrinceHeader()}?from=4"
                    } else {
                        currentUrl.substringBefore("&token").substringBefore("?token")
                    }
                }
            }

        val oldQrUrl = when (scene) {
            CommonConstant.Scene.SCIENCE_FICTION, CommonConstant.Scene.ACTIVITY_LINK, CommonConstant.Scene.MARKETING_TOOL -> {
                currentUrl.substringBefore("?token").substringBefore("&token")
            }

            CommonConstant.Scene.PRINCE -> {
                if (currentUrl.contains(getPrinceHeader())) oldShareUrl else ""
            }

            CommonConstant.Scene.SEC_KILL -> {
                if (currentUrl.contains(getSecKillHeader())) oldShareUrl else ""
            }
        }

        val shareUrl = webShareUrl.ifEmpty {
            oldShareUrl
        }

        val qrUrl = webShareUrl.ifEmpty {
            oldQrUrl
        }


        val normalObject = ShareObject.NormalObject(
            title = title,
            desc = desc,
            coverUrl = posterImg,
            imageUrls = imageList.toMutableList(),
            posterType = ShareEnum.PosterType.ACTIVITY_LINK,
        )

        val linkObject = ShareObject.LinkObject(
            wechatTitle = title, momentsTitle = title, weiboTitle = title, desc = desc, linkUrl = shareUrl.replace("isShare=1", ""), coverUrl = coverSquareImageUrl, coverBt = null
        )

        val marketingToolObject = ShareObject.MarketingToolObject(
            title = title,
            desc = desc,
            coverImageUrl = coverImageUrl,
            coverSquareImageUrl = coverSquareImageUrl,
            shareUrl = oldShareUrl.replace("isShare=1", ""),
            h5Type = when (scene) {
                CommonConstant.Scene.PRINCE -> 1
                CommonConstant.Scene.SEC_KILL -> 2
                CommonConstant.Scene.ACTIVITY_LINK, CommonConstant.Scene.MARKETING_TOOL -> 3
                CommonConstant.Scene.SCIENCE_FICTION -> 4
            },
        )

        val personalLetterObject = ShareObject.PersonalLetterObject(
            type = ShareObject.MessageType.MarketingTool, marketingToolObject = marketingToolObject
        )

        return ShareObject(
            stype = ShareEnum.SourceType.MARKETING_TOOL,
            qrUrl = qrUrl.replace("isShare=1", ""),
            linkUrl = null,
            normalObject = normalObject,
            calendarObject = null,
            marketingObject = null,
            commentObject = null,
            userObject = null,
            linkObject = linkObject,
            personalLetterObject = personalLetterObject,
            noBottom = noBottom
        )
    }


    @Serializable
    data class ShareEntity(
        /**
         * 分享标题
         */
        var shareTitle: String = "",

        /**
         * 分享描述
         */
        var shareDescribe: String = "",

        /**
         * 分享竖图
         */
        var shareImg: String = "",

        /**
         * 分享方图
         */
        var shareSquareImg: String = "",

        /**
         * 海报图
         */
        var posterImg: String = "",

        /**
         * 来自页面（大主题 如thirtyYears）
         */
        var pageType: String = "",

        /**
         *来自页面 （页面 如好书公园页）
         */
        var pageName: String = "",

        /**
         * 是否直接展示海报图
         */
        var needPoster: Boolean = false,

        /**
         * 是否使用原生底部
         */
        var noBottom: Boolean = false,

        /**
         * 出版社信息
         */
        var bookPark: BookPark = BookPark(),

        /**
         * 如果有这个字段分享出去的链接就用 shareUrl，没有还是用以前的默认逻辑
         */
        var shareUrl: String = "",


        @Deprecated(
            message = "该字段目前不开放", level = DeprecationLevel.HIDDEN
        ) var innerApp: ThirdPartEntity? = null,

        @Deprecated(
            message = "该字段目前不开放", level = DeprecationLevel.HIDDEN
        ) @SerializedName("wx") var wechatFriends: ThirdPartEntity? = null,

        @Deprecated(
            message = "该字段目前不开放", level = DeprecationLevel.HIDDEN
        ) @SerializedName("pyq") var wechatMoments: ThirdPartEntity? = null,

        @Deprecated(
            message = "该字段目前不开放", level = DeprecationLevel.HIDDEN
        ) @SerializedName("wb") var sinaBlog: ThirdPartEntity? = null,
    ) {

        @Serializable
        data class ThirdPartEntity(
            var shareTitle: String = "",
            var shareDescribe: String = "",
            var shareImg: String = "",
            var shareSquareImg: String = "",
            var posterImg: String = "",
        )

        @Serializable
        data class BookPark(
            /**
             * 推荐书本书
             */
            var count: Int = 0,
            /**
             * 出版社名称
             */
            var pressName: String = "",
            /**
             * 推荐书本
             */
            var recommendBookCover: ArrayList<String?> = arrayListOf()
        )
    }

}


