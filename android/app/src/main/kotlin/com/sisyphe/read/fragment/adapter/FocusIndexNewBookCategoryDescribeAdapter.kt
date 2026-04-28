package com.sisyphe.read.fragment.adapter

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.text.buildSpannedString
import androidx.recyclerview.widget.RecyclerView
import com.google.android.flexbox.FlexDirection
import com.google.android.flexbox.FlexWrap
import com.google.android.flexbox.FlexboxLayoutManager
import com.sisyphe.framework.appendAuthorNameTwo
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.jumpGoodsDetails
import com.sisyphe.gaea.entity.GoodsEntity
import com.sisyphe.mobile.databinding.LibReadAdapterNewBookCategoryDescribeBinding

class FocusIndexNewBookCategoryDescribeAdapter : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private val items = mutableListOf<GoodsEntity>()

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return MyViewHolder(LibReadAdapterNewBookCategoryDescribeBinding.inflate(LayoutInflater.from(parent.context), parent, false))
    }

    override fun getItemCount(): Int {
        return items.size
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val item = items[position]
        if (holder is MyViewHolder) {
            val mLabelAdapter = FocusIndexNewBookCategoryLabelAdapter()
            holder.binding.libReadViewNewBookCategoryItemLabel.apply {
                layoutManager = FlexboxLayoutManager(context).apply {
                    flexDirection = FlexDirection.ROW;//主轴为水平方向，起点在左端。
                    flexWrap = FlexWrap.WRAP;//按正常方向换行
                    maxLine = 2
                }
                adapter = mLabelAdapter
            }
            holder.binding.libReadViewNewBookCategoryItemInfoView.setRepeatClickListener {
                jumpGoodsDetails(
                    spuCode = item.spuCode,
                    sourceFrom = "APP首页"
                )
            }
            holder.binding.libReadViewNewBookCategoryItemTitle.apply {
                text = item.appShowName
            }
            holder.binding.libReadViewNewBookCategoryItemAuthor.apply {
                text = buildSpannedString {
                    append(item.authorAdapter.appendAuthorNameTwo())
                    append(" | ")
                    append(item.pressName)
                }
            }
            val labelData = conformityTagData(item)
            mLabelAdapter.setData(labelData)
            holder.binding.libReadViewNewBookCategoryItemLabelNum.apply {
                text = String.format("等${labelData.size}项")
                visibility = View.GONE
            }
            holder.binding.libReadViewNewBookCategoryItemInfoView.setRepeatClickListener {
                jumpGoodsDetails(spuCode = item.spuCode)
            }
        }
    }

    inner class MyViewHolder(val binding: LibReadAdapterNewBookCategoryDescribeBinding) : RecyclerView.ViewHolder(binding.root)

    @SuppressLint("NotifyDataSetChanged")
    fun setData(data: MutableList<GoodsEntity>) {
        items.apply {
            clear()
            addAll(data)
        }
        notifyDataSetChanged()
    }

    @SuppressLint("NotifyDataSetChanged")
    fun addData(data: MutableList<GoodsEntity>) {
        val startPosition = items.size
        items.apply {
            addAll(data)
        }
        notifyItemRangeChanged(startPosition, data.size)
    }

    /**
     * 整合标签数据
     */
    private fun conformityTagData(goodsEntity: GoodsEntity): MutableList<FocusIndexNewBookCategoryLabelAdapter.GoodsLabel> {
        val labelData = mutableListOf<FocusIndexNewBookCategoryLabelAdapter.GoodsLabel>()
        // 出版品牌
//        if (!goodsEntity.publishCompany.isNullOrEmpty()) {
//            labelData.add(FocusIndexNewBookCategoryLabelAdapter.GoodsLabel(
//                labelType = 4,
//                labelContent = goodsEntity.publishCompany ?: ""
//            ))
//        }
        // 前台类目
        if (!goodsEntity.firstFrontCategoryName.isNullOrEmpty()) {
            labelData.add(
                FocusIndexNewBookCategoryLabelAdapter.GoodsLabel(
                    labelType = 1,
                    labelContent = goodsEntity.firstFrontCategoryName ?: ""
                )
            )
        }
        if (!goodsEntity.secondFrontCategoryName.isNullOrEmpty()) {
            labelData.add(
                FocusIndexNewBookCategoryLabelAdapter.GoodsLabel(
                    labelType = 1,
                    labelContent = goodsEntity.secondFrontCategoryName ?: ""
                )
            )
        }
        if (!goodsEntity.thirdFrontCategoryName.isNullOrEmpty()) {
            labelData.add(
                FocusIndexNewBookCategoryLabelAdapter.GoodsLabel(
                    labelType = 1,
                    labelContent = goodsEntity.thirdFrontCategoryName ?: ""
                )
            )
        }
        // 主题标签
        goodsEntity.subjectTagNameList.forEach { tagName ->
            labelData.add(
                FocusIndexNewBookCategoryLabelAdapter.GoodsLabel(
                    labelType = 2,
                    labelContent = tagName
                )
            )
        }
        return labelData
    }

    fun getPositionItemData(position: Int): GoodsEntity? {
        return if (itemCount > 0) {
            if (position >= itemCount) {
                items.getOrNull(position % itemCount - 1)
            } else if (position < 0) {
                items.getOrNull(itemCount - 1)
            } else {
                items.getOrNull(position)
            }
        } else null
    }
}