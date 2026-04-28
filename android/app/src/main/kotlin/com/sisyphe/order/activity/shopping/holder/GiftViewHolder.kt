package com.sisyphe.order.activity.shopping.holder

import android.annotation.SuppressLint
import android.graphics.Paint
import android.view.View
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.core.content.res.ResourcesCompat
import com.lego.basic.LegoImage
import com.lego.basic.shiftShadow
import com.lego.design.lego_design_shadow_home_book_onwhite
import com.lego.design.lego_design_spacing_m
import com.lego.design.lego_design_spacing_s
import com.sisyphe.framework.actualWidth
import com.sisyphe.framework.appendAuthorName
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.jumpGoodsDetails
import com.sisyphe.gaea.entity.shoppingcart.ProductBean
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibOrderShoppingCartFragmentItemGiftBinding
import com.sisyphe.order.activity.shopping.ActionType
import com.sisyphe.order.activity.shopping.bean.MantleBean
import com.sisyphe.order.activity.shopping.bean.ShopBean
import com.sisyphe.order.activity.shopping.communal.bean.ICartItem
import com.sisyphe.order.activity.shopping.communal.holder.CartViewHolder
import com.sisyphe.order.activity.shopping.listener.SimpleToShoppingCartItemListener
import com.sisyphe.order.fragment.shopping.adapter.ShoppingCartAdapter
import com.sisyphe.toolkit.mContext

/**
 * 赠品
 */
class GiftViewHolder(var binding: LibOrderShoppingCartFragmentItemGiftBinding) : CartViewHolder(binding.root, binding.libOrderFragmentShoppingCartActionCheckbox.id) {
    /**
     * 用于埋点统计来源页面
     */
    var sourceName: String = "购物车页"

    private var itemListener: SimpleToShoppingCartItemListener? = null

    private var mantlePosition = -1

    private var shoppingCartAdapter: ShoppingCartAdapter? = null

    fun refreshData(
        shopBean: ShopBean,
        items: MutableList<ICartItem>,
        listener: SimpleToShoppingCartItemListener?,
        shoppingCartAdapter: ShoppingCartAdapter
    ) {
        this.itemListener = listener
        this.shoppingCartAdapter = shoppingCartAdapter
        val productBean = shopBean.product
        //请注意顺序（1、初始化（initVarietyStatus），2、处理商品显示（dealProductShow），3、处理失效和售馨）
        val actionBean = productBean?.currentGoodsActivityDTO
        val actionType = actionBean?.conditionActivityType ?: shopBean.conditionActivityType ?: ""
        //是否是第一个活动商品
        var isFirstActionProduct = false
        if (bindingAdapterPosition > 1 && items[bindingAdapterPosition - 1] is ShopBean) {
            if ((items[bindingAdapterPosition - 1] as ShopBean).isNormal) {
                isFirstActionProduct = true
            }
        }
        productBean?.let { dealActionShow(it, actionType, isFirstActionProduct) }
        productBean?.let {
            setOnChildClickListener(it)
            dealMantleToCollectionOrDelListener(bindingAdapterPosition, it)
        }
    }

