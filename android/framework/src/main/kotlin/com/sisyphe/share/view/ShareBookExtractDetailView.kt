package com.sisyphe.share.view

import android.content.Context
import android.graphics.Bitmap
import android.view.LayoutInflater
import android.view.View
import android.widget.ImageView
import androidx.core.content.res.ResourcesCompat
import com.pocket.doraemon.screenWidth
import com.sisyphe.framework.R
import com.sisyphe.framework.databinding.LibFrameworkViewShareBookExtractDetailBinding
import com.sisyphe.framework.image.loadSrcImage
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
 * 单条书摘详情
 */
class ShareBookExtractDetailView(
    context: Context, block: (posterBitmap: PosterBitmapEntity) -> Unit
) : BaseSharePosterView(context, block), CoroutineScope by MainScope() {

    private var contentBinding: LibFrameworkViewShareBookExtractDetailBinding? = null

    init {
        layoutParams = LayoutParams(screenWidth - 48f.roundPx(), LayoutParams.MATCH_PARENT).apply {
            marginStart = 8f.roundPx()
        }
    }


    override fun bindPosterData(data: ShareObject?, rqcodeBitmap: Bitmap?) {
        contentBinding = LibFrameworkViewShareBookExtractDetailBinding.inflate(LayoutInflater.from(context))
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

        //书摘内容
        val digestdigestContent = bookDigestBean?.digestContent
        //书摘来源
        val digestSource = bookDigestBean?.digestSource
        //书摘随记
        val digestNote = bookDigestBean?.digestNote

        //2、处理内容部分数据
        contentBinding?.libFrameworkViewShareBookExtractDetailUserBarAvatar?.loadSrcImage(
            url = avatarUrl ?: "",
            errorResource = R.drawable.lib_framework_man,
            placeResource = R.drawable.lib_framework_man,
            isCircleCrop = true
        )
        contentBinding?.libFrameworkViewShareBookExtractDetailUserBarName?.text = userName
        contentBinding?.libFrameworkViewShareBookExtractDetailUserBarTime?.text = shareTime

        contentBinding?.libFrameworkViewShareBookExtractDetailBookCover?.scaleType = ImageView.ScaleType.FIT_CENTER
        context?.resources?.let { ResourcesCompat.getDrawable(it, R.mipmap.lib_framework_pld_book_corner, null) }?.let {
            contentBinding?.libFrameworkViewShareBookExtractDetailBookCover?.loadSrcImage(
                url = coverImageUrl ?: "",
                placeDrawable = it,
                errorDrawable = it,
            )
        }

        contentBinding?.libFrameworkViewShareBookExtractDetailBookName?.text = spuName
        contentBinding?.libFrameworkViewShareBookExtractDetailBookAuthor?.text = authorName
        contentBinding?.libFrameworkViewShareBookExtractDetailBookPress?.text = pressName

        contentBinding?.libFrameworkViewShareBookExtractDetailContainerDigest?.text = digestdigestContent
        contentBinding?.libFrameworkViewShareBookExtractDetailContainerSource?.text = digestSource
        if (digestNote.isNullOrEmpty()) {
            contentBinding?.libFrameworkViewShareBookExtractDetailContainerNoteTitle?.visibility = View.INVISIBLE
            contentBinding?.libFrameworkViewShareBookExtractDetailContainerDiv?.visibility = View.INVISIBLE
        } else {
            contentBinding?.libFrameworkViewShareBookExtractDetailContainerNoteTitle?.visibility = View.VISIBLE
            contentBinding?.libFrameworkViewShareBookExtractDetailContainerDiv?.visibility = View.VISIBLE
            contentBinding?.libFrameworkViewShareBookExtractDetailContainerNote?.text = digestNote
        }


        launch(Dispatchers.IO) {
            //通过封面吸取主题色（用于内容背景和背景框）
            val colorArray =
                coverImageUrl?.let { url -> ShareUtils.getUgcShareThemeColor(url = url) }
            withContext(Dispatchers.Main) {
                val topColor = colorArray?.get(0)
                val bottomColor = colorArray?.get(1)
                //3、处理背景主题色
                topColor?.let { colorVal ->
                    contentBinding?.libFrameworkViewShareBookExtractDetailTopBg?.setBackgroundColor(
                        colorVal
                    )
                }
                bottomColor?.let { colorVal ->
                    contentBinding?.libFrameworkViewShareBookExtractDetailBottomBg?.setBackgroundColor(
                        colorVal
                    )
                }
                //4、处理背景主题边框
                bottomColor?.let { colorVal ->
                    contentBinding?.libFrameworkViewShareBookExtractDetailStroke?.setBackgroundResource(
                        ShareUtils.getUgcShareThemeStroke(colorVal)
                    )
                }
            }
        }
        rqcodeBitmap?.let { contentBinding?.libFrameworkViewShareBookExtractDetailQr?.setRqcode(it, "看更多图书书摘") }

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