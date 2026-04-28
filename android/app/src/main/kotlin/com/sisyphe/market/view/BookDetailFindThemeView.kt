package com.sisyphe.market.view

import android.content.Context
import android.graphics.Rect
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.sisyphe.gaea.pojo.market.response.ListTopicBySpuResponse
import com.sisyphe.mobile.databinding.LibMarketViewBookDetailFindThemeBinding
import com.sisyphe.market.view.adapter.BookDetailFindThemeAdapter
import com.sisyphe.toolkit.roundPx

/**
 * 图书详情-发现-主题
 */
class BookDetailFindThemeView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs) {

    private val binding = LibMarketViewBookDetailFindThemeBinding.inflate(LayoutInflater.from(context), this, true)

    private val mAdapter = BookDetailFindThemeAdapter(context)

    init {
        binding.libMarketViewBookDetailFindThemeBook.apply {
            layoutManager = LinearLayoutManager(context, RecyclerView.HORIZONTAL, false)
            adapter = mAdapter
            addItemDecoration(object : RecyclerView.ItemDecoration() {
                override fun getItemOffsets(outRect: Rect, view: View, parent: RecyclerView, state: RecyclerView.State) {
                    super.getItemOffsets(outRect, view, parent, state)
                    outRect.right = 12f.roundPx()
                }
            })
        }
    }

    fun bindData(data: MutableList<ListTopicBySpuResponse.TopicListEntity>) {
        mAdapter.setData(data)
    }

}