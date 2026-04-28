package com.sisyphe.market.fragment.view

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.util.AttributeSet
import android.view.LayoutInflater
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.app.ActivityCompat
import androidx.fragment.app.FragmentManager
import com.alibaba.android.arouter.launcher.ARouter
import com.amap.api.location.AMapLocation
import com.gaea.mixin.ViewModelAccessor
import com.gaea.mixin.ViewModelInjector
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.location
import com.sisyphe.framework.utils.MapUtils
import com.sisyphe.gaea.entity.GoodsEntity
import com.sisyphe.gaea.pojo.request.NearByShopRequest
import com.sisyphe.gaea.pojo.response.NearByShopResponse
import com.sisyphe.mobile.databinding.LibMarketLayoutProductDetailLocalCommonBinding
import com.sisyphe.market.dialog.NearbyStoresDialog
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.pick
import com.sisyphe.toolkit.toast

/**
 * 商品详情页规格选择、门店信息
 */
class ProductDetailLocalCommonView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs), ViewModelAccessor by ViewModelInjector(context) {
    private val binding = LibMarketLayoutProductDetailLocalCommonBinding.inflate(
        LayoutInflater.from(context),
        this,
        true
    )

    private var mGoodsEntity: GoodsEntity? = null


    /**
     * @param isShowTopLine 是否显示上面8dp 的分割 ，默认为显示
     */
    fun setData(
        skuCode: String,
        goodsEntity: GoodsEntity,
        fm: FragmentManager?,
        isShowTopLine: Boolean = true
    ) {
        mGoodsEntity = goodsEntity
        val arrayList = goodsEntity.goodsAggList.ifEmpty { goodsEntity.skus }
        val imageList = arrayList.pick { it.imgUrl }
        if (imageList.isNotEmpty()) {
            binding.libMarketLayoutProductDetailSpecLocalCommonLocalDiv.visibility = GONE
            binding.libMarketLayoutProductDetailSpecLocalCommonLocalDivLine.visibility = VISIBLE
        } else {
            if (isShowTopLine) {
                binding.libMarketLayoutProductDetailSpecLocalCommonLocalDiv.visibility = VISIBLE
            }
            binding.libMarketLayoutProductDetailSpecLocalCommonLocalDivLine.visibility = GONE
        }
        if (goodsEntity.skuPrimaryProperty.isNotEmpty()) {
            binding.libMarketLayoutProductDetailSpecLocalCommonLocalDiv.visibility = GONE
            binding.libMarketLayoutProductDetailSpecLocalCommonLocalDivLine.visibility = VISIBLE
        } else {
            if (isShowTopLine) {
                binding.libMarketLayoutProductDetailSpecLocalCommonLocalDiv.visibility = VISIBLE
            }
            binding.libMarketLayoutProductDetailSpecLocalCommonLocalDivLine.visibility = GONE
        }

        binding.libMarketLayoutProductDetailSpecLocalCommonLocalGrant.setRepeatClickListener {
            context.startActivity(Intent().apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                action = "android.settings.APPLICATION_DETAILS_SETTINGS"
                data = Uri.fromParts("package", context.packageName, null)
            })
        }

