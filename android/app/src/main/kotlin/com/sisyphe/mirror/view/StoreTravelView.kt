package com.sisyphe.mirror.view

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.recyclerview.widget.PagerSnapHelper
import com.alibaba.android.arouter.launcher.ARouter
import com.sisyphe.gaea.pojo.mirror.response.TravelResponse
import com.sisyphe.mirror.adapter.TravelContentAdapter
import com.sisyphe.mirror.adapter.TravelIndicatorAdapter
import com.sisyphe.mirror.recycler.ScaleLayoutManager
import com.sisyphe.mirror.recycler.ScrollHelper
import com.sisyphe.mirror.recycler.TravelLayoutManager
import com.sisyphe.mirror.recycler.ViewPagerLayoutManager
import com.sisyphe.mobile.databinding.LibMirrorLayoutStoreTravelBinding
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.roundPx

class StoreTravelView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs) {

    private val binding = LibMirrorLayoutStoreTravelBinding.inflate(LayoutInflater.from(context), this)

    private val indicatorAdapter by lazy { TravelIndicatorAdapter() }

    private val indicatorManager by lazy { TravelLayoutManager(context, 0) }

    private val contentAdapter by lazy { TravelContentAdapter() }

    private val contentManager by lazy { ScaleLayoutManager(context, 0) }

    private var storeCurrentCode: String? = null

    init {
        indicatorManager.maxScale = 1.33f
        indicatorManager.infinite = true
        indicatorManager.maxVisibleItemCount = 7
        contentManager.minScale = 0.92f
        contentManager.infinite = true
        contentManager.itemSpace = (-30f).roundPx()

        binding.libMirrorFragmentShanghaiTravelIndicator.apply {
            layoutManager = indicatorManager
            adapter = indicatorAdapter
            PagerSnapHelper().attachToRecyclerView(this)
        }
        binding.libMirrorFragmentShanghaiTravelContainer.apply {
            layoutManager = contentManager
            adapter = contentAdapter
            PagerSnapHelper().attachToRecyclerView(this)
        }
        indicatorAdapter.setClickBlock { i, s, v ->
            val targetPosition = ScrollHelper.smoothScrollToTargetView(binding.libMirrorFragmentShanghaiTravelIndicator, v)
            ScrollHelper.smoothScrollToPosition(binding.libMirrorFragmentShanghaiTravelContainer, contentManager, targetPosition)
        }
        indicatorManager.setOnPageChangeListener(object : ViewPagerLayoutManager.OnPageChangeListener {
            override fun onPageSelected(position: Int) {
                // 选中指示器
                ScrollHelper.smoothScrollToPosition(binding.libMirrorFragmentShanghaiTravelContainer, contentManager, position)
            }

            override fun onPageScrollStateChanged(state: Int) {
            }
        })
        contentManager.setOnPageChangeListener(object : ViewPagerLayoutManager.OnPageChangeListener {
            override fun onPageSelected(position: Int) {
                // 选中内容
                ScrollHelper.smoothScrollToPosition(binding.libMirrorFragmentShanghaiTravelIndicator, indicatorManager, position)
            }

            override fun onPageScrollStateChanged(state: Int) {
            }
        })

        contentAdapter.setClickBlock { i, s ->
            ARouter.getInstance()
                .build(Router.ActivityScope.mirrorGoodsList)
                .withString(CommonConstant.BundleKey.STORE_CURRENT_CODE, storeCurrentCode)
                .withBoolean(CommonConstant.BundleKey.SWITCH_SHOW, false)
                .withString(CommonConstant.BundleKey.COME_FROM_INFO, Router.ActivityScope.travelStoreHome)
                .withString(CommonConstant.BundleKey.CATEGORY_CURRENT_NAME, s.topicName)
                .withString(CommonConstant.BundleKey.TOPIC_CODE, s.topicCode)
                .navigation()
        }
    }

    fun setData(storeCurrentCode: String, arrayList: List<TravelResponse.TravelBean>) {
        this.storeCurrentCode = storeCurrentCode
        indicatorAdapter.setNewData(arrayList)
        contentAdapter.setNewData(arrayList, storeCurrentCode)
    }
}