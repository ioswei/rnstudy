package com.sisyphe.mobile.jsBridge

import androidx.appcompat.app.AppCompatActivity
import com.sisyphe.framework.IMarketDialogGlue
import com.sisyphe.framework.utils.jumpNewAction

import com.sisyphe.gaea.pojo.user.response.UserMedalResponse
import com.sisyphe.market.jsBridge.impl.IMarketJsImpl
import com.sisyphe.share.BasePosterShareDialog
import com.sisyphe.share.bean.ShareEnum
import com.sisyphe.share.bean.ShareObject
import com.sisyphe.share.utils.PagePosterType
import com.sisyphe.toolkit.urlDecode
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.URLDecoder

/**
 * 显示我的勋章
 */
class JsToShowMyMedal(
    private var activity: AppCompatActivity,
    var marketDialogGlue: IMarketDialogGlue? = null,
    private var onInvokedCallbackListener: (functionType: com.sisyphe.mobile.MarketingJsBridgeImpl.FunctionType, functionName: String, functionParams: String?) -> Unit = { _, _, _ -> },
) : IMarketJsImpl, CoroutineScope by MainScope() {
    override fun getJsParams(content: String?) {
        launch(Dispatchers.IO) {
            if (true == content?.isNotEmpty()) {
                try {
                    val jsonObject = JSONObject(content.urlDecode())
                    val userMedalEntity = UserMedalResponse.UserMedalBean.UserMedalEntity(
                        badgeCode = jsonObject.optString("badgeCode") ?: "",
                        badgeImage = jsonObject.optString("badgeImage") ?: "",
                        badgeName = jsonObject.optString("badgeName") ?: "",
                        badgeRemark = jsonObject.optString("badgeRemark") ?: "",
                        getTime = jsonObject.optLong("getTime"),
                        light = jsonObject.optBoolean("light"),
                        ranking = jsonObject.optInt("ranking"),
                        closeBadgeImage = jsonObject.optString("closeBadgeImage") ?: "",
                        sharUrl = jsonObject.optString("sharUrl") ?: "",
                        isFirst = jsonObject.optBoolean("isFirst", false),
                        //如果是30周年进入的勋章，需要加一个type，后端给定的type如果不为空，及表示30周年
                        type = jsonObject.optString("type") ?: "",
                    )
                    withContext(Dispatchers.Main) {
                        marketDialogGlue?.glue(
                            medalEntity = userMedalEntity, fm = activity.supportFragmentManager
                        ) {
                            if (userMedalEntity.light) {
                                BasePosterShareDialog(PagePosterType.PAGE_TYPE_POSTER_ANNIVERSARY_MEDAL, shareDataConverter(userMedalEntity), null, activity) {

                                }.open(activity.supportFragmentManager)
                            } else {
                                jumpNewAction(
                                    linkType = userMedalEntity.linkType,
                                    sourceName = "我的勋章",
                                    skipValue = userMedalEntity.skipValue,
                                )
                            }
                        }
                    }
                } catch (ignore: Exception) {
                }
            }
        }
    }


    /**
     * 分享虚拟勋章数据转换器
     */
    private fun shareDataConverter(medalEntity: UserMedalResponse.UserMedalBean.UserMedalEntity): ShareObject {
        val normalObject = ShareObject.NormalObject(
            title = medalEntity.badgeName, desc = medalEntity.badgeRemark, coverUrl = medalEntity.badgeImage, authorPress = medalEntity.getTime.toString(), shareText = medalEntity.ranking.toString()
        )
        return ShareObject(
            stype = ShareEnum.SourceType.USER_MEDAL, qrUrl = medalEntity.sharUrl, null, normalObject = normalObject
        )
    }


}