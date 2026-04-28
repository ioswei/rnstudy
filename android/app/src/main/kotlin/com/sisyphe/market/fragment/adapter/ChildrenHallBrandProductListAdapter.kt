package com.sisyphe.market.fragment.adapter

import android.content.Context
import android.os.Build
import android.text.Spannable
import android.text.style.DynamicDrawableSpan
import android.text.style.ImageSpan
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import androidx.core.text.buildSpannedString
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.RecyclerView.ViewHolder
import com.pocket.doraemon.bottomSafeAreaHeight
import com.sisyphe.framework.R
import com.sisyphe.framework.appendAuthorName
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.jumpGoodsDetails
import com.sisyphe.framework.utils.ProductActivityUtil
import com.sisyphe.gaea.entity.GoodsEntity
import com.sisyphe.mobile.databinding.LibMarketAdapterChildrenHallBrandProductListBinding
import com.sisyphe.toolkit.roundPx
import dagger.hilt.android.qualifiers.ActivityContext
import java.util.Locale
import javax.inject.Inject

class ChildrenHallBrandProductListAdapter @Inject constructor(@ActivityContext private val context: Context) : RecyclerView.Adapter<ViewHolder>() {

    private val arrayList = arrayListOf<GoodsEntity>()

    private var onItemClickListener: (GoodsEntity) -> Unit = {}

    fun setOnItemClickListener(onItemClickListener: (GoodsEntity) -> Unit) {
        this.onItemClickListener = onItemClickListener
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return Holder(LibMarketAdapterChildrenHallBrandProductListBinding.inflate(LayoutInflater.from(parent.context), parent, false))
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        if (holder is Holder) {
            val bean = arrayList[position]

            holder.binding.libMarketAdapterChildrenHallBrandProductListBookCover.apply {

                bean.spuSubjectTag?.let { setShowOperateTag(isShow = true, tagBean = it) }
                setShowPresale(bean.spuAdvanceSale > 0 && 0 != bean.spuPublishStatus)
                setImageUrl(url = bean.appImgUrl, localDrawableRes = null, spuType = bean.spuType, isChildrenHall = true)
                setScaleType(ImageView.ScaleType.CENTER_CROP)
            }
            holder.binding.libMarketAdapterChildrenHallBrandProductListTitle.text = bean.appShowName

            val authorName = bean.authorAdapter.appendAuthorName()
            val pressName = bean.pressName
            holder.binding.libMarketAdapterChildrenHallBrandProductListAuthor.text = buildSpannedString {
                append(authorName)
                if (authorName.isNotEmpty() && pressName.isNotEmpty()) {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                        append(" ", ImageSpan(context, R.drawable.lib_framework_ic_divide_gray_top_empty, DynamicDrawableSpan.ALIGN_CENTER), Spannable.SPAN_INCLUSIVE_EXCLUSIVE)
                    } else {
                        append(" ", ImageSpan(context, R.drawable.lib_framework_ic_divide_gray_bottom_empty, DynamicDrawableSpan.ALIGN_BOTTOM), Spannable.SPAN_INCLUSIVE_EXCLUSIVE)
                    }
                }
                append(pressName)
            }

            holder.binding.libMarketAdapterChildrenHallBrandProductListAuthor.visibility = if (authorName.isEmpty() && pressName.isEmpty()) {
                View.GONE
            } else {
                View.VISIBLE
            }

            ProductActivityUtil.setProductActivities(holder.binding.libMarketAdapterChildrenHallBrandProductListActivityInfo, bean.goodsActivityDTOS)

            val minPrice = bean.minSalePrice
            val maxPrice = bean.maxSalePrice
            if (minPrice < maxPrice) {
                holder.binding.libMarketAdapterChildrenHallBrandProductListMoney.text = String.format(Locale.CHINA, "%.2f-%.2f", minPrice, maxPrice)
            } else {
                holder.binding.libMarketAdapterChildrenHallBrandProductListMoney.text = String.format(Locale.CHINA, "%.2f", minPrice)
            }

            holder.binding.libMarketAdapterChildrenHallBrandProductListShoppingCartButton.setRepeatClickListener {
                onItemClickListener.invoke(bean)
            }

            holder.binding.root.setRepeatClickListener {
                jumpGoodsDetails(
                    spuCode = bean.spuCode,
                    isGift = 1 == bean.openSearch
                )
            }

            when (position) {
                arrayList.size - 1 -> {
                    with(holder.binding.root) {
                        layoutParams = (this.layoutParams as RecyclerView.LayoutParams).apply {
                            setMargins(16.roundPx(), 12.roundPx(), 16.roundPx(), 12.roundPx() + bottomSafeAreaHeight())
                        }
                    }
                }

                else -> {
                    with(holder.binding.root) {
                        layoutParams = (this.layoutParams as RecyclerView.LayoutParams).apply {
                            setMargins(16.roundPx(), 12.roundPx(), 16.roundPx(), 0)
                        }
                    }
                }
            }
        }
    }

    override fun getItemCount(): Int {
        return arrayList.size
    }

    fun insert(arrayList: ArrayList<GoodsEntity>) {
        this.arrayList.apply {
            clear()
            addAll(arrayList)
        }

        notifyDataSetChanged()
    }

    fun append(arrayList: ArrayList<GoodsEntity>) {
        this.arrayList.apply {
            addAll(arrayList)
        }

        notifyDataSetChanged()
    }

    inner class Holder(var binding: LibMarketAdapterChildrenHallBrandProductListBinding) : ViewHolder(binding.root)

}