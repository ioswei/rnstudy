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
import com.sisyphe.mobile.databinding.LibMirrorLayoutStoreHeavyItemSingleBinding
import com.sisyphe.toolkit.roundPx
import java.util.Locale

/**
 * 重磅单品单个 Item View
 */
class StoreHeavyItemSingleView @JvmOverloads constructor(
    context: Context, var onBlock: ((Int, String) -> Unit)? = null, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs) {

    private val binding = LibMirrorLayoutStoreHeavyItemSingleBinding.inflate(LayoutInflater.from(context), this)

    init {
        layoutParams = LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT).apply {
            setMargins(0, 20f.roundPx(), 0, 0)
        }
    }

    fun setData(arrayList: List<GoodsEntity>) {
        val goodsEntity = arrayList[0]

        val spuType = goodsEntity.spuType
        binding.libMirrorLayoutStoreHeavyItemSingleCover.apply {
            setImageUrl(goodsEntity.appImgUrl, null, spuType)
            isShowTopShadow(false)
            setScaleType(ImageView.ScaleType.FIT_XY)
        }

        binding.libMirrorLayoutStoreHeavyItemSingleTitle.text = String.format(Locale.CHINA, "%s", goodsEntity.appShowName)
        binding.libMirrorLayoutStoreHeavyItemSinglePress.text = String.format(Locale.CHINA, "%s", goodsEntity.pressInfo.pressName)
        binding.libMirrorLayoutStoreHeavyItemSinglePrice.text = String.format(Locale.CHINA, "%.2f", goodsEntity.standardPrice)
        val authorName = goodsEntity.authorAdapter.appendAuthorName()
        val authorVal = authorName.trim()
        binding.libMirrorLayoutStoreHeavyItemSingleAuthor.text = String.format(Locale.CHINA, "%s", authorVal)

        // 活动标签
        ProductActivityUtil.setProductActivities(
            binding.libMirrorLayoutStoreHeavyItemSingleProductActivity,
            goodsEntity.goodsActivityDTOS
        )

        this.binding.root.setRepeatClickListener {
            onBlock?.invoke(goodsEntity.spuType, goodsEntity.spuCode)
        }
    }

}