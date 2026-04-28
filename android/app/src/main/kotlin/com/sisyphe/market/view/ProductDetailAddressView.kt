package com.sisyphe.market.view

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.app.ActivityCompat
import androidx.core.text.buildSpannedString
import androidx.fragment.app.FragmentManager
import com.amap.api.location.AMapLocation
import com.gaea.mixin.ViewModelAccessor
import com.gaea.mixin.ViewModelInjector
import com.sisyphe.framework.LoginJumpUtils
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.location
import com.sisyphe.framework.view.CitySlidDialogFragment
import com.sisyphe.gaea.entity.AreaEntity
import com.sisyphe.gaea.entity.GoodsEntity
import com.sisyphe.gaea.pojo.request.GetDeliveryInfoRequest
import com.sisyphe.gaea.pojo.response.UserAddressListResponseX
import com.sisyphe.mobile.databinding.LibMarketViewProductDetailAddressBinding
import com.sisyphe.market.dialog.ShippingAddressDialog
import com.sisyphe.toolkit.CommonConstant
import com.poseidon.Poseidon
import com.sisyphe.toolkit.roundPx
import com.sisyphe.toolkit.toast

/**
 * 商品详情-派送
 */
class ProductDetailAddressView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs), ViewModelAccessor by ViewModelInjector(context) {

    private val binding = LibMarketViewProductDetailAddressBinding.inflate(LayoutInflater.from(context), this, true)

    private var mFragmentManager: FragmentManager? = null
    private var mSkuCode: String? = null

    private val shippingAddressDialog = ShippingAddressDialog {
        if (it) {
            requestData()
        } else {
            selectCity()
        }
    }
    init {
        binding.libMarketViewProductDetailAddressContent.setRepeatClickListener {
            if (LoginJumpUtils.isLoginJump(context, false)) {
                mFragmentManager?.let {
                    if (!shippingAddressDialog.isAdded())
                        shippingAddressDialog.show(it, "ShippingAreaDialog")
                }
            } else {
                selectCity()
            }
        }
    }

    fun bindData(goodsEntity: GoodsEntity, skuCode: String, fragmentManager: FragmentManager) {
        mSkuCode = skuCode
        mFragmentManager = fragmentManager
        binding.root.apply {
            if(goodsEntity.skuPrimaryProperty.isNotEmpty()) {
                setPadding(16f.roundPx(), 0, 16f.roundPx(), 16f.roundPx())
            } else {
                setPadding(16f.roundPx(), 0, 16f.roundPx(), 12f.roundPx())
            }
        }
        binding.libMarketViewProductDetailAddressDivide.apply {
            visibility = if(goodsEntity.skuPrimaryProperty.isNotEmpty()) View.VISIBLE else View.INVISIBLE
        }
        binding.libMarketViewProductDetailAddressTitle.apply {
            val mLayoutParams: LayoutParams = layoutParams as LayoutParams
            if(goodsEntity.skuPrimaryProperty.isNotEmpty()) {
                mLayoutParams.setMargins(0, 10f.roundPx(), 0, 0)
            } else {
                mLayoutParams.setMargins(0, 12f.roundPx(), 0, 0)
            }
        }
        requestData()
    }

