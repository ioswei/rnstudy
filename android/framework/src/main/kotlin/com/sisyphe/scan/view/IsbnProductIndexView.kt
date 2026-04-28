package com.sisyphe.scan.view

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.databinding.LibFrameworkDialogScanProductListViewBinding
import com.sisyphe.gaea.entity.GoodsEntity
import com.sisyphe.scan.adapter.ISBNProductAdapter
import com.sisyphe.scan.enumcomm.ScanType

/**
 * 通过isbn搜索的结果列表view
 */
class IsbnProductIndexView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = -1,
    var block: (type: ScanType, result: String?) -> Unit
) : ConstraintLayout(context, attrs, defStyleAttr) {


    private var scanType: ScanType = ScanType.SCAN


    private val binding = LibFrameworkDialogScanProductListViewBinding.inflate(LayoutInflater.from(context), this, true)


    private val mAdapter by lazy { ISBNProductAdapter() }


    init {
        binding.libFrameworkDialogViewScanProductListRv.apply {
            layoutManager = LinearLayoutManager(context, RecyclerView.VERTICAL, false)
            adapter = mAdapter
        }


        binding.libFrameworkDialogViewScanProductListClose.setRepeatClickListener {
            block.invoke(scanType, null)
        }
    }


    /**
     * 设置搜索结果数据
     */
    fun setData(datas: MutableList<GoodsEntity>, scanType: ScanType, stationCode: String? = null) {
        this.scanType = scanType
        mAdapter.setBodyData(datas, stationCode = stationCode)
        mAdapter.setFoodData(ISBNProductAdapter.FoodBean("已显示全部结果"))
    }


}