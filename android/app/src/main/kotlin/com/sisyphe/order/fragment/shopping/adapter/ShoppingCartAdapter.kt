package com.sisyphe.order.fragment.shopping.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.FragmentManager
import com.sisyphe.framework.event.ShoppingCartAdapterFinishEvent
import com.sisyphe.gaea.entity.shoppingcart.ProductBean
import com.sisyphe.gaea.pojo.response.CommodityBasicEntity.GiftProductInfo
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibOrderFragmentRecommendItemBinding
import com.sisyphe.mobile.databinding.LibOrderShoppingCartFragmentItemChildBinding
import com.sisyphe.mobile.databinding.LibOrderShoppingCartFragmentItemCombinationBottomBinding
import com.sisyphe.mobile.databinding.LibOrderShoppingCartFragmentItemCombinationHeadBinding
import com.sisyphe.mobile.databinding.LibOrderShoppingCartFragmentItemEmptyBinding
import com.sisyphe.mobile.databinding.LibOrderShoppingCartFragmentItemGiftBinding
import com.sisyphe.mobile.databinding.LibOrderShoppingCartFragmentItemGroupBinding
import com.sisyphe.mobile.databinding.LibOrderShoppingCartFragmentItemOtherBinding
import com.sisyphe.mobile.databinding.LibOrderShoppingCartFragmentItemRecommendTitleBinding
import com.sisyphe.order.activity.shopping.bean.EmptyBean
import com.sisyphe.order.activity.shopping.bean.GroupGoodsEntity
import com.sisyphe.order.activity.shopping.bean.MantleBean
import com.sisyphe.order.activity.shopping.bean.ShopBean
import com.sisyphe.order.activity.shopping.communal.adapter.CartAdapter
import com.sisyphe.order.activity.shopping.communal.bean.CartItemBean
import com.sisyphe.order.activity.shopping.communal.bean.ICartItem
import com.sisyphe.order.activity.shopping.communal.holder.CartViewHolder
import com.sisyphe.order.activity.shopping.holder.ChildEmptyViewHolder
import com.sisyphe.order.activity.shopping.holder.ChildViewHolder
import com.sisyphe.order.activity.shopping.holder.CombinationBodyViewHolder
import com.sisyphe.order.activity.shopping.holder.CombinationFootViewHolder
import com.sisyphe.order.activity.shopping.holder.CombinationHeadViewHolder
import com.sisyphe.order.activity.shopping.holder.GiftViewHolder
import com.sisyphe.order.activity.shopping.holder.GridItemViewHolder
import com.sisyphe.order.activity.shopping.holder.GridTitleViewHolder
import com.sisyphe.order.activity.shopping.holder.GroupViewHolder
import com.sisyphe.order.activity.shopping.holder.InvalidTitleViewHolder
import com.sisyphe.order.activity.shopping.listener.SimpleToShoppingCartItemListener
import org.greenrobot.eventbus.EventBus

class ShoppingCartAdapter(mContext: Context?, val fragmentManager: FragmentManager) : CartAdapter<CartViewHolder>(mContext) {

    /**
     * 用于埋点统计来源页面
     */
    var sourceName: String = ""

    private var itemListener: SimpleToShoppingCartItemListener? = null

    var mantleBeans = mutableListOf<MantleBean>()

    /**
     * 是否需要锚点
     */
    private var pointCode: String? = null

    /**
     * 是否新加入购物车商品
     */
    private var isNewAddShoppingCart: Boolean = false

    /**
     * 是否删除购物车商品
     */
    private var isDelShoppingCart: Boolean = false

    /**
     * 计步器快速重复点击限制
     */
    var lastSystemTimeMillisToCount = 0L

    /**
     * 商品item重复点击限制
     */
    var lastSystemTimeMillisToItem = 0L

    /**
     * 是否允许发送加载完成事件
     */
    private var isAllowLoadDataFinishEvent = true

    /**
     * 统计item绘制数量
     */
    private var statisticsCount = 0

    /**
     * 购物车商品列表
     */
    private var shoppingBeans: MutableList<CartItemBean> = mutableListOf()

    /**
     * 推荐商品列表
     */
    private var recommendBeans: MutableList<CartItemBean> = mutableListOf()

    /**
     * 购物车为空
     */
    private var emptyBeans: MutableList<CartItemBean> = mutableListOf()

    private var onGiftDialogClick: (String?, String?, GiftProductInfo) -> Unit = { _, _, _ -> }

