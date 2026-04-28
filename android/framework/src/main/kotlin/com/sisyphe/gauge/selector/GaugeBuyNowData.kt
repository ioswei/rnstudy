package com.sisyphe.gauge.selector

import com.alibaba.android.arouter.launcher.ARouter
import com.poseidon.Poseidon
import com.sisyphe.gaea.entity.shoppingcart.ProductBean
import com.sisyphe.gaea.entity.shoppingcart.ProductBean.SingleSkuGiftEntity
import com.sisyphe.gaea.pojo.response.UserAddressListResponseX
import com.sisyphe.gauge.selector.viewmodel.GaugeSelectorNewViewModel
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router

/**
 * 立即购买（
 * 包含组合和单商品
 *）
 */
class GaugeBuyNowData {

    /**
     * 立即购买
     * 购买之前需要做商品管控和购买检查
     */
    fun toBuyNow(gaugeSelectorViewModel: GaugeSelectorNewViewModel, confirmFrom: Int = 0) {
        if (gaugeSelectorViewModel.isCombo.value) {
            composeBuyNow(gaugeSelectorViewModel, confirmFrom)
        } else {
            normalButNow(gaugeSelectorViewModel, confirmFrom)
        }
    }

    /**
     * 普通商品立即购买
     */
    private fun normalButNow(
        gaugeSelectorViewModel: GaugeSelectorNewViewModel,
        confirmFrom: Int = 0
    ) {
        //得到活动赠品对象
        val activityList = gaugeSelectorViewModel.activityList
        val selectActivity = activityList.findLast {
            it.activityJoinStatus.value == "SELECTED"
        }

        //活动赠品数据
        val selectedGoodsSkuIdsLocal: ArrayList<String> = arrayListOf()
        selectActivity?.recGiftProductList?.forEach {
            selectedGoodsSkuIdsLocal.add(it.skuCode)
        }

        val productList = arrayListOf<ProductBean>()
        val productBean = ProductBean(
            spuCode = gaugeSelectorViewModel.nowChooseSpu,
            isAdvanceSale = gaugeSelectorViewModel.isPresale,
            skuId = gaugeSelectorViewModel.nowChooseSku.value,
            skuName = gaugeSelectorViewModel.localHeadData.value.title,
            imgUrl = gaugeSelectorViewModel.localHeadData.value.image,
            spuType = gaugeSelectorViewModel.spuType,
            quantity = gaugeSelectorViewModel.quantity.intValue,
            recommendAmount = gaugeSelectorViewModel.quantity.intValue,
            skuProperty = gaugeSelectorViewModel.salePropertyName.value,
            stockAmount = gaugeSelectorViewModel.purchaseLimitInfo.value.stock.value,
            activityCode = if (gaugeSelectorViewModel.perSingleReachGiftActivityList.size > 0
                && gaugeSelectorViewModel.perSingleReachGiftActivityList[0].activityJoinStatus == "USABLE"
            ) {
                /*如果选中活动为满赠或每满赠且未选择赠品，就移除活动code*/
                ""
            } else {
                selectActivity?.activityCode ?: ""
            },
            giftsSkuCodes = selectedGoodsSkuIdsLocal,
            goodsType = 1,
            //满赠券
            singleReachGiftProductInfo = if (gaugeSelectorViewModel.perSingleReachGiftActivityList.size > 0
                && gaugeSelectorViewModel.perSingleReachGiftActivityList[0].activityJoinStatus == "USABLE"
            ) {
                SingleSkuGiftEntity(
                    activityCode = gaugeSelectorViewModel.perSingleReachGiftActivityList[0].activityCode
                        ?: "",
                    giftProductList = gaugeSelectorViewModel.perSingleReachGiftActivityList[0].selectedGoods

                )
            } else {
                null
            },
            couponActivityInfoCode = selectActivity?.activityCode ?: "",

            activityInfoCode = if (selectActivity?.giftClaimedOut == true) {
                ""
            } else {
                selectActivity?.activityCode ?: ""
            },


            activityType = selectActivity?.activityType ?: ""
        )
        productBean.skuProperty = gaugeSelectorViewModel.salePropertyName.value
        productBean.price = gaugeSelectorViewModel.localHeadData.value.salePrice
        productBean.standardPrice = gaugeSelectorViewModel.localHeadData.value.standardPrice
        productList.add(productBean)
        selectActivity?.let { selectActivityItem ->
            selectActivityItem.recGiftProductList.forEach {
                val giftsBean = ProductBean(
                    activityCode = selectActivityItem.activityCode,
                    spuCode = it.spuCode,
                    appShowName = selectActivityItem.showText,
                    skuCode = it.skuCode,
                    skuId = it.skuCode,
                    skuName = selectActivityItem.activityCategoryName,
                    couponActivityInfoCode = selectActivity.activityCode,
                    recommendAmount = it.quantity,
                    giftTypeEnum = it.giftTypeEnum,
                    goodsType = 3,
                    isGift = true,
                )
                productList.add(giftsBean)
            }

        }

        val aRouter = ARouter.getInstance()
            .build(Router.ActivityScope.confirmOrderNewAct)
            .withParcelableArrayList(CommonConstant.BundleKey.PARCELABLE_JSON, productList)
        val address = Poseidon.getObject(
            CommonConstant.SpKey.SHIPPING_ADDRESS,
            UserAddressListResponseX.DataBean::class.java
        )
        address?.addressId?.let { it1 ->
            aRouter.withString(CommonConstant.BundleKey.ADDRESS_ID, it1)
        }
        aRouter.withInt(CommonConstant.BundleKey.CONFIRM_FROM, confirmFrom)
        aRouter.navigation()
        gaugeSelectorViewModel.isCloseGauge.value = true
    }

