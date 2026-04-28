package com.sisyphe.gaea.pojo.mirror.request

import kotlinx.serialization.Serializable

@Serializable
data class CampaignMirrorStoreListRequest(var provinceAddressName: String, var cityAddressName: String)