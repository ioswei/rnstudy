package com.sisyphe.order.activity.view.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.RecyclerView.ViewHolder
import com.sisyphe.framework.appendAuthorName
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.jumpGoodsDetails
import com.sisyphe.gaea.pojo.order.response.OfflineOrderProductEntity
import com.sisyphe.gaea.pojo.order.response.OrderProductType
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibOrderAdapterOfflineOrderDetailProductExhibitionAdditionalBinding
import com.sisyphe.mobile.databinding.LibOrderAdapterOfflineOrderDetailProductExhibitionAskCardBinding
import com.sisyphe.mobile.databinding.LibOrderAdapterOfflineOrderDetailProductExhibitionGiftBinding
import com.sisyphe.mobile.databinding.LibOrderAdapterOfflineOrderDetailProductExhibitionGoodsBinding
import com.sisyphe.mobile.databinding.LibOrderAdapterOfflineOrderDetailProductExhibitionTitleBinding
import com.sisyphe.mobile.databinding.LibOrderAdapterOfflineOrderDetailProductPickUpBinding
import dagger.hilt.android.qualifiers.ActivityContext
import javax.inject.Inject

/**
 * 线下订单商品展示列表
 */
class OfflineOrderDetailProductListExhibitionAdapter @Inject constructor(@ActivityContext private val context: Context) : RecyclerView.Adapter<ViewHolder>() {

    private val arrayList = arrayListOf<OrderProductExhibitionEntity>()

    override fun getItemViewType(position: Int): Int {
        return arrayList[position].productType.code
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return when (viewType) {
            OrderProductExhibitionEntity.ProductType.GOODS.code -> {
                GoodsHolder(LibOrderAdapterOfflineOrderDetailProductExhibitionGoodsBinding.inflate(LayoutInflater.from(parent.context), parent, false))
            }

            OrderProductExhibitionEntity.ProductType.ASK_CARD_SINGLE.code,
            OrderProductExhibitionEntity.ProductType.ASK_CARD_BATCH.code -> {
                AskCardSingleHolder(LibOrderAdapterOfflineOrderDetailProductExhibitionAskCardBinding.inflate(LayoutInflater.from(parent.context), parent, false))
            }

            OrderProductExhibitionEntity.ProductType.ADDITIONAL.code -> {
                AdditionalHolder(LibOrderAdapterOfflineOrderDetailProductExhibitionAdditionalBinding.inflate(LayoutInflater.from(parent.context), parent, false))
            }

            OrderProductExhibitionEntity.ProductType.GIFT.code -> {
                GiftHolder(LibOrderAdapterOfflineOrderDetailProductExhibitionGiftBinding.inflate(LayoutInflater.from(parent.context), parent, false))
            }

            OrderProductExhibitionEntity.ProductType.PICK_UP.code -> {
                PickUpHolder(LibOrderAdapterOfflineOrderDetailProductPickUpBinding.inflate(LayoutInflater.from(parent.context), parent, false))
            }

            OrderProductExhibitionEntity.ProductType.TITLE.code -> {
                TitleHolder(LibOrderAdapterOfflineOrderDetailProductExhibitionTitleBinding.inflate(LayoutInflater.from(parent.context), parent, false))
            }

            else -> {
                EmptyHolder(View(context))
            }
        }
    }

