package com.sisyphe.mirror.view.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.ImageView
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.recyclerview.widget.RecyclerView
import com.pocket.doraemon.screenWidth
import com.sisyphe.framework.appendAuthorName
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.utils.ProductActivityUtil
import com.sisyphe.gaea.entity.GoodsEntity
import com.sisyphe.mobile.databinding.LibMirrorAdapterTravelHeavyItemMultipleBinding
import com.sisyphe.toolkit.multi
import com.sisyphe.toolkit.roundPx
import java.util.Locale
import kotlin.math.roundToInt

class TravelHeavyItemMultipleAdapter(val context: Context, var onBlock: ((Int, String) -> Unit)? = null) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private val arrayList = mutableListOf<GoodsEntity>()

    private val itemWidth by lazy {
        if (arrayList.size > 1) {
            multi(0.72, screenWidth.toDouble()).roundToInt()
        } else {
            multi(1.0, screenWidth.toDouble()).roundToInt() - 16f.roundPx()
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return Holder(LibMirrorAdapterTravelHeavyItemMultipleBinding.inflate(LayoutInflater.from(parent.context), parent, false))
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val bean = arrayList[position]
        val spuType = bean.spuType
        if (holder is Holder) {
            holder.binding.apply {
                root.layoutParams = ConstraintLayout.LayoutParams(itemWidth, ConstraintLayout.LayoutParams.WRAP_CONTENT)
                libMirrorLayoutStoreHeavyItemMultipleCover.apply {
                    setImageUrl(bean.appImgUrl, null, spuType)
                    isShowTopShadow(false)
                    setScaleType(ImageView.ScaleType.FIT_XY)
                }
                libMirrorLayoutStoreHeavyItemMultipleTitle.text = String.format(Locale.CHINA, "%s", bean.appShowName)
                libMirrorLayoutStoreHeavyItemMultiplePrice.text = String.format(Locale.CHINA, "%.2f", bean.standardPrice)
                val authorName = bean.authorAdapter.appendAuthorName()
                libMirrorLayoutStoreHeavyItemMultipleAuthor.text = String.format(Locale.CHINA, "%s", authorName)
                ProductActivityUtil.setProductActivities(libMirrorLayoutStoreHeavyItemProductActivity, bean.goodsActivityDTOS)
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

    inner class Holder(val binding: LibMirrorAdapterTravelHeavyItemMultipleBinding) : RecyclerView.ViewHolder(binding.root)
}