    private fun checkPermission(block: (Boolean, AMapLocation?) -> Unit) {
        if (PackageManager.PERMISSION_GRANTED == ActivityCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_FINE_LOCATION
            )
        ) {
            context.location {
                block.invoke(true, it)
            }
        } else {
            block.invoke(false, null)
        }
    }

    private fun requestData() {
        getRequestParams { params ->
            childrenHallViewModel.getDeliveryInfo(params).observeForever {
                it.response?.let { response ->
                    binding.libMarketViewProductDetailAddressContent.apply {
                        text = buildSpannedString {
                            if (response.data?.deliveryInfoResponse?.deliveryAreaDesc.isNullOrEmpty()) {
                                append("请选择配送区域")
                            } else {
                                append("至  ")
                                append(response.data?.deliveryInfoResponse?.deliveryAreaDesc ?: "")
                            }
                        }
                    }
                    binding.libMarketViewProductDetailAddressDescribe.apply {
                        visibility = if (response.data?.deliveryInfoResponse?.freightDesc.isNullOrEmpty()) {
                            View.GONE
                        } else {
                            View.VISIBLE
                        }
                        text = response.data?.deliveryInfoResponse?.freightDesc
                    }
                } ?: it.errorResponse?.let { errorResponse ->
                    context.toast(errorResponse.errorMessage)
                }
            }
        }
    }

    private fun getRequestParams(block: (GetDeliveryInfoRequest) -> Unit) {
        val addressEntity = Poseidon.getObject(CommonConstant.SpKey.SHIPPING_ADDRESS, UserAddressListResponseX.DataBean::class.java)
        val province = Poseidon.getObject(CommonConstant.SpKey.SHIPPING_AREA, AreaEntity::class.java)
        if (addressEntity != null || province != null) {
            val city = if (province?.child?.isNotEmpty() == true) province.child?.first() else null
            val area = if (city?.child?.isNotEmpty() == true) city.child?.first() else null
            val params = GetDeliveryInfoRequest(
                consigneeInfoRequest = GetDeliveryInfoRequest.ConsigneeInfoRequest(
                    addressId = addressEntity?.addressId,
                    address = addressEntity?.address,
                    cityId = addressEntity?.cityId?.toString() ?: city?.id,
                    cityName = addressEntity?.cityName ?: city?.name,
                    areaId = addressEntity?.areaId?.toString() ?: area?.id,
                    areaName = addressEntity?.areaName ?: area?.name,
                    provinceId = addressEntity?.provinceId?.toString() ?: province?.id,
                    provinceName = addressEntity?.provinceName ?: province?.name,
                ),
                goodsInfoRequest = GetDeliveryInfoRequest.GoodsInfoRequest(
                    skuCode = mSkuCode
                ),
            )
            block.invoke(params)
        } else {
            checkPermission { isGrant, aMapLocation ->
                val params = GetDeliveryInfoRequest(
                    goodsInfoRequest = GetDeliveryInfoRequest.GoodsInfoRequest(
                        skuCode = mSkuCode
                    ),
                )
                if (isGrant) {
                    params.locationInfoRequest = GetDeliveryInfoRequest.LocationInfoRequest(
                        provinceName = aMapLocation?.province,
                        lat = aMapLocation?.latitude?.toString(),
                        lng = aMapLocation?.longitude?.toString()
                    )
                    block.invoke(params)
                } else {
                    block.invoke(params)
                    /* 无权限 */
                }
            }
        }
    }

    /**
     * 选择城市区域
     */
    private fun selectCity() {
        val province = Poseidon.getObject(CommonConstant.SpKey.SHIPPING_AREA, AreaEntity::class.java)
        val city = province?.child?.firstOrNull()
        val county = city?.child?.firstOrNull()
        mFragmentManager?.let {
            CitySlidDialogFragment(province?.id ?: "", city?.id ?: "", county?.id ?: "", object : CitySlidDialogFragment.IDialogResultListener<String> {
                override fun onDataResult(result: String) {
                    val strAddress = result.split("&".toRegex()).toTypedArray()
                    Poseidon.putObject(
                        CommonConstant.SpKey.SHIPPING_AREA, AreaEntity(
                            id = strAddress[1],
                            name = strAddress[0],
                            child = mutableListOf(
                                AreaEntity(
                                    id = strAddress[3],
                                    name = strAddress[2],
                                    child = mutableListOf(
                                        AreaEntity(
                                            id = strAddress[5],
                                            name = strAddress[4],
                                        )
                                    )
                                )
                            )
                        )
                    )
                    Poseidon.clear(CommonConstant.SpKey.SHIPPING_ADDRESS)
                    requestData()
                }

            }, titleStr = "配送至").show(it, null)
        }
    }

}