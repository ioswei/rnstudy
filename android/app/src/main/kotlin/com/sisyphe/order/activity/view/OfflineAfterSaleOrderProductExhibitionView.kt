package com.sisyphe.order.activity.view

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.recyclerview.widget.LinearLayoutManager
import com.alibaba.android.arouter.launcher.ARouter
import com.sisyphe.framework.jumpGoodsDetails
import com.sisyphe.gaea.pojo.order.response.OfflineAfterSaleOrderRecordEntity
import com.sisyphe.gaea.pojo.order.response.OrderProductType
import com.sisyphe.mobile.databinding.LibOrderIbOrderLayoutOfflineAfterSaleOrderProductExhibitionBinding
import com.sisyphe.order.activity.view.adapter.OfflineAfterSaleDetailProductExhibitionAdapter
import com.sisyphe.order.activity.view.adapter.OrderProductExhibitionEntity
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

/**
 * 线下售后单详情商品展示控件
 */
@AndroidEntryPoint
class OfflineAfterSaleOrderProductExhibitionView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs) {

    private val binding = LibOrderIbOrderLayoutOfflineAfterSaleOrderProductExhibitionBinding.inflate(LayoutInflater.from(context), this, true)

    @Inject
    lateinit var offlineAfterSaleDetailProductExhibitionAdapter: OfflineAfterSaleDetailProductExhibitionAdapter

    init {
        with(binding.libOrderIbOrderLayoutOfflineAfterSaleOrderProductExhibitionRecyclerView) {
            layoutManager = LinearLayoutManager(context)
        }
    }

    fun setData(offlineAfterSaleOrderRecordEntity: OfflineAfterSaleOrderRecordEntity, scene: Scene) {
        when (scene) {
            Scene.AFTER_SALE_ORDER_LIST -> {
                offlineAfterSaleDetailProductExhibitionAdapter.apply {
                    setOnItemClick {
                        ARouter.getInstance().build(Router.ActivityScope.offlineAfterSaleOrderDetail)
                            .withString(CommonConstant.BundleKey.AFTER_SALE_ORDERNO, offlineAfterSaleOrderRecordEntity.afterSaleOrderCode)
                            .navigation()
                    }
                }
            }

            Scene.AFTER_SALE_ORDER_DETAIL -> {
                offlineAfterSaleDetailProductExhibitionAdapter.apply {
                    setOnItemClick { offlineOrderProductEntity ->
                        if (null != offlineOrderProductEntity) {
                            when (offlineOrderProductEntity.firstCategory) {
                                // 图书
                                OrderProductType.BK -> {
                                    jumpGoodsDetails(
                                        spuCode = offlineOrderProductEntity.spuCode,
                                        isGift = 1 == offlineOrderProductEntity.openSearch
                                    )
                                }
                                // 文创
                                OrderProductType.BA -> {
                                    jumpGoodsDetails(
                                        spuCode = offlineOrderProductEntity.spuCode,
                                        isGift = 1 == offlineOrderProductEntity.openSearch
                                    )
                                }

                                else -> {}
                            }
                        }
                    }
                }
            }
        }
        binding.libOrderIbOrderLayoutOfflineAfterSaleOrderProductExhibitionRecyclerView.apply {
            adapter = offlineAfterSaleDetailProductExhibitionAdapter
        }

        val productExhibitionList = arrayListOf<OrderProductExhibitionEntity>()

        val goodsList = offlineAfterSaleOrderRecordEntity.goodsList
        val askCardList = offlineAfterSaleOrderRecordEntity.askCardList
        val additionalList = offlineAfterSaleOrderRecordEntity.additionalList
        val giftList = offlineAfterSaleOrderRecordEntity.giftList
        if (goodsList.isNotEmpty()) {
            goodsList.forEach {
                productExhibitionList.add(
                    OrderProductExhibitionEntity(
                        productType = OrderProductExhibitionEntity.ProductType.GOODS,
                        offlineOrderProductEntity = it
                    )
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

        offlineAfterSaleDetailProductExhibitionAdapter.insert(productExhibitionList, scene)
    }

    enum class Scene {
        AFTER_SALE_ORDER_LIST,
        AFTER_SALE_ORDER_DETAIL,
    }

}