    /**
     * 处理显示活动数据
     */
    private fun dealActionShow(
        productBean: ProductBean,
        actionType: String,
        isFirstActionProduct: Boolean
    ) {
        //名称spuName
        val productName = productBean.appShowName
        //封面
        var coverImageUrl: Any? = productBean.imgUrl
        //数量
        val quantity = productBean.recommendAmount
        //sku价格
        val redeemPrice = productBean.redeemPrice
        //定价价
        val standardPrice = productBean.showStandardPrice
        //所选参数
        var property = productBean.skuProperty
        //1书，3非书
        val type = productBean.spuType

        if (actionType == ActionType.TYPE_SWAP.type) {
            //换购显示
            val redeemPriceVal = (redeemPrice).toDouble()
            if (redeemPriceVal > 9999) {
                binding.libOrderFragmentShoppingCartActionItemSwapTagTop.visibility = View.VISIBLE
                binding.libOrderFragmentShoppingCartActionItemSwapTag.visibility = View.GONE
            } else {
                binding.libOrderFragmentShoppingCartActionItemSwapTagTop.visibility = View.GONE
                binding.libOrderFragmentShoppingCartActionItemSwapTag.visibility = View.VISIBLE
            }
            binding.libOrderFragmentShoppingCartActionAuthorSku.visibility = View.VISIBLE
        } else if (actionType == ActionType.TYPE_GIFT.type || actionType == ActionType.TYPE_EACH_GIFT.type) {
            //满赠
            binding.libOrderFragmentShoppingCartActionItemPriceLayout.visibility = View.GONE
            binding.libOrderFragmentShoppingCartActionAuthorSku.visibility = View.VISIBLE

            // 激励商品
            if (productBean.giftTypeEnum == "COUPON" ||
                productBean.giftTypeEnum == "GIVE_AWAY" ||
                productBean.giftTypeEnum == "QUALIFICATION_CODE"
            ) {
                binding.libOrderFragmentShoppingCartActionItemPriceLayout.visibility = View.GONE
                // 封面
                coverImageUrl = ResourcesCompat.getDrawable(binding.root.resources, R.drawable.lib_framework_pld_excitation_coupon, null)
            }
        }
        // 分割线
        if (isFirstActionProduct) {
            binding.libOrderFragmentShoppingCartActionLine.visibility = View.VISIBLE
        } else {
            binding.libOrderFragmentShoppingCartActionLine.visibility = View.GONE
        }

        // 加载封面图
        binding.libOrderFragmentShoppingCartActionCoverImage.apply {
            setContent {
                if ("COUPON" == productBean.giftTypeEnum || "GIVE_AWAY" == productBean.giftTypeEnum || "QUALIFICATION_CODE" == productBean.giftTypeEnum) {
                    Image(
                        painter = painterResource(R.drawable.lib_framework_pld_excitation_coupon),
                        contentDescription = null,
                        modifier = Modifier
                            .padding(start = lego_design_spacing_s)
                            .width(84.dp.actualWidth())
                            .aspectRatio(ratio = if (3 == type) 1f else 80f / 120f)
                            .clip(RoundedCornerShape(4.dp))
                            .shiftShadow(
                                cornersRadius = 4.dp,
                                attribute = lego_design_shadow_home_book_onwhite
                            )
                            .background(color = Color.White, shape = RoundedCornerShape(4.dp))
                            .padding(bottom = lego_design_spacing_m)
                    )
                } else {
                    LegoImage(
                        model = coverImageUrl,
                        error = painterResource(id = if (3 == type) R.mipmap.lib_framework_ic_book_default_two else R.mipmap.lib_framework_pld_book_corner),
                        placeholder = painterResource(id = if (3 == type) R.mipmap.lib_framework_ic_book_default_two else R.mipmap.lib_framework_pld_book_corner),
                        modifier = Modifier
                            .padding(start = lego_design_spacing_s)
                            .width(80.dp.actualWidth())
                            .aspectRatio(ratio = if (3 == type) 1f else 80f / 120f)
                            .clip(RoundedCornerShape(4.dp))
                            .shiftShadow(
                                cornersRadius = 4.dp,
                                attribute = lego_design_shadow_home_book_onwhite
                            )
                            .background(color = Color.White, shape = RoundedCornerShape(4.dp))
                            .padding(bottom = lego_design_spacing_m)
                    )
                }
            }
        }

        //加载商品名称
        binding.libOrderFragmentShoppingCartActionTitle.text = productName

        //区分图书文创显示对应具体特性
        binding.libOrderFragmentShoppingCartActionSelectCategory.visibility = View.VISIBLE
        //没有可选SKU参数
        if (property == null || "" == property) {
            binding.libOrderFragmentShoppingCartActionSelectCategory.visibility = View.GONE
        }
        if (type == 3) {
            //文创商品
            binding.libOrderFragmentShoppingCartActionAuthor.visibility = View.GONE
        }
        if ((productBean.goodsAggList?.size ?: 0) > 0) {
            //所选参数
            property = productBean.goodsAggList?.filter { goodsAggEntity -> goodsAggEntity.skuCode == productBean.skuId }?.let {
                if (it.isNotEmpty()) {
                    it[0].aggregateName ?: ""
                } else {
                    ""
                }
            }
            binding.libOrderFragmentShoppingCartActionSelectCategory.visibility = View.VISIBLE
        }

        //加载商品作者（只有图书显示）
        val authorName = productBean.authorAdapter.appendAuthorName()
        binding.libOrderFragmentShoppingCartActionAuthor.text = authorName
        //加载商品sku(只有文创显示)
        binding.libOrderFragmentShoppingCartActionSelectCategory.text = property
        if (authorName.trim() == "") {
            binding.libOrderFragmentShoppingCartActionAuthor.visibility = View.GONE
        } else {
            binding.libOrderFragmentShoppingCartActionAuthor.visibility = View.VISIBLE
        }

        //加载商品价格
        binding.libOrderFragmentShoppingCartActionItemPrice.text = mContext?.resources?.getString(
            R.string.lib_order_shopping_cart_rmb_total,
            redeemPrice.toDouble()
        )
        //加载商品划线价
        binding.libOrderFragmentShoppingCartActionItemPricing.text = mContext?.resources?.getString(
            R.string.lib_order_shopping_cart_rmb_symbol,
            standardPrice?.toDouble()
        )
        binding.libOrderFragmentShoppingCartActionItemPricing.paint?.flags = Paint.STRIKE_THRU_TEXT_FLAG//划中线
        binding.libOrderFragmentShoppingCartActionItemPricing.paint?.isAntiAlias = true//抗锯齿

        //加载商品数量
        binding.libOrderFragmentShoppingCartActionItemCount.text = "x$quantity"

        binding.libOrderFragmentShoppingCartActionStatusTag.apply {
            visibility = View.VISIBLE
            //下架或者缺货
            when {
                productBean.isExpire -> {
                    text = "已失效"
                }

                productBean.onSale == 2 -> {
                    text = "停售"
                }

                productBean.isSoldOut -> {
                    text = "缺货"
                }

                else -> {
                    visibility = View.GONE
                }
            }
        }
    }

