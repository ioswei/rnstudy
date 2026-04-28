package com.sisyphe.mirror.view.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.recyclerview.widget.RecyclerView
import com.pocket.doraemon.screenWidth
import com.sisyphe.framework.R
import com.sisyphe.framework.appendAuthorName
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.image.loadSrcImage
import com.sisyphe.framework.utils.ProductActivityUtil
import com.sisyphe.gaea.entity.GoodsEntity
import com.sisyphe.mobile.databinding.LibMirrorAdapterStoreHeavyItemMultipleBinding
import com.sisyphe.toolkit.multi
import com.sisyphe.toolkit.roundPx
import java.util.Locale
import kotlin.math.roundToInt

class StoreHeavyItemMultipleAdapter(val context: Context, var onBlock: ((Int, String) -> Unit)? = null) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private val arrayList = mutableListOf<GoodsEntity>()

    private val itemWidth by lazy { multi(0.4, screenWidth.toDouble()).roundToInt() }


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return Holder(LibMirrorAdapterStoreHeavyItemMultipleBinding.inflate(LayoutInflater.from(parent.context), parent, false))
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val bean = arrayList[position]
        if (holder is Holder) {
            holder.binding.apply {
                root.layoutParams = ConstraintLayout.LayoutParams(itemWidth, ConstraintLayout.LayoutParams.WRAP_CONTENT).apply {
                    if (0 == position) {
                        setMargins(6f.roundPx(), 0, 0, 0)
                    } else if ((itemCount - 1) == position) {
                        setMargins(0, 0, 16f.roundPx(), 0)
                    }
                }

                val drawableResource = if (bean.spuType == 1) {
                    R.mipmap.lib_framework_pld_book_corner
                } else {
                    R.mipmap.lib_framework_pld_product_corner
                }

                libMirrorLayoutStoreHeavyItemMultipleCover.loadSrcImage(
                    url = bean.appImgUrl,
                    placeResource = drawableResource,
                    errorResource = drawableResource,
                    radius = 4
                )

                libMirrorLayoutStoreHeavyItemMultipleTitle.text = String.format(Locale.CHINA, "%s", bean.appShowName)
                libMirrorLayoutStoreHeavyItemMultiplePrice.text = String.format(Locale.CHINA, "%.2f", bean.standardPrice)
                val authorName = bean.authorAdapter.appendAuthorName()
                libMirrorLayoutStoreHeavyItemMultipleAuthor.text = String.format(Locale.CHINA, "%s", authorName)

                // 活动标签
                ProductActivityUtil.setProductActivities(
                    libMirrorLayoutStoreHeavyItemMultipleProductActivity,
                    bean.goodsActivityDTOS
                )
                if (bean.goodsActivityDTOS.isEmpty()) {
                    libMirrorLayoutStoreHeavyItemMultipleProductActivity.apply {
                        layoutParams.height = 18f.roundPx()
                        visibility = View.INVISIBLE
                    }
                }
            }
            holder.itemView.setRepeatClickListener {
                onBlock?.invoke(bean.spuType, bean.spuCode)
            }
        }
    }

    override fun getItemCount(): Int {
        return arrayList.size
    }

    fun setData(arrayList: List<GoodsEntity>) {
        this.arrayList.apply {
            clear()
            addAll(arrayList)
        }

        notifyItemRangeChanged(0, this.arrayList.size)
    }

    inner class Holder(val binding: LibMirrorAdapterStoreHeavyItemMultipleBinding) : RecyclerView.ViewHolder(binding.root)
}