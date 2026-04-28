package com.sisyphe.framework.widget

import android.content.Context
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.util.AttributeSet
import android.util.TypedValue
import android.view.LayoutInflater
import android.view.View
import androidx.constraintlayout.widget.ConstraintLayout
import com.sisyphe.framework.R
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.databinding.LibFrameworkLayoutMirrorStoreBillBrandStandardBinding
import com.sisyphe.framework.databinding.LibFrameworkLayoutMirrorStoreBillBrandTravelBinding
import com.sisyphe.framework.databinding.LibFrameworkLayoutMirrorStoreBillBrandWinWillBinding
import com.sisyphe.framework.databinding.LibFrameworkLibMirrorLayoutMirrorStoreBillBrandBinding
import com.sisyphe.framework.utils.MapUtils
import com.sisyphe.gaea.entity.StoreInfoEntity
import com.sisyphe.toolkit.px
import com.sisyphe.toolkit.roundPx
import java.util.Locale

class MirrorStoreBillBrandView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0
) : ConstraintLayout(context, attrs, defStyleAttr) {

    private val binding = LibFrameworkLibMirrorLayoutMirrorStoreBillBrandBinding.inflate(LayoutInflater.from(context), this, true)


    enum class SceneType {
        MIRROR_STORE,
        ORDER_DETAIL
    }

    fun updateDate(storeInfoEntity: StoreInfoEntity, sceneType: SceneType = SceneType.MIRROR_STORE) {
        when (storeInfoEntity.mirrorType) {
            StoreInfoEntity.MirrorType.DEFAULT -> {
                var standardBinding: LibFrameworkLayoutMirrorStoreBillBrandStandardBinding? = null
                if (binding.libFrameworkLayoutMirrorStoreBillBrandStandardViewStub.parent != null) {
                    val viewStub = binding.libFrameworkLayoutMirrorStoreBillBrandStandardViewStub.inflate()
                    standardBinding = LibFrameworkLayoutMirrorStoreBillBrandStandardBinding.bind(viewStub)
                }
                when (storeInfoEntity.stationType) {
                    StoreInfoEntity.StationType.GREEN,
                    StoreInfoEntity.StationType.CUSTOM,
                    StoreInfoEntity.StationType.FAST,
                    StoreInfoEntity.StationType.TOPIC -> {
                        standardBinding?.libFrameworkLayoutMirrorStoreBillBrandThemeView?.setBackgroundColor(Color.parseColor("#055621"))
                        standardBinding?.libFrameworkLayoutMirrorStoreBillBrandMaskView?.setImageResource(R.mipmap.lib_framework_layout_mirror_store_detail_header_green)
                        standardBinding?.libFrameworkLayoutMirrorStoreBillBrandFlagView?.setImageResource(R.mipmap.lib_framework_store_flag_green)
                    }

                    StoreInfoEntity.StationType.RED -> {
                        standardBinding?.libFrameworkLayoutMirrorStoreBillBrandThemeView?.setBackgroundColor(Color.parseColor("#710C00"))
                        standardBinding?.libFrameworkLayoutMirrorStoreBillBrandMaskView?.setImageResource(R.mipmap.lib_framework_layout_mirror_store_detail_header_red)
                        standardBinding?.libFrameworkLayoutMirrorStoreBillBrandFlagView?.setImageResource(R.mipmap.lib_framework_store_flag_red)
                    }

                    StoreInfoEntity.StationType.BLACK -> {
                        standardBinding?.libFrameworkLayoutMirrorStoreBillBrandThemeView?.setBackgroundColor(Color.parseColor("#1E1E1E"))
                        standardBinding?.libFrameworkLayoutMirrorStoreBillBrandMaskView?.setImageResource(R.mipmap.lib_framework_layout_mirror_store_detail_header_black)
                        standardBinding?.libFrameworkLayoutMirrorStoreBillBrandFlagView?.setImageResource(R.mipmap.lib_framework_store_flag_black)
                    }
                }

                standardBinding?.libFrameworkLayoutMirrorStoreBillBrandStoreName?.apply {
                    text = String.format("%s", storeInfoEntity.showName)
                    when {
                        10 >= storeInfoEntity.showName.length -> {
                            setTextSize(TypedValue.COMPLEX_UNIT_DIP, 20f)
                        }

                        10 < storeInfoEntity.showName.length -> {
                            setTextSize(TypedValue.COMPLEX_UNIT_DIP, 18f)
                        }

                        else -> {
                            setTextSize(TypedValue.COMPLEX_UNIT_DIP, 20f)
                        }
                    }
                }

                standardBinding?.libFrameworkLayoutMirrorStoreBillBrandTagContainer?.apply {
                    visibility = if (sceneType != SceneType.ORDER_DETAIL) {
                        View.VISIBLE
                    } else {
                        View.GONE
                    }
                }
                val age = storeInfoEntity.stationLvText
                standardBinding?.libFrameworkLayoutMirrorStoreBillBrandStoreAge?.apply {
                    visibility = if (age.isNotEmpty()) {
                        text = String.format(Locale.CHINA, "%s", age)
                        View.VISIBLE
                    } else {
                        View.GONE
                    }
                }

                val type = storeInfoEntity.stationTypeText
                if (type.isNotEmpty() && sceneType != SceneType.ORDER_DETAIL) {
                    val normalShape = GradientDrawable()
                    normalShape.setColor(Color.parseColor("#00000000"))
                    normalShape.cornerRadius = 28f.px()
                    val colorVal = when (storeInfoEntity.stationType) {
                        StoreInfoEntity.StationType.RED -> {
                            Color.parseColor("#C50000")
                        }

                        StoreInfoEntity.StationType.GREEN -> {
                            Color.parseColor("#046626")
                        }

                        StoreInfoEntity.StationType.BLACK -> {
                            Color.parseColor("#000000")
                        }

                        StoreInfoEntity.StationType.CUSTOM -> {
                            Color.parseColor("#EA6900")
                        }

                        StoreInfoEntity.StationType.TOPIC -> {
                            Color.parseColor("#0C83D5")
                        }

                        StoreInfoEntity.StationType.FAST -> {
                            Color.parseColor("#CC00511D")
                        }
                    }
                    normalShape.setStroke(0.5f.roundPx(), colorVal)
                    standardBinding?.libFrameworkLayoutMirrorStoreBillBrandStoreGender?.setTextColor(colorVal)
                    standardBinding?.libFrameworkLayoutMirrorStoreBillBrandStoreGender?.background = normalShape

                    standardBinding?.libFrameworkLayoutMirrorStoreBillBrandStoreGender?.apply {
                        visibility = View.VISIBLE
                        text = String.format(Locale.CHINA, "%s", type)
                    }
                } else {
                    standardBinding?.libFrameworkLayoutMirrorStoreBillBrandStoreGender?.visibility = View.GONE
                }

                standardBinding?.libFrameworkLayoutMirrorStoreBillBrandAddress?.apply {
                    text = String.format(
                        "%s",
                        if (sceneType == SceneType.ORDER_DETAIL) {
                            if (storeInfoEntity.provinceAddressName == storeInfoEntity.cityAddressName) {
                                /* 直辖市 */
                                storeInfoEntity.cityAddressName +
                                        storeInfoEntity.areaAddressName + storeInfoEntity.addressDetail
                            } else {
                                storeInfoEntity.provinceAddressName + storeInfoEntity.cityAddressName +
                                        storeInfoEntity.areaAddressName + storeInfoEntity.addressDetail
                            }
                        } else {
                            storeInfoEntity.addressDetail
                        }
                    )
                    setRepeatClickListener {
                        if (sceneType == SceneType.ORDER_DETAIL) {
                            goMap(storeInfoEntity)
                        }
                    }
                }
            }

            StoreInfoEntity.MirrorType.TRAVEL -> {
                var travelBinding: LibFrameworkLayoutMirrorStoreBillBrandTravelBinding? = null
                if (binding.libFrameworkLayoutMirrorStoreBillBrandTravelViewStub.parent != null) {
                    val viewStub = binding.libFrameworkLayoutMirrorStoreBillBrandTravelViewStub.inflate()
                    travelBinding = LibFrameworkLayoutMirrorStoreBillBrandTravelBinding.bind(viewStub)
                }

                travelBinding?.libFrameworkLayoutMirrorStoreBillBrandTravelStoreName?.text = String.format("%s", storeInfoEntity.showName)
                travelBinding?.libFrameworkLayoutMirrorStoreBillBrandTravelStoreAddress?.apply {
                    text = String.format(
                        "%s",
                        if (sceneType == SceneType.ORDER_DETAIL) {
                            if (storeInfoEntity.provinceAddressName == storeInfoEntity.cityAddressName) {
                                /* 直辖市 */
                                storeInfoEntity.cityAddressName +
                                        storeInfoEntity.areaAddressName + storeInfoEntity.addressDetail
                            } else {
                                storeInfoEntity.provinceAddressName + storeInfoEntity.cityAddressName +
                                        storeInfoEntity.areaAddressName + storeInfoEntity.addressDetail
                            }
                        } else {
                            storeInfoEntity.addressDetail
                        }
                    )
                    setRepeatClickListener {
                        if (sceneType == SceneType.ORDER_DETAIL) {
                            goMap(storeInfoEntity)
                        }
                    }
                }
            }

            StoreInfoEntity.MirrorType.WINWILL -> {
                var winWillBinding: LibFrameworkLayoutMirrorStoreBillBrandWinWillBinding? = null
                if (binding.libFrameworkLayoutMirrorStoreBillBrandWinWillViewStub.parent != null) {
                    val viewStub = binding.libFrameworkLayoutMirrorStoreBillBrandWinWillViewStub.inflate()
                    winWillBinding = LibFrameworkLayoutMirrorStoreBillBrandWinWillBinding.bind(viewStub)
                }

                winWillBinding?.libFrameworkLayoutMirrorStoreBillBrandWinWillAddress?.apply {
                    text = String.format(
                        "%s",
                        if (sceneType == SceneType.ORDER_DETAIL) {
                            if (storeInfoEntity.provinceAddressName == storeInfoEntity.cityAddressName) {
                                /* 直辖市 */
                                storeInfoEntity.cityAddressName +
                                        storeInfoEntity.areaAddressName + storeInfoEntity.addressDetail
                            } else {
                                storeInfoEntity.provinceAddressName + storeInfoEntity.cityAddressName +
                                        storeInfoEntity.areaAddressName + storeInfoEntity.addressDetail
                            }
                        } else {
                            storeInfoEntity.addressDetail
                        }
                    )
                    setRepeatClickListener {
                        if (sceneType == SceneType.ORDER_DETAIL) {
                            goMap(storeInfoEntity)
                        }
                    }
                }
            }
        }

        when (sceneType) {
            SceneType.MIRROR_STORE -> {

            }

            SceneType.ORDER_DETAIL -> {

            }
        }
    }

    /**
     * 跳转地图
     */
    private fun goMap(storeInfoEntity: StoreInfoEntity) {
        MapUtils.showMaps2Jump(
            context,
            storeInfoEntity.showName,
            storeInfoEntity.glatitude.toString(),
            storeInfoEntity.glongitude.toString(),
            storeInfoEntity.blatitude.toString(),
            storeInfoEntity.blongitude.toString()
        )
    }

}