package com.sisyphe.mobile.jsBridge

import androidx.appcompat.app.AppCompatActivity
import com.sisyphe.market.jsBridge.impl.IMarketJsImpl
import com.sisyphe.share.BasePosterShareDialog
import com.sisyphe.share.bean.ShareEnum
import com.sisyphe.share.bean.ShareObject
import com.sisyphe.share.utils.PagePosterType
import com.sisyphe.toolkit.jsonInit
import com.sisyphe.toolkit.urlDecode
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable

/**
 * 分享实物勋章
 */
class JsToShareMaterialMedal(
    private var activity: AppCompatActivity,
    private var onInvokedCallbackListener: (functionType: com.sisyphe.mobile.MarketingJsBridgeImpl.FunctionType, functionName: String, functionParams: String?) -> Unit = { _, _, _ -> },
) : IMarketJsImpl, CoroutineScope by MainScope() {
    override fun getJsParams(content: String?) {
        if (true == content?.isNotEmpty()) {
            launch(Dispatchers.IO) {
                val decodeContent = content.urlDecode()
                val anniversaryMaterialMedalEntity = jsonInit().decodeFromString<AnniversaryMaterialMedalEntity>(decodeContent)
                withContext(Dispatchers.Main) {
                    BasePosterShareDialog(
                        PagePosterType.PAGE_TYPE_POSTER_ANNIVERSARY_MATERIAL_MEDAL, shareDataConverter(anniversaryMaterialMedalEntity), null, activity
                    ) {
                        shareStatistics(
                            it, anniversaryMaterialMedalEntity.pageType, anniversaryMaterialMedalEntity.pageName
                        )
                    }.open(activity.supportFragmentManager)
                }
            }
        }
    }

    /**
     * 分享实物勋章数据转换器
     */
    private fun shareDataConverter(medalEntity: AnniversaryMaterialMedalEntity): ShareObject {
        val normalObject = ShareObject.NormalObject(
            title = medalEntity.stationName,
            currentMedalEntity = medalEntity.currentMedal,
            materialMedalList = medalEntity.medalList,
        )
        return ShareObject(
            stype = ShareEnum.SourceType.USER_MEDAL, qrUrl = medalEntity.shareUrl, null, normalObject = normalObject
        )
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

    @Serializable
    data class AnniversaryMaterialMedalEntity(
        /**
         * 领取站点名称
         */
        var stationName: String = "",
        /**
         * 徽章列表
         */
        var medalList: List<ShareObject.NormalObject.MedalEntity> = arrayListOf(),
        /**
         * 当前徽章
         */
        var currentMedal: ShareObject.NormalObject.MedalEntity = ShareObject.NormalObject.MedalEntity(),

        /**
         * 分享网页地址
         */
        var shareUrl: String = "",

        /**
         * 来自页面（大主题 如thirtyYears）
         */
        var pageType: String = "",

        /**
         *来自页面 （页面 如好书公园页）
         */
        var pageName: String = "",
    )

}