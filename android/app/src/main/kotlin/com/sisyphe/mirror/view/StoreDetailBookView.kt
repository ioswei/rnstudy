package com.sisyphe.mirror.view

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import android.widget.FrameLayout
import android.widget.ImageView
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.graphics.drawable.toBitmap
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.image.loadImage
import com.sisyphe.framework.jumpGoodsDetails
import com.sisyphe.framework.utils.ProductActivityUtil
import com.sisyphe.gaea.entity.GoodsEntity
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibMirrorLayoutStoreDetailBookBinding
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.roundPx
import java.util.Locale

class StoreDetailBookView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs) {

    private val binding =
        LibMirrorLayoutStoreDetailBookBinding.inflate(LayoutInflater.from(context), this)

    /**
     * 用于埋点统计来源页面
     */
    var sourceName: String = "镜像店常规店店铺页"

    fun setData(
        goodsEntity: GoodsEntity? = null,
        storeCurrentCode: String?,
        showCategory: Boolean = true,
        type: String? = Router.ActivityScope.mirrorStoreHome,
        isDealCultural: Boolean? = false
    ) {
        if (null != goodsEntity) {
            this.visibility = View.VISIBLE
            val spuType = goodsEntity.spuType

            if (isDealCultural == true && spuType == 3) {
                binding.libMirrorLayoutStoreDetailBookCoverShadowContainer.apply {
                    (layoutParams as LayoutParams).apply {
                        width = 88.roundPx()
                        height = 88.roundPx()
                    }
                }
                binding.libMirrorLayoutStoreDetailBookCover.apply {
                    (layoutParams as FrameLayout.LayoutParams).apply {
                        width = 80.roundPx()
                        height = 80.roundPx()
                    }
                }
            } else if (isDealCultural == true) {
                binding.libMirrorLayoutStoreDetailBookCoverShadowContainer.apply {
                    (layoutParams as LayoutParams).apply {
                        width = 88.roundPx()
                        height = 128.roundPx()
                    }
                }
                binding.libMirrorLayoutStoreDetailBookCover.apply {
                    (layoutParams as FrameLayout.LayoutParams).apply {
                        width = 80.roundPx()
                        height = 120.roundPx()
                    }
                }
            }

            binding.libMirrorLayoutStoreDetailBookCover.apply {
                loadImage(
                    url = goodsEntity.appImgUrl,
                    placeResource = R.mipmap.lib_framework_pld_book_corner,
                    errorResource = R.mipmap.lib_framework_pld_book_corner,
                    block = { isSuccess, drawable ->
                        if (isSuccess) {
                            val width = drawable?.toBitmap()?.width ?: 0
                            val height = drawable?.toBitmap()?.height ?: 0
                            if (width >= height) {
                                binding.libMirrorLayoutStoreDetailBookCover.scaleType =
                                    ImageView.ScaleType.FIT_CENTER
                            } else {
                                binding.libMirrorLayoutStoreDetailBookCover.scaleType =
                                    ImageView.ScaleType.CENTER_CROP
                            }
                        } else {
                            scaleType = ImageView.ScaleType.FIT_XY
                        }
                    }
                )
            }

            binding.libMirrorLayoutStoreDetailBookTitle.text =
                String.format(Locale.CHINA, "%s", goodsEntity.appShowName)
            binding.libMirrorLayoutStoreDetailBookPriceSymbol.visibility = View.VISIBLE
            if (1 == spuType || 4 == spuType) {
                binding.libMirrorLayoutStoreDetailBookPrice.text = String.format(Locale.CHINA, "%.2f", goodsEntity.standardPrice)
            } else if (3 == spuType) {
                binding.libMirrorLayoutStoreDetailBookPrice.text = String.format(Locale.CHINA, "%.2f", goodsEntity.minStandardPrice)
            }
            // 活动标签
            ProductActivityUtil.setProductActivities(
                binding.libMirrorLayoutStoreDetailBookMarketing,
                goodsEntity.goodsActivityDTOS
            )

            if (goodsEntity.goodsActivityDTOS.isNotEmpty()) {
                binding.libMirrorLayoutStoreDetailBookMarketing.visibility = View.VISIBLE
            } else {
                binding.libMirrorLayoutStoreDetailBookMarketing.visibility = View.INVISIBLE
            }

            if (showCategory) {
                binding.libMirrorLayoutStoreDetailBookCategory.visibility = View.VISIBLE
                val categoryList = goodsEntity.frontCategory
                if (categoryList.isNotEmpty()) {
                    val marketCategoryEntity = categoryList.firstOrNull {
                        !it.categoryCode.uppercase(Locale.CHINA).startsWith("HDQ")
                    }
                    if (null != marketCategoryEntity) {
                        when (marketCategoryEntity.categoryCode.substring(0 until 2)) {
                            "A2" -> {
                                if (type == Router.ActivityScope.mirrorStoreHome)
                                    binding.libMirrorLayoutStoreDetailBookCategory.setImageResource(
                                        R.mipmap.lib_mirror_ic_store_category_literature
                                    )
                                else
                                    binding.libMirrorLayoutStoreDetailBookCategory.setImageResource(
                                        R.mipmap.lib_mirror_ic_store_category_literature_travel
                                    )
                            }

                            "A3" -> {
                                if (type == Router.ActivityScope.mirrorStoreHome)
                                    binding.libMirrorLayoutStoreDetailBookCategory.setImageResource(
                                        R.mipmap.lib_mirror_ic_store_category_life
                                    )
                                else
                                    binding.libMirrorLayoutStoreDetailBookCategory.setImageResource(
                                        R.mipmap.lib_mirror_ic_store_category_life_travel
                                    )
                            }

                            "A4" -> {
                                if (type == Router.ActivityScope.mirrorStoreHome)
                                    binding.libMirrorLayoutStoreDetailBookCategory.setImageResource(
                                        R.mipmap.lib_mirror_ic_store_category_art
                                    )
                                else
                                    binding.libMirrorLayoutStoreDetailBookCategory.setImageResource(
                                        R.mipmap.lib_mirror_ic_store_category_art_travel
                                    )
                            }

                            "A5" -> {
                                if (type == Router.ActivityScope.mirrorStoreHome)
                                    binding.libMirrorLayoutStoreDetailBookCategory.setImageResource(
                                        R.mipmap.lib_mirror_ic_store_category_design
                                    )
                                else
                                    binding.libMirrorLayoutStoreDetailBookCategory.setImageResource(
                                        R.mipmap.lib_mirror_ic_store_category_design_travel
                                    )
                            }

                            "A6" -> {
                                if (type == Router.ActivityScope.mirrorStoreHome)
                                    binding.libMirrorLayoutStoreDetailBookCategory.setImageResource(
                                        R.mipmap.lib_mirror_ic_store_category_society
                                    )
                                else
                                    binding.libMirrorLayoutStoreDetailBookCategory.setImageResource(
                                        R.mipmap.lib_mirror_ic_store_category_society
                                    )
                            }

                            "A7" -> {
                                if (type == Router.ActivityScope.mirrorStoreHome)
                                    binding.libMirrorLayoutStoreDetailBookCategory.setImageResource(
                                        R.mipmap.lib_mirror_ic_store_category_technology
                                    )
                                else
                                    binding.libMirrorLayoutStoreDetailBookCategory.setImageResource(
                                        R.mipmap.lib_mirror_ic_store_category_technology
                                    )
                            }

                            "A8" -> {
                                if (type == Router.ActivityScope.mirrorStoreHome)
                                    binding.libMirrorLayoutStoreDetailBookCategory.setImageResource(
                                        R.mipmap.lib_mirror_ic_store_category_economy
                                    )
                                else
                                    binding.libMirrorLayoutStoreDetailBookCategory.setImageResource(
                                        R.mipmap.lib_mirror_ic_store_category_economy
                                    )
                            }

                            "A9" -> {
                                if (type == Router.ActivityScope.mirrorStoreHome)
                                    binding.libMirrorLayoutStoreDetailBookCategory.setImageResource(
                                        R.mipmap.lib_mirror_ic_store_category_soul
                                    )
                                else
                                    binding.libMirrorLayoutStoreDetailBookCategory.setImageResource(
                                        R.mipmap.lib_mirror_ic_store_category_soul
                                    )
                            }
                        }
                    }
                }
            } else {
                binding.libMirrorLayoutStoreDetailBookCategory.visibility = View.GONE
            }

            setRepeatClickListener {
                jumpGoodsDetails(
                    spuCode = goodsEntity.spuCode,
                    storeCode = storeCurrentCode ?: "",
                    sourceFrom = sourceName,
                    isGift = 1 == goodsEntity.openSearch
                )
            }

        }
    }

}