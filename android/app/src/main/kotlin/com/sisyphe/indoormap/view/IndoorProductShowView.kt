package com.sisyphe.indoormap.view

import android.content.Context
import android.graphics.Color
import android.text.Spannable
import android.text.style.DynamicDrawableSpan
import android.text.style.ForegroundColorSpan
import android.text.style.ImageSpan
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.text.buildSpannedString
import com.pocket.doraemon.statusBarHeight
import com.sisyphe.framework.appendAuthorName
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.jumpGoodsDetails
import com.sisyphe.framework.jumpShopAroundGoodsDetails
import com.sisyphe.gaea.entity.GoodsEntity
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibIndoorLayoutIndoorProductShowBinding
import com.sisyphe.toolkit.pickTo
import com.sisyphe.toolkit.roundPx
import java.util.Locale

class IndoorProductShowView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs) {

    private val binding = LibIndoorLayoutIndoorProductShowBinding.inflate(LayoutInflater.from(context), this, true)

    private var onCollapsedClickListener: () -> Unit = {}
    private var isFromShopAround: Boolean = false

    fun setOnCollapsedClickListener(isFromShopAround: Boolean = false, onCollapsedClickListener: () -> Unit) {
        this.onCollapsedClickListener = onCollapsedClickListener
        this.isFromShopAround = isFromShopAround
    }

    init {
//        with(binding.libIndoorActivityIndoorMapSearchBehaviorMoreContainer) {
//            layoutParams = (this.layoutParams as LayoutParams).apply {
//                setMargins(0, 0, 0, statusBarHeight() + 66.roundPx())
//            }
//        }

//        with(binding.root) {
//            layoutParams = (this.layoutParams as LayoutParams).apply {
//                setPadding(0, 0, 0, statusBarHeight() + 50.roundPx())
//            }
//        }

        binding.root.setOnClickListener { }

        with(binding.libIndoorActivityIndoorMapSearchBehaviorProductInfoNestedScrollView) {
            layoutParams = (this.layoutParams as LayoutParams).apply {
                setPadding(0, 0, 0, statusBarHeight() + 50.roundPx())
            }
        }
    }