    override fun getItemCount(): Int {
        return arrayList.size
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val bean = arrayList[position]
        when (holder) {
            is GoodsHolder -> {
                val offlineOrderProductEntity = bean.offlineOrderProductEntity
                holder.binding.libOrderAdapterOfflineOrderDetailProductExhibitionGoodsCover.apply {
                    setImageUrl(
                        url = offlineOrderProductEntity?.imgUrl,
                        localDrawableRes = getDrawableRes(offlineOrderProductEntity),
                        spuType = when (offlineOrderProductEntity?.showStyleType) {
                            // 文创
                            2 -> 3
                            else -> 0
                        },
                        placeDrawableRes = getDrawableRes(offlineOrderProductEntity),
                        errorDrawableRes = getDrawableRes(offlineOrderProductEntity),
                        isChildrenHall = false
                    )
                    if (offlineOrderProductEntity?.showStyleType == 2) {
                        // 文创
                        setShowStyleTwo(3)
                    }
                }
                holder.binding.root.setRepeatClickListener {
                    jumpProduct(offlineOrderProductEntity)
                }

                holder.binding.libOrderAdapterOfflineOrderDetailProductExhibitionGoodsTitle.text = String.format("%s", offlineOrderProductEntity?.name)
                holder.binding.libOrderAdapterOfflineOrderDetailProductExhibitionGoodsNumber.text = String.format("x%d", offlineOrderProductEntity?.num)

                val authorAdapter = offlineOrderProductEntity?.authorAdapter
                if (authorAdapter.appendAuthorName().isNotEmpty()) {
                    holder.binding.libOrderAdapterOfflineOrderDetailProductExhibitionGoodsAuthor.text = String.format("%s", authorAdapter.appendAuthorName())

                    holder.binding.libOrderAdapterOfflineOrderDetailProductExhibitionGoodsAuthor.visibility = View.VISIBLE
                } else {
                    holder.binding.libOrderAdapterOfflineOrderDetailProductExhibitionGoodsAuthor.visibility = View.GONE
                }

                val press = offlineOrderProductEntity?.publisherName
                if (true == press?.isNotEmpty()) {
                    holder.binding.libOrderAdapterOfflineOrderDetailProductExhibitionGoodsPress.text = String.format("%s", press)

                    holder.binding.libOrderAdapterOfflineOrderDetailProductExhibitionGoodsPress.visibility = View.VISIBLE
                } else {
                    holder.binding.libOrderAdapterOfflineOrderDetailProductExhibitionGoodsPress.visibility = View.GONE
                }

                val attributeName = offlineOrderProductEntity?.specsName
                if (true == attributeName?.isNotEmpty()) {
                    holder.binding.libOrderAdapterOfflineOrderDetailProductExhibitionGoodsAttribute.text = String.format("%s", attributeName)

                    holder.binding.libOrderAdapterOfflineOrderDetailProductExhibitionGoodsAttribute.visibility = View.VISIBLE
                } else {
                    holder.binding.libOrderAdapterOfflineOrderDetailProductExhibitionGoodsAttribute.visibility = View.GONE
                }

                holder.binding.libOrderAdapterOfflineOrderDetailProductExhibitionGoodsPrice.text = String.format("%.2f", offlineOrderProductEntity?.originalPrice)

                if (OfflineOrderProductEntity.AfterOrderStatus.AFTER_SALE_SUCCESS == offlineOrderProductEntity?.afterOrderStatus) {
                    holder.binding.libOrderAdapterOfflineOrderDetailProductExhibitionGoodsAfterSaleStatus.visibility = View.VISIBLE
                } else {
                    holder.binding.libOrderAdapterOfflineOrderDetailProductExhibitionGoodsAfterSaleStatus.visibility = View.GONE
                }
            }

            is AskCardSingleHolder -> {
                val askCardEntity = bean.askCardEntity

                holder.binding.libOrderAdapterOfflineOrderDetailProductExhibitionAskCardPrice.text = String.format("%.2f", askCardEntity?.amount)
                holder.binding.libOrderAdapterOfflineOrderDetailProductExhibitionAskCardCardCode.text = String.format("%s", askCardEntity?.cardCode)
                holder.binding.libOrderAdapterOfflineOrderDetailProductExhibitionAskCardNumber.text = String.format("x%d", askCardEntity?.num)
            }

            is AdditionalHolder -> {
                val additionalEntity = bean.additionalEntity
                holder.binding.libOrderAdapterOfflineOrderDetailProductExhibitionAdditionalCover.setImageUrl(
                    url = additionalEntity?.imgUrl,
                    localDrawableRes = getDrawableRes(additionalEntity),
                    spuType = 0,
                    placeDrawableRes = getDrawableRes(additionalEntity),
                    errorDrawableRes = getDrawableRes(additionalEntity),
                    isChildrenHall = false
                )
                holder.binding.root.setRepeatClickListener {
                    jumpProduct(additionalEntity)
                }
                holder.binding.libOrderAdapterOfflineOrderDetailProductExhibitionAdditionalTitle.text = String.format("%s", additionalEntity?.name)
                holder.binding.libOrderAdapterOfflineOrderDetailProductExhibitionAdditionalNumber.text = String.format("x%d", additionalEntity?.num)

                val authorAdapter = additionalEntity?.authorAdapter
                if (authorAdapter.appendAuthorName().isNotEmpty()) {
                    holder.binding.libOrderAdapterOfflineOrderDetailProductExhibitionAdditionalAuthor.text = String.format("%s", authorAdapter.appendAuthorName())

                    holder.binding.libOrderAdapterOfflineOrderDetailProductExhibitionAdditionalAuthor.visibility = View.VISIBLE
                } else {
                    holder.binding.libOrderAdapterOfflineOrderDetailProductExhibitionAdditionalAuthor.visibility = View.GONE
                }

                val press = additionalEntity?.publisherName
                if (true == press?.isNotEmpty()) {
                    holder.binding.libOrderAdapterOfflineOrderDetailProductExhibitionAdditionalPress.text = String.format("%s", press)

                    holder.binding.libOrderAdapterOfflineOrderDetailProductExhibitionAdditionalPress.visibility = View.VISIBLE
                } else {
                    holder.binding.libOrderAdapterOfflineOrderDetailProductExhibitionAdditionalPress.visibility = View.GONE
                }


                holder.binding.libOrderAdapterOfflineOrderDetailProductExhibitionAdditionalPrice.text = String.format("%s", additionalEntity?.originalPrice)

                holder.binding.libOrderAdapterOfflineOrderDetailProductExhibitionAdditionalAfterSaleStatus.visibility = View.VISIBLE

                if (OfflineOrderProductEntity.AfterOrderStatus.AFTER_SALE_SUCCESS == additionalEntity?.afterOrderStatus) {
                    holder.binding.libOrderAdapterOfflineOrderDetailProductExhibitionAdditionalAfterSaleStatus.visibility = View.VISIBLE
                } else {
                    holder.binding.libOrderAdapterOfflineOrderDetailProductExhibitionAdditionalAfterSaleStatus.visibility = View.GONE
                }
            }

            is GiftHolder -> {
                val giftEntity = bean.giftEntity

                holder.binding.libOrderAdapterOfflineOrderDetailProductExhibitionGiftCover.setImageUrl(
                    url = giftEntity?.imgUrl,
                    localDrawableRes = when (giftEntity?.discountTag) {
                        //发券激励
                        OfflineOrderProductEntity.DiscountTag.EXCITATION_COUPON -> R.mipmap.lib_framework_pld_coupon_corner
                        //赠品激励
                        OfflineOrderProductEntity.DiscountTag.EXCITATION_GIFT -> R.mipmap.lib_framework_pld_gift_corner
                        //会员激励
                        OfflineOrderProductEntity.DiscountTag.EXCITATION_USER -> R.mipmap.lib_framework_pld_vip_corner
                        // 其它
                        else -> R.mipmap.lib_framework_pld_product
                    },
                    spuType = 0,
                    isChildrenHall = false
                )
                holder.binding.root.setRepeatClickListener {
                    jumpProduct(giftEntity)
                }

                holder.binding.libOrderAdapterOfflineOrderDetailProductExhibitionGiftTitle.text = String.format("%s", giftEntity?.name)
                holder.binding.libOrderAdapterOfflineOrderDetailProductExhibitionGiftNumber.text = String.format("x%d", giftEntity?.num)

                val authorAdapter = giftEntity?.authorAdapter
                if (true == authorAdapter?.isNotEmpty()) {
                    holder.binding.libOrderAdapterOfflineOrderDetailProductExhibitionGiftAuthor.text = String.format("%s", authorAdapter.appendAuthorName(), authorAdapter)

                    holder.binding.libOrderAdapterOfflineOrderDetailProductExhibitionGiftAuthor.visibility = View.VISIBLE
                } else {
                    holder.binding.libOrderAdapterOfflineOrderDetailProductExhibitionGiftAuthor.visibility = View.GONE
                }

                val press = giftEntity?.publisherName
                if (true == press?.isNotEmpty()) {
                    holder.binding.libOrderAdapterOfflineOrderDetailProductExhibitionGiftPress.text = String.format("%s", press)

                    holder.binding.libOrderAdapterOfflineOrderDetailProductExhibitionGiftPress.visibility = View.VISIBLE
                } else {
                    holder.binding.libOrderAdapterOfflineOrderDetailProductExhibitionGiftPress.visibility = View.GONE
                }

                val attribute = giftEntity?.specsName
                if (true == attribute?.isNotEmpty()) {
                    holder.binding.libOrderAdapterOfflineOrderDetailProductExhibitionGiftAttribute.text = String.format("%s", attribute)

                    holder.binding.libOrderAdapterOfflineOrderDetailProductExhibitionGiftAttribute.visibility = View.VISIBLE
                } else {
                    holder.binding.libOrderAdapterOfflineOrderDetailProductExhibitionGiftAttribute.visibility = View.GONE
                }

                holder.binding.libOrderAdapterOfflineOrderDetailProductExhibitionGiftPriceSymbol.visibility = View.GONE
                holder.binding.libOrderAdapterOfflineOrderDetailProductExhibitionGiftPrice.visibility = View.GONE
                holder.binding.libOrderAdapterOfflineOrderDetailProductExhibitionGiftPrice.text = String.format("%s", giftEntity?.originalPrice)

                if (OfflineOrderProductEntity.AfterOrderStatus.AFTER_SALE_SUCCESS == giftEntity?.afterOrderStatus) {
                    holder.binding.libOrderAdapterOfflineOrderDetailProductExhibitionGiftAfterSaleStatus.visibility = View.VISIBLE
                } else {
                    holder.binding.libOrderAdapterOfflineOrderDetailProductExhibitionGiftAfterSaleStatus.visibility = View.GONE
                }
            }

            is PickUpHolder -> {
                val pickUpEntity = bean.pickUpEntity
                holder.binding.libOrderAdapterOfflineOrderDetailProductPickUpAttribute.visibility = View.GONE
                holder.binding.libOrderAdapterOfflineOrderDetailProductPickUpAuthor.visibility = View.GONE
                holder.binding.libOrderAdapterOfflineOrderDetailProductPickUpPress.visibility = View.GONE
                holder.binding.libOrderAdapterOfflineOrderDetailProductPickUpCover.apply {
                    setImageUrl(
                        url = pickUpEntity?.imgUrl,
                        localDrawableRes = getDrawableRes(pickUpEntity),
                        spuType = if (pickUpEntity?.firstCategory == OrderProductType.BA) 3 else 1,
                        placeDrawableRes = getDrawableRes(pickUpEntity),
                        errorDrawableRes = getDrawableRes(pickUpEntity),
                        isChildrenHall = false
                    )
                    setShowStyleTwo(if (pickUpEntity?.firstCategory == OrderProductType.BA) 3 else 1)
                }

                holder.binding.root.setRepeatClickListener {
                    jumpProduct(pickUpEntity)
                }

                holder.binding.libOrderAdapterOfflineOrderDetailProductPickUpTitle.text = String.format("%s", pickUpEntity?.name)
                holder.binding.libOrderAdapterOfflineOrderDetailProductPickUpNumber.text = String.format("x%d", pickUpEntity?.num)

                val authorAdapter = pickUpEntity?.authorAdapter
                if (true == authorAdapter?.isNotEmpty()) {
                    holder.binding.libOrderAdapterOfflineOrderDetailProductPickUpAuthor.apply {
                        text = String.format("%s", authorAdapter.appendAuthorName(), authorAdapter)
                        visibility = if (pickUpEntity.firstCategory == OrderProductType.BK) View.VISIBLE else View.GONE
                    }
                }

                val press = pickUpEntity?.publisherName
                if (true == press?.isNotEmpty()) {
                    holder.binding.libOrderAdapterOfflineOrderDetailProductPickUpPress.apply {
                        text = String.format("%s", press)
                        visibility = if (pickUpEntity.firstCategory == OrderProductType.BK) View.VISIBLE else View.GONE
                    }
                }

                val attribute = pickUpEntity?.specsName
                if (true == attribute?.isNotEmpty()) {
                    holder.binding.libOrderAdapterOfflineOrderDetailProductPickUpAttribute.apply {
                        text = String.format("%s", attribute)
                        visibility = if (pickUpEntity.firstCategory == OrderProductType.BA) View.VISIBLE else View.GONE
                    }
                }

                holder.binding.libOrderAdapterOfflineOrderDetailProductPickUpPrice.text = String.format("%.2f", pickUpEntity?.originalPrice)
                if (OfflineOrderProductEntity.AfterOrderStatus.AFTER_SALE_SUCCESS == pickUpEntity?.afterOrderStatus) {
                    holder.binding.libOrderAdapterOfflineOrderDetailProductPickUpStatus.visibility = View.VISIBLE
                } else {
                    holder.binding.libOrderAdapterOfflineOrderDetailProductPickUpStatus.visibility = View.GONE
                }
            }

            is TitleHolder -> {
                holder.binding.libOrderAdapterOfflineOrderDetailProductExhibitionTitleName.text = String.format("%s", bean.title)
            }

            is EmptyHolder -> {
                holder.itemView.visibility = View.GONE
            }
        }
    }

