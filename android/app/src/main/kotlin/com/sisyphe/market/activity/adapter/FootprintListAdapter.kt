package com.sisyphe.market.activity.adapter

import android.content.Context
import android.util.TypedValue
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.jumpGoodsDetails
import com.sisyphe.framework.utils.JumpSimilarityUtil
import com.sisyphe.framework.utils.ProductActivityUtil
import com.sisyphe.gaea.pojo.market.FootprintItmType
import com.sisyphe.gaea.pojo.market.FootprintListResponse
import com.sisyphe.mobile.databinding.LibMarketAdapterFootprintListBinding
import com.sisyphe.mobile.databinding.LibMarketAdapterFootprintListDateBinding
import com.sisyphe.mobile.databinding.LibMarketAdapterFootprintListFooterBinding
import com.sisyphe.toolkit.roundPx
import dagger.hilt.android.qualifiers.ActivityContext
import java.text.SimpleDateFormat
import java.util.Locale
import javax.inject.Inject

class FootprintListAdapter @Inject constructor(@ActivityContext private val context: Context) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    var sourceName: String = ""

    companion object {
        private const val ITEM_DATE = 0
        private const val ITEM_NORMAL = 1
        private const val ITEM_FOOTER = 2
    }

    private val arrayList = arrayListOf<FootprintListResponse>()
    private val sdf by lazy { SimpleDateFormat("yyyy-MM-dd", Locale.CHINA) }
    private val sdf1 by lazy { SimpleDateFormat("M月d日", Locale.CHINA) }

    override fun getItemViewType(position: Int): Int {
        return when (arrayList[position].footprintItmType) {
            FootprintItmType.ITEM_DATE -> {
                ITEM_DATE
            }

            FootprintItmType.ITEM_NORMAL -> {
                ITEM_NORMAL
            }

            FootprintItmType.ITEM_FOOTER -> {
                ITEM_FOOTER
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return when (viewType) {
            ITEM_DATE -> {
                DateHolder(LibMarketAdapterFootprintListDateBinding.inflate(LayoutInflater.from(parent.context), parent, false))
            }

            ITEM_NORMAL -> {
                Holder(LibMarketAdapterFootprintListBinding.inflate(LayoutInflater.from(parent.context), parent, false))
            }

            ITEM_FOOTER -> {
                FooterHolder(LibMarketAdapterFootprintListFooterBinding.inflate(LayoutInflater.from(parent.context), parent, false))
            }

            else -> {
                Holder(LibMarketAdapterFootprintListBinding.inflate(LayoutInflater.from(parent.context), parent, false))
            }
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val footprintListResponse = arrayList[position]
        when (holder) {
            is DateHolder -> {
                with(holder.binding.root) {
                    layoutParams = ConstraintLayout.LayoutParams(ConstraintLayout.LayoutParams.WRAP_CONTENT, ConstraintLayout.LayoutParams.WRAP_CONTENT).apply {
                        setMargins(16.roundPx(), 28.roundPx(), 16.roundPx(), 0)
                        leftToLeft = ConstraintLayout.LayoutParams.PARENT_ID
                        topToTop = ConstraintLayout.LayoutParams.PARENT_ID
                    }
                }

                val datetime = footprintListResponse.createTime
                val date = try {
                    sdf.parse(datetime)
                } catch (e: Exception) {
                    null
                }
                if (null != date) {
                    holder.binding.libMarketAdapterFootprintListDateDate.text = String.format("%s", sdf1.format(date))
                } else {
                    holder.binding.libMarketAdapterFootprintListDateDate.text = String.format("%s", datetime)
                }
            }

            is Holder -> {
                with(holder.binding.libMarketAdapterFootprintListMoney) {
                    if (1 == footprintListResponse.spuType || 4 == footprintListResponse.spuType) {
                        text = String.format("%.2f", footprintListResponse.salePrice)
                        setTextSize(TypedValue.COMPLEX_UNIT_DIP, 14F)
                    } else {
                        text = String.format("%.2f", footprintListResponse.minSalePrice, footprintListResponse.minSalePrice)
                        setTextSize(TypedValue.COMPLEX_UNIT_DIP, 14F)
                    }
                }

                with(holder.binding.libMarketAdapterFootprintListCover) {
                    setImageUrl(url = footprintListResponse.appImgUrl, spuType = footprintListResponse.spuType)
                    if (footprintListResponse.spuType == 1) {
                        setOnLongClickListener {
                            //跳转找相似
                            JumpSimilarityUtil.jumpPage2Animation(
                                context = context,
                                animationView = it,
                                sharedElement = it,
                                spuCode = footprintListResponse.spuCode,
                                appShowName = footprintListResponse.spuName,
                                imageUrl = footprintListResponse.appImgUrl
                            )
                            true
                        }
                    }

                    setRepeatClickListener {
                        jumpGoodsDetails(
                            spuCode = footprintListResponse.spuCode,
                            sourceFrom = sourceName,
                        )
                    }
                }

                holder.binding.libMarketAdapterFootprintListTitle.text = String.format("%s", footprintListResponse.spuName)
                ProductActivityUtil.setProductActivities(holder.binding.libMarketAdapterFootprintListActivity, footprintListResponse.goodsActivityDTOS)
            }

            is FooterHolder -> {

            }
        }
    }

    override fun getItemCount(): Int {
        return arrayList.size
    }

    override fun onAttachedToRecyclerView(recyclerView: RecyclerView) {
        super.onAttachedToRecyclerView(recyclerView)
        val layoutManager = recyclerView.layoutManager
        if (layoutManager is GridLayoutManager) {
            layoutManager.spanSizeLookup = object : GridLayoutManager.SpanSizeLookup() {
                override fun getSpanSize(position: Int): Int {
                    return try {
                        when (this@FootprintListAdapter.arrayList[position].footprintItmType) {
                            FootprintItmType.ITEM_NORMAL -> {
                                1
                            }

                            FootprintItmType.ITEM_DATE, FootprintItmType.ITEM_FOOTER -> {
                                3
                            }
                        }
                    } catch (e: Exception) {
                        3
                    }
                }
            }
        }
    }

    fun insert(arrayList: MutableList<FootprintListResponse>, clearOld: Boolean = false, isLastPage: Boolean = false) {
        arrayList.wrapDataList(clearOld, isLastPage).also {
            this@FootprintListAdapter.arrayList.apply {
                if (clearOld) {
                    clear()
                }
                addAll(it)
            }

            notifyDataSetChanged()
        }
    }

    /**
     * 重新包装数据
     */
    private fun MutableList<FootprintListResponse>.wrapDataList(clearOld: Boolean, isLastPage: Boolean): MutableList<FootprintListResponse> {
        arrayList.removeIf { it.footprintItmType == FootprintItmType.ITEM_FOOTER }
        if (clearOld) {
            this@FootprintListAdapter.arrayList.removeIf { FootprintItmType.ITEM_DATE == it.footprintItmType }
        }
        val arrayList = mutableListOf<FootprintListResponse>()
        val groupMap = this.groupBy { it.createTime.split(" ")[0] }
        groupMap.keys.forEach {
            if (!this@FootprintListAdapter.arrayList.any { footprintListResponse -> footprintListResponse.createTime == it }) {
                arrayList.add(FootprintListResponse(footprintItmType = FootprintItmType.ITEM_DATE, createTime = it))
            }
            arrayList.addAll(groupMap[it] ?: arrayListOf())
        }
        if (isLastPage) {
            arrayList.add(FootprintListResponse(footprintItmType = FootprintItmType.ITEM_FOOTER))
        }
        return arrayList
    }

    inner class Holder(val binding: LibMarketAdapterFootprintListBinding) : RecyclerView.ViewHolder(binding.root)
    inner class DateHolder(val binding: LibMarketAdapterFootprintListDateBinding) : RecyclerView.ViewHolder(binding.root)
    inner class FooterHolder(val binding: LibMarketAdapterFootprintListFooterBinding) : RecyclerView.ViewHolder(binding.root)

}