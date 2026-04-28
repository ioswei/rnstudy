package com.sisyphe.read.adapter

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.FrameLayout.LayoutParams
import android.widget.ImageView
import androidx.recyclerview.widget.RecyclerView
import com.sisyphe.framework.R
import com.sisyphe.framework.image.loadSrcImage
import com.sisyphe.framework.jumpGoodsDetails
import com.sisyphe.gaea.entity.GoodsEntity
import com.sisyphe.mobile.databinding.LibReadActivityFocusNewBookSlideOutAdapterItemBinding
import com.sisyphe.read.view.NewBookTabView
import com.sisyphe.toolkit.roundPx
import javax.inject.Inject

/**
 * 新书速递适配器
 * @param pageTabPositionVal 1:图书新品,2:少儿新品,3:文创新品
 */
class NewBookSlideOutAdapter @Inject constructor(val pageTabPositionVal: Int) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    var sourceName: String = "新品速递"

    private val mItems = mutableListOf<GoodsEntity>()

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return ViewHolder(LibReadActivityFocusNewBookSlideOutAdapterItemBinding.inflate(LayoutInflater.from(parent.context), parent, false))
    }

    override fun getItemCount(): Int {
        return mItems.size
    }

    @SuppressLint("SetTextI18n")
    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        if (position >= mItems.size) {
            return
        }

        if (holder is ViewHolder) {
            val tvProductName =
                holder.binding.libReadActivityFocusNewBookSlideOutAdapterItemProductName
            val ivProductCover =
                holder.binding.libReadActivityFocusNewBookSlideOutAdapterItemProductCover
            val mCoverShadow = holder.binding.libReadActivityFocusNewBookSlideOutAdapterItemProductCoverShadow

            mCoverShadow.apply {
                when (pageTabPositionVal) {
                    NewBookTabView.NewBookTab.NEWBOOK_CULTURAL.position -> {
                        setCornerRadius(4.roundPx())
                    }

                    NewBookTabView.NewBookTab.NEWBOOK_CHILD.position -> {
                        setCornerRadius(8.roundPx())
                    }

                    else -> {
                        setCornerRadius(2.roundPx())
                    }
                }
            }
            ivProductCover.apply {
                val params = (layoutParams as LayoutParams)
                when (pageTabPositionVal) {
                    NewBookTabView.NewBookTab.NEWBOOK_CULTURAL.position -> {
                        params.width = 110.roundPx()
                        params.height = 110.roundPx()

                        this.scaleType = ImageView.ScaleType.CENTER_CROP
                    }

                    NewBookTabView.NewBookTab.NEWBOOK_CHILD.position -> {
                        params.width = 100.roundPx()
                        params.height = 118.roundPx()

                        this.scaleType = ImageView.ScaleType.CENTER_CROP
                    }

                    else -> {
                        params.width = 96.roundPx()
                        params.height = 144.roundPx()

                        this.scaleType = ImageView.ScaleType.FIT_CENTER
                    }
                }
            }

            val item = mItems[position]

            val productName = item.appShowName
            tvProductName.text = productName
            val imageUrl = item.appImgUrl
            val spuType = item.spuType

            //设置图片
            val tag = if (ivProductCover.tag == null) "" else (ivProductCover.tag as String)
            if (tag != imageUrl) {
                ivProductCover.tag = imageUrl

                val coverImageDrawable = if (spuType == 1) {
                    R.mipmap.lib_framework_pld_book_corner
                } else {
                    R.mipmap.lib_framework_ic_book_default_two
                }

                ivProductCover.loadSrcImage(
                    url = imageUrl,
                    placeResource = coverImageDrawable,
                    errorResource = coverImageDrawable,
                )

                if (spuType == 3) {
                    ivProductCover.scaleType = ImageView.ScaleType.CENTER_CROP
                } else {
                    ivProductCover.loadSrcImage(
                        url = imageUrl,
                        onResourceReady = { view, bitmap ->
                            if (bitmap.width >= bitmap.height) {
                                view.scaleType = ImageView.ScaleType.FIT_CENTER
                            } else {
                                view.scaleType = ImageView.ScaleType.CENTER_CROP
                            }
                        }
                    )
                }

            }

            jumpPage(holder = holder, item = item)
        }
    }

    override fun getItemViewType(position: Int): Int {
        return position
    }

    private fun jumpPage(holder: ViewHolder, item: GoodsEntity) {
        val spuCode = item.spuCode
        holder.binding.libReadActivityFocusNewBookSlideOutAdapterItemProductContainer.setOnClickListener {
            jumpGoodsDetails(
                spuCode = spuCode,
                sourceFrom = sourceName,
                isGift = 1 == item.openSearch
            )
        }
    }

    /**
     * 初始数据（会清楚列表数据，重新加入新的数据）
     */
    fun setData(items: MutableList<GoodsEntity>?) {
        if (items != null) {
            mItems.clear()
            mItems.addAll(items)
            notifyDataSetChanged()
        }
    }

    fun addData(list: MutableList<GoodsEntity>) {
        mItems.addAll(list)
        notifyDataSetChanged()
    }

    fun getItem(position: Int): GoodsEntity {
        return mItems[position]
    }

    inner class ViewHolder(val binding: LibReadActivityFocusNewBookSlideOutAdapterItemBinding) :
        RecyclerView.ViewHolder(binding.root)
}