    /**
     * 组合商品立即购买
     */
    private fun composeBuyNow(
        gaugeSelectorViewModel: GaugeSelectorNewViewModel,
        confirmFrom: Int = 0
    ) {

        //得到活动赠品对象
        val activityList = gaugeSelectorViewModel.activityList
        val selectActivity = activityList.findLast {
            it.activityJoinStatus.value == "SELECTED"
        }

        //活动赠品数据
        val selectedGoodsSkuIdsLocal: ArrayList<String> = arrayListOf()
        selectActivity?.recGiftProductList?.forEach {
            selectedGoodsSkuIdsLocal.add(it.skuCode)
        }


        val position = gaugeSelectorViewModel.comboChooseListPosition.intValue
        val comboData = gaugeSelectorViewModel.comboInfoList[position]

        //包装组合数据
        val productBeanList: ArrayList<ProductBean> = arrayListOf()
        comboData.comboGroupList.forEachIndexed { _, comboGroupListEntity ->
            val productBean = ProductBean()
            productBean.comboName = comboData.comboName
            productBean.optionalNum = comboGroupListEntity.optionalNum
            productBean.comboGroupName = comboGroupListEntity.comboGroupName
            productBean.comboCode = comboData.comboCode
            productBean.comboGroupCode = comboGroupListEntity.comboGroupCode
            productBean.skuId = comboData.comboCode
            productBean.skuCode = comboGroupListEntity.comboGroupDetails[0].skuCode
            productBean.spuCode = comboGroupListEntity.comboGroupDetails[0].spuCode
            productBean.skuName = ""
            productBean.isAdvanceSale = gaugeSelectorViewModel.isPresale
            productBean.quantity = gaugeSelectorViewModel.quantity.intValue
            //满赠券
            productBean.singleReachGiftProductInfo =
                if (gaugeSelectorViewModel.perSingleReachGiftActivityList.size > 0
                    && gaugeSelectorViewModel.perSingleReachGiftActivityList[0].activityJoinStatus == "USABLE"
                ) {
                    SingleSkuGiftEntity(
                        activityCode = gaugeSelectorViewModel.singleReachGiftActivityList[0].activityCode,
                        giftProductList = gaugeSelectorViewModel.perSingleReachGiftActivityList[0].selectedGoods
                    )
                } else {
                    null
                }
            productBean.couponActivityInfoCode = ""
            productBean.activityInfoCode = if (selectActivity?.giftClaimedOut == true) {
                ""
            } else {
                selectActivity?.activityCode ?: ""
            }
            productBean.activityType = selectActivity?.activityType ?: ""
            productBeanList.add(productBean)
        }

        val productList = arrayListOf<ProductBean>()
        val productBean = ProductBean(
            skuProperty = gaugeSelectorViewModel.localHeadData.value.title,
            comboName = comboData.comboName,
            giftsSkuCodes = selectedGoodsSkuIdsLocal,
            skuName = comboData.comboName,
            comboPrice = comboData.comboPrice.toDouble(),
            activityCode = if (gaugeSelectorViewModel.perSingleReachGiftActivityList.size > 0
                && gaugeSelectorViewModel.perSingleReachGiftActivityList[0].activityJoinStatus == "USABLE"
            ) {
                /*如果选中活动为满赠或每满赠且未选择赠品，就移除活动code*/
                ""
            } else {
                selectActivity?.activityCode ?: ""
            },
            price = comboData.comboPrice,
            goodsTypeEnum = "COMBO",
            quantity = gaugeSelectorViewModel.quantity.intValue,
            skuCode = gaugeSelectorViewModel.nowChooseSku.value,
            recommendAmount = gaugeSelectorViewModel.quantity.intValue,
            skuId = gaugeSelectorViewModel.nowChooseSku.value,
            comboDetail = productBeanList,
            //满赠券
            singleReachGiftProductInfo = if (gaugeSelectorViewModel.perSingleReachGiftActivityList.size > 0
                && gaugeSelectorViewModel.perSingleReachGiftActivityList[0].activityJoinStatus == "USABLE"
            ) {
                SingleSkuGiftEntity(
                    activityCode = gaugeSelectorViewModel.perSingleReachGiftActivityList[0].activityCode
                        ?: "",
                    giftProductList = gaugeSelectorViewModel.perSingleReachGiftActivityList[0].selectedGoods
                )
            } else {
                null
            },
            couponActivityInfoCode = selectActivity?.activityCode ?: "",

            activityInfoCode = if (selectActivity?.giftClaimedOut == true) {
                ""
            } else {
                selectActivity?.activityCode ?: ""
            },
            activityType = selectActivity?.activityType ?: "",
        )
        productList.add(productBean)
        selectActivity?.let { selectActivityItem ->
            selectActivityItem.recGiftProductList.forEach {
                val giftsBean = ProductBean(
                    activityCode = selectActivityItem.activityCode,
                    spuCode = it.spuCode,
                    appShowName = selectActivityItem.showText,
                    skuCode = it.skuCode,
                    skuId = it.skuCode,
                    skuName = selectActivityItem.activityCategoryName,
                    recommendAmount = it.quantity,
                    giftTypeEnum = it.giftTypeEnum,
                    goodsType = 3,
                    isGift = true,
                )
                productList.add(giftsBean)
            }
        }

        val aRouter = ARouter.getInstance()
            .build(Router.ActivityScope.confirmOrderNewAct)
            .withParcelableArrayList(CommonConstant.BundleKey.PARCELABLE_JSON, productList)
        val address = Poseidon.getObject(
            CommonConstant.SpKey.SHIPPING_ADDRESS,
            UserAddressListResponseX.DataBean::class.java
        )
        address?.addressId?.let { it1 ->
            aRouter.withString(CommonConstant.BundleKey.ADDRESS_ID, it1)
        }
        aRouter.withInt(CommonConstant.BundleKey.CONFIRM_FROM, confirmFrom)
        aRouter.navigation()
        gaugeSelectorViewModel.isCloseGauge.value = true
    }

}