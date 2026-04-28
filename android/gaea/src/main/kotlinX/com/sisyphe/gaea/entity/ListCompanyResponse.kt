package com.sisyphe.gaea.entity

import com.gaea.ext.exec.entity.SuperResponse
import kotlinx.serialization.Serializable

@Serializable
data class ListCompanyResponse(var data: MutableList<CompanyBean> = mutableListOf()) : SuperResponse() {

    @Serializable
    data class CompanyBean(
        /**
         * 银行账户
         */
        var buyerAccount: String = "",
        /**
         * 企业地址
         */
        var buyerAddress: String = "",
        /**
         * 开户银行
         */
        var buyerBank: String = "",
        /**
         * 发票抬头
         */
        var buyerName: String = "",
        /**
         * 纳税人识别号
         */
        var buyerTaxpayerId: String = "",
        /**
         * 企业电话
         */
        var buyerTel: String = "",
    )

}