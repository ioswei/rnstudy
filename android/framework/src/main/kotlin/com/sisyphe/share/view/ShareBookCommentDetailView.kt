package com.sisyphe.share.view

import android.content.Context
import android.graphics.Bitmap
import android.view.LayoutInflater
import android.widget.ImageView
import com.pocket.doraemon.screenWidth
import com.sisyphe.framework.R
import com.sisyphe.framework.databinding.LibFrameworkViewShareBookCommentDetailBinding
import com.sisyphe.framework.image.loadSrcImage
import com.sisyphe.gaea.entity.UserEntity
import com.sisyphe.share.bean.ShareObject
import com.sisyphe.share.utils.PosterBitmapEntity
import com.sisyphe.share.utils.PosterStyleWay
import com.sisyphe.share.utils.ShareUtils
import com.sisyphe.toolkit.roundPx
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * 单条书评
 */
class ShareBookCommentDetailView(
    context: Context, block: (posterBitmap: PosterBitmapEntity) -> Unit
) : BaseSharePosterView(context, block), CoroutineScope by MainScope() {

    private var contentBinding: LibFrameworkViewShareBookCommentDetailBinding? = null

    init {
        layoutParams = LayoutParams(screenWidth - 48f.roundPx(), LayoutParams.MATCH_PARENT).apply {
            marginStart = 8f.roundPx()
        }
    }


    override fun bindPosterData(data: ShareObject?, rqcodeBitmap: Bitmap?) {
        contentBinding = LibFrameworkViewShareBookCommentDetailBinding.inflate(LayoutInflater.from(context))
        val bookDigestBean: ShareObject.BookDigestObject? = data?.bookDigestObject
        //头像
        val avatarUrl = bookDigestBean?.avatarUrl
        //书评用户名
        val userName = bookDigestBean?.userName
        //书评分享时间
        val shareTime = bookDigestBean?.shareTime?.substringBefore(" ")
        //书封
        val coverImageUrl = bookDigestBean?.coverImageUrl
        //商品名称
        val spuName = bookDigestBean?.spuName
        //作者集合名称
        val authorName = bookDigestBean?.authorName
        //出版社集合名称
        val pressName = bookDigestBean?.pressName

        //书评标题
        val commentTitle = bookDigestBean?.commentTitle
        //书评内容
        val commentContent = bookDigestBean?.commentContent

        val userEntity = UserEntity(
            avatarUrl = data?.bookDigestObject?.avatarUrl,
            status = data?.commentObject?.commentorObject?.status ?: "NORMAL",
            gender = data?.commentObject?.commentorObject?.gender,
            userIdentityInfoResponses = data?.commentObject?.commentorObject?.userIdentityInfoResponses,
        )
        //2、处理内容部分数据
        contentBinding?.libFrameworkViewShareBookExtractCommentUserBarAvatar?.apply {
            bindData(userEntity = userEntity)
        }
        contentBinding?.libFrameworkViewShareBookExtractCommentUserBarIcon?.apply {
            bindData(userEntity = userEntity)
        }
        contentBinding?.libFrameworkViewShareBookExtractCommentUserBarName?.text = userName
        contentBinding?.libFrameworkViewShareBookExtractCommentUserBarTime?.text = shareTime

        contentBinding?.libFrameworkViewShareBookExtractCommentBookCover?.loadSrcImage(
            url = coverImageUrl ?: "",
            onResourceReady = { view, bitmap ->
                val width = bitmap.width
                val height = bitmap.height
                if (width >= height) {
                    view.scaleType = ImageView.ScaleType.FIT_CENTER
                } else {
                    view.scaleType = ImageView.ScaleType.CENTER_CROP
                }
                view.setImageBitmap(bitmap)
            },
            onLoadCleared = { view ->
                view.apply {
                    setImageResource(R.mipmap.lib_framework_pld_book_corner)
                    scaleType = ImageView.ScaleType.FIT_XY
                }
            }
        )

        contentBinding?.libFrameworkViewShareBookExtractCommentBookName?.text = spuName
        contentBinding?.libFrameworkViewShareBookExtractCommentBookAuthor?.text = authorName
        contentBinding?.libFrameworkViewShareBookExtractCommentBookPress?.text = pressName

        contentBinding?.libFrameworkViewShareBookExtractCommentContainerTitle?.text = commentTitle
        contentBinding?.libFrameworkViewShareBookExtractCommentContainerContent?.text = commentContent


        launch(Dispatchers.IO) {
            //通过封面吸取主题色（用于内容背景和背景框）
            val colorArray = coverImageUrl?.let { url -> ShareUtils.getUgcShareThemeColor(url = url) }
            withContext(Dispatchers.Main) {
                val topColor = colorArray?.get(0)
                val bottomColor = colorArray?.get(1)
                //3、处理背景主题色
                topColor?.let { colorVal ->
                    contentBinding?.libFrameworkViewShareBookExtractCommentTopBg?.setBackgroundColor(colorVal)
                }
                bottomColor?.let { colorVal ->
                    contentBinding?.libFrameworkViewShareBookExtractCommentBottomBg?.setBackgroundColor(colorVal)
                }
                //4、处理背景主题边框
                bottomColor?.let { colorVal ->
                    contentBinding?.libFrameworkViewShareBookExtractCommentDigestStroke?.setBackgroundResource(
                        ShareUtils.getUgcShareThemeStroke(colorVal)
                    )
                }
            }
        }
        rqcodeBitmap?.let { contentBinding?.libFrameworkViewShareBookExtractCommentQr?.setRqcode(it, "看更多精彩书评") }

        contentBinding?.apply {
            val posterView = root
            setRatio(posterView)
            postDelayedView(posterView)
        }
    }

    override fun onDetachedFromWindow() {
        super.onDetachedFromWindow()
        cancel()
    }

    override fun getPosterStyleWay() = PosterStyleWay.STYLE_ONE

}