package com.sisyphe.order.activity.view

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.recyclerview.widget.LinearLayoutManager
import com.sisyphe.gaea.entity.OrderType
import com.sisyphe.gaea.pojo.order.response.OfflineOrderDetailResponse
import com.sisyphe.order.activity.view.adapter.OfflineOrderDetailProductListExhibitionAdapter
import com.sisyphe.order.activity.view.adapter.OrderProductExhibitionEntity
import com.sisyphe.mobile.databinding.LibOrderLayoutOfflineOrderDetailProductListExhibitionBinding
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

/**
 * 线下订单详情商品展示控件
 */
@AndroidEntryPoint
class OfflineOrderDetailProductListExhibitionView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs) {

    private val binding = LibOrderLayoutOfflineOrderDetailProductListExhibitionBinding.inflate(LayoutInflater.from(context), this, true)

    @Inject
    lateinit var offlineOrderDetailProductListExhibitionAdapter: OfflineOrderDetailProductListExhibitionAdapter

    init {
        with(binding.libOrderLayoutOfflineOrderDetailProductListExhibitionRecyclerView) {
            layoutManager = LinearLayoutManager(context)
            adapter = offlineOrderDetailProductListExhibitionAdapter
        }
    }

    fun setData(offlineOrderDetailEntity: OfflineOrderDetailResponse.OfflineOrderDetailEntity) {

        val goodsList = offlineOrderDetailEntity.goodsList
        val askCardList = offlineOrderDetailEntity.askCardList
        val additionalList = offlineOrderDetailEntity.additionalList
        val giftList = offlineOrderDetailEntity.giftList

        val productExhibitionList = arrayListOf<OrderProductExhibitionEntity>()
        if (goodsList.isNotEmpty()) {
            goodsList.forEach {
                productExhibitionList.add(
                    if (offlineOrderDetailEntity.getOrderType() == OrderType.PRE_SALE_SELF_PICKUP) {
                        OrderProductExhibitionEntity(
                            productType = OrderProductExhibitionEntity.ProductType.PICK_UP,
                            pickUpEntity = it
                        )
                    } else {
                        OrderProductExhibitionEntity(
                            productType = OrderProductExhibitionEntity.ProductType.GOODS,
                            offlineOrderProductEntity = it
                        )
                    }

                )
            }
        } else if (askCardList.isNotEmpty()) {
            askCardList.forEach {
                productExhibitionList.add(
                    OrderProductExhibitionEntity(
                        productType = OrderProductExhibitionEntity.ProductType.ASK_CARD_SINGLE,
                        askCardEntity = it
                    )
                )
            }
        }

        if (additionalList.isNotEmpty()) {
            productExhibitionList.add(
                OrderProductExhibitionEntity(
                    productType = OrderProductExhibitionEntity.ProductType.TITLE,
                    title = "附加商品"
                )
            )

            additionalList.forEach {
                productExhibitionList.add(
                    OrderProductExhibitionEntity(
                        productType = OrderProductExhibitionEntity.ProductType.ADDITIONAL,
                        additionalEntity = it
                    )
                )
            }
        }

        if (giftList.isNotEmpty()) {
            productExhibitionList.add(
                OrderProductExhibitionEntity(
                    productType = OrderProductExhibitionEntity.ProductType.TITLE,
                    title = "赠品"
                )
            )
            giftList.forEach {
                productExhibitionList.add(
                    OrderProductExhibitionEntity(
                        productType = OrderProductExhibitionEntity.ProductType.GIFT,
                        giftEntity = it
                    )
                )
            }
        }

        offlineOrderDetailProductListExhibitionAdapter.insert(productExhibitionList)
    }

}