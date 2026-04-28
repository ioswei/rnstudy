package com.sisyphe.mirror.view

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import androidx.constraintlayout.widget.ConstraintLayout
import com.alibaba.android.arouter.launcher.ARouter
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.jumpGoodsDetails
import com.sisyphe.gaea.entity.GoodsEntity
import com.sisyphe.mobile.databinding.LibMirrorStoreDetailHeavyBinding
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router

/**
 * 重磅单品
 */
class StoreHeavyView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs) {

    /**
     * 用于埋点统计来源页面
     */
    var sourceName: String = ""

    private val binding = LibMirrorStoreDetailHeavyBinding.inflate(LayoutInflater.from(context), this)

    fun setData(storeCode: String, arrayList: List<GoodsEntity>) {
        when (arrayList.size) {
            1 -> {
                binding.libMirrorFragmentStoreDetailHeavyItemContainer.apply {
                    removeAllViews()
                    addView(StoreHeavyItemSingleView(context, onBlock = { _, spuCode ->
                        jumpProductDetail(spuCode = spuCode, stationCode = storeCode)
                    }).apply {
                        setData(arrayList)
                    })
                }

                binding.libMirrorFragmentStoreDetailHeavyMore.visibility = View.GONE
            }

            2 -> {
                binding.libMirrorFragmentStoreDetailHeavyItemContainer.apply {
                    removeAllViews()
                    addView(StoreHeavyItemTwiceView(context, onBlock = { _, spuCode ->
                        jumpProductDetail(spuCode = spuCode, stationCode = storeCode)
                    }).apply {
                        setData(arrayList)
                    })
                }

                binding.libMirrorFragmentStoreDetailHeavyMore.visibility = View.GONE
            }

            3 -> {
                binding.libMirrorFragmentStoreDetailHeavyItemContainer.apply {
                    removeAllViews()
                    addView(StoreHeavyItemMultipleView(context, onBlock = { _, spuCode ->
                        jumpProductDetail(spuCode = spuCode, stationCode = storeCode)
                    }).apply {
                        setData(arrayList)
                    })
                }

                binding.libMirrorFragmentStoreDetailHeavyMore.visibility = View.VISIBLE
            }

            else -> {
                binding.libMirrorFragmentStoreDetailHeavyItemContainer.apply {
                    removeAllViews()
                    addView(StoreHeavyItemMultipleView(context, onBlock = { _, spuCode ->
                        jumpProductDetail(spuCode = spuCode, stationCode = storeCode)
                    }).apply {
                        setData(arrayList)
                    })
                }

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