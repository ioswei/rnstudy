package com.sisyphe.mirror.view

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.recyclerview.widget.LinearLayoutManager
import com.alibaba.android.arouter.launcher.ARouter
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.jumpGoodsDetails
import com.sisyphe.gaea.entity.GoodsEntity
import com.sisyphe.mirror.view.adapter.TravelHeavyItemMultipleAdapter
import com.sisyphe.mobile.databinding.LibMirrorTravelHeavyBinding
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router

class TravelHeavyView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs) {

    private val binding = LibMirrorTravelHeavyBinding.inflate(LayoutInflater.from(context), this)

    private var storeCode = ""

    /**
     * 用于埋点统计来源页面
     */
    var sourceName: String = ""

    private val storeHeavyItemMultipleAdapter by lazy {
        TravelHeavyItemMultipleAdapter(context, onBlock = { _, spuCode ->
            jumpProductDetail(spuCode = spuCode, stationCode = storeCode)
        })
    }

    fun setData(storeCode: String, arrayList: List<GoodsEntity>) {
        this.storeCode = storeCode
        with(binding.libMirrorLayoutStoreHeavyItemMultipleRecyclerView) {
            layoutManager = LinearLayoutManager(context, LinearLayoutManager.HORIZONTAL, false)
            adapter = storeHeavyItemMultipleAdapter
        }
        storeHeavyItemMultipleAdapter.setData(arrayList)

        when (arrayList.size) {
            1 -> {
                binding.libMirrorFragmentStoreDetailHeavyMore.visibility = View.GONE
            }

            2 -> {
                binding.libMirrorFragmentStoreDetailHeavyMore.visibility = View.GONE
            }

            3 -> {
                binding.libMirrorFragmentStoreDetailHeavyMore.visibility = View.VISIBLE
            }

            else -> {
                binding.libMirrorFragmentStoreDetailHeavyMore.visibility = View.VISIBLE
            }
        }

        binding.libMirrorFragmentStoreDetailHeavyMore.setRepeatClickListener {
            ARouter.getInstance()
                .build(Router.ActivityScope.areaMirrorGoodsList)
                .withString(CommonConstant.BundleKey.STORE_DETAILS_AREA_NAME, "重磅单品")
                .withString(CommonConstant.BundleKey.STORE_AREA_CURRENT_CODE, "X1")
                .withString(CommonConstant.BundleKey.STORE_CURRENT_CODE, storeCode)
                .navigation()
        }
    }

    private fun jumpProductDetail(spuCode: String, stationCode: String) {
        jumpGoodsDetails(
            spuCode = spuCode,
            storeCode = stationCode,
            sourceFrom = sourceName
        )
    }

}