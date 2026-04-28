package com.sisyphe.market.activity.adapter

import android.graphics.Color
import android.text.Spannable
import android.text.style.ForegroundColorSpan
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.text.buildSpannedString
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.RecyclerView.ViewHolder
import com.alibaba.android.arouter.launcher.ARouter
import com.pocket.doraemon.bottomSafeAreaHeight
import com.sisyphe.framework.view.BookStackView
import com.sisyphe.gaea.entity.childrens.response.ChildrenHallBrandListResponse
import com.sisyphe.mobile.databinding.LibMarketAdapterChildrenHallBrandListBinding
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.pick
import com.sisyphe.toolkit.roundPx
import javax.inject.Inject

class ChildrenHallBrandListAdapter @Inject constructor() : RecyclerView.Adapter<ViewHolder>() {

    private val arrayList = arrayListOf<ChildrenHallBrandListResponse.ChildrenHallBrandListEntity>()

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return Holder(LibMarketAdapterChildrenHallBrandListBinding.inflate(LayoutInflater.from(parent.context), parent, false))
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        if (holder is Holder) {
            val bean = arrayList[position]
            holder.binding.libMarketAdapterChildrenHallBrandListTitle.text = String.format("%s", bean.title)

            val bookCoverList = bean.goodsInfos.pick { it.imgUrl }

            with(holder.binding.libMarketAdapterChildrenHallBrandListBookCover) {
                setSpacing(space = 8u)
                render(
                    bookList = bookCoverList.toMutableList(),
                    bookStackType = BookStackView.BookStackType.BOTTOM_BASE_PERSPECTIVE,
                    bookStackSize = BookStackView.BookStackSize.CUSTOM,
                    size = BookStackView.Size(55f, 65f)
                )
            }

            val bookNameList = bean.goodsInfos.pick { it.name }

            try {
                holder.binding.libMarketAdapterChildrenHallBrandListBookOne.text = buildSpannedString {
                    append("1. ", ForegroundColorSpan(Color.parseColor("#E04D0A")), Spannable.SPAN_INCLUSIVE_EXCLUSIVE)
                    append(bookNameList[0], ForegroundColorSpan(Color.parseColor("#333333")), Spannable.SPAN_INCLUSIVE_EXCLUSIVE)
                }
            } catch (ignore: Exception) {

            }

            try {
                holder.binding.libMarketAdapterChildrenHallBrandListBookTwo.text = buildSpannedString {
                    append("2.", ForegroundColorSpan(Color.parseColor("#F65906")), Spannable.SPAN_INCLUSIVE_EXCLUSIVE)
                    append(bookNameList[1], ForegroundColorSpan(Color.parseColor("#333333")), Spannable.SPAN_INCLUSIVE_EXCLUSIVE)
                }
            } catch (ignore: Exception) {
            }

            try {
                holder.binding.libMarketAdapterChildrenHallBrandListBookThree.text = buildSpannedString {
                    append("3.", ForegroundColorSpan(Color.parseColor("#F68558")), Spannable.SPAN_INCLUSIVE_EXCLUSIVE)
                    append(bookNameList[2], ForegroundColorSpan(Color.parseColor("#333333")), Spannable.SPAN_INCLUSIVE_EXCLUSIVE)
                }
            } catch (ignore: Exception) {
            }

            holder.binding.root.setOnClickListener {
                ARouter.getInstance()
                    .build(Router.ActivityScope.childrenHallBrandProductListActivity)
                    .withSerializable(CommonConstant.BundleKey.CATEGORY_TYPE, bean.rankTypeEnum)
                    .withString(CommonConstant.BundleKey.TITLE, bean.title)
                    .withParcelableArrayList(CommonConstant.BundleKey.CATEGORY_INFO, arrayList)
                    .navigation()
            }

            when (position) {
                0 -> {
                    with(holder.binding.root) {
                        layoutParams = (this.layoutParams as RecyclerView.LayoutParams).apply {
                            setMargins(16.roundPx(), 12.roundPx(), 16.roundPx(), 0)
                        }
                    }
                }

                arrayList.size - 1 -> {
                    with(holder.binding.root) {
                        layoutParams = (this.layoutParams as RecyclerView.LayoutParams).apply {
                            setMargins(16.roundPx(), 8.roundPx(), 16.roundPx(), 8.roundPx() + bottomSafeAreaHeight())
                        }
                    }
                }

                else -> {
                    with(holder.binding.root) {
                        layoutParams = (this.layoutParams as RecyclerView.LayoutParams).apply {
                            setMargins(16.roundPx(), 8.roundPx(), 16.roundPx(), 0)
                        }
                    }
                }
            }
        }
    }

    override fun getItemCount(): Int {
        return arrayList.size
    }

    fun insert(arrayList: ArrayList<ChildrenHallBrandListResponse.ChildrenHallBrandListEntity>) {
        this.arrayList.apply {
            clear()
            addAll(arrayList)
        }
        notifyDataSetChanged()
    }

    inner class Holder(val binding: LibMarketAdapterChildrenHallBrandListBinding) : ViewHolder(binding.root)
}