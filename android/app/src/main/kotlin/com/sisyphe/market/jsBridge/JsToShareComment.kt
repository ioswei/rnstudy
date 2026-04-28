package com.sisyphe.market.jsBridge

import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.FragmentManager
import com.google.gson.Gson
import com.sisyphe.gaea.entity.CommentEntity
import com.sisyphe.gaea.entity.CommentObjEntity
import com.sisyphe.gaea.entity.CommentRefType
import com.sisyphe.market.jsBridge.impl.IMarketJsImpl
import com.sisyphe.share.BasePosterShareDialog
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

class JsToShareComment(
    private var activity: AppCompatActivity,
    var mFragmentManager: FragmentManager? = null,
) : IMarketJsImpl, CoroutineScope by MainScope() {
    override fun getJsParams(content: String?) {
        launch(Dispatchers.IO) {
            try {
                val jsonObject = JSONObject(content.urlDecode())
                val goodsImg = jsonObject.optString("goodsImg")
                val goodsName = jsonObject.optString("goodsName")
                val shareUrl = jsonObject.optString("shareUrl")
                val commentEntity = Gson().fromJson(jsonObject.optString("comment"), CommentEntity::class.java)
                val appCommentMainDTO = commentEntity.appCommentMainDTO ?: CommentObjEntity()
                appCommentMainDTO.resourceUrl = goodsImg
                appCommentMainDTO.title = goodsName
                appCommentMainDTO.shareUrl = shareUrl
                appCommentMainDTO.refType = CommentRefType.REF_HEAVY.type
                appCommentMainDTO.refId = "-1"
                commentEntity.appCommentMainDTO = appCommentMainDTO
                withContext(Dispatchers.Main) {
                    mFragmentManager?.let {
                        BasePosterShareDialog(
                            pagePosterType = PagePosterType.PAGE_TYPE_POSTER_COMMENT_SINGLE,
                            data = commentEntity?.let { entity -> ShareConverterUtil.normalSingleCommentDataConverter(dataEntity = entity) },
                            shareListener = null,
                            activity = activity as AppCompatActivity,
                        ).open(it)
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}