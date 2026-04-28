package com.sisyphe.framework.event

import com.sisyphe.gaea.pojo.response.UserAddressListResponseX

class AddressModifyEvent(
    var addressBean: UserAddressListResponseX.DataBean?,
)