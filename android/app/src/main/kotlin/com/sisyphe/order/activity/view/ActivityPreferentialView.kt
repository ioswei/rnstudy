package com.sisyphe.order.activity.view

import android.content.Context
import android.graphics.Rect
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.sisyphe.gaea.entity.GoodsActivityEntity
import com.sisyphe.mobile.databinding.LibOrderViewActivityPreferentialBinding
import com.sisyphe.order.activity.view.adapter.ActivityPreferentialViewAdapter
import com.sisyphe.toolkit.roundPx

/**
 * 商品规格选择器中的活动列表
 */
class ActivityPreferentialView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0
) : ConstraintLayout(context, attrs, defStyleAttr) {

    private val binding = LibOrderViewActivityPreferentialBinding.inflate(LayoutInflater.from(context), this, true)

    private var backBlock: ((GoodsActivityEntity) -> Unit)? = null

    // 活动列表
    private val mData = mutableListOf<GoodsActivityEntity>()

    private val mAdapter = ActivityPreferentialViewAdapter { _, entity ->
        selectPreferential(entity)
    }

    init {
        binding.libOrderViewActivityPreferentialRecyclerView.apply {
            layoutManager = LinearLayoutManager(context)
            addItemDecoration(object : RecyclerView.ItemDecoration() {

                override fun getItemOffsets(outRect: Rect, view: View, parent: RecyclerView, state: RecyclerView.State) {
                    super.getItemOffsets(outRect, view, parent, state)
                    outRect.bottom = 12.roundPx()
                }
            })
            adapter = mAdapter
        }
    }

    fun setActivityCode(activityCode: String) {
        mAdapter.setActivityCode(activityCode)
    }

    fun refresh(data: MutableList<GoodsActivityEntity>) {
        mData.apply {
            clear()
            addAll(data)
        }
        mAdapter.setData(data)
        mAdapter.getSelActivityPosition()?.let {
            binding.libOrderViewActivityPreferentialRecyclerView.scrollToPosition(it)
        }
    }

    /**
     * 选中活动
     */
    private fun selectPreferential(entity: GoodsActivityEntity) {
        backBlock?.invoke(entity)
    }

    /**
     * 设置回调监听
     */
    fun setBackBlock(backBlock: ((GoodsActivityEntity) -> Unit)) {
        this.backBlock = backBlock
    }

}