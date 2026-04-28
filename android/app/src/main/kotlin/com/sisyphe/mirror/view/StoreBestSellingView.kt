package com.sisyphe.mirror.view

import android.content.Context
import android.graphics.Color
import android.util.AttributeSet
import android.view.LayoutInflater
import androidx.constraintlayout.widget.ConstraintLayout
import com.alibaba.android.arouter.launcher.ARouter
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.gaea.entity.GoodsEntity
import com.sisyphe.gaea.entity.StoreShowLayoutModelEntity
import com.sisyphe.mobile.R
import com.sisyphe.mirror.snapUtils.BannerLayoutManager
import com.sisyphe.mirror.snapUtils.BannerLayoutManager.HORIZONTAL
import com.sisyphe.mirror.snapUtils.CenterSnapHelper
import com.sisyphe.mirror.view.adapter.StoreBestSellingListAdapter
import com.sisyphe.mirror.view.adapter.TravelBestSellingAdapter
import com.sisyphe.mobile.databinding.LibMirrorStoreDetailBestSellingBinding
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.roundPx

/**
 * 本店畅销
 */
class StoreBestSellingView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs) {

    /**
     * 用于埋点统计来源页面
     */
    var sourceName: String = ""

    private val binding = LibMirrorStoreDetailBestSellingBinding.inflate(LayoutInflater.from(context), this)

    private val bestSellingAdapter by lazy { StoreBestSellingListAdapter(context) }
    private val bestSellingAdapter1 by lazy { TravelBestSellingAdapter(context) }

    private val mLayoutManager by lazy { BannerLayoutManager(context, HORIZONTAL) }

    init {
        mLayoutManager.setItemSpace(14.roundPx())
        mLayoutManager.setCenterScale(1.2f)
        mLayoutManager.infinite = true
        mLayoutManager.maxVisibleItemCount = 5
        binding.libMirrorFragmentStoreDetailBestSelling.apply {
            layoutManager = mLayoutManager
            CenterSnapHelper().attachToRecyclerView(this, true)
        }
    }

    fun setData(storeCurrentCode: String, arrayList: List<GoodsEntity>, type: String, layoutEntity: StoreShowLayoutModelEntity) {
        if (type == Router.ActivityScope.mirrorStoreHome) {
            binding.libMirrorFragmentStoreDetailBestSellingTitle.setLeftDrawable(R.drawable.lib_mirror_ic_store_title_left_wing_green)
            binding.libMirrorFragmentStoreDetailBestSellingTitle.setRightDrawable(R.drawable.lib_mirror_ic_store_title_right_wing_green)
            binding.libMirrorFragmentStoreDetailBestSelling.adapter = bestSellingAdapter
            bestSellingAdapter.storeCurrentCode = storeCurrentCode
            bestSellingAdapter.setData(arrayList)
            bestSellingAdapter.sourceName = "镜像店常规店店铺页"
        } else {
            binding.libMirrorFragmentStoreDetailBestSellingTitle.setBackgroundResource(R.mipmap.lib_mirror_ic_travel_title_flag)
            binding.libMirrorFragmentStoreDetailBestSellingTitle.setPadding(16f.roundPx(), 0, 0, 6f.roundPx())
            binding.libMirrorFragmentStoreDetailBestSellingTitle.letterSpacing = 0.2f
            binding.libMirrorFragmentStoreDetailBestSelling.adapter = bestSellingAdapter1
            bestSellingAdapter1.storeCurrentCode = storeCurrentCode
            bestSellingAdapter1.setData(arrayList)
            bestSellingAdapter1.sourceName = "镜像店旅行店店铺页"
            binding.libMirrorFragmentStoreDetailBestSellingDescription.letterSpacing = 0.1f
            binding.libMirrorFragmentStoreDetailBestSellingDescription.setTextColor(Color.parseColor("#997A7A7A"))
        }
        mLayoutManager.infinite = arrayList.size > 1
        binding.libMirrorFragmentStoreDetailBestSellingDescription.text = layoutEntity.subTitle
        binding.libMirrorFragmentStoreDetailBestSellingTitle.text = layoutEntity.title
        binding.libMirrorFragmentStoreDetailBestSellingMore.setRepeatClickListener {
            ARouter.getInstance()
                .build(Router.ActivityScope.areaMirrorGoodsList)
                .withString(CommonConstant.BundleKey.STORE_DETAILS_AREA_NAME, layoutEntity.title)
                .withString(CommonConstant.BundleKey.STORE_AREA_CURRENT_CODE, "B")
                .withString(CommonConstant.BundleKey.STORE_CURRENT_CODE, storeCurrentCode)
                .navigation()
        }
        binding.libMirrorFragmentStoreDetailBestSelling.post {
            binding.libMirrorFragmentStoreDetailBestSelling.requestLayout()
        }
    }

}