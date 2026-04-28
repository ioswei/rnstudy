package com.sisyphe.order.fragment.adapter.view.adapter

import android.content.Context
import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.constraintlayout.widget.Constraints.LayoutParams
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.RecyclerView.ViewHolder
import com.pocket.doraemon.screenWidth
import com.sisyphe.framework.appendAuthorName
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.gaea.pojo.order.response.OfflineOrderProductEntity
import com.sisyphe.gaea.pojo.order.response.OrderProductType
import com.sisyphe.gaea.pojo.order.response.OrderType
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibOrderAdapterOfflineOrderListProductExhibitionBinding
import com.sisyphe.mobile.databinding.LibOrderAdapterOfflineOrderListProductExhibitionTitleBinding
import com.sisyphe.toolkit.px
import com.sisyphe.toolkit.roundPx
import com.sisyphe.toolkit.toast
import dagger.hilt.android.qualifiers.ActivityContext
import javax.inject.Inject

/**
 * 线下订单列表商品展示 Adapter
 *
 * 父页面 @see [com.sisyphe.order.fragment.adapter.view.OfflineOrderListProductExhibitionView]
 */
class OfflineOrderListProductExhibitionAdapter @Inject constructor(@ActivityContext private val context: Context) :
    RecyclerView.Adapter<ViewHolder>() {

    private var arrayList = arrayListOf<OfflineOrderProductEntity>()
    companion object {
        private const val ITEM_COVER = 0
        private const val ITEM_TITLE = 1
    }

    override fun getItemViewType(position: Int): Int {
        return when (arrayList[position].type) {
            OfflineOrderProductEntity.Type.COVER -> {
                ITEM_COVER
            }

            OfflineOrderProductEntity.Type.TITLE -> {
                ITEM_TITLE
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return when (viewType) {
            ITEM_COVER -> {
                Holder(
                    LibOrderAdapterOfflineOrderListProductExhibitionBinding.inflate(
                        LayoutInflater.from(parent.context),
                        parent,
                        false
                    )
                )
            }

            ITEM_TITLE -> {
                TitleHolder(
                    LibOrderAdapterOfflineOrderListProductExhibitionTitleBinding.inflate(
                        LayoutInflater.from(parent.context),
                        parent,
                        false
                    )
                )
            }

            else -> {
                Holder(
                    LibOrderAdapterOfflineOrderListProductExhibitionBinding.inflate(
                        LayoutInflater.from(parent.context),
                        parent,
                        false
                    )
                )
            }
        }
    }

    override fun getItemCount(): Int {
        return arrayList.size
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val productEntity = arrayList[position]
        val count = arrayList.count { it.type != OfflineOrderProductEntity.Type.TITLE }
        if (holder is Holder) {
            holder.binding.libOrderAdapterOfflineOrderListProductExhibitionCover.apply {
                cardElevation = if(count==1){
                    setBookWidth(80f.px())
                    8.px()
                }else{
                    setBookWidth(60f.px())
                    0.1.px()
                }
                if(productEntity.showStyleType == 2){
                    if(count==1){
                        setShowStyleTwo(3)
                    }else{
                        setShowStyleOne(3)
                    }
                }else{
                    setShowStyleOne(0)
                }
            }
            var imgUrl = if ("" == productEntity.imgUrl) {
                null
            } else {
                productEntity.imgUrl
            }
            var defaultDarwable = R.mipmap.lib_framework_pld_product
            var spuType = 0
            when (productEntity.discountTag) {
                OfflineOrderProductEntity.DiscountTag.EXCITATION_COUPON -> {
                    //发券激励
                    defaultDarwable = R.mipmap.lib_framework_pld_coupon_corner
                }

                OfflineOrderProductEntity.DiscountTag.EXCITATION_GIFT -> {
                    //赠品激励
                    defaultDarwable = R.mipmap.lib_framework_pld_gift_corner
                }

                OfflineOrderProductEntity.DiscountTag.EXCITATION_USER -> {
                    //会员激励
                    defaultDarwable = R.mipmap.lib_framework_pld_vip_corner
                }

                else -> {
                    //原逻辑
                    when (productEntity.firstCategory) {
                        OrderProductType.CF -> {
                            defaultDarwable = R.mipmap.lib_framework_pld_food_corner
                        }

                        OrderProductType.VC -> {
                            imgUrl = null
                            defaultDarwable = R.mipmap.lib_framework_pld_card_corner
                        }

                        OrderProductType.CP -> {
                            imgUrl = null
                            defaultDarwable = R.mipmap.lib_framework_pld_coupon_corner
                        }

                        else -> {
                            when (productEntity.showStyleType) {
                                1 -> {
                                    //图书
                                    spuType = 1
                                }
                                2 -> {
                                    //文创
                                    spuType = 3
                                }
                                else -> {
                                    defaultDarwable = R.mipmap.lib_framework_pld_product
                                }
                            }

                        }
                    }

                }
            }
            holder.binding.libOrderAdapterOfflineOrderListProductExhibitionCover.setImageUrl(
                url = imgUrl,
                localDrawableRes = defaultDarwable,
                spuType = spuType,
                isChildrenHall = false
            )
        } else if (holder is TitleHolder) {
            //解释：80：封面宽度，16*2：左右padding，10：偏移量
            val width = screenWidth - 80.px() - (16*2).px() - 10.px()
            holder.binding.root.apply {
                layoutParams =
                    LayoutParams(width.toInt(), LayoutParams.WRAP_CONTENT).apply {
                        leftToLeft = ConstraintLayout.LayoutParams.PARENT_ID
                        topToTop = ConstraintLayout.LayoutParams.PARENT_ID

                        setMargins(2.roundPx(), 0, 0, 0)
                    }
            }

            holder.binding.libOrderAdapterOfflineOrderListProductExhibitionTitleName.text =
                String.format("%s", productEntity.name)

            val authorAdapter = productEntity.authorAdapter
            if (authorAdapter.isNotEmpty()) {
                with(holder.binding.libOrderAdapterOfflineOrderListProductExhibitionTitleAuthor) {
                    text = String.format("%s", authorAdapter.appendAuthorName())
                    visibility = View.VISIBLE
                }
            } else {
                holder.binding.libOrderAdapterOfflineOrderListProductExhibitionTitleAuthor.visibility =
                    View.GONE
            }

            val press = productEntity.publisherName
            if (press.isNotEmpty()) {
                with(holder.binding.libOrderAdapterOfflineOrderListProductExhibitionTitlePress) {
                    text = String.format("%s", press)
                    visibility = View.VISIBLE
                }
            } else {
                holder.binding.libOrderAdapterOfflineOrderListProductExhibitionTitlePress.visibility =
                    View.GONE
            }

            val attribute = productEntity.specsName
            if (attribute.isNotEmpty()) {
                with(holder.binding.libOrderAdapterOfflineOrderListProductExhibitionTitleAttribute) {
                    text = String.format("%s", attribute)
                    visibility = View.VISIBLE
                    if (productEntity.orderType == OrderType.PRE_SALE_SELF_PICKUP) {
                        // 自提订单，处理规格
                        setBackgroundColor(Color.parseColor("#00000000"))
                        setPadding(0, 3.roundPx(), 0, 3.roundPx())
                    } else {
                        setBackgroundResource(R.drawable.lib_order_adapter_offline_order_list_product_exhibition_title_ic_attribute_bg)
                        setPadding(8.roundPx(), 3.roundPx(), 8.roundPx(), 3.roundPx())
                    }
                }
            } else {
                holder.binding.libOrderAdapterOfflineOrderListProductExhibitionTitleAttribute.visibility =
                    View.GONE
            }
        }
    }

    /**
     * 单个书封宽度（旧方案，下版本切换成新方案）
     */
    fun insert(arrayList: ArrayList<OfflineOrderProductEntity>) {
//        isJustOne = (1 == arrayList.size)
        if (1 == arrayList.size) {
            val titleName = arrayList[0].name
            val authorAdapter = arrayList[0].authorAdapter
            val publishName = arrayList[0].publisherName
            val specsName = arrayList[0].specsName
            arrayList.add(
                OfflineOrderProductEntity(
                    name = titleName,
                    authorAdapter = authorAdapter,
                    publisherName = publishName,
                    specsName = specsName,
                    type = OfflineOrderProductEntity.Type.TITLE
                )
            )
        }

        this.arrayList.apply {
            clear()
            addAll(arrayList)
        }

        notifyItemRangeChanged(0, this.arrayList.size)
    }

    inner class Holder(val binding: LibOrderAdapterOfflineOrderListProductExhibitionBinding) :
        ViewHolder(binding.root)

    inner class TitleHolder(val binding: LibOrderAdapterOfflineOrderListProductExhibitionTitleBinding) :
        ViewHolder(binding.root)

}