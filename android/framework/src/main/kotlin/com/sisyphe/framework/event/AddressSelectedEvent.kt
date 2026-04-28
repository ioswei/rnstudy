package com.sisyphe.framework.event

import com.sisyphe.gaea.pojo.response.UserAddressListResponseX

class AddressSelectedEvent(
    var addressBean: UserAddressListResponseX.DataBean?,
    var addressBeans: MutableList<UserAddressListResponseX.DataBean>,
    var isSelected: Boolean
)