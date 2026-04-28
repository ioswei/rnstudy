package com.sisyphe.market.activity.view

import android.content.Context
import android.graphics.Paint
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import androidx.constraintlayout.widget.ConstraintLayout
import com.alibaba.android.arouter.launcher.ARouter
import com.sisyphe.framework.appendAuthorName
import com.sisyphe.framework.bean.PreviewEntity
import com.sisyphe.gaea.entity.GoodsEntity
import com.sisyphe.gaea.entity.ProductGroupResponse
import com.sisyphe.gaea.entity.SkuEntity
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibMarketViewSpecsChoiceGoodsInfoBinding
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.roundPx
import dagger.hilt.android.AndroidEntryPoint

/**
 * 选规格弹窗-顶部sku展示信息
 */
@AndroidEntryPoint
class SpecsChoiceGoodsInfoView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs) {

    private var binding = LibMarketViewSpecsChoiceGoodsInfoBinding.inflate(LayoutInflater.from(context), this, true)
    private var mSkuEntity: SkuEntity? = null
    private var mGoodsEntity: GoodsEntity? = null
    private var tipStr: String = ""
    private var comboArrayList: ArrayList<ProductGroupResponse.ProductGroupEntity>? = null

    init {
        layoutParams = LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT)
    }

    /**
     * 设置数据
     * @param skuEntity sku对象
     */
    fun setData(skuEntity: SkuEntity, goodsEntity: GoodsEntity?) {
        this.mSkuEntity = skuEntity
        this.mGoodsEntity = goodsEntity
        when (skuEntity.spuType) {
            1, 4 -> {
                /*图书*/
                val authorSb = skuEntity.authorAdapter.appendAuthorName()
                binding.libMarketViewSpecsChoiceGoodsInfoAuthor.apply {
                    text = String.format("%s", authorSb.trim())
                    visibility = if (authorSb.isNotEmpty()) {
                        View.VISIBLE
                    } else {
                        View.GONE
                    }
                }
                binding.libMarketViewSpecsChoiceGoodsInfoPublisher.apply {
                    text = skuEntity.pressInfo.pressName
                    visibility = if (skuEntity.pressInfo.pressName.isNotEmpty()) {
                        View.VISIBLE
                    } else {
                        View.GONE
                    }
                }
            }
            3 -> {
                /*文创*/
                binding.libMarketViewSpecsChoiceGoodsInfoAuthor.apply {
                    visibility = GONE
                }
                binding.libMarketViewSpecsChoiceGoodsInfoPublisher.apply {
                    visibility = GONE
                }
            }
        }
        /* 封面图 */
        binding.libMarketViewSpecsChoiceGoodsInfoCover.apply {
            val url = skuEntity.imgUrl
            setImageUrl(url, R.mipmap.lib_framework_pld_book_corner, skuEntity.spuType)
            if (skuEntity.spuType == 3) {
                setBookWidth(100f.roundPx().toFloat())
            } else {
                setBookWidth(90f.roundPx().toFloat())
            }
            setShowStyleTwo(skuEntity.spuType)

            setShowPresale(skuEntity.advanceSale == 1)

            setOnClickListener {
                ARouter.getInstance().build(Router.ActivityScope.previewActivity)
                    .withParcelableArrayList(CommonConstant.BundleKey.IMG_LIST, arrayListOf(PreviewEntity(url = url, tag = "")))
                    .withString(CommonConstant.BundleKey.MEDIA_URL, url)
                    .navigation()
            }
        }

        binding.libMarketViewSpecsChoiceGoodsInfoTitle.apply {
            text = goodsEntity?.appShowName ?: skuEntity.skuName
        }

        val salePrice = skuEntity.salePrice
        val originPrice = skuEntity.standardPrice
        /* 划线价 */
        binding.libMarketViewSpecsChoiceGoodsInfoOriginMoney.apply {
            paint?.flags = Paint.STRIKE_THRU_TEXT_FLAG
            text = String.format("￥%.2f", originPrice)
            visibility = if (salePrice != originPrice) {
                View.VISIBLE
            } else {
                View.GONE
            }
        }
        /* 售价 */
        binding.libMarketViewSpecsChoiceGoodsInfoMoney.apply {
            text = String.format("%.2f", salePrice)
        }
        if (mGoodsEntity?.skuPrimaryProperty.isNullOrEmpty()) {
            setSelectProperty("已选：${mGoodsEntity?.appShowName ?: ""}")
        }
    }

    /**
     * 设置选中规格提示
     */
    fun setSelectProperty(content: String) {
        this.tipStr = content
        binding.libMarketViewSpecsChoiceGoodsInfoTip.apply {
            visibility = if (mGoodsEntity?.skuPrimaryProperty.isNullOrEmpty() && comboArrayList.isNullOrEmpty()) {
                View.GONE
            } else {
                if (content.isEmpty()) View.GONE else View.VISIBLE
            }
            text = content
        }
    }

    /**
     * 设置组合数据
     */
    fun setComboGoodsInfo(arrayList: ArrayList<ProductGroupResponse.ProductGroupEntity>) {
        this.comboArrayList = arrayList
        setSelectProperty(tipStr)
    }

}