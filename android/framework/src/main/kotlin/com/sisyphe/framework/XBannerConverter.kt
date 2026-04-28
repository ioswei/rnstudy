package com.sisyphe.framework

import com.stx.xhb.androidx.entity.SimpleBannerInfo

class XBannerConverter {
    companion object {
        /**
         * 内部数据转换（XBanner只接受SimpleBannerInfo类型实体）
         */
        fun convertInternalData(urls: MutableList<String>): List<BannerInfo> {
            val bannerInfos = mutableListOf<BannerInfo>()
            urls.forEach { url ->
                bannerInfos.add(BannerInfo(imgUrl = url))
            }
            return bannerInfos
        }
    }

    data class BannerInfo(val imgUrl: String = "") : SimpleBannerInfo() {
        override fun getXBannerUrl(): String {
            return imgUrl
        }
    }

}