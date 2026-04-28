package com.sisyphe.mirror.view

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import androidx.annotation.DrawableRes
import androidx.constraintlayout.widget.ConstraintLayout
import com.alibaba.android.arouter.launcher.ARouter
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.gaea.entity.GoodsEntity
import com.sisyphe.gaea.entity.StoreShowLayoutModelEntity
import com.sisyphe.mobile.databinding.LibMirrorLayoutTravelSpecialAreaItemBinding
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import java.util.Locale

class TravelSpecialAreaItem @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs) {

    private val binding = LibMirrorLayoutTravelSpecialAreaItemBinding.inflate(LayoutInflater.from(context), this)

    init {
        layoutParams = LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT)//357f.roundPx()
    }

    fun renderSkeleton(storeShowLayoutModelEntity: StoreShowLayoutModelEntity, @DrawableRes drawableRes: Int) {
        binding.libMirrorLayoutStoreDetailSpecialAreaItemTop.setImageResource(drawableRes)
        binding.libMirrorLayoutStoreDetailSpecialAreaItemTitle.text = String.format(Locale.CHINA, "%s", storeShowLayoutModelEntity.title)
        binding.libMirrorLayoutStoreDetailSpecialAreaItemDescription.text = String.format(Locale.CHINA, "%s", storeShowLayoutModelEntity.subTitle)
    }

    fun setData(storeCode: String, type: TravelSpecialType, arrayList: List<GoodsEntity>) {
        binding.libMirrorLayoutStoreDetailSpecialAreaItemBookAlpha.sourceName = "镜像店旅行店店铺页"
        binding.libMirrorLayoutStoreDetailSpecialAreaItemBookBeta.sourceName = "镜像店旅行店店铺页"
        binding.libMirrorLayoutStoreDetailSpecialAreaItemBookGamma.sourceName = "镜像店旅行店店铺页"
        when (arrayList.size) {
            0 -> {
                binding.libMirrorLayoutStoreDetailSpecialAreaItemBookAlpha.setData(null, storeCode, type = Router.ActivityScope.travelStoreHome)
                binding.libMirrorLayoutStoreDetailSpecialAreaItemBookBeta.setData(null, storeCode, type = Router.ActivityScope.travelStoreHome)
                binding.libMirrorLayoutStoreDetailSpecialAreaItemBookGamma.setData(null, storeCode, type = Router.ActivityScope.travelStoreHome)

                binding.libMirrorLayoutStoreDetailSpecialAreaItemBookAlpha.visibility = View.INVISIBLE
                binding.libMirrorLayoutStoreDetailSpecialAreaItemBookBeta.visibility = View.INVISIBLE
                binding.libMirrorLayoutStoreDetailSpecialAreaItemBookGamma.visibility = View.INVISIBLE
            }

            1 -> {
                binding.libMirrorLayoutStoreDetailSpecialAreaItemBookAlpha.setData(arrayList[0], storeCode, type = Router.ActivityScope.travelStoreHome)
                binding.libMirrorLayoutStoreDetailSpecialAreaItemBookBeta.setData(null, storeCode, type = Router.ActivityScope.travelStoreHome)
                binding.libMirrorLayoutStoreDetailSpecialAreaItemBookGamma.setData(null, storeCode, type = Router.ActivityScope.travelStoreHome)

                binding.libMirrorLayoutStoreDetailSpecialAreaItemBookBeta.visibility = View.INVISIBLE
                binding.libMirrorLayoutStoreDetailSpecialAreaItemBookGamma.visibility = View.INVISIBLE
            }

            2 -> {
                binding.libMirrorLayoutStoreDetailSpecialAreaItemBookAlpha.setData(arrayList[0], storeCode, type = Router.ActivityScope.travelStoreHome)
                binding.libMirrorLayoutStoreDetailSpecialAreaItemBookBeta.setData(arrayList[1], storeCode, type = Router.ActivityScope.travelStoreHome)
                binding.libMirrorLayoutStoreDetailSpecialAreaItemBookGamma.setData(null, storeCode, type = Router.ActivityScope.travelStoreHome)

                binding.libMirrorLayoutStoreDetailSpecialAreaItemBookGamma.visibility = View.INVISIBLE
            }

            3 -> {
                binding.libMirrorLayoutStoreDetailSpecialAreaItemBookAlpha.setData(arrayList[0], storeCode, type = Router.ActivityScope.travelStoreHome)
                binding.libMirrorLayoutStoreDetailSpecialAreaItemBookBeta.setData(arrayList[1], storeCode, type = Router.ActivityScope.travelStoreHome)
                binding.libMirrorLayoutStoreDetailSpecialAreaItemBookGamma.setData(arrayList[2], storeCode, type = Router.ActivityScope.travelStoreHome)
            }
        }

        binding.libMirrorLayoutStoreDetailSpecialAreaItemTitle.setRepeatClickListener { checkMore(storeCode, type) }
        binding.libMirrorLayoutStoreDetailSpecialAreaItemMoreButton.setRepeatClickListener { checkMore(storeCode, type) }
    }

    private fun checkMore(storeCode: String, type: TravelSpecialType) {
        when (type) {
            TravelSpecialType.Type_Child -> {
                ARouter.getInstance()
                    .build(Router.ActivityScope.mirrorGoodsList)
                    .withString(CommonConstant.BundleKey.STORE_CURRENT_CODE, storeCode)
                    .withString(CommonConstant.BundleKey.CATEGORY_CURRENT_CODE, "A1")
                    .withString(CommonConstant.BundleKey.CATEGORY_CURRENT_NAME, "儿童读物")
                    .navigation()
            }

            TravelSpecialType.Type_Stationery -> {
                ARouter.getInstance()
                    .build(Router.ActivityScope.mirrorGoodsList)
                    .withString(CommonConstant.BundleKey.STORE_CURRENT_CODE, storeCode)
                    .withString(CommonConstant.BundleKey.CATEGORY_CURRENT_CODE, "BR")
                    .withString(CommonConstant.BundleKey.CATEGORY_CURRENT_NAME, "不二生活")
                    .navigation()
            }
        }
    }

    open class TravelSpecialType {
        object Type_Child : TravelSpecialType()
        object Type_Stationery : TravelSpecialType()
    }

}