package com.sisyphe.market.jsBridge

import androidx.appcompat.app.AppCompatActivity
import com.gaea.viewModel.ReadViewModel
import com.sisyphe.gaea.entity.BookExtractCommentEntity
import com.sisyphe.gaea.pojo.request.ReviewInfoRequest
import com.sisyphe.market.jsBridge.impl.IMarketJsImpl
import com.sisyphe.share.BasePosterShareDialog
import com.sisyphe.share.ShareNaviBarDialog
import com.sisyphe.share.utils.PagePosterType
import com.sisyphe.share.utils.ShareConverterUtil
import com.sisyphe.toolkit.urlDecode
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.URLDecoder

/**
 * 单条直接分享
 */
class JsToSingleShare(
    private var activity: AppCompatActivity,
    var readViewModel: ReadViewModel? = null,

    ) : IMarketJsImpl, CoroutineScope by MainScope() {
    override fun getJsParams(content: String?) {
        launch(Dispatchers.IO) {
            if (true == content?.isNotEmpty()) {
                try {
                    val jsonObject = JSONObject(content.urlDecode())
                    val reviewId = jsonObject.optString("reviewId") ?: ""

                    withContext(Dispatchers.Main) {
                        readViewModel?.getReviewActivityInfo(ReviewInfoRequest(reviewId = reviewId))?.observeForever { response ->
                            response?.response?.let { bookExtractCommentEntity ->
                                bookExtractCommentEntity.data?.let {
                                    shareBookExtract(it)
                                }
                            }
                        }
                    }
                } catch (ignore: Exception) {
                }
            }
        }
    }

    /**
     * 分享书摘（书评）
     */
    private fun shareBookExtract(objEntity: BookExtractCommentEntity) {
        when (objEntity.reviewType) {
            1 -> {
                // 书评分享
                ShareNaviBarDialog(
                    shareObject = ShareConverterUtil.bookCommentDataConverter(dataEntity = objEntity), isCanceledOnTouchOutside = true, activity = activity
                ) {}.open()
            }

            2 -> {
                // 书摘分享
                ShareNaviBarDialog(
                    shareObject = ShareConverterUtil.bookDigestDataConverter(dataEntity = objEntity), isCanceledOnTouchOutside = true, activity = activity
                ) {

                }.open()
            }

            4 -> {
                // 动态书单
                BasePosterShareDialog(
                    PagePosterType.PAGE_TYPE_POSTER_ACTIVITY_BOOKS, ShareConverterUtil.activityBooksDataConverter(dataEntity = objEntity), null, activity
                ).open(fragmentManager = activity.supportFragmentManager)
            }

            5 -> {
                // 阅读瞬间
                BasePosterShareDialog(
                    PagePosterType.PAGE_TYPE_POSTER_ACTIVITY_READ_DYNAMIC, ShareConverterUtil.activityReadDynamicDataConverter(dataEntity = objEntity), null, activity
                ).open(fragmentManager = activity.supportFragmentManager)
            }
        }
    }



}