    fun insert(arrayList: ArrayList<OrderProductExhibitionEntity>) {
        this.arrayList.apply {
            clear()
            addAll(arrayList)
        }

        notifyItemRangeChanged(0, this.arrayList.size)
    }

    /**
     * 商品信息
     */
    inner class GoodsHolder(val binding: LibOrderAdapterOfflineOrderDetailProductExhibitionGoodsBinding) : ViewHolder(binding.root)

    /**
     * 单张储值卡
     */
    inner class AskCardSingleHolder(val binding: LibOrderAdapterOfflineOrderDetailProductExhibitionAskCardBinding) : ViewHolder(binding.root)

    /**
     * 附加商品
     */
    inner class AdditionalHolder(val binding: LibOrderAdapterOfflineOrderDetailProductExhibitionAdditionalBinding) : ViewHolder(binding.root)

    /**
     * 赠品
     */
    inner class GiftHolder(val binding: LibOrderAdapterOfflineOrderDetailProductExhibitionGiftBinding) : ViewHolder(binding.root)

    /**
     * 自提
     */
    inner class PickUpHolder(val binding: LibOrderAdapterOfflineOrderDetailProductPickUpBinding) : ViewHolder(binding.root)

    /**
     * 标题
     */
    inner class TitleHolder(val binding: LibOrderAdapterOfflineOrderDetailProductExhibitionTitleBinding) : ViewHolder(binding.root)

    /**
     * 默认布局
     */
    inner class EmptyHolder(view: View) : ViewHolder(view)

    private fun getDrawableRes(offlineOrderProductEntity: OfflineOrderProductEntity?): Int {
        return when (offlineOrderProductEntity?.firstCategory) {
            OrderProductType.CF -> R.mipmap.lib_framework_pld_food_corner

            OrderProductType.VC -> R.mipmap.lib_framework_pld_card_corner

            OrderProductType.CP -> R.mipmap.lib_framework_pld_coupon_corner

            else -> when (offlineOrderProductEntity?.showStyleType) {
                // 图书
                1 -> R.mipmap.lib_framework_pld_product
                // 文创
                2 -> R.mipmap.lib_framework_pld_product
                // 其它
                else -> {
                    R.mipmap.lib_framework_pld_product
                }
            }
        }
    }

    /**
     * 跳转商品详情
     */
    private fun jumpProduct(offlineOrderProductEntity: OfflineOrderProductEntity?) {
        when (offlineOrderProductEntity?.firstCategory) {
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