package com.sisyphe.market.activity.view

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import androidx.constraintlayout.widget.ConstraintLayout
import com.gaea.viewModel.ProductViewModel
import com.sisyphe.framework.LoginJumpUtils
import com.sisyphe.gaea.pojo.request.QueryPurchaseLimitBySkuRequest
import com.sisyphe.gaea.pojo.response.QueryPurchaseLimitBySkuResponse
import com.sisyphe.mobile.databinding.LibMarketViewLimitBuyHintBinding
import com.sisyphe.toolkit.toast
import dagger.hilt.android.AndroidEntryPoint

/**
 * 选规格弹窗-限购提示
 */
@AndroidEntryPoint
class SpecsChoiceLimitBuyHintView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs) {

    private var binding = LibMarketViewLimitBuyHintBinding.inflate(LayoutInflater.from(context), this, true)

    /**
     * 可够数量，库存数量 回调
     */
    private var numBlock: ((Int, Int) -> Unit) = { _, _ -> }

    /**
     * 刷新(商品详情)并结束(当前弹框) 回调
     */
    private var refreshBlock: (() -> Unit) = {}

    private var productViewModel: ProductViewModel? = null

    /**
     * 结束(当前弹框) 回调
     */
    private var dismissBlock: (() -> Unit) = {}

    init {
        this.visibility = View.GONE
    }

    /**
     * 设置数据
     * @param skuCode skuCode
     * @param refreshBlock 刷新(商品详情)并结束(当前弹框) 回调
     * @param numBlock 可够数量，库存数量 回调
     * @param dismissBlock 结束(当前弹框) 回调
     */
    fun setData(
        skuCode: String,
        presaleId: String,
        productViewModel: ProductViewModel,
        refreshBlock: (() -> Unit) = {},
        numBlock: ((Int, Int) -> Unit) = { _, _ -> },
        dismissBlock: (() -> Unit) = {}
    ) {
        this.productViewModel = productViewModel
        this.refreshBlock = refreshBlock
        this.numBlock = numBlock
        this.dismissBlock = dismissBlock
        queryPurchaseLimitBySku(skuCode, presaleId)
    }

    /**
     * 设置数据
     * @param data 限购信息
     */
    fun setDataNew(
        data: QueryPurchaseLimitBySkuResponse.DataBean,
    ) {
        setViewData(data)
    }

    /**
     * 请求限购信息
     */
    private fun queryPurchaseLimitBySku(skuCode: String, presaleId: String) {
        val params = QueryPurchaseLimitBySkuRequest(
            skuCode = skuCode,
            presaleId = presaleId,
        )
        productViewModel?.queryPurchaseLimitBySku(params)?.observeForever {
            it.response?.let { response ->
                setViewData(response.data)
            } ?: it.errorResponse?.let { errorResponse ->
                visibility = View.GONE
                when (errorResponse.errorType) {
                    200102, 200105 -> {
                        /* 预售活动已结束, 预售订阅失败 */
                        refreshBlock.invoke()
                    }
                    200103, 200104 -> {
                        /* 已超过预购限制数量,数量超过预售库存范围 */
                        queryPurchaseLimitBySku(skuCode, presaleId)
                    }
                    200106 -> {
                        /* 预售活动未开始 */
                        dismissBlock.invoke()
                    }
                }
                context.toast(errorResponse.errorMessage)
            }
        }
    }

    /**
     * 设置界面数据
     */
    private fun setViewData(dataBean: QueryPurchaseLimitBySkuResponse.DataBean) {
        if ((dataBean.limit) <= 0) {
            visibility = GONE
        } else {
            visibility = VISIBLE
            binding.libMarketViewLimitBuyHintContent.apply {
                text = if (LoginJumpUtils.isLoginJump(context, false)) {
                    String.format("限购：每个用户可购买最大数量为%d（已购买%d）", dataBean.limit, dataBean.purchased)
                } else {
                    String.format("限购：每个用户可购买最大数量为%d", dataBean.limit)
                }
            }
            var canBuyNum = (dataBean.limit) - (dataBean.purchased)
            if (canBuyNum > (dataBean.stock)) {
                canBuyNum = (dataBean.stock)
            }
            numBlock.invoke(canBuyNum, dataBean.stock)
        }
    }

}