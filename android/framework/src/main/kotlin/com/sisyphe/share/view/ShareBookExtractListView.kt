package com.sisyphe.share.view

import android.content.Context
import android.graphics.Bitmap
import android.view.LayoutInflater
import androidx.core.content.res.ResourcesCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.pocket.doraemon.screenWidth
import com.sisyphe.framework.R
import com.sisyphe.framework.databinding.LibFrameworkViewShareBookExtractListBinding
import com.sisyphe.framework.image.loadSrcImage
import com.sisyphe.share.adapter.SingleBookDigestAdapter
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
class ShareBookExtractListView(
    context: Context, block: (posterBitmap: PosterBitmapEntity) -> Unit
) : BaseSharePosterView(context, block), CoroutineScope by MainScope() {

    private var contentBinding: LibFrameworkViewShareBookExtractListBinding? = null

    private val mAdapter = SingleBookDigestAdapter()

    init {
        layoutParams = LayoutParams(screenWidth - 48f.roundPx(), LayoutParams.MATCH_PARENT).apply {
            marginStart = 8f.roundPx()
        }
    }


    override fun bindPosterData(data: ShareObject?, rqcodeBitmap: Bitmap?) {
        contentBinding = LibFrameworkViewShareBookExtractListBinding.inflate(LayoutInflater.from(context))

        contentBinding?.libFrameworkViewShareBookExtractListRecyclerView.apply {
            this?.layoutManager = LinearLayoutManager(context, RecyclerView.VERTICAL, false)
            this?.adapter = mAdapter
            this?.setHasFixedSize(true)
            this?.isNestedScrollingEnabled = false

        }

        val singleBookDigestBean: ShareObject.BookDigestObject? = data?.bookDigestObject
        //头像
        val avatarUrl = singleBookDigestBean?.avatarUrl
        //书评用户名
        val userName = singleBookDigestBean?.userName
        //书评分享时间
        val shareTime = singleBookDigestBean?.shareTime
        //书封
        val coverImageUrl = singleBookDigestBean?.coverImageUrl
        //商品名称
        val spuName = singleBookDigestBean?.spuName
        //作者集合名称
        val authorName = singleBookDigestBean?.authorName
        //出版社集合名称
        val pressName = singleBookDigestBean?.pressName
        //书摘内容列表
        val digestList = singleBookDigestBean?.digestList

        //2、处理内容部分数据
        contentBinding?.libFrameworkViewShareBookExtractListUserBarAvatar?.loadSrcImage(
            url = avatarUrl ?: "",
            errorResource = R.drawable.lib_framework_man,
            placeResource = R.drawable.lib_framework_man,
            isCircleCrop = true
        )

        contentBinding?.libFrameworkViewShareBookExtractListUserBarName?.text = userName
        contentBinding?.libFrameworkViewShareBookExtractListUserBarTime?.text = shareTime

        context?.resources?.let { ResourcesCompat.getDrawable(it, R.mipmap.lib_framework_pld_book_corner, null) }?.let {
            contentBinding?.libFrameworkViewShareBookExtractListBookCover?.loadSrcImage(
                url = coverImageUrl ?: "",
                placeDrawable = it,
                errorDrawable = it,
            )
        }

        contentBinding?.libFrameworkViewShareBookExtractListBookName?.text = spuName
        contentBinding?.libFrameworkViewShareBookExtractListBookAuthor?.text = authorName
        contentBinding?.libFrameworkViewShareBookExtractListBookPress?.text = pressName
        digestList?.let { mAdapter.addAll(it) }


        launch(Dispatchers.IO) {
            //通过封面吸取主题色（用于内容背景和背景框）
            val colorArray = coverImageUrl?.let { url -> ShareUtils.getUgcShareThemeColor(url = url) }
            withContext(Dispatchers.Main) {
                val topColor = colorArray?.get(0)
                val bottomColor = colorArray?.get(1)
                //3、处理背景主题色
                topColor?.let { colorVal ->
                    contentBinding?.libFrameworkViewShareBookExtractListTopBg?.setBackgroundColor(colorVal)
                }
                bottomColor?.let { colorVal ->
                    contentBinding?.libFrameworkViewShareBookExtractListBottomBg?.setBackgroundColor(colorVal)
                }
                //4、处理背景主题边框
                bottomColor?.let { colorVal ->
                    contentBinding?.libFrameworkViewShareBookExtractListStroke?.setBackgroundResource(
                        ShareUtils.getUgcShareThemeStroke(colorVal)
                    )
                }
            }
        }
        rqcodeBitmap?.let { contentBinding?.libFrameworkViewShareBookExtractListQr?.setRqcode(it, "看更多图书书摘") }

        contentBinding?.apply {
            val posterView = root
            setRatio(posterView)
            postDelayedView(posterView)
        }
    }

    override fun getPosterStyleWay() = PosterStyleWay.STYLE_ONE

    override fun onDetachedFromWindow() {
        cancel()
        super.onAttachedToWindow()
    }


}