package com.sisyphe.mirror.view

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import android.widget.ImageView
import androidx.constraintlayout.widget.ConstraintLayout
import com.sisyphe.framework.appendAuthorName
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.utils.ProductActivityUtil
import com.sisyphe.gaea.entity.GoodsEntity
import com.sisyphe.mobile.databinding.LibMirrorLayoutStoreHeavyItemTwiceBinding
import com.sisyphe.toolkit.roundPx
import java.util.Locale

/**
 * 重磅单品两个 Item View
 */
class StoreHeavyItemTwiceView @JvmOverloads constructor(
    context: Context, var onBlock: ((Int, String) -> Unit)? = null, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs) {

    private val binding = LibMirrorLayoutStoreHeavyItemTwiceBinding.inflate(LayoutInflater.from(context), this)


    init {
        layoutParams = LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT).apply {
            setMargins(0, 20f.roundPx(), 0, 0)
        }
    }

    fun setData(arrayList: List<GoodsEntity>) {
        val goodsEntityAlpha = arrayList[0]

        val spuType1 = goodsEntityAlpha.spuType
        binding.libMirrorLayoutStoreHeavyItemTwiceCoverLeft.apply {
            setImageUrl(goodsEntityAlpha.appImgUrl, null, spuType1)
            isShowTopShadow(false)
            setScaleType(ImageView.ScaleType.FIT_XY)
        }
        binding.libMirrorLayoutStoreHeavyItemTwiceTitleLeft.text = String.format(Locale.CHINA, "%s", goodsEntityAlpha.appShowName)
        binding.libMirrorLayoutStoreHeavyItemTwicePriceLeft.text = String.format(Locale.CHINA, "%.2f", goodsEntityAlpha.standardPrice)
        val authorName1 = goodsEntityAlpha.authorAdapter.appendAuthorName()
        binding.libMirrorLayoutStoreHeavyItemTwiceAuthorLeft.text = String.format(Locale.CHINA, "%s", authorName1)

        // 活动标签
        ProductActivityUtil.setProductActivities(
            binding.libMirrorLayoutStoreHeavyItemTwiceProductActivityLeft,
            goodsEntityAlpha.goodsActivityDTOS
        )

        binding.libMirrorLayoutStoreHeavyItemTwiceCoverLeft.setRepeatClickListener { onBlock?.invoke(goodsEntityAlpha.spuType, goodsEntityAlpha.spuCode) }
        binding.libMirrorLayoutStoreHeavyItemTwiceContainerLeft.setRepeatClickListener { onBlock?.invoke(goodsEntityAlpha.spuType, goodsEntityAlpha.spuCode) }


        val goodsEntityBeta = arrayList[1]

        val spuType2 = goodsEntityBeta.spuType
        binding.libMirrorLayoutStoreHeavyItemTwiceCoverRight.apply {
            setImageUrl(goodsEntityBeta.appImgUrl, null, spuType2)
            isShowTopShadow(false)
            setScaleType(ImageView.ScaleType.FIT_XY)
        }

        binding.libMirrorLayoutStoreHeavyItemTwiceTitleRight.text = String.format(Locale.CHINA, "%s", goodsEntityBeta.appShowName)
        binding.libMirrorLayoutStoreHeavyItemTwicePriceRight.text = String.format(Locale.CHINA, "%.2f", goodsEntityBeta.standardPrice)
        val authorName2 = goodsEntityBeta.authorAdapter.appendAuthorName()
        binding.libMirrorLayoutStoreHeavyItemTwiceAuthorRight.text = String.format(Locale.CHINA, "%s", authorName2)

        // 活动标签
        ProductActivityUtil.setProductActivities(
            binding.libMirrorLayoutStoreHeavyItemTwiceProductActivityRight,
            goodsEntityBeta.goodsActivityDTOS
        )

        binding.libMirrorLayoutStoreHeavyItemTwiceCoverRight.setRepeatClickListener { onBlock?.invoke(goodsEntityBeta.spuType, goodsEntityBeta.spuCode) }
        binding.libMirrorLayoutStoreHeavyItemTwiceContainerRight.setRepeatClickListener { onBlock?.invoke(goodsEntityBeta.spuType, goodsEntityBeta.spuCode) }
    }

}