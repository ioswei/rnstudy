package com.sisyphe.order.activity.view

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.fragment.app.viewModels
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.LottieConstants
import com.airbnb.lottie.compose.animateLottieCompositionAsState
import com.airbnb.lottie.compose.rememberLottieComposition
import com.gaea.ext.exec.entity.RemoteWrapResponse
import com.gaea.viewModel.ProductViewModel
import com.gaea.viewModel.ShoppingCartViewModel
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.view.FailedView
import com.sisyphe.framework.widget.BaseDialogFragment
import com.sisyphe.gaea.entity.GoodsActivityEntity
import com.sisyphe.gaea.pojo.request.CartExecuteCommandRequest
import com.sisyphe.gaea.pojo.request.GoodsActivitySkuListRequest
import com.sisyphe.gaea.pojo.response.GoodsSkuActivityListResponse
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibOrderDialogShoppingCartActionBinding
import com.sisyphe.order.activity.shopping.listener.SimpleToShoppingCartItemListener
import com.sisyphe.toolkit.toast
import dagger.hilt.android.AndroidEntryPoint

/**
 * 商品详情-活动列表
 */
@AndroidEntryPoint
class ActivityPreferentialDialog(
    var spuCode: String = "",
    var _id: String = "",
    var _skuId: String = "",
    var _quantity: Int = 0,
    var _activityCode: String = "",
    var addressId: String = "",
    var isCombo: Boolean = false,
    var switchActionListener: SimpleToShoppingCartItemListener
) : BaseDialogFragment() {

    private val productViewModel: ProductViewModel by viewModels()

    private val shoppingCartViewModel: ShoppingCartViewModel by viewModels()

    private var binding: LibOrderDialogShoppingCartActionBinding? = null

    private var activityEntity: GoodsActivityEntity? = null

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        binding = LibOrderDialogShoppingCartActionBinding.inflate(inflater, container, false)
        return binding?.root
    }

    override fun onViewStateRestored(savedInstanceState: Bundle?) {
        super.onViewStateRestored(savedInstanceState)

        binding?.libOrderDialogShoppingCartActionLoading?.apply {
            setContent {
                Box(
                    modifier = Modifier
                        .size(64.dp),
                    contentAlignment = Alignment.Center
                ) {
                    val composition by rememberLottieComposition(LottieCompositionSpec.RawRes(R.raw.book_flipping_green))
                    val progress by animateLottieCompositionAsState(composition, iterations = LottieConstants.IterateForever)
                    LottieAnimation(
                        composition = composition, progress = { progress }, modifier = Modifier
                            .size(48.dp)
                            .align(Alignment.Center)
                            .padding(bottom = 16.dp)
                    )
                }
            }
        }

        binding?.libOrderDialogShoppingCartActionPreferential?.setBackBlock {
            // 要切换的活动
            activityEntity = it
        }

        binding?.libOrderDialogShoppingCartActionCommit?.setRepeatClickListener {
            activityEntity?.let { requestSwitchAction(mutableListOf(it)) }
        }

        requestPreferentialList(_skuId, _activityCode)
    }

    /**
     * 获取活动列表
     */
    private fun requestPreferentialList(skuCode: String, activityCode: String) {
        binding?.libOrderDialogShoppingCartActionLoading?.visibility = View.VISIBLE

        productViewModel.querySkuActivityListInfo(
            GoodsActivitySkuListRequest(
                skuCode = skuCode,
                quantity = _quantity,
                goodsTypeEnum = if (isCombo) "COMBO" else "SKU"
            )
        ).observe(viewLifecycleOwner) { response ->
            when (response) {
                is RemoteWrapResponse.Error -> {
                    context?.toast(response.errorResponse?.errorMessage)
                }

                is RemoteWrapResponse.Success -> {
                    response.response?.apply {
                        formatActivityListData(this, activityCode)
                    }
                }
            }
            binding?.libOrderDialogShoppingCartActionLoading?.visibility = View.GONE
        }
    }

    /**
     * 整理活动数据
     */
    private fun formatActivityListData(response: GoodsSkuActivityListResponse, activityCode: String) {
        if (response.data.activityList.isNotEmpty()) {
            binding?.libOrderDialogShoppingCartActionPreferential?.visibility = View.VISIBLE
            binding?.libOrderDialogShoppingCartActionPreferential?.setActivityCode(activityCode)
            binding?.libOrderDialogShoppingCartActionPreferential?.refresh(response.data.activityList)
        } else {
            binding?.libOrderDialogShoppingCartActionPreferential?.visibility = View.GONE
            binding?.libOrderDialogShoppingCartActionFailed?.setFailedType(FailedView.V2_NO_DATA)
        }
    }

    private fun requestSwitchAction(entities: MutableList<GoodsActivityEntity>) {
        val goodsList = mutableListOf<CartExecuteCommandRequest.CartExecuteCommandGoods>()
        entities.forEach { entity ->
            goodsList.add(
                CartExecuteCommandRequest.CartExecuteCommandGoods(
                    activityCode = entity.activityCode,
                    cartId = _id,
                    skuCode = _skuId,
                    spuCode = spuCode,
                    quantity = _quantity,
                )
            )
        }

        binding?.libOrderDialogShoppingCartActionLoading?.visibility = View.VISIBLE

        shoppingCartViewModel.cartExecuteCommand(
            CartExecuteCommandRequest(
                buggyExecuteCommandEnum = CartExecuteCommandRequest.BuggyExecuteCommand.CHANGE_MARKETING_ACTIVITY_COMMAND,
                goodsList = goodsList,
                responseResult = true,
                addressId = addressId,
            )
        ).observe(viewLifecycleOwner) { response ->
            when (response) {
                is RemoteWrapResponse.Error -> {
                    context?.toast(response.errorResponse?.errorMessage)
                }

                is RemoteWrapResponse.Success -> {
                    switchActionListener.refreshShoppingCartProductList(response.response?.data?.id, response.response?.data)
                }
            }

            binding?.libOrderDialogShoppingCartActionLoading?.visibility = View.GONE
            dismiss()
        }
    }

}