package com.sisyphe.framework.utils

import com.sisyphe.gaea.pojo.response.UserAddressListResponseX


/**
 * 获取默认地址信息(目前适用于积分商品（实物）兑换)，筛选优先
 * 1、存在筛选值，不会理会默认值逻辑
 */
fun getDefaultAddressFilterFirst(
    addressBeans: MutableList<UserAddressListResponseX.DataBean>,
    queryAddressEntity: UserAddressListResponseX.DataBean? = null
): UserAddressListResponseX.DataBean? {
    var screenDefaultAddressEntity: UserAddressListResponseX.DataBean? = null
    if (queryAddressEntity != null) {
        //筛选匹配指定地址
        addressBeans.forEach { bean ->
            val iteratorAddressId = bean.addressId
            val queryAddressId = queryAddressEntity.addressId
            if (iteratorAddressId.isNotEmpty() && (queryAddressId.isNotEmpty()) && iteratorAddressId == queryAddressId) {
                screenDefaultAddressEntity = bean
                return@forEach
            }
        }
        //未查询到指定地址值，说明该地址已经不存在（已被移除），获取默认地址（有默认地址则返回默认值，无则返回第一条）
        if (screenDefaultAddressEntity == null) {
            screenDefaultAddressEntity = queryDefaultAddress(addressBeans)
        }
    } else {
        //直接查询默认地址（有默认地址则返回默认值，无则返回第一条）
        addressBeans.forEach { bean ->
            if (bean.isDefault == 1) {
                screenDefaultAddressEntity = bean
                return@forEach
            }
        }
        if (screenDefaultAddressEntity == null && addressBeans.size > 0) {
            screenDefaultAddressEntity = addressBeans[0]
        }
    }

    return screenDefaultAddressEntity
}

//查询默认地址（有默认地址则返回默认值，无则返回第一条）
private fun queryDefaultAddress(addressBeans: MutableList<UserAddressListResponseX.DataBean>): UserAddressListResponseX.DataBean? {
    var screenDefaultAddressEntity: UserAddressListResponseX.DataBean? = null
    addressBeans.forEach { bean ->
        if (bean.isDefault == 1) {
            screenDefaultAddressEntity = bean
            return@forEach
        }
    }
    if (screenDefaultAddressEntity == null && addressBeans.size > 0) {
        screenDefaultAddressEntity = addressBeans[0]
    }
    return screenDefaultAddressEntity
}