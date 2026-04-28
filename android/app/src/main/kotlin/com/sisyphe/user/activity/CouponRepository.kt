package com.sisyphe.user.activity

import com.gaea.ext.exec.entity.RemoteWrapResponse
import com.gaea.viewModel.CouponViewModel
import com.sisyphe.framework.ApplicationWrapper
import com.sisyphe.framework.Cache
import com.sisyphe.gaea.pojo.request.CouponListsRequest
import com.sisyphe.gaea.pojo.response.CouponResponseX
import javax.inject.Inject

class CouponRepository @Inject constructor(private val applicationWrapper: ApplicationWrapper) {

    private val couponViewModel = CouponViewModel(applicationWrapper.application)
    private var pageIndex = 1
    private val pageSize = 10

    suspend fun getCouponList(firstPage: Boolean = false, block: ((RemoteWrapResponse<CouponResponseX>) -> Unit)) {
        if (firstPage) {
            pageIndex = 1
        } else {
            pageIndex += 1
        }
        couponViewModel.couponList(
            CouponListsRequest(
                couponDonateStatus = 1,
                memberCode = Cache.userInfo?.userCode ?: "",
                pageNum = pageIndex,
                pageSize = pageSize
            )
        ).observeForever {
            block.invoke(it)
        }
    }

}