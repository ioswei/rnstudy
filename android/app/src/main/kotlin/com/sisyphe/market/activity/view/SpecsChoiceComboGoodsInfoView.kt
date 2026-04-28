package com.sisyphe.market.activity.view

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import androidx.constraintlayout.widget.ConstraintLayout
import com.alibaba.android.arouter.launcher.ARouter
import com.sisyphe.framework.bean.PreviewEntity
import com.sisyphe.gaea.entity.ProductGroupResponse
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibMarketViewSpecsChoiceComboGoodsInfoBinding
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import dagger.hilt.android.AndroidEntryPoint
import kotlin.math.abs

/**
 * 选规格弹窗-顶部组合展示信息
 */
@AndroidEntryPoint
class SpecsChoiceComboGoodsInfoView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs) {

    private var binding = LibMarketViewSpecsChoiceComboGoodsInfoBinding.inflate(LayoutInflater.from(context), this, true)

    init {
        layoutParams = LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT)
    }

    /**
     * 设置数据
     * @param productGroupEntity 组合商品对象
     */
    fun setData(productGroupEntity: ProductGroupResponse.ProductGroupEntity) {
        /* 封面图 */
        binding.libMarketViewSpecsChoiceComboGoodsInfoCover.apply {
            val url = productGroupEntity.imgUrl
            setImageUrl(url, R.mipmap.lib_framework_pld_book_corner, 1)

            setShowPresale(productGroupEntity.presaleStatus == 1)

            setOnClickListener {
                ARouter.getInstance().build(Router.ActivityScope.previewActivity)
                    .withParcelableArrayList(CommonConstant.BundleKey.IMG_LIST, arrayListOf(PreviewEntity(url = url, tag = "")))
                    .withString(CommonConstant.BundleKey.MEDIA_URL, url)
                    .navigation()
            }
        }

        binding.libMarketViewSpecsChoiceComboGoodsInfoCount.apply {
            text = String.format("共%d件", productGroupEntity.comboAmount)
        }

        binding.libMarketViewSpecsChoiceComboGoodsInfoTitle.apply {
            text = productGroupEntity.comboName
        }

        /* 售价 */
        binding.libMarketViewSpecsChoiceComboGoodsInfoMoney.apply {
            text = String.format("%.2f", productGroupEntity.comboPrice)
        }

        /* 折扣 */
        binding.libMarketViewSpecsChoiceComboGoodsInfoDiscount.apply {
            text = String.format("立减 %.2f", abs(productGroupEntity.discountAmount))
            visibility = if (abs(productGroupEntity.discountAmount) > 0) {
                View.VISIBLE
            } else {
                View.GONE
            }
        }
        setSelectProperty("已选：${productGroupEntity.comboName}")
    }

    /**
     * 设置选中规格提示
     */
    fun setSelectProperty(content: String) {
        binding.libMarketViewSpecsChoiceComboGoodsInfoTip.apply {
            visibility = if (content.isEmpty()) View.GONE else View.VISIBLE
            text = content
        }
    }

}