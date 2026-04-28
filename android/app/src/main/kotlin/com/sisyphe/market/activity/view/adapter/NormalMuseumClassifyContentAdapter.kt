package com.sisyphe.market.activity.view.adapter

import android.annotation.SuppressLint
import android.graphics.Color
import android.graphics.Typeface
import android.text.Spannable
import android.text.Spanned
import android.text.style.ForegroundColorSpan
import android.text.style.StyleSpan
import android.view.LayoutInflater
import android.view.ViewGroup
import android.view.ViewTreeObserver
import androidx.core.text.buildSpannedString
import androidx.recyclerview.widget.RecyclerView
import com.pocket.doraemon.screenWidth
import com.sisyphe.framework.GoodsShowUtils
import com.sisyphe.framework.utils.ProductActivityUtil
import com.sisyphe.gaea.entity.GoodsEntity
import com.sisyphe.mobile.databinding.LibMarketAdapterNormalMuseumClassifyContentBinding
import com.sisyphe.toolkit.computeTextLen
import com.sisyphe.toolkit.roundPx

class NormalMuseumClassifyContentAdapter: RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private val items = mutableListOf<GoodsEntity>()

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return MyViewHolder(LibMarketAdapterNormalMuseumClassifyContentBinding.inflate(LayoutInflater.from(parent.context), parent, false))
    }

    override fun getItemCount(): Int {
        return items.size
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val item = items[position]
        if (holder is MyViewHolder) {
            var activityViewWidth: Float
            holder.binding.libMarketAdapterNormalMuseumClassifyBookActivity.apply {
                val mLayoutParams = layoutParams
                val activityContentWidth = ProductActivityUtil.getProductActivityWidth(this, item.goodsActivityDTOS)
                if (activityContentWidth > ((screenWidth - 52f.roundPx()) / 2)) {
                    mLayoutParams.width = ((screenWidth - 52f.roundPx()) / 2)
                } else {
                    mLayoutParams.width = activityContentWidth.toInt()
                }
                activityViewWidth = mLayoutParams.width.toFloat()
                layoutParams = mLayoutParams
                ProductActivityUtil.setProductActivities(
                    this,
                    item.goodsActivityDTOS
                )
            }
            holder.binding.libMarketAdapterNormalMuseumClassifyBookTitle.apply {
                viewTreeObserver.addOnGlobalLayoutListener(object : ViewTreeObserver.OnGlobalLayoutListener {
                    override fun onGlobalLayout() {
                        viewTreeObserver.removeOnGlobalLayoutListener(this)
                        refreshActivityView(holder, item, activityViewWidth)
                    }
                })
                text = GoodsShowUtils.getTitleText(item)
            }
            holder.binding.libMarketAdapterNormalMuseumClassifyBookPrice.apply {
                viewTreeObserver.addOnGlobalLayoutListener(object : ViewTreeObserver.OnGlobalLayoutListener {
                    override fun onGlobalLayout() {
                        viewTreeObserver.removeOnGlobalLayoutListener(this)
                        refreshActivityView(holder, item, activityViewWidth)
                    }
                })
                text = GoodsShowUtils.getPriceText(item)
            }
            holder.binding.libMarketAdapterNormalMuseumClassifyBookAuthor.apply {
                text = GoodsShowUtils.getAuthorText(item)
                visibility = GoodsShowUtils.getAuthorVisible(item)
            }
            holder.binding.libMarketAdapterNormalMuseumClassifyBookPress.apply {
                text = GoodsShowUtils.getPressText(item)
                visibility = GoodsShowUtils.getPressVisible(item)
            }
            holder.binding.libMarketAdapterNormalMuseumClassifyBookIntroduction.apply {
                text = buildSpannedString {
                    append("内容简介：", StyleSpan(Typeface.BOLD), Spannable.SPAN_EXCLUSIVE_EXCLUSIVE)
                    setSpan(ForegroundColorSpan(Color.BLACK), 0, 5, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
                    append(item.adaptedRecommend?.contentDesc)
                }
            }
        }
    }

    inner class MyViewHolder(val binding: LibMarketAdapterNormalMuseumClassifyContentBinding): RecyclerView.ViewHolder(binding.root)

    @SuppressLint("NotifyDataSetChanged")
    fun setData(data: MutableList<GoodsEntity>) {
        items.apply {
            clear()
            addAll(data)
        }
        notifyDataSetChanged()
    }

    private fun refreshActivityView(holder: MyViewHolder, item: GoodsEntity, activityViewWidth: Float) {
        holder.binding.libMarketAdapterNormalMuseumClassifyBookTitle.apply {
            if (lineCount > 1) {
                val contentStrAll = GoodsShowUtils.getTitleText(item) ?: ""
                var contentStr = contentStrAll
                val allWidth = width + screenWidth - 52f.roundPx() - activityViewWidth
                if (computeTextLen(contentStrAll) > allWidth) {
                    for (i in contentStrAll.indices) {
                        /* 文字长度+间距 > 总长度 */
                        if (computeTextLen(contentStrAll.substring(0, i) + "...") + 4f.roundPx() >= allWidth) {
                            contentStr = contentStrAll.substring(0, i - 1) + "..."
                            break
                        }
                    }
                }
                text = contentStr
            } else {
                holder.binding.libMarketAdapterNormalMuseumClassifyBookAuthor.apply {
                    val contentStrAll = GoodsShowUtils.getAuthorText(item)
                    var contentStr = contentStrAll
                    val allWidth = screenWidth - 52f.roundPx() - activityViewWidth
                    if (computeTextLen(contentStrAll) > allWidth) {
                        for (i in contentStrAll.indices) {
                            /* 文字长度+间距 > 总长度 */
                            if (computeTextLen(contentStrAll.substring(0, i) + "...") + 4f.roundPx() >= allWidth) {
                                contentStr = contentStrAll.substring(0, i - 1) + "..."
                                break
                            }
                        }
                    }
                    text = contentStr
                }
            }
        }
    }

}