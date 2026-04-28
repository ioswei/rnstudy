package com.sisyphe.order.activity.shopping.listener

import com.sisyphe.gaea.entity.shoppingcart.ProductBean
import com.sisyphe.gaea.entity.shoppingcart.ShoppingCartEntity
import com.sisyphe.order.activity.shopping.bean.GroupGoodsEntity

interface SimpleToShoppingCartItemListener {

    /**
     * 去凑单/再逛逛/去换购/选满赠商品 (注意：满赠与换购需要调用后端前置接口:isRequest)
     */
    fun onActionProductSelect(groupGoodsEntity: GroupGoodsEntity, position: Int, isRequest: Boolean, actionStatusType: String)

    /**
     * 弹出规格选择（文创sku选择框）
     * */
    fun onSKUSelect(
        cartId: String,
        activityCode: String,
        spuCode: String,
        skuCode: String,
        skuCount: Int,
        spuType: Int
    )

    /**
     * 数量改变监听
     * */
    fun onCountChange(count: Int, productBean: ProductBean, position: Int)

    /**
     * 换活动
     */
    fun onActionSwitch(productBean: ProductBean)

    /**
     * 收藏和删除
     */
    fun onCollectionOrDel(isCollection: Boolean, productBean: ProductBean, isNormal: Boolean)

    /**
     * 商品勾选状态设置
     */
    fun onCheckStatus(isCheck: Boolean, productBean: ProductBean? = null, groupGoodsEntity: GroupGoodsEntity? = null)

    /**
     * 更新购物车数据
     */
    fun refreshShoppingCartProductList(pointCode: String?, shoppingCartEntity: ShoppingCartEntity?)

    /**
     * 失效商品移入收藏夹
     */
    fun onCollectionToInvalid(productBeans: MutableList<ProductBean>)

    /**
     * 失效商品批量删除
     */
    fun onDelToToInvalid(productBeans: MutableList<ProductBean>)

    /**
     * 加载动画
     */
    fun loading(isLoading: Boolean)
}