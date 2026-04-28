package com.sisyphe.share.view

import android.content.Context
import android.graphics.Bitmap
import android.view.LayoutInflater
import android.view.ViewGroup
import com.pocket.doraemon.screenWidth
import com.sisyphe.framework.R
import com.sisyphe.framework.databinding.LibFrameworkSharePosterActivityBookParkPublishBinding
import com.sisyphe.share.bean.ShareObject
import com.sisyphe.share.utils.PosterBitmapEntity
import com.sisyphe.share.utils.PosterStyleWay
import com.sisyphe.toolkit.roundPx


/**
 * 好书公园出版社
 */
class BookParkPublishView(context: Context, block: (posterBitmap: PosterBitmapEntity) -> Unit) : BaseSharePosterView(context, block) {

    private var mBinding: LibFrameworkSharePosterActivityBookParkPublishBinding? = null

    init {
        layoutParams = LayoutParams(screenWidth - 48f.roundPx(), ViewGroup.LayoutParams.MATCH_PARENT).apply {
            marginStart = 8f.roundPx()
        }
    }

    override fun bindPosterData(data: ShareObject?, qrcodeBitmap: Bitmap?) {
        mBinding = LibFrameworkSharePosterActivityBookParkPublishBinding.inflate(LayoutInflater.from(context), null, false)

        mBinding?.apply {
            val title = data?.normalObject?.title

            mBinding?.libFrameworkSharePosterActivityBookParkPublishPublishPressName?.text = String.format("%s", data?.normalObject?.desc)

            mBinding?.libFrameworkSharePosterActivityBookParkPublishRecommendCount?.text = String.format("为你推荐了%s本好书", title)

            val imageList = data?.normalObject?.imageUrls

            try {
                mBinding?.libFrameworkSharePosterActivityBookParkPublishFirstBook?.setImageUrl(
                    url = imageList?.get(0),
                    spuType = 1,
                    errorDrawableRes = R.mipmap.lib_framework_pld_book_corner,
                    placeDrawableRes = R.mipmap.lib_framework_pld_book_corner
                )
            } catch (ignore: Exception) {
                mBinding?.libFrameworkSharePosterActivityBookParkPublishFirstBook?.setImageUrl(url = null, spuType = 1)
            }
            try {
                mBinding?.libFrameworkSharePosterActivityBookParkPublishSecondBook?.setImageUrl(
                    url = imageList?.get(1),
                    spuType = 1,
                    errorDrawableRes = R.mipmap.lib_framework_pld_book_corner,
                    placeDrawableRes = R.mipmap.lib_framework_pld_book_corner
                )
            } catch (ignore: Exception) {
                mBinding?.libFrameworkSharePosterActivityBookParkPublishSecondBook?.setImageUrl(url = null, spuType = 1)
            }
            try {
                mBinding?.libFrameworkSharePosterActivityBookParkPublishThirdBook?.setImageUrl(
                    url = imageList?.get(2),
                    spuType = 1,
                    errorDrawableRes = R.mipmap.lib_framework_pld_book_corner,
                    placeDrawableRes = R.mipmap.lib_framework_pld_book_corner
                )
            } catch (ignore: Exception) {
                mBinding?.libFrameworkSharePosterActivityBookParkPublishThirdBook?.setImageUrl(url = null, spuType = 1)
            }
            try {
                mBinding?.libFrameworkSharePosterActivityBookParkPublishFourthBook?.setImageUrl(
                    url = imageList?.get(3),
                    spuType = 1,
                    errorDrawableRes = R.mipmap.lib_framework_pld_book_corner,
                    placeDrawableRes = R.mipmap.lib_framework_pld_book_corner
                )
            } catch (ignore: Exception) {
                mBinding?.libFrameworkSharePosterActivityBookParkPublishFourthBook?.setImageUrl(url = null, spuType = 1)
            }
            try {
                mBinding?.libFrameworkSharePosterActivityBookParkPublishFifthBook?.setImageUrl(
                    url = imageList?.get(4),
                    spuType = 1,
                    errorDrawableRes = R.mipmap.lib_framework_pld_book_corner,
                    placeDrawableRes = R.mipmap.lib_framework_pld_book_corner
                )
            } catch (ignore: Exception) {
                mBinding?.libFrameworkSharePosterActivityBookParkPublishFifthBook?.setImageUrl(url = null, spuType = 1)
            }

            qrcodeBitmap?.let {
                mBinding?.libFrameworkSharePosterActivityBookParkPublishBottomView?.setRqcode(it, "30周年精彩活动")
            }

            setRationAndPostDelayed(this.root)
        }
    }

    override fun getPosterStyleWay() = PosterStyleWay.STYLE_ONE

}