    private fun setOnChildClickListener(productBean: ProductBean) {
        /**
         * 跳转对应商品详情
         */
        itemView.setRepeatClickListener {
            // 激励商品不可点击
            if (productBean.giftTypeEnum != "COUPON" &&
                productBean.giftTypeEnum != "GIVE_AWAY" &&
                productBean.giftTypeEnum != "QUALIFICATION_CODE"
            ) {
                val currentTimeMillis = System.currentTimeMillis()
                if (currentTimeMillis - (shoppingCartAdapter?.lastSystemTimeMillisToItem ?: 0) < 800) {
                    return@setRepeatClickListener
                }
                shoppingCartAdapter?.lastSystemTimeMillisToItem = currentTimeMillis
                jumpGoodsDetails(
                    spuCode = productBean.spuCode,
                    skuCode = productBean.skuId.ifEmpty { productBean.skuCode },
                    sourceFrom = sourceName
                )

                val tag = itemView.tag as Int
                if (tag != mantlePosition && mantlePosition != -1) {
                    shoppingCartAdapter?.notifyItemChanged(mantlePosition)
                    mantlePosition = -1
                }
            }
        }
        /**
         * 商品勾选状态设置
         */
        mCheckBox?.setRepeatClickListener {
            itemListener?.onCheckStatus(mCheckBox?.isChecked == true, productBean)
        }
    }

    /**
     * 处理收藏与删除蒙层
     */
    @SuppressLint("ClickableViewAccessibility")
    fun dealMantleToCollectionOrDelListener(
        position: Int,
        productBean: ProductBean
    ) {
        binding.libOrderFragmentShoppingCartActionMantle.visibility = View.GONE
        itemView.tag = position

        itemView.setOnLongClickListener {
            // 图书&&未在失效区
            if (productBean.goodsType == 1 && !productBean.isInvalid) {
                val productBeans = shoppingCartAdapter?.getAllProducts() ?: mutableListOf()
                productBeans.forEach {
                    it.isMantle = false
                }
                productBean.isMantle = true
                binding.libOrderFragmentShoppingCartActionMantle.visibility = View.VISIBLE
                binding.libOrderFragmentShoppingCartActionMantle.viewTreeObserver.addOnGlobalLayoutListener {
                    createMantleBean(
                        binding.libOrderFragmentShoppingCartActionMantleCollection,
                        binding.libOrderFragmentShoppingCartActionMantleDel
                    )
                }
                mantlePosition = position
            }
            true
        }
        //活动商品
        binding.libOrderFragmentShoppingCartActionMantleCollection.setRepeatClickListener {
            itemListener?.onCollectionOrDel(true, productBean, false)
            shoppingCartAdapter?.notifyItemChanged(mantlePosition)
            mantlePosition = -1
        }
        binding.libOrderFragmentShoppingCartActionMantleDel.setRepeatClickListener {
            itemListener?.onCollectionOrDel(false, productBean, false)
            shoppingCartAdapter?.notifyItemChanged(mantlePosition)
            mantlePosition = -1
        }
    }

    private fun createMantleBean(collectionView: View?, delView: View?) {
        shoppingCartAdapter?.mantleBeans?.clear()
        if (collectionView != null) {
            val location = IntArray(2)
            collectionView.getLocationOnScreen(location)
            val left = location[0]
            val top = location[1]
            val right = left + collectionView.measuredWidth
            val bottom = top + collectionView.measuredHeight
            val collectBean = MantleBean(left = left, top = top, right = right, bottom = bottom)
            shoppingCartAdapter?.mantleBeans?.add(collectBean)
        }
        if (delView != null) {
            val location = IntArray(2)
            delView.getLocationOnScreen(location)
            val left = location[0]
            val top = location[1]
            val right = left + delView.measuredWidth
            val bottom = top + delView.measuredHeight
            val delBean = MantleBean(left = left, top = top, right = right, bottom = bottom)
            shoppingCartAdapter?.mantleBeans?.add(delBean)
        }
    }

}
