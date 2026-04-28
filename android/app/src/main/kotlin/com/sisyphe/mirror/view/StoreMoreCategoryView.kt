package com.sisyphe.mirror.view

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.recyclerview.widget.GridLayoutManager
import com.sisyphe.gaea.entity.GoodsEntity
import com.sisyphe.gaea.entity.StoreShowLayoutModelEntity
import com.sisyphe.mirror.view.adapter.StoreMoreCategoryListAdapter
import com.sisyphe.mobile.databinding.LibMirrorStoreDetailMoreCategoryBinding
import com.sisyphe.toolkit.Router

/**
 * 更多分类
 */
class StoreMoreCategoryView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs) {

    private val binding = LibMirrorStoreDetailMoreCategoryBinding.inflate(LayoutInflater.from(context), this)

    private val storeMoreCategoryListAdapter by lazy { StoreMoreCategoryListAdapter(context, Router.ActivityScope.mirrorStoreHome) }

    init {
        with(binding.libMirrorFragmentStoreDetailCategoryMoreRecyclerView) {
            layoutManager = GridLayoutManager(context, 2)
            adapter = storeMoreCategoryListAdapter
        }
    }

    /**
     * 渲染骨架
     */
    fun renderSkeleton(locationItems: List<StoreShowLayoutModelEntity>) {
        val arrayList = mutableListOf<StoreMoreCategoryListAdapter.MoreCategoryEntity>()
        locationItems.forEach {
            arrayList.add(StoreMoreCategoryListAdapter.MoreCategoryEntity(storeCode = it.stationCode, refCode = it.refCode, title = it.title, subTitle = it.subTitle))
        }

        visibility = if (arrayList.isNotEmpty()) {
            storeMoreCategoryListAdapter.setData(arrayList)
            View.VISIBLE
        } else {
            View.GONE
        }
    }

    fun setData(refCode: String, arrayList: List<GoodsEntity>) {
        storeMoreCategoryListAdapter.updateData(refCode, arrayList)
    }
}