package com.sisyphe.gaea.pojo.response

import android.os.Parcelable
import com.gaea.ext.exec.entity.SuperResponse
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable

@Serializable
class AddressShippingAllResponse(var data: DataBean? = null) : SuperResponse() {

    @Serializable
    @Parcelize
    class DataBean(
        /**
         * 原订单收货地址
         */
        var originOrderConsigneeInfo: UserAddressListResponseX.DataBean? = null,
        /**
         * 可用收货地址
         */
        var availableAddresses: MutableList<UserAddressListResponseX.DataBean> = mutableListOf(),
        /**
         * 不可用收货地址
         */
        var unavailableAddresses: MutableList<UserAddressListResponseX.DataBean> = mutableListOf(),
    ) : Parcelable
}