        dealStatus(spuCode = goodsEntity.spuCode, skuCode = skuCode)
    }

    private fun requestNearByShop(
        spuCode: String,
        skuCode: String,
        glatitude: Double,
        glongitude: Double
    ) {
        productViewModel.queryNearByShop(
            NearByShopRequest(
                spuCode = spuCode,
                skuCode = skuCode,
                glatitude = glatitude,
                glongitude = glongitude
            )
        ).observe(activity) {
            if ((it.response?.data?.size ?: 0) > 0) {
                val nearbyStores = it.response?.data
                val nearByStores2Stock = nearbyStores?.filter { bean -> bean.stock }

                val nearByShopInfo = if ((nearByStores2Stock?.size ?: 0) > 0) {
                    nearByStores2Stock?.minBy { bean -> bean.distance }
                } else {
                    null
                }
                binding.libMarketLayoutProductDetailSpecLocalCommonLocalAddress.apply {
                    //附近门店
                    text = if (nearByShopInfo?.showName.isNullOrEmpty()) {
                        setTextColor(Color.parseColor("#666666"))
                        "附近门店暂无库存"
                    } else {
                        setTextColor(Color.parseColor("#000000"))
                        nearByShopInfo?.showName
                    }
                }
                //注意：1.14.0暂时不上，门店找书未上线
                if (nearByShopInfo?.showName.isNullOrEmpty()) {
                    binding.libMarketLayoutProductDetailSpecLocalCommonLocalNavi.visibility = GONE
                    binding.libMarketLayoutProductDetailSpecLocalCommonLocalIndoorMap.visibility =
                        GONE
                } else {
                    binding.libMarketLayoutProductDetailSpecLocalCommonLocalNavi.visibility =
                        VISIBLE
                    binding.libMarketLayoutProductDetailSpecLocalCommonLocalIndoorMap.visibility =
                        VISIBLE
                }
                binding.libMarketLayoutProductDetailSpecLocalCommonLocalNavi.setRepeatClickListener {
                    // 唤起地图选择
                    nearByShopInfo?.let { info -> jumpSelectDialog(info) }
                }
                binding.libMarketLayoutProductDetailSpecLocalCommonLocalIndoorMap.setRepeatClickListener {
                    // 跳转室内地图（stationCode + skuCode 查询商品落位信息）
                    mGoodsEntity?.let {
                        jumpIndoorMap(
                            spuCode = spuCode,
                            skuCode = skuCode,
                            stationCode = nearByShopInfo?.stationCode ?: ""
                        )
                    }
                }

                //有无权限
                binding.libMarketLayoutProductDetailSpecLocalCommonLocalGrant.visibility = GONE

                binding.libMarketLayoutProductDetailSpecLocalCommonLocalNearbyBar.apply {
                    visibility = if (nearByShopInfo?.stock == true) {
                        VISIBLE
                    } else {
                        GONE
                    }
                    setRepeatClickListener {
                        // 附件门店跳转
                        val dialog = NearbyStoresDialog { shopInfo ->
                            // 跳转室内地图（stationCode + skuCode 查询商品落位信息）
                            mGoodsEntity?.let {
                                jumpIndoorMap(
                                    spuCode = spuCode,
                                    skuCode = skuCode,
                                    stationCode = shopInfo?.stationCode ?: "",
                                )
                            }
                        }
                        val data = Bundle()
                        data.putSerializable("nearByStores", nearbyStores)
                        dialog.arguments = data
                        dialog.show(activity.supportFragmentManager, "NearbyStoresDialog")
                    }
                }
            } else {
                binding.libMarketLayoutProductDetailSpecLocalCommonLocalAddress.apply {
                    //无门店
                    setTextColor(Color.parseColor("#666666"))
                    text = "附近暂无门店"
                }
                //有无货
                //binding.libMarketLayoutProductDetailSpecLocalCommonLocalStock.visibility = GONE
                //有无权限
                binding.libMarketLayoutProductDetailSpecLocalCommonLocalGrant.visibility = GONE
            }
        }
    }

    //处理定位位置门店状态
    private fun dealStatus(spuCode: String, skuCode: String) {
        binding.libMarketLayoutProductDetailSpecLocalCommonLocalAddress.apply {
            //无门店
            setTextColor(Color.parseColor("#666666"))
            text = "附近门店暂无库存"
        }
        //有无货
        //binding.libMarketLayoutProductDetailSpecLocalCommonLocalStock.visibility = GONE
        //有无权限
        binding.libMarketLayoutProductDetailSpecLocalCommonLocalGrant.visibility = GONE

        checkPermission { isGrant, aMapLocation ->
            if (isGrant) {
                val latitude = aMapLocation?.latitude ?: 0.0
                val longitude = aMapLocation?.longitude ?: 0.0
                requestNearByShop(
                    spuCode = spuCode,
                    skuCode = skuCode,
                    glatitude = latitude,
                    glongitude = longitude
                )
            } else {
                //无权限
                binding.libMarketLayoutProductDetailSpecLocalCommonLocalAddress.apply {
                    setTextColor(Color.parseColor("#666666"))
                    text = "授权位置信息可为您提供门店服务"
                }
                //有无货
                //binding.libMarketLayoutProductDetailSpecLocalCommonLocalStock.visibility = GONE
                //有无权限
                binding.libMarketLayoutProductDetailSpecLocalCommonLocalGrant.visibility = VISIBLE
            }
        }
    }

    /**
     * 选择地图弹窗
     */
    private fun jumpSelectDialog(nearByShopInfo: NearByShopResponse.NearByShopInfo) {
        val showName = nearByShopInfo.showName
        val blatitude = nearByShopInfo.blatitude.toString()
        val blongitude = nearByShopInfo.blongitude.toString()
        val latitude = nearByShopInfo.glatitude.toString()
        val longitude = nearByShopInfo.glongitude.toString()
        MapUtils.showMaps2Jump(context, showName, latitude, longitude, blatitude, blongitude)
    }

    /**
     * 跳转室内地图（stationCode + skuCode 查询商品落位信息）
     */
    private fun jumpIndoorMap(
        spuCode: String,
        skuCode: String,
        stationCode: String,
    ) {
        if (stationCode.isNotEmpty()) {
            //跳转室内地图（stationCode + skuCode 查询商品落位信息）
            ARouter.getInstance()
                .build(Router.ActivityScope.indoorMapShowActivity)
                .withString(CommonConstant.BundleKey.STATION_CODE, stationCode)
                .withString(CommonConstant.BundleKey.SPU_CODE, spuCode)
                .withBoolean(CommonConstant.BundleKey.COME_FROM_INFO, true)
                .navigation()
        } else {
            context.toast("无法获取站点编码")
        }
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

}
