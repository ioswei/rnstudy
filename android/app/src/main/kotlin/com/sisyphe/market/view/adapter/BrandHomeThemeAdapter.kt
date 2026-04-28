package com.sisyphe.market.view.adapter

import android.annotation.SuppressLint
import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.alibaba.android.arouter.launcher.ARouter
import com.makeramen.roundedimageview.RoundedImageView
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.image.blurSrcImage
import com.sisyphe.framework.image.loadSrcImage
import com.sisyphe.gaea.pojo.response.BrandHomeGoodsUnPagerListResponse
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibMarketViewBrandHomeThemeItemBinding
import com.sisyphe.market.util.ColorUtils
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import dagger.hilt.android.qualifiers.ActivityContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

/**
 * 主题畅销榜-适配器
 */
class BrandHomeThemeAdapter @Inject constructor(@ActivityContext private val context: Context) :
    RecyclerView.Adapter<RecyclerView.ViewHolder>(), CoroutineScope by MainScope() {

    private var mItems = arrayListOf<BrandHomeGoodsUnPagerListResponse.BrandCommonEntity>()

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): RecyclerView.ViewHolder {
        return ViewHolder(
            LibMarketViewBrandHomeThemeItemBinding.inflate(
                LayoutInflater.from(
                    parent.context
                ), parent, false
            )
        )
    }

    @SuppressLint("UseCompatLoadingForDrawables", "SetTextI18n")
    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        if (position >= mItems.size) {
            return
        } else {
            val item = mItems[position]
            if (holder is ViewHolder) {
                holder.binding.libMarketViewBrandHomeThemeItemTitle.text = item.categoryName
                item.goodsBeans?.forEachIndexed { index, goodsEntity ->
                    when (index) {
                        0 -> {
                            gradientMask2Color(
                                holder.binding.libMarketViewBrandHomeThemeItemGradientBg,
                                goodsEntity.appImgUrl
                            )
                            loadCoverImage(
                                blurImageView = holder.binding.libMarketViewBrandHomeThemeItemCover,
                                coverImageView = holder.binding.libMarketViewBrandHomeThemeItemCoverShadowCenterImage,
                                imageUrl = goodsEntity.appImgUrl
                            )
                        }

                        1 -> {
                            loadCoverImage(
                                coverImageView = holder.binding.libMarketViewBrandHomeThemeItemCoverShadowLeftImage,
                                imageUrl = goodsEntity.appImgUrl
                            )
                            holder.binding.libMarketViewBrandHomeThemeItemCoverShadowLeft.visibility = View.VISIBLE
                            holder.binding.libImageViewBrandHomeThemeItemCoverShadowLeft.visibility = View.VISIBLE
                        }

                        2 -> {
                            loadCoverImage(
                                coverImageView = holder.binding.libMarketViewBrandHomeThemeItemCoverShadowRightImage,
                                imageUrl = goodsEntity.appImgUrl
                            )
                            holder.binding.libMarketViewBrandHomeThemeItemCoverShadowRight.visibility = View.VISIBLE
                        }
                    }
                }
                holder.itemView.setRepeatClickListener {
                    jumpBrandDetail(item.categoryCode)
                }
            }
        }
    }

    override fun getItemCount(): Int {
        return mItems.size
    }

    private fun loadCoverImage(
        blurImageView: ImageView? = null,
        coverImageView: RoundedImageView,
        imageUrl: String
    ) {
        val coverImageDrawable = ContextCompat.getDrawable(
            context,
            com.sisyphe.framework.R.mipmap.lib_framework_pld_book_corner
        )

        blurImageView?.apply {
            blurSrcImage(
                url = imageUrl,
                placeDrawable = drawable,
                errorDrawable = coverImageDrawable,
                blurRadius = 18,
                scale = 1
            )
        }

        coverImageView.loadSrcImage(
            url = imageUrl,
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
                view.setImageResource(R.mipmap.lib_framework_pld_book_corner)
                view.scaleType = ImageView.ScaleType.FIT_XY
            }
        )
    }

    private fun gradientMask2Color(gradientImageView: ImageView, imageUrl: String) {
        launch(Dispatchers.IO) {
            //通过封面吸取主题色（用于内容背景和背景框）
            val drawableRid =
                ColorUtils.getCategoryThemeCoverImageColor(url = imageUrl)
            withContext(Dispatchers.Main) {
                gradientImageView.apply {
                    setBackgroundResource(drawableRid)
                }
            }
        }
    }

    private fun jumpBrandDetail(themeId: String) {
        val id = if (themeId.isEmpty()) {
            0
        } else {
            themeId.toInt()
        }
        ARouter.getInstance()
            .build(Router.ActivityScope.themeBrandDetailActivity)
            .withInt(CommonConstant.BundleKey.THEME_ID, id)
            .navigation()
    }

    fun clearData() {
        mItems.clear()
        notifyDataSetChanged()
    }

    fun update(mutableList: MutableList<BrandHomeGoodsUnPagerListResponse.BrandCommonEntity>) {
        mItems.clear()
        mItems.addAll(mutableList)
        notifyDataSetChanged()
    }

    private class ViewHolder(val binding: LibMarketViewBrandHomeThemeItemBinding) :
        RecyclerView.ViewHolder(binding.root)
}