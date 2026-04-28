package com.sisyphe.order.activity.view.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.constraintlayout.widget.ConstraintLayout.LayoutParams
import androidx.recyclerview.widget.RecyclerView
import com.sisyphe.framework.appendAuthorName
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.jumpGoodsDetails
import com.sisyphe.gaea.pojo.order.response.OfflineOrderProductEntity
import com.sisyphe.gaea.pojo.order.response.OrderProductType
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibOrderAdapterOfflineAfterSaleDetailProductExhibitionAskCardBinding
import com.sisyphe.mobile.databinding.LibOrderAdapterOfflineAfterSaleDetailProductExhibitionBinding
import com.sisyphe.mobile.databinding.LibOrderAdapterOfflineAfterSaleDetailProductExhibitionTitleBinding
import com.sisyphe.order.activity.view.OfflineAfterSaleOrderProductExhibitionView
import dagger.hilt.android.qualifiers.ActivityContext
import javax.inject.Inject

class OfflineAfterSaleDetailProductExhibitionAdapter @Inject constructor(@ActivityContext private val context: Context) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private var scene: OfflineAfterSaleOrderProductExhibitionView.Scene = OfflineAfterSaleOrderProductExhibitionView.Scene.AFTER_SALE_ORDER_LIST

    private val arrayList = arrayListOf<OrderProductExhibitionEntity>()

    private var onItemClick: (OfflineOrderProductEntity?) -> Unit = { _ -> }

    fun setOnItemClick(onItemClick: (OfflineOrderProductEntity?) -> Unit) {
        this.onItemClick = onItemClick
    }

    override fun getItemViewType(position: Int): Int {
        return arrayList[position].productType.code
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return when (viewType) {
            OrderProductExhibitionEntity.ProductType.PICK_UP.code,
            OrderProductExhibitionEntity.ProductType.GOODS.code -> {
                GoodsHolder(LibOrderAdapterOfflineAfterSaleDetailProductExhibitionBinding.inflate(LayoutInflater.from(parent.context), parent, false))
            }

            OrderProductExhibitionEntity.ProductType.ASK_CARD_BATCH.code,
            OrderProductExhibitionEntity.ProductType.ASK_CARD_SINGLE.code -> {
                AskCardSingleHolder(LibOrderAdapterOfflineAfterSaleDetailProductExhibitionAskCardBinding.inflate(LayoutInflater.from(parent.context), parent, false))
            }

            OrderProductExhibitionEntity.ProductType.ADDITIONAL.code -> {
                AdditionalHolder(LibOrderAdapterOfflineAfterSaleDetailProductExhibitionBinding.inflate(LayoutInflater.from(parent.context), parent, false))
            }

            OrderProductExhibitionEntity.ProductType.GIFT.code -> {
                GiftHolder(LibOrderAdapterOfflineAfterSaleDetailProductExhibitionBinding.inflate(LayoutInflater.from(parent.context), parent, false))
            }

            OrderProductExhibitionEntity.ProductType.TITLE.code -> {
                TitleHolder(LibOrderAdapterOfflineAfterSaleDetailProductExhibitionTitleBinding.inflate(LayoutInflater.from(parent.context), parent, false))
            }

            else -> {
                EmptyHolder(View(context))
            }
        }
    }

    override fun getItemCount(): Int {
        return arrayList.size
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val bean = arrayList[position]
        when (holder) {
            is GoodsHolder -> {
                val offlineOrderProductEntity = bean.offlineOrderProductEntity
                holder.binding.libOrderAdapterOfflineAfterSaleDetailProductExhibitionCover.apply {
                    setImageUrl(
                        url = offlineOrderProductEntity?.imgUrl,
                        localDrawableRes = getDefaultDrawable(offlineOrderProductEntity),
                        spuType = when (offlineOrderProductEntity?.showStyleType) {
                            // 文创
                            2 -> 3
                            else -> 0
                        },
                        placeDrawableRes = getDefaultDrawable(offlineOrderProductEntity),
                        errorDrawableRes = getDefaultDrawable(offlineOrderProductEntity),
                        isChildrenHall = false
                    )
                    if (offlineOrderProductEntity?.showStyleType == 2) {
                        // 文创
                        setShowStyleTwo(3)
                    } else {
                        setShowStyleTwo(0)
                    }
                }

                holder.binding.libOrderAdapterOfflineAfterSaleDetailProductExhibitionTitle.text = String.format("%s", offlineOrderProductEntity?.name)

                when (scene) {
                    OfflineAfterSaleOrderProductExhibitionView.Scene.AFTER_SALE_ORDER_LIST -> {
                        holder.binding.libOrderAdapterOfflineAfterSaleDetailProductExhibitionNumber.apply {
                            layoutParams = (this.layoutParams as LayoutParams).apply {
                                topToTop = LayoutParams.UNSET
                                bottomToBottom = holder.binding.libOrderAdapterOfflineAfterSaleDetailProductExhibitionCover.id
                                rightToRight = LayoutParams.PARENT_ID
                            }
                            text = String.format("申请数量：%d", offlineOrderProductEntity?.num)
                        }
                        holder.binding.libOrderAdapterOfflineAfterSaleDetailProductExhibitionTitle.apply {
                            layoutParams = (layoutParams as LayoutParams).apply {
                                rightToLeft = LayoutParams.UNSET
                                rightToRight = LayoutParams.PARENT_ID
                            }
                        }
                    }

                    OfflineAfterSaleOrderProductExhibitionView.Scene.AFTER_SALE_ORDER_DETAIL -> {
                        holder.binding.libOrderAdapterOfflineAfterSaleDetailProductExhibitionNumber.apply {
                            layoutParams = (this.layoutParams as LayoutParams).apply {
                                topToTop = R.id.lib_order_adapter_offline_after_sale_detail_product_exhibition_title
                                bottomToBottom = R.id.lib_order_adapter_offline_after_sale_detail_product_exhibition_title
                                rightToRight = LayoutParams.PARENT_ID
                            }
                            text = String.format("x%d", offlineOrderProductEntity?.num)
                        }
                        holder.binding.libOrderAdapterOfflineAfterSaleDetailProductExhibitionTitle.apply {
                            layoutParams = (layoutParams as LayoutParams).apply {
                                rightToLeft = holder.binding.libOrderAdapterOfflineAfterSaleDetailProductExhibitionNumber.id
                                rightToRight = LayoutParams.UNSET
                            }
                        }
                    }
                }

                val authorAdapter = offlineOrderProductEntity?.authorAdapter
                if (authorAdapter.appendAuthorName().isNotEmpty()) {
                    holder.binding.libOrderAdapterOfflineAfterSaleDetailProductExhibitionAuthor.text = String.format("%s", authorAdapter.appendAuthorName())

                    holder.binding.libOrderAdapterOfflineAfterSaleDetailProductExhibitionAuthor.visibility = View.VISIBLE
                } else {
                    holder.binding.libOrderAdapterOfflineAfterSaleDetailProductExhibitionAuthor.visibility = View.GONE
                }

                val press = offlineOrderProductEntity?.publisherName
                if (true == press?.isNotEmpty()) {
                    holder.binding.libOrderAdapterOfflineAfterSaleDetailProductExhibitionPress.text = String.format("%s", press)

                    holder.binding.libOrderAdapterOfflineAfterSaleDetailProductExhibitionPress.visibility = View.VISIBLE
                } else {
                    holder.binding.libOrderAdapterOfflineAfterSaleDetailProductExhibitionPress.visibility = View.GONE
                }

                val attributeName = offlineOrderProductEntity?.specsName
                if (true == attributeName?.isNotEmpty()) {
                    holder.binding.libOrderAdapterOfflineAfterSaleDetailProductExhibitionAttribute.text = String.format("%s", attributeName)

                    holder.binding.libOrderAdapterOfflineAfterSaleDetailProductExhibitionAttribute.visibility = View.VISIBLE
                } else {
                    holder.binding.libOrderAdapterOfflineAfterSaleDetailProductExhibitionAttribute.visibility = View.GONE
                }

                holder.binding.libOrderAdapterOfflineAfterSaleDetailProductExhibitionPrice.text = String.format("%.2f", offlineOrderProductEntity?.originalPrice)

                holder.binding.root.setRepeatClickListener {
                    onItemClick(offlineOrderProductEntity)
                }
            }

            is AskCardSingleHolder -> {
                val askCardEntity = bean.askCardEntity

                holder.binding.libOrderAdapterOfflineAfterSaleDetailProductExhibitionCover.setImageUrl(
                    url = null,
                    localDrawableRes = R.mipmap.lib_framework_pld_card_corner,
                    spuType = 0,
                    placeDrawableRes = R.mipmap.lib_framework_pld_card_corner,
                    errorDrawableRes = R.mipmap.lib_framework_pld_card_corner,
                    isChildrenHall = false
                )

                holder.binding.libOrderAdapterOfflineAfterSaleDetailProductExhibitionTitle.text = String.format("%s", askCardEntity?.askCardTypeName)
                holder.binding.libOrderAdapterOfflineAfterSaleDetailProductExhibitionNumber.text = String.format("x%d", askCardEntity?.num)
                holder.binding.libOrderAdapterOfflineAfterSaleDetailProductExhibitionCardNumber.text = String.format("卡号：%s", askCardEntity?.cardCode)
                holder.binding.libOrderAdapterOfflineAfterSaleDetailProductExhibitionPrice.text = String.format("%.2f", askCardEntity?.amount)

                when (scene) {
                    OfflineAfterSaleOrderProductExhibitionView.Scene.AFTER_SALE_ORDER_LIST -> {
                        holder.binding.libOrderAdapterOfflineAfterSaleDetailProductExhibitionNumber.apply {
                            layoutParams = (this.layoutParams as LayoutParams).apply {
                                topToTop = LayoutParams.UNSET
                                bottomToBottom = holder.binding.libOrderAdapterOfflineAfterSaleDetailProductExhibitionCover.id
                                rightToRight = LayoutParams.PARENT_ID
                            }
                            text = String.format("申请数量：%d", askCardEntity?.num)
                        }
                        holder.binding.libOrderAdapterOfflineAfterSaleDetailProductExhibitionTitle.apply {
                            layoutParams = (layoutParams as LayoutParams).apply {
                                rightToLeft = LayoutParams.UNSET
                                rightToRight = LayoutParams.PARENT_ID
                            }
                        }
                    }

                    OfflineAfterSaleOrderProductExhibitionView.Scene.AFTER_SALE_ORDER_DETAIL -> {
                        holder.binding.libOrderAdapterOfflineAfterSaleDetailProductExhibitionNumber.apply {
                            layoutParams = (this.layoutParams as LayoutParams).apply {
                                topToTop = R.id.lib_order_adapter_offline_after_sale_detail_product_exhibition_title
                                bottomToBottom = R.id.lib_order_adapter_offline_after_sale_detail_product_exhibition_title
                                rightToRight = LayoutParams.PARENT_ID
                            }
                            text = String.format("x%d", askCardEntity?.num)
                        }
                        holder.binding.libOrderAdapterOfflineAfterSaleDetailProductExhibitionTitle.apply {
                            layoutParams = (layoutParams as LayoutParams).apply {
                                rightToLeft = holder.binding.libOrderAdapterOfflineAfterSaleDetailProductExhibitionNumber.id
                                rightToRight = LayoutParams.UNSET
                            }
                        }
                    }
                }

                holder.binding.root.setRepeatClickListener {
                    onItemClick(null)
                }
            }

            is AdditionalHolder -> {
                val additionalEntity = bean.additionalEntity
                holder.binding.libOrderAdapterOfflineAfterSaleDetailProductExhibitionCover.setImageUrl(
                    url = additionalEntity?.imgUrl,
                    localDrawableRes = getDefaultDrawable(additionalEntity),
                    spuType = 0,
                    placeDrawableRes = getDefaultDrawable(additionalEntity),
                    errorDrawableRes = getDefaultDrawable(additionalEntity),
                    isChildrenHall = false
                )
                holder.binding.root.setRepeatClickListener {
                    jumpProduct(additionalEntity)
                }

                holder.binding.libOrderAdapterOfflineAfterSaleDetailProductExhibitionTitle.text = String.format("%s", additionalEntity?.name)
                holder.binding.libOrderAdapterOfflineAfterSaleDetailProductExhibitionNumber.text = String.format("x%d", additionalEntity?.num)

                when (scene) {
                    OfflineAfterSaleOrderProductExhibitionView.Scene.AFTER_SALE_ORDER_LIST -> {
                        holder.binding.libOrderAdapterOfflineAfterSaleDetailProductExhibitionNumber.apply {
                            layoutParams = (this.layoutParams as LayoutParams).apply {
                                topToTop = LayoutParams.UNSET
                                bottomToBottom = holder.binding.libOrderAdapterOfflineAfterSaleDetailProductExhibitionCover.id
                                rightToRight = LayoutParams.PARENT_ID
                            }
                            text = String.format("申请数量：%d", additionalEntity?.num)
                        }
                        holder.binding.libOrderAdapterOfflineAfterSaleDetailProductExhibitionTitle.apply {
                            layoutParams = (layoutParams as LayoutParams).apply {
                                rightToLeft = LayoutParams.UNSET
                                rightToRight = LayoutParams.PARENT_ID
                            }
                        }
                    }

                    OfflineAfterSaleOrderProductExhibitionView.Scene.AFTER_SALE_ORDER_DETAIL -> {
                        holder.binding.libOrderAdapterOfflineAfterSaleDetailProductExhibitionNumber.apply {
                            layoutParams = (this.layoutParams as LayoutParams).apply {
                                topToTop = R.id.lib_order_adapter_offline_after_sale_detail_product_exhibition_title
                                bottomToBottom = R.id.lib_order_adapter_offline_after_sale_detail_product_exhibition_title
                                rightToRight = LayoutParams.PARENT_ID
                            }
                            text = String.format("x%d", additionalEntity?.num)
                        }

                        holder.binding.libOrderAdapterOfflineAfterSaleDetailProductExhibitionTitle.apply {
                            layoutParams = (layoutParams as LayoutParams).apply {
                                rightToLeft = holder.binding.libOrderAdapterOfflineAfterSaleDetailProductExhibitionNumber.id
                                rightToRight = LayoutParams.UNSET
                            }
                        }
                    }
                }

                val authorAdapter = additionalEntity?.authorAdapter
                if (authorAdapter.appendAuthorName().isNotEmpty()) {
                    holder.binding.libOrderAdapterOfflineAfterSaleDetailProductExhibitionAuthor.text = String.format("%s", authorAdapter.appendAuthorName())

                    holder.binding.libOrderAdapterOfflineAfterSaleDetailProductExhibitionAuthor.visibility = View.VISIBLE
                } else {
                    holder.binding.libOrderAdapterOfflineAfterSaleDetailProductExhibitionAuthor.visibility = View.GONE
                }

                val press = additionalEntity?.publisherName
                if (true == press?.isNotEmpty()) {
                    holder.binding.libOrderAdapterOfflineAfterSaleDetailProductExhibitionPress.text = String.format("%s", press)

                    holder.binding.libOrderAdapterOfflineAfterSaleDetailProductExhibitionPress.visibility = View.VISIBLE
                } else {
                    holder.binding.libOrderAdapterOfflineAfterSaleDetailProductExhibitionPress.visibility = View.GONE
                }

                holder.binding.libOrderAdapterOfflineAfterSaleDetailProductExhibitionPrice.text = String.format("%.2f", additionalEntity?.originalPrice)

                holder.binding.root.setRepeatClickListener {
                    onItemClick(additionalEntity)
                }
            }

            is GiftHolder -> {
                val giftEntity = bean.giftEntity

                holder.binding.libOrderAdapterOfflineAfterSaleDetailProductExhibitionCover.setImageUrl(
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

                holder.binding.libOrderAdapterOfflineAfterSaleDetailProductExhibitionTitle.text = String.format("%s", giftEntity?.name)
                holder.binding.libOrderAdapterOfflineAfterSaleDetailProductExhibitionNumber.text = String.format("x%d", giftEntity?.num)

                when (scene) {
                    OfflineAfterSaleOrderProductExhibitionView.Scene.AFTER_SALE_ORDER_LIST -> {
                        holder.binding.libOrderAdapterOfflineAfterSaleDetailProductExhibitionNumber.apply {
                            layoutParams = (this.layoutParams as LayoutParams).apply {
                                topToTop = LayoutParams.UNSET
                                bottomToBottom = holder.binding.libOrderAdapterOfflineAfterSaleDetailProductExhibitionCover.id
                                rightToRight = LayoutParams.PARENT_ID
                            }
                            text = String.format("申请数量：%d", giftEntity?.num)
                        }
                        holder.binding.libOrderAdapterOfflineAfterSaleDetailProductExhibitionTitle.apply {
                            layoutParams = (layoutParams as LayoutParams).apply {
                                rightToLeft = LayoutParams.UNSET
                                rightToRight = LayoutParams.PARENT_ID
                            }
                        }
                    }

                    OfflineAfterSaleOrderProductExhibitionView.Scene.AFTER_SALE_ORDER_DETAIL -> {
                        holder.binding.libOrderAdapterOfflineAfterSaleDetailProductExhibitionNumber.apply {
                            layoutParams = (this.layoutParams as LayoutParams).apply {
                                topToTop = R.id.lib_order_adapter_offline_after_sale_detail_product_exhibition_title
                                bottomToBottom = R.id.lib_order_adapter_offline_after_sale_detail_product_exhibition_title
                                rightToRight = LayoutParams.PARENT_ID
                            }
                            text = String.format("x%d", giftEntity?.num)
                        }
                        holder.binding.libOrderAdapterOfflineAfterSaleDetailProductExhibitionTitle.apply {
                            layoutParams = (layoutParams as LayoutParams).apply {
                                rightToLeft = holder.binding.libOrderAdapterOfflineAfterSaleDetailProductExhibitionNumber.id
                                rightToRight = LayoutParams.UNSET
                            }
                        }
                    }
                }

                val authorAdapter = giftEntity?.authorAdapter
                if (true == authorAdapter?.isNotEmpty()) {
                    holder.binding.libOrderAdapterOfflineAfterSaleDetailProductExhibitionAuthor.text = String.format("%s", authorAdapter.appendAuthorName(), authorAdapter)

                    holder.binding.libOrderAdapterOfflineAfterSaleDetailProductExhibitionAuthor.visibility = View.VISIBLE
                } else {
                    holder.binding.libOrderAdapterOfflineAfterSaleDetailProductExhibitionAuthor.visibility = View.GONE
                }

                val press = giftEntity?.publisherName
                if (true == press?.isNotEmpty()) {
                    holder.binding.libOrderAdapterOfflineAfterSaleDetailProductExhibitionPress.text = String.format("%s", press)

                    holder.binding.libOrderAdapterOfflineAfterSaleDetailProductExhibitionPress.visibility = View.VISIBLE
                } else {
                    holder.binding.libOrderAdapterOfflineAfterSaleDetailProductExhibitionPress.visibility = View.GONE
                }

                val attribute = giftEntity?.specsName
                if (true == attribute?.isNotEmpty()) {
                    holder.binding.libOrderAdapterOfflineAfterSaleDetailProductExhibitionAttribute.text = String.format("%s", attribute)

                    holder.binding.libOrderAdapterOfflineAfterSaleDetailProductExhibitionAttribute.visibility = View.VISIBLE
                } else {
                    holder.binding.libOrderAdapterOfflineAfterSaleDetailProductExhibitionAttribute.visibility = View.GONE
                }

                holder.binding.libOrderAdapterOfflineAfterSaleDetailProductExhibitionPriceSymbol.visibility = View.GONE
                holder.binding.libOrderAdapterOfflineAfterSaleDetailProductExhibitionPrice.visibility = View.GONE
                holder.binding.libOrderAdapterOfflineAfterSaleDetailProductExhibitionPrice.text = String.format("%s", giftEntity?.originalPrice)

                holder.binding.root.setRepeatClickListener {
                    onItemClick(giftEntity)
                }
            }

            is TitleHolder -> {
                holder.binding.libOrderAdapterOfflineOrderDetailProductExhibitionTitleName.text = String.format("%s", bean.title)

                holder.binding.root.setRepeatClickListener {
                    onItemClick(null)
                }
            }

            is EmptyHolder -> {
                holder.itemView.visibility = View.GONE
            }
        }
    }

    fun insert(arrayList: ArrayList<OrderProductExhibitionEntity>, scene: OfflineAfterSaleOrderProductExhibitionView.Scene) {
        this.scene = scene
        this.arrayList.apply {
            clear()
            addAll(arrayList)
        }

        notifyItemRangeChanged(0, this.arrayList.size)
    }

    /**
     * 商品信息
     */
    inner class GoodsHolder(val binding: LibOrderAdapterOfflineAfterSaleDetailProductExhibitionBinding) : RecyclerView.ViewHolder(binding.root)

    /**
     * 单张储值卡
     */
    inner class AskCardSingleHolder(val binding: LibOrderAdapterOfflineAfterSaleDetailProductExhibitionAskCardBinding) : RecyclerView.ViewHolder(binding.root)

    /**
     * 附加商品
     */
    inner class AdditionalHolder(val binding: LibOrderAdapterOfflineAfterSaleDetailProductExhibitionBinding) : RecyclerView.ViewHolder(binding.root)

    /**
     * 赠品
     */
    inner class GiftHolder(val binding: LibOrderAdapterOfflineAfterSaleDetailProductExhibitionBinding) : RecyclerView.ViewHolder(binding.root)

    /**
     * 标题
     */
    inner class TitleHolder(val binding: LibOrderAdapterOfflineAfterSaleDetailProductExhibitionTitleBinding) : RecyclerView.ViewHolder(binding.root)

    /**
     * 默认布局
     */
    inner class EmptyHolder(view: View) : RecyclerView.ViewHolder(view)

    private fun getDefaultDrawable(offlineOrderProductEntity: OfflineOrderProductEntity?): Int {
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