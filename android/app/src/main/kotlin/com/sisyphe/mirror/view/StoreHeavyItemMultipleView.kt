package com.sisyphe.mirror.view

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.recyclerview.widget.LinearLayoutManager
import com.sisyphe.gaea.entity.GoodsEntity
import com.sisyphe.mirror.view.adapter.StoreHeavyItemMultipleAdapter
import com.sisyphe.mobile.databinding.LibMirrorLayoutStoreHeavyItemMultipleBinding
import com.sisyphe.toolkit.roundPx

/**
 * 重磅单品多个 Item View
 */
class StoreHeavyItemMultipleView @JvmOverloads constructor(
    context: Context, var onBlock: ((Int, String) -> Unit)? = null, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs) {

    private val binding = LibMirrorLayoutStoreHeavyItemMultipleBinding.inflate(LayoutInflater.from(context), this)

    private val storeHeavyItemMultipleAdapter by lazy {
        StoreHeavyItemMultipleAdapter(context, onBlock = { spuType, spuCode ->
            this.onBlock?.invoke(spuType, spuCode)
        })
    }

    init {
        layoutParams = LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT).apply {
            setMargins(0, 20f.roundPx(), 0, 0)
        }
        with(binding.libMirrorLayoutStoreHeavyItemMultipleRecyclerView) {
            layoutManager = LinearLayoutManager(context, LinearLayoutManager.HORIZONTAL, false)
            adapter = storeHeavyItemMultipleAdapter
        }
    }

    fun setData(arrayList: List<GoodsEntity>) {
        storeHeavyItemMultipleAdapter.setData(arrayList)
    }

}