    fun renderProductDetailDialog(goodsEntity: GoodsEntity) {
        binding.libIndoorActivityIndoorMapSearchBehaviorViewBookName.text = String.format("%s", goodsEntity.appShowName)

        val stationsDTO = goodsEntity.stationsDTO
        if (null != stationsDTO) {
            val zoneName = stationsDTO.zoneName
            val displayPropsList = goodsEntity.stationsDTO?.displayProps
            val locationSplitChar = if (zoneName.isNotEmpty() && true == displayPropsList?.isNotEmpty()) {
                "."
            } else if ("" == zoneName && true == displayPropsList?.isEmpty()) {
                "暂无落位信息，请咨询店内工作人员"
            } else {
                ""
            }
            binding.libIndoorActivityIndoorMapSearchBehaviorViewLocation.text =
                String.format("%s%s%s", zoneName, locationSplitChar, displayPropsList?.pickTo(connectorSymbol = '.') { it } ?: "")
        } else {
            binding.libIndoorActivityIndoorMapSearchBehaviorViewLocation.text = "暂无落位信息，请咨询店内工作人员"
        }

        binding.libIndoorActivityIndoorMapSearchBehaviorViewCoverImage.apply {
            setImageUrl(url = goodsEntity.appImgUrl, spuType = null)
            setShowStyleTwo(goodsEntity.spuType)
        }
        binding.libIndoorActivityIndoorMapSearchBehaviorViewBookTitle.text = String.format("%s", goodsEntity.appShowName)

        val author = goodsEntity.authorAdapter.appendAuthorName()
        val press = goodsEntity.pressInfo.pressName

        val splitChar = if (author.isNotEmpty() && press.isNotEmpty()) {
            "\u0020|\u0020"
        } else {
            ""
        }
        binding.libIndoorActivityIndoorMapSearchBehaviorViewAuthorAndPress.text =
            String.format("%s%s%s", author, splitChar, press)

        when (goodsEntity.spuType) {
            1, 4 -> {
                binding.libIndoorActivityIndoorMapSearchBehaviorViewMoney.text =
                    String.format(Locale.CHINA, "%.2f", goodsEntity.salePrice)
                binding.libIndoorActivityIndoorMapSearchBehaviorViewMoney.visibility = View.VISIBLE
            }

            3 -> {
                val minPrice = goodsEntity.minSalePrice
                val maxPrice = goodsEntity.maxSalePrice
                if (minPrice == maxPrice) {
                    binding.libIndoorActivityIndoorMapSearchBehaviorViewMoney.text = String.format(Locale.CHINA, "%.2f", minPrice)
                } else {
                    binding.libIndoorActivityIndoorMapSearchBehaviorViewMoney.text =
                        String.format(Locale.CHINA, "%.2f\u0020\u002d\u0020%.2f", minPrice, maxPrice)
                }
                binding.libIndoorActivityIndoorMapSearchBehaviorViewMoney.visibility = View.VISIBLE
            }

            else -> {
                binding.libIndoorActivityIndoorMapSearchBehaviorViewMoney.visibility = View.INVISIBLE
            }
        }

        val operatorRecommend = goodsEntity.operatorRecommend
        if (true == operatorRecommend?.isNotEmpty()) {
            binding.libIndoorActivityIndoorMapSearchBehaviorRecommendContainer.visibility = View.VISIBLE
            binding.libIndoorActivityIndoorMapSearchBehaviorRecommendContent.text = buildSpannedString {
                append(
                    " ",
                    ImageSpan(context, R.drawable.lib_indoor_ic_recommend_icon, DynamicDrawableSpan.ALIGN_BASELINE),
                    Spannable.SPAN_INCLUSIVE_EXCLUSIVE
                )
                append("品管推荐：", ForegroundColorSpan(Color.BLACK), Spannable.SPAN_INCLUSIVE_EXCLUSIVE)
                append(operatorRecommend, ForegroundColorSpan(Color.parseColor("#7A7A7A")), Spannable.SPAN_INCLUSIVE_EXCLUSIVE)
            }
        } else {
            binding.libIndoorActivityIndoorMapSearchBehaviorRecommendContainer.visibility = View.GONE
        }

        val briefContent = goodsEntity.contentBrief
        if (true == briefContent?.isNotEmpty()) {
            binding.libIndoorActivityIndoorMapSearchBehaviorBriefContainer.visibility = View.VISIBLE
            binding.libIndoorActivityIndoorMapSearchBehaviorBriefContent.text = buildSpannedString {
                append(
                    " ",
                    ImageSpan(context, R.drawable.lib_indoor_ic_brief_icon, DynamicDrawableSpan.ALIGN_BASELINE),
                    Spannable.SPAN_INCLUSIVE_EXCLUSIVE
                )
                append("内容简介：", ForegroundColorSpan(Color.BLACK), Spannable.SPAN_INCLUSIVE_EXCLUSIVE)
                append(briefContent, ForegroundColorSpan(Color.parseColor("#7A7A7A")), Spannable.SPAN_INCLUSIVE_EXCLUSIVE)
            }
        } else {
            binding.libIndoorActivityIndoorMapSearchBehaviorBriefContainer.visibility = View.GONE
        }

        binding.libIndoorActivityIndoorMapSearchBehaviorViewCollapsedButton.setOnClickListener {
            onCollapsedClickListener()
        }

        binding.libIndoorActivityIndoorMapSearchBehaviorProductView.setRepeatClickListener {
            if (!isFromShopAround) {
                jumpGoodsDetails(spuCode = goodsEntity.spuCode)
            } else {
                jumpShopAroundGoodsDetails(
                    spuCode = goodsEntity.spuCode,
                    stationCode = goodsEntity.stationsDTO?.stationCode ?: "",
                    from = "店内找书"
                )
            }

        }

        binding.libIndoorActivityIndoorMapSearchBehaviorMoreContainer.setRepeatClickListener {
            if (!isFromShopAround) {
                jumpGoodsDetails(spuCode = goodsEntity.spuCode)
            } else {
                jumpShopAroundGoodsDetails(
                    spuCode = goodsEntity.spuCode,
                    stationCode = goodsEntity.stationsDTO?.stationCode ?: "",
                    from = "店内找书"
                )
            }
        }
    }

    fun setResetButtonVisibility(visibility: Int) {
        binding.libIndoorActivityIndoorMapSearchResetButton.visibility = visibility
    }

    fun getResetButton(): View {
        return binding.libIndoorActivityIndoorMapSearchResetButton
    }

    fun setSkipToProductDetailAvailable(isComeFromProductDetail: Boolean = false) {
        binding.libIndoorActivityIndoorMapSearchBehaviorProductView.isEnabled = !isComeFromProductDetail
        if (isComeFromProductDetail) {
            binding.libIndoorActivityIndoorMapSearchBehaviorMoreContainer.visibility = View.GONE
        } else {
            binding.libIndoorActivityIndoorMapSearchBehaviorMoreContainer.visibility = View.VISIBLE
        }
    }

    fun setCollapsedButtonVisibility(visibility: Int) {
        binding.libIndoorActivityIndoorMapSearchBehaviorViewCollapsedButton.visibility = visibility
    }

    fun updateSlideOffset(slideOffset: Float) {
        if (0.34f > slideOffset) {
            getResetButton().alpha = 1f

            getResetButton().isEnabled = true
        } else if (slideOffset in 0.34f..1.0f) {
            getResetButton().alpha = 1f - slideOffset
            getResetButton().isEnabled = false
        } else {
            getResetButton().alpha = 1f - slideOffset
            getResetButton().isEnabled = false
        }
    }
}