    fun setOnGiftDialogClickListener(onGiftDialogClick: (String?, String?, GiftProductInfo) -> Unit) {
        this.onGiftDialogClick = onGiftDialogClick
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CartViewHolder {
        return when (viewType) {
            ICartItem.TYPE_GROUP -> {
                GroupViewHolder(
                    LibOrderShoppingCartFragmentItemGroupBinding.inflate(LayoutInflater.from(parent.context), parent, false),
                )
            }

            ICartItem.TYPE_INVALID_TITLE -> {
                InvalidTitleViewHolder(
                    LibOrderShoppingCartFragmentItemOtherBinding.inflate(LayoutInflater.from(parent.context), parent, false),
                )
            }

            ICartItem.TYPE_CHILD -> {
                object : ChildViewHolder(LibOrderShoppingCartFragmentItemChildBinding.inflate(LayoutInflater.from(parent.context), parent, false)) {
                    override fun onNeedCalculate() {
                        if (this@ShoppingCartAdapter.onCheckChangeListener != null) {
                            onCheckChangeListener?.onCalculateChanged(null)
                        }
                    }
                }
            }

            ICartItem.TYPE_GIFT -> {
                GiftViewHolder(
                    LibOrderShoppingCartFragmentItemGiftBinding.inflate(LayoutInflater.from(parent.context), parent, false)
                )
            }

            ICartItem.TYPE_COMBINATION_HEAD -> {
                CombinationHeadViewHolder(
                    LibOrderShoppingCartFragmentItemCombinationHeadBinding.inflate(LayoutInflater.from(parent.context), parent, false),
                )
            }

            ICartItem.TYPE_COMBINATION_BODY -> {
                CombinationBodyViewHolder(
                    LibOrderShoppingCartFragmentItemChildBinding.inflate(LayoutInflater.from(parent.context), parent, false)
                )
            }

            ICartItem.TYPE_COMBINATION_FOOT -> {
                CombinationFootViewHolder(
                    LibOrderShoppingCartFragmentItemCombinationBottomBinding.inflate(LayoutInflater.from(parent.context), parent, false)
                )
            }

            ICartItem.TYPE_CHILD_EMPTY -> {
                ChildEmptyViewHolder(
                    LibOrderShoppingCartFragmentItemEmptyBinding.inflate(LayoutInflater.from(parent.context), parent, false)
                )
            }

            ICartItem.TYPE_GRID_TITLE -> {
                GridTitleViewHolder(
                    LibOrderShoppingCartFragmentItemRecommendTitleBinding.inflate(LayoutInflater.from(parent.context), parent, false)
                )
            }

            ICartItem.TYPE_GRID -> {
                GridItemViewHolder(
                    LibOrderFragmentRecommendItemBinding.inflate(LayoutInflater.from(parent.context), parent, false)
                )
            }

            else -> CartViewHolder(View(parent.context))
        }
    }

    override fun onBindViewHolder(holder: CartViewHolder, position: Int) {
        super.onBindViewHolder(holder, position)
        //最后一条界面绘制时，如需锚点则发送该信息
        holder.itemView.viewTreeObserver.addOnGlobalLayoutListener {
            if (isAllowLoadDataFinishEvent && (pointCode != null || isNewAddShoppingCart || isDelShoppingCart) && statisticsCount == 0) {
                //使用完数据后重置
                isAllowLoadDataFinishEvent = false
                ++statisticsCount
                EventBus.getDefault().post(ShoppingCartAdapterFinishEvent(pointCode))
            }
        }

        when (holder) {
            is ChildViewHolder -> {
                mData?.let {
                    holder.refreshData((it[position] as ShopBean), itemListener, this)
                    holder.binding.shoppingCartGiftView.setOnGiftDialogClickListener { giftBean ->
                        onGiftDialogClick(
                            "SKU",
                            (it[position] as ShopBean).product?.skuId,
                            giftBean.copy(
                                mainProductMinQuantity = (it[position] as ShopBean).product?.quantity ?: 0
                            )
                        )
                    }
                }
            }

            is GiftViewHolder -> {
                mData?.let {
                    holder.refreshData((it[position] as ShopBean), it, itemListener, this)
                }
            }

            is GroupViewHolder -> {
                mData?.let {
                    holder.refreshData((it[position] as GroupGoodsEntity), itemListener)
                }
            }

            is CombinationHeadViewHolder -> {
                mData?.let {
                    holder.refreshData((it[position] as ShopBean), itemListener)
                }
            }

            is CombinationBodyViewHolder -> {
                mData?.let {
                    holder.refreshData((it[position] as ShopBean), itemListener, fragmentManager, this)
                }
            }

            is CombinationFootViewHolder -> {
                mData?.let {
                    holder.refreshData((it[position] as ShopBean), itemListener)
                    holder.binding.shoppingCartGiftView.setOnGiftDialogClickListener { giftBean ->
                        onGiftDialogClick(
                            "COMBO",
                            (it[position] as ShopBean).product?.skuId,
                            giftBean.copy(
                                mainProductMinQuantity = (it[position] as ShopBean).product?.quantity ?: 0
                            )
                        )
                    }
                }
            }

            is InvalidTitleViewHolder -> {
                holder.refreshData(itemListener)
            }

            is GridItemViewHolder -> {
                mData?.let {
                    holder.refreshData((it[position] as ShopBean))
                }
            }
        }
    }

    /**
     * 获取正常商品
     */
    fun getNormalProducts(): MutableList<ProductBean> {
        val normalBeans = mutableListOf<ProductBean>()
        shoppingBeans.forEach { iCartItem ->
            if (ICartItem.TYPE_CHILD == iCartItem.itemType || ICartItem.TYPE_GIFT == iCartItem.itemType || ICartItem.TYPE_COMBINATION_HEAD == iCartItem.itemType) {
                val mShopBean = (iCartItem as ShopBean)
                if (mShopBean.isNormal) {
                    val productBean = mShopBean.product
                    productBean?.let { normalBeans.add(it) }
                }
            }
        }
        return normalBeans
    }

    /**
     * 获取所有商品
     */
    fun getAllProducts(): List<ProductBean> {
        val allProductBeans = arrayListOf<ProductBean>()
        shoppingBeans.forEach { iCartItem ->
            if (iCartItem.itemType == ICartItem.TYPE_CHILD || iCartItem.itemType == ICartItem.TYPE_GIFT || iCartItem.itemType == ICartItem.TYPE_COMBINATION_HEAD) {
                val mShopBean = (iCartItem as ShopBean)
                val productBean = mShopBean.product
                productBean?.let {
                    it.activityStatus = mShopBean.activityStatus
                    allProductBeans.add(it)
                }
            }
        }
        return allProductBeans
    }

    /**
     * 获取所有有效商品
     */
    fun getAllValidProducts(): MutableList<ProductBean> {
        val validProductBeans = mutableListOf<ProductBean>()
        shoppingBeans.forEach { iCartItem ->
            if (iCartItem.itemType == ICartItem.TYPE_CHILD || iCartItem.itemType == ICartItem.TYPE_GIFT || iCartItem.itemType == ICartItem.TYPE_COMBINATION_HEAD) {
                val mShopBean = (iCartItem as ShopBean)
                val productBean = mShopBean.product
                productBean?.let {
                    if (!it.isInvalid) {
                        validProductBeans.add(it)
                    }
                }
            }
        }
        return validProductBeans
    }

    /**
     * 获取所有失效商品
     */
    fun getAllInvalidProducts(): MutableList<ProductBean> {
        val invalidProductBeans = mutableListOf<ProductBean>()
        shoppingBeans.forEach { iCartItem ->
            if (iCartItem.itemType == ICartItem.TYPE_CHILD || iCartItem.itemType == ICartItem.TYPE_GIFT || iCartItem.itemType == ICartItem.TYPE_COMBINATION_HEAD) {
                val mShopBean = (iCartItem as ShopBean)
                val productBean = mShopBean.product
                productBean?.let {
                    if (it.isInvalid) {
                        invalidProductBeans.add(it)
                    }
                }
            }
        }
        return invalidProductBeans
    }

    /**
     * 有效的商品选中
     */
    fun getProduct2InvalidSelected(): MutableList<ProductBean> {
        val validProductBeans = mutableListOf<ProductBean>()
        shoppingBeans.forEach { iCartItem ->
            if (iCartItem.itemType == ICartItem.TYPE_CHILD || iCartItem.itemType == ICartItem.TYPE_GIFT || iCartItem.itemType == ICartItem.TYPE_COMBINATION_HEAD) {
                val mShopBean = (iCartItem as ShopBean)
                val productBean = mShopBean.product
                productBean?.let {

                    if (!it.isInvalid && it.chooseStatus == 1) {
                        validProductBeans.add(it)
                    }
                }
            }
        }
        return validProductBeans
    }

    /**
     * 获取选中商品和对应组中的所有活动
     */
    fun getProductActionProducts(cartId: String, activityCode: String): MutableList<ProductBean> {
        val productBeans = mutableListOf<ProductBean>()
        shoppingBeans.forEach { iCartItem ->
            if (iCartItem.itemType == ICartItem.TYPE_CHILD || iCartItem.itemType == ICartItem.TYPE_GIFT || iCartItem.itemType == ICartItem.TYPE_COMBINATION_HEAD) {
                val mShopBean = (iCartItem as ShopBean)
                val isNormal = mShopBean.isNormal
                val productBean = mShopBean.product
                val mActivityCode = productBean?.activityCode
                val mCartId = productBean?.id
                if (isNormal) {
                    if (mCartId == cartId) {
                        productBeans.add(productBean)
                    }
                } else {
                    if (mActivityCode == activityCode) {
                        productBeans.add(productBean)
                    }
                }
            }
        }
        return productBeans
    }

    /**
     * 获取活动商品(对应分组下的活动商品)
     */
    fun getActionProductsToGroup(bean: GroupGoodsEntity): MutableList<ProductBean> {
        val actionBeans = mutableListOf<ProductBean>()
        val activityCode = bean.activityCode
        //有效循环
        var isCycle = false
        val count = shoppingBeans.size
        for (i in 0 until count) {
            val iCartItem = shoppingBeans[i]
            if (iCartItem.itemType == ICartItem.TYPE_GROUP) {
                val mGroupGoodsEntity = (iCartItem as GroupGoodsEntity)
                val mActivityCode = mGroupGoodsEntity.activityCode
                isCycle = mActivityCode == activityCode
            }
            if (iCartItem.itemType == ICartItem.TYPE_CHILD || iCartItem.itemType == ICartItem.TYPE_GIFT || iCartItem.itemType == ICartItem.TYPE_COMBINATION_HEAD) {
                val mShopBean = (iCartItem as ShopBean)
                val isNormal = mShopBean.isNormal
                if (isCycle && !isNormal) {
                    val productBean = mShopBean.product
                    productBean?.let { mBean -> actionBeans.add(mBean) }
                }
            }
        }
        return actionBeans
    }

    /**
     * 获取锚点位置
     */
    fun getAppointProduct(cartId: String): Int {
        var position = -1
        val count = shoppingBeans.size
        for (i in 0 until count) {
            val iCartItem = shoppingBeans[i]
            if (iCartItem.itemType == ICartItem.TYPE_CHILD || iCartItem.itemType == ICartItem.TYPE_GIFT || iCartItem.itemType == ICartItem.TYPE_COMBINATION_HEAD) {
                val mShopBean = (iCartItem as ShopBean)
                if (mShopBean.isNormal && mShopBean.product?.id == cartId) {
                    position = i
                    break
                }
            }
        }
        return position
    }

    fun setPointCode(pointCode: String?) {
        this.pointCode = pointCode
    }

    fun setNewAddShoppingCart(status: Boolean) {
        isNewAddShoppingCart = status
    }

    fun setDelShoppingCart(status: Boolean) {
        isDelShoppingCart = status
    }

    fun setShoppingData(shoppingItemBeans: MutableList<CartItemBean>) {
        statisticsCount = 0
        shoppingBeans.clear()
        shoppingBeans.addAll(shoppingItemBeans)
        if (shoppingBeans.size > 0) {
            setNewData(shoppingBeans)
            addNewData(recommendBeans)
        } else {
            setEmptyData(R.mipmap.lib_framework_v2_no_data, "购物车是空的，再去逛逛吧")
        }
    }

    fun setRecommendData(recommendItemBeans: MutableList<CartItemBean>) {
        recommendBeans.clear()
        recommendBeans.addAll(recommendItemBeans)
        if (shoppingBeans.size > 0) {
            setNewData(shoppingBeans)
            addNewData(recommendBeans)
        } else {
            setEmptyData(R.mipmap.lib_framework_v2_no_data, "购物车是空的，再去逛逛吧")
        }
    }

    fun addRecommendData(recommendItemBeans: MutableList<CartItemBean>) {
        recommendBeans.addAll(recommendItemBeans)
        addNewData(recommendItemBeans)
    }

    fun setEmptyData(rid: Int, msg: String) {
        statisticsCount = 0
        shoppingBeans.clear()
        createEmptyData(rid, msg)
        setNewData(emptyBeans)
        addNewData(recommendBeans)
    }

    private fun createEmptyData(rid: Int, msg: String) {
        emptyBeans.clear()
        //推荐标签分组
        val emptyBean = EmptyBean()
        emptyBean.icoRid = rid
        emptyBean.message = msg
        emptyBean.itemType = ICartItem.TYPE_CHILD_EMPTY
        emptyBeans.add(emptyBean)
    }


    fun getShoppingItemCount(): Int {
        return shoppingBeans.size
    }

    fun getRecommendItemCount(): Int {
        return recommendBeans.size
    }

    fun setAllowLoadDataFinishEvent(status: Boolean) {
        isAllowLoadDataFinishEvent = status
    }

    fun isFullRow(position: Int): Int {
        val type = mData?.get(position)?.itemType
        return if (type == ICartItem.TYPE_GRID) {
            1
        } else {
            3
        }
    }

    fun setOnItemListener(listener: SimpleToShoppingCartItemListener) {
        itemListener = listener
    }
}