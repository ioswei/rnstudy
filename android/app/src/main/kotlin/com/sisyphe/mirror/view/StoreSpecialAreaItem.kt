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
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibMirrorLayoutStoreDetailSpecialAreaItemBinding
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import java.util.*

class StoreSpecialAreaItem @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs) {

    private val binding =
        LibMirrorLayoutStoreDetailSpecialAreaItemBinding.inflate(LayoutInflater.from(context), this)

    init {
        layoutParams =
            LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT)//357f.roundPx()
    }

    fun renderSkeleton(
        storeShowLayoutModelEntity: StoreShowLayoutModelEntity,
        @DrawableRes drawableRes: Int
    ) {
        binding.libMirrorLayoutStoreDetailSpecialAreaItemBackground.setImageResource(drawableRes)
        if ("A1" == storeShowLayoutModelEntity.refCode) {
            binding.libMirrorLayoutStoreDetailSpecialAreaItemTopBackground.setBackgroundResource(R.drawable.lib_mirror_store_special_area_children_top_bg)
        } else {
            binding.libMirrorLayoutStoreDetailSpecialAreaItemTopBackground.setBackgroundResource(R.drawable.lib_mirror_store_special_area_stationery_top_bg)
        }
        binding.libMirrorLayoutStoreDetailSpecialAreaItemTitle.text =
            String.format(Locale.CHINA, "%s", storeShowLayoutModelEntity.title)
        binding.libMirrorLayoutStoreDetailSpecialAreaItemDescription.text =
            String.format(Locale.CHINA, "%s", storeShowLayoutModelEntity.subTitle)
    }

    fun setData(storeCode: String, type: StoreSpecialType, arrayList: List<GoodsEntity>) {
        when (arrayList.size) {
            0 -> {
                binding.libMirrorLayoutStoreDetailSpecialAreaItemBookAlpha.setData(
                    goodsEntity = null,
                    storeCurrentCode = storeCode,
                    isDealCultural = true
                )
                binding.libMirrorLayoutStoreDetailSpecialAreaItemBookBeta.setData(
                    goodsEntity = null,
                    storeCurrentCode = storeCode,
                    isDealCultural = true
                )
                binding.libMirrorLayoutStoreDetailSpecialAreaItemBookGamma.setData(
                    goodsEntity = null,
                    storeCurrentCode = storeCode,
                    isDealCultural = true
                )

                binding.libMirrorLayoutStoreDetailSpecialAreaItemBookAlpha.visibility =
                    View.INVISIBLE
                binding.libMirrorLayoutStoreDetailSpecialAreaItemBookBeta.visibility =
                    View.INVISIBLE
                binding.libMirrorLayoutStoreDetailSpecialAreaItemBookGamma.visibility =
                    View.INVISIBLE
            }

            1 -> {
                binding.libMirrorLayoutStoreDetailSpecialAreaItemBookAlpha.setData(
                    goodsEntity = arrayList[0],
                    storeCurrentCode = storeCode,
                    isDealCultural = true
                )
                binding.libMirrorLayoutStoreDetailSpecialAreaItemBookBeta.setData(
                    goodsEntity = null,
                    storeCurrentCode = storeCode,
                    isDealCultural = true
                )
                binding.libMirrorLayoutStoreDetailSpecialAreaItemBookGamma.setData(
                    goodsEntity = null,
                    storeCurrentCode = storeCode,
                    isDealCultural = true
                )

                binding.libMirrorLayoutStoreDetailSpecialAreaItemBookBeta.visibility =
                    View.INVISIBLE
                binding.libMirrorLayoutStoreDetailSpecialAreaItemBookGamma.visibility =
                    View.INVISIBLE
            }

            2 -> {
                binding.libMirrorLayoutStoreDetailSpecialAreaItemBookAlpha.setData(
                    goodsEntity = arrayList[0],
                    storeCurrentCode = storeCode,
                    isDealCultural = true
                )
                binding.libMirrorLayoutStoreDetailSpecialAreaItemBookBeta.setData(
                    goodsEntity = arrayList[1],
                    storeCurrentCode = storeCode,
                    isDealCultural = true
                )
                binding.libMirrorLayoutStoreDetailSpecialAreaItemBookGamma.setData(
                    goodsEntity = null,
                    storeCurrentCode = storeCode,
                    isDealCultural = true
                )

                binding.libMirrorLayoutStoreDetailSpecialAreaItemBookGamma.visibility =
                    View.INVISIBLE
            }

            3 -> {
                binding.libMirrorLayoutStoreDetailSpecialAreaItemBookAlpha.setData(
                    goodsEntity = arrayList[0],
                    storeCurrentCode = storeCode,
                    isDealCultural = true
                )
                binding.libMirrorLayoutStoreDetailSpecialAreaItemBookBeta.setData(
                    goodsEntity = arrayList[1],
                    storeCurrentCode = storeCode,
                    isDealCultural = true
                )
                binding.libMirrorLayoutStoreDetailSpecialAreaItemBookGamma.setData(
                    goodsEntity = arrayList[2],
                    storeCurrentCode = storeCode,
                    isDealCultural = true
                )
            }
        }

        binding.libMirrorLayoutStoreDetailSpecialAreaItemTitle.setRepeatClickListener {
            checkMore(
                storeCode,
                type
            )
        }
        binding.libMirrorLayoutStoreDetailSpecialAreaItemMoreButton.setRepeatClickListener {
            checkMore(
                storeCode,
                type
            )
        }
    }

    private fun checkMore(storeCode: String, type: StoreSpecialType) {
        when (type) {
            StoreSpecialType.Type_Child -> {
                ARouter.getInstance()
                    .build(Router.ActivityScope.mirrorGoodsList)
                    .withString(CommonConstant.BundleKey.STORE_CURRENT_CODE, storeCode)
                    .withString(CommonConstant.BundleKey.CATEGORY_CURRENT_CODE, "A1")
                    .withString(CommonConstant.BundleKey.CATEGORY_CURRENT_NAME, "儿童读物")
                    .navigation()
            }

            StoreSpecialType.Type_Stationery -> {
                ARouter.getInstance()
                    .build(Router.ActivityScope.mirrorGoodsList)
                    .withString(CommonConstant.BundleKey.STORE_CURRENT_CODE, storeCode)
                    .withString(CommonConstant.BundleKey.CATEGORY_CURRENT_CODE, "BR")
                    .withString(CommonConstant.BundleKey.CATEGORY_CURRENT_NAME, "不二生活")
                    .navigation()
            }
        }
    }

    open class StoreSpecialType {
        object Type_Child : StoreSpecialType()
        object Type_Stationery : StoreSpecialType()
    }

}