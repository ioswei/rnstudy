package com.sisyphe.mirror.view

import android.content.Context
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.util.AttributeSet
import android.util.TypedValue
import android.view.LayoutInflater
import android.view.View
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.content.ContextCompat
import com.sisyphe.gaea.entity.StoreInfoEntity
import com.sisyphe.mobile.R
import com.sisyphe.mirror.fragment.sealed.StoreType
import com.sisyphe.mobile.databinding.LibMirrorLayoutStoreHeaderBinding
import com.sisyphe.toolkit.px
import com.sisyphe.toolkit.roundPx
import java.util.Locale


class StoreHeaderView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs) {

    private val binding = LibMirrorLayoutStoreHeaderBinding.inflate(LayoutInflater.from(context), this)

    fun setStoreType(storeType: StoreType) {
        setTitleMargin(storeType)
        when (storeType) {
            StoreType.RedLabel -> {
                binding.libMirrorFragmentStoreDetailAnchor.setBackgroundColor(Color.parseColor("#710C00"))
                binding.libMirrorFragmentStoreDetailBanner.setImageResource(R.mipmap.lib_framework_layout_mirror_store_detail_header_red)
                binding.libMirrorFragmentStoreDetailFlag.setImageResource(R.mipmap.lib_mirror_store_flag_red)
            }

            StoreType.GreenLabel -> {
                binding.libMirrorFragmentStoreDetailAnchor.setBackgroundColor(Color.parseColor("#055621"))
                binding.libMirrorFragmentStoreDetailBanner.setImageResource(R.mipmap.lib_framework_layout_mirror_store_detail_header_green)
                binding.libMirrorFragmentStoreDetailFlag.setImageResource(R.mipmap.lib_mirror_store_flag_green)
            }

            StoreType.BlackLabel -> {
                binding.libMirrorFragmentStoreDetailAnchor.setBackgroundColor(Color.parseColor("#1E1E1E"))
                binding.libMirrorFragmentStoreDetailBanner.setImageResource(R.mipmap.lib_framework_layout_mirror_store_detail_header_black)
                binding.libMirrorFragmentStoreDetailFlag.setImageResource(R.mipmap.lib_mirror_store_flag_black)
            }
        }
    }

    fun setData(storeInfoEntity: StoreInfoEntity) {
        binding.libMirrorFragmentStoreDetailStoreName.apply {
            val storeName = storeInfoEntity.showName
            text = String.format(Locale.CHINA, "%s", storeName)

            /* 根据文字个数设置字体大小，小于等于10：20px；大于10:18px */
            when {
                10 >= storeName.length -> {
                    setTextSize(TypedValue.COMPLEX_UNIT_DIP, 20f)
                }

                10 < storeName.length -> {
                    setTextSize(TypedValue.COMPLEX_UNIT_DIP, 18f)
                }

                else -> {
                    setTextSize(TypedValue.COMPLEX_UNIT_DIP, 20f)
                }
            }

        }

        val age = storeInfoEntity.stationLvText
        if ("" == age) {
            binding.libMirrorFragmentStoreDetailStoreAge.visibility = View.GONE
        } else {
            binding.libMirrorFragmentStoreDetailStoreAge.apply {
                visibility = View.VISIBLE
                text = String.format(Locale.CHINA, "%s", age)
            }
        }

        val type = storeInfoEntity.stationTypeText
        if ("" == type) {
            binding.libMirrorFragmentStoreDetailStoreGender.visibility = View.GONE
        } else {
            var colorVal = Color.parseColor("#FFFFFF")
            val normalShape = GradientDrawable()
            normalShape.setColor(Color.parseColor("#00000000"))
            normalShape.cornerRadius = 28f.px()
            when (storeInfoEntity.stationType) {
                StoreInfoEntity.StationType.RED -> {
                    colorVal = ContextCompat.getColor(context, R.color.lib_mirror_store_red)
                    binding.libMirrorFragmentStoreDetailStoreGender.visibility = View.VISIBLE
                }

                StoreInfoEntity.StationType.GREEN -> {
                    colorVal = ContextCompat.getColor(context, R.color.lib_mirror_store_green)
                    binding.libMirrorFragmentStoreDetailStoreGender.visibility = View.VISIBLE
                }

                StoreInfoEntity.StationType.BLACK -> {
                    colorVal = ContextCompat.getColor(context, R.color.lib_mirror_store_black)
                    binding.libMirrorFragmentStoreDetailStoreGender.visibility = View.VISIBLE
                }

                StoreInfoEntity.StationType.CUSTOM -> {
                    colorVal = ContextCompat.getColor(context, R.color.lib_mirror_store_custom)
                    binding.libMirrorFragmentStoreDetailStoreGender.visibility = View.VISIBLE
                }

                StoreInfoEntity.StationType.TOPIC -> {
                    colorVal = ContextCompat.getColor(context, R.color.lib_mirror_store_topic)
                    binding.libMirrorFragmentStoreDetailStoreGender.visibility = View.VISIBLE
                }

                StoreInfoEntity.StationType.FAST -> {
                    colorVal = ContextCompat.getColor(context, R.color.lib_mirror_store_fast)
                    binding.libMirrorFragmentStoreDetailStoreGender.visibility = View.VISIBLE
                }
            }
            normalShape.setStroke(0.5f.roundPx(), colorVal)
            binding.libMirrorFragmentStoreDetailStoreGender.setTextColor(colorVal)
            binding.libMirrorFragmentStoreDetailStoreGender.background = normalShape

            binding.libMirrorFragmentStoreDetailStoreGender.apply {
                visibility = View.VISIBLE
                text = String.format(Locale.CHINA, "%s", type)
            }
        }


        binding.libMirrorFragmentStoreDetailStoreAddress.text =
            String.format(Locale.CHINA, "%s%s%s", storeInfoEntity.cityAddressName, storeInfoEntity.areaAddressName, storeInfoEntity.addressDetail)
    }

    private fun setTitleMargin(storeType: StoreType) {
        val layoutParams = binding.libMirrorFragmentStoreDetailHeader.layoutParams as LayoutParams

        if (storeType == StoreType.RedLabel) {
            layoutParams.topMargin = 60.roundPx()
        } else {
            layoutParams.topMargin = 55.roundPx()
        }
    }

}