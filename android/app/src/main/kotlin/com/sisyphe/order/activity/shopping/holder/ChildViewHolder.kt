package com.sisyphe.order.activity.shopping.holder

import android.annotation.SuppressLint
import android.text.Editable
import android.text.Spanned
import android.text.TextWatcher
import android.text.style.LeadingMarginSpan
import android.view.View
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.text.buildSpannedString
import com.sisyphe.framework.appendAuthorName
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.jumpGoodsDetails
import com.sisyphe.framework.utils.setDrawableRes
import com.sisyphe.framework.view.SisypheFragmentDialog
import com.sisyphe.gaea.entity.shoppingcart.ProductBean
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibOrderShoppingCartFragmentItemChildBinding
import com.sisyphe.order.activity.shopping.bean.MantleBean
import com.sisyphe.order.activity.shopping.bean.NormalGoodsStyle
import com.sisyphe.order.activity.shopping.bean.ShopBean
import com.sisyphe.order.activity.shopping.communal.holder.CartViewHolder
import com.sisyphe.order.activity.shopping.listener.SimpleToShoppingCartItemListener
import com.sisyphe.order.fragment.shopping.adapter.ShoppingCartAdapter
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.mContext
import com.sisyphe.toolkit.roundPx
import com.sisyphe.toolkit.toast
import dagger.hilt.android.internal.managers.FragmentComponentManager

abstract class ChildViewHolder(val binding: LibOrderShoppingCartFragmentItemChildBinding) :
    CartViewHolder(binding.root, binding.libOrderFragmentShoppingCartCheckbox.id), View.OnClickListener {

    /**
     * 用于埋点统计来源页面
     */
    var sourceName: String = "购物车页"

    private var itemListener: SimpleToShoppingCartItemListener? = null

    private var mantlePosition = -1

    private var shoppingCartAdapter: ShoppingCartAdapter? = null

    fun refreshData(
        shopBean: ShopBean,
        listener: SimpleToShoppingCartItemListener?,
        shoppingCartAdapter: ShoppingCartAdapter
    ) {
        this.itemListener = listener
        this.shoppingCartAdapter = shoppingCartAdapter
        val productBean = shopBean.product
        // 设置库存：根据限购和最大CommonConstant.BUY_LIMIT_COUNT
        productBean?.stockAmount =
            if ((productBean?.quantityLimit ?: 0) > 0 && (productBean?.quantityLimit ?: 0) <= CommonConstant.BUY_LIMIT_COUNT) {
                if ((productBean?.quantityLimit ?: 0) > (productBean?.stockAmount ?: 0)) {
                    (productBean?.stockAmount ?: 0)
                } else {
                    (productBean?.quantityLimit ?: 0)
                }
            } else {
                if ((productBean?.stockAmount ?: 0) > CommonConstant.BUY_LIMIT_COUNT) {
                    CommonConstant.BUY_LIMIT_COUNT
                } else {
                    productBean?.stockAmount ?: 0
                }
            }
        //请注意顺序（1、初始化（initVarietyStatus），2、处理商品显示（dealProductShow），3、处理失效和售馨）
        initVarietyStatus()
        productBean?.let {
            dealProductShow(it)
            dealInvalidSellingStatus(it)
        }
        dealEnable(shopBean)
        productBean?.let {
            setOnChildClickListener(it, bindingAdapterPosition)
            dealMantleToCollectionOrDelListener(bindingAdapterPosition, it)
        }
        setBgStyle(shopBean.normalGoodsStyle)

        val giftBean = productBean?.giftInfo
        if (null != giftBean) {
            setGiftBean(giftBean)
            binding.shoppingCartGiftView.visibility = View.VISIBLE
        } else {
            binding.shoppingCartGiftView.visibility = View.GONE
        }
    }

    /**
     * 设置赠品
     */
    private fun setGiftBean(giftBean: ProductBean.GiftBean) {
        binding.shoppingCartGiftView.insertGiftBean(giftBean)
    }

    /**
     * 初始化根据参数变化的控件显示状态(默认以图书，非文创商品)
     */
    private fun initVarietyStatus() {
        binding.libOrderFragmentShoppingCartNormal.visibility = View.VISIBLE
        mCheckBox?.visibility = View.VISIBLE//选择器（正常商品展示，换购商品隐藏，但状态为选中）

        binding.libOrderFragmentShoppingCartCoverImage.setShowPresale(false)//预售标志

        binding.libOrderFragmentShoppingCartAuthor.visibility = View.VISIBLE//作者
        binding.libOrderFragmentShoppingCartPress.visibility = View.VISIBLE//出版社
        binding.libOrderFragmentShoppingCartSelectCategory.visibility = View.GONE//参数选择

        binding.libOrderFragmentShoppingCartCounter.visibility = View.VISIBLE//计步器（与车车互斥）
        binding.libOrderFragmentShoppingCartPrice.visibility = View.VISIBLE//单价（同划价一同显示，与失效互斥）
        binding.libOrderFragmentShoppingCartPricing.visibility = View.VISIBLE//划价（同单价一同显示，与失效互斥）
        binding.libOrderFragmentShoppingCartStatusTag.visibility = View.GONE//商品状态：缺货、下架

        binding.libOrderFragmentShoppingCartItemPriceLayout.visibility = View.VISIBLE//显示价格
        binding.libOrderFragmentShoppingCartSelectSkuNotify.visibility = View.GONE//当前规格重选原因提示
        binding.libOrderFragmentShoppingCartAgain.visibility = View.GONE//sku规格重选

        binding.libOrderFragmentShoppingCartSelectCategory.apply {
            isEnabled = true
            setDrawableRes(
                rightDrawableRes = R.drawable.lib_order_ic_gray_down_arrow,
                drawablePadding = 4f
            )
            setPadding(8f.roundPx(), 0, 4f.roundPx(), 0)
        }
        //禁用编辑
        binding.libOrderFragmentShoppingCartCounter.enableEditor(false)
    }

    /**
     * 显示商品信息
     */
    private fun dealProductShow(productBean: ProductBean) {
        //名称spuName
        val productName = productBean.appShowName
        //封面 如果商品已失效则展示默认图
        val coverImageUrl = if (productBean.isExpire) "" else productBean.imgUrl
        //数量
        val quantity = productBean.quantity
        //sku价格
        val price = productBean.showPrice
        //所选参数
        var property = productBean.skuPropertyLocal
        //1书，3非书
        var type = productBean.spuType

        //是否可以换购
        val activityCount = productBean.goodsActivityCount

        if (activityCount > 1) {
            binding.libOrderFragmentShoppingCartSwitchAction.visibility = View.VISIBLE
        } else {
            binding.libOrderFragmentShoppingCartSwitchAction.visibility = View.GONE
        }

        //区分图书文创显示对应具体特性
        binding.libOrderFragmentShoppingCartSelectCategory.visibility = View.VISIBLE
        //没有可选SKU参数
        if (property == null || "" == property) {
            binding.libOrderFragmentShoppingCartSelectCategory.visibility = View.GONE
        }

        if ((productBean.goodsAggList?.size ?: 0) > 0) {
            //所选参数
            property =
                productBean.goodsAggList?.filter { goodsAggEntity -> goodsAggEntity.skuCode == productBean.skuId }
                    ?.let {
                        if (it.isNotEmpty()) {
                            it[0].aggregateName ?: ""
                        } else {
                            ""
                        }
                    }
            binding.libOrderFragmentShoppingCartSelectCategory.visibility = View.VISIBLE
        }
        //包邮
        binding.libOrderFragmentShoppingCartPostLabel.apply {
            visibility = if (productBean.isSingletonFreeShipping) View.VISIBLE else View.GONE
        }
        //加载商品名称
        binding.libOrderFragmentShoppingCartTitle.apply {
            text = buildSpannedString {
                if (productBean.isSingletonFreeShipping) {
                    append(
                        "",
                        LeadingMarginSpan.Standard(28f.roundPx(), 0),
                        Spanned.SPAN_INCLUSIVE_EXCLUSIVE
                    )
                }
                append(productName)
            }
        }
        //加载商品sku(只有文创显示)
        binding.libOrderFragmentShoppingCartSelectCategory.text = property
        //加载商品作者（只有图书显示）
        val authorName = productBean.authorAdapter.appendAuthorName()

        binding.libOrderFragmentShoppingCartAuthor.text = authorName
        if (type == 1 && authorName.trim().isNotEmpty()) {
            //图书
            binding.libOrderFragmentShoppingCartAuthor.visibility = View.VISIBLE
        } else {
            //文创商品（非书）
            binding.libOrderFragmentShoppingCartAuthor.visibility = View.GONE
        }

        //加载商品出版社（只有图书显示）
        val pressName = if (productBean.pressInfo != null) {
            productBean.pressInfo?.pressName ?: ""
        } else {
            ""
        }
        if (type == 1 && pressName.isNotEmpty()) {
            binding.libOrderFragmentShoppingCartPress.visibility = View.VISIBLE
        } else {
            binding.libOrderFragmentShoppingCartPress.visibility = View.GONE
        }
        binding.libOrderFragmentShoppingCartPress.text = pressName
        //加载商品价格
        binding.libOrderFragmentShoppingCartPrice.text = price
        //加载商品划线价
        binding.libOrderFragmentShoppingCartPricing.visibility = View.INVISIBLE

        //加载商品数量
        binding.libOrderFragmentShoppingCartCounter.apply {
            setNotify(true)
            if (productBean.stockAmount == 0) {
                setMin(0)
                setMax(0)
            } else {
                setMin(1)
                setMax(productBean.stockAmount)
            }

            setAllowExceedMax(true)
            text(quantity)
        }
        if (productBean.isExpire) {
            type = 1
        }
        //加载商品封面
        binding.libOrderFragmentShoppingCartCoverImage.apply {
            setImageUrl(
                url = coverImageUrl,
                localDrawableRes = null,
                spuType = type ?: 1
            )
            setShowStyleTwo(type ?: 1)
        }

        //是否显示预售（不区分文创和图书）
        binding.libOrderFragmentShoppingCartCoverImage.setShowPresale(productBean.isAdvanceSale)

        // 未开售
        binding.libOrderFragmentShoppingCartPresale.visibility = View.GONE

        //显示选中状态(0否 1是)
        mCheckBox?.isChecked = productBean.chooseStatus != 0
    }

    /***
     * 处理 失效||售馨||未开售||直送不卖 状态
     */
    private fun dealInvalidSellingStatus(productBean: ProductBean) {
        // 是否在失效区
        if (productBean.isInvalid) {
            //可选数量(计数器)
            binding.libOrderFragmentShoppingCartCounter.visibility = View.GONE
            if (
                ((productBean.isAdvanceSale && productBean.cartAdvanceSaleState == 1) || productBean.onSale == 0) &&
                !productBean.isExpire &&
                productBean.onSale != 2 &&
                productBean.unSale != 1
            ) {
                /* (预售&&未开始)||未开售||非只送不卖 */
                binding.libOrderFragmentShoppingCartStatusTag.visibility = View.GONE
                binding.libOrderFragmentShoppingCartPresale.visibility = View.VISIBLE
                binding.libOrderFragmentShoppingCartPresale.apply {
                    setFrom(Router.FragmentScope.shoppingCartFragment)
                    setData(productBean)
                    setClickBlock { true }
                }
            } else {
                binding.libOrderFragmentShoppingCartStatusTag.visibility = View.VISIBLE
                binding.libOrderFragmentShoppingCartPresale.visibility = View.GONE
                if (0 == productBean.appChannelOpen) {
                    /* app售卖渠道未开启 */
                    binding.libOrderFragmentShoppingCartStatusTag.text = "停售"
                } else if (productBean.isExpire || productBean.unSale == 1) {
                    /* 失效下架||只送不卖 */
                    binding.libOrderFragmentShoppingCartStatusTag.text = "已失效"
                    binding.libOrderFragmentShoppingCartAuthor.visibility = View.GONE
                    binding.libOrderFragmentShoppingCartPress.visibility = View.GONE
                    binding.libOrderFragmentShoppingCartSelectCategory.visibility = View.INVISIBLE
                    binding.libOrderFragmentShoppingCartItemPriceLayout.visibility = View.INVISIBLE
                } else if (productBean.onSale == 2) {
                    /* 售馨缺货，替换补货标签 */
                    binding.libOrderFragmentShoppingCartStatusTag.text = "停售"
                } else if (productBean.isSoldOut || (productBean.isAdvanceSale && productBean.cartAdvanceSaleState == 3)) {
                    /* 售馨缺货，替换补货标签 */
                    binding.libOrderFragmentShoppingCartStatusTag.text = "缺货"
                } else {
                    binding.libOrderFragmentShoppingCartStatusTag.visibility = View.GONE
                }
            }

            if (productBean.available || productBean.goodsAggAvailable) {
                binding.libOrderFragmentShoppingCartAgain.visibility = View.VISIBLE
            } else {
                binding.libOrderFragmentShoppingCartSelectCategory.apply {
                    isEnabled = false
                    setDrawableRes()
                    setPadding(8f.roundPx(), 0, 8f.roundPx(), 0)
                }
            }
        }
    }

    /**
     * 处理管理（需要判断编辑状态（在编辑状态下所有，选择框可用）
     */
    private fun dealEnable(shopBean: ShopBean) {
        val productBean = shopBean.product

        mCheckBox?.isEnabled = true
        // 是否在失效区
        if (productBean?.isInvalid == true) {
            mCheckBox?.isEnabled = false
        }
    }

    private fun setOnChildClickListener(productBean: ProductBean, position: Int) {
        /**
         * 选择SKU
         */
        binding.libOrderFragmentShoppingCartSelectCategory.setRepeatClickListener {
            if (productBean.available ||
                productBean.goodsAggAvailable
            ) {
                binding.libOrderFragmentShoppingCartSelectCategory.setCompoundDrawables(
                    binding.libOrderFragmentShoppingCartSelectCategory.compoundDrawables[0], // 保持 drawableLeft 不变
                    binding.libOrderFragmentShoppingCartSelectCategory.compoundDrawables[1], // 保持 drawableTop 不变
                    binding.libOrderFragmentShoppingCartSelectCategory.compoundDrawables[2],
                    binding.libOrderFragmentShoppingCartSelectCategory.compoundDrawables[3]  // 保持 drawableBottom 不变
                )

                val cartId = productBean.id
                val activityCode = productBean.activityCode
                val spuType = productBean.spuType ?: 3
                val spuCode = productBean.spuCode
                val skuCode = productBean.skuId
                binding.libOrderFragmentShoppingCartCounter.getViewVal().let { count ->
                    itemListener?.onSKUSelect(
                        cartId = cartId,
                        activityCode = activityCode,
                        spuCode = spuCode,
                        skuCode = skuCode,
                        skuCount = count,
                        spuType = spuType,
                    )
                }
            } else {
                //不能切换规格
                binding.libOrderFragmentShoppingCartSelectCategory.setCompoundDrawables(
                    binding.libOrderFragmentShoppingCartSelectCategory.compoundDrawables[0], // 保持 drawableLeft 不变
                    binding.libOrderFragmentShoppingCartSelectCategory.compoundDrawables[1], // 保持 drawableTop 不变
                    null, // 移除 drawableRight
                    binding.libOrderFragmentShoppingCartSelectCategory.compoundDrawables[3]  // 保持 drawableBottom 不变
                )
            }

        }
        /**
         * 重选规格
         */
        binding.libOrderFragmentShoppingCartAgain.setRepeatClickListener {
            val cartId = productBean.id
            val activityCode = productBean.activityCode
            val spuCode = productBean.spuCode
            val spuType = productBean.spuType ?: 3
            val skuCode = productBean.skuId
            val count = productBean.quantity
            itemListener?.onSKUSelect(
                cartId = cartId,
                activityCode = activityCode,
                spuCode = spuCode,
                skuCode = skuCode,
                skuCount = count,
                spuType = spuType
            )
        }
        /**
         * 计算数量
         */
        binding.libOrderFragmentShoppingCartCounter.setOnCounterListener(
            onSub = {
                //拦截超库存
                val countVal = interceptMax(it, productBean)
                itemListener?.onCountChange(countVal, productBean, position)
            },
            onAdd = {
                //拦截超库存
                val countVal = interceptMax(it, productBean)
                itemListener?.onCountChange(countVal, productBean, position)
            },
            doEdit = {
                dialogEditor(it, productBean, position)
            }
        )
        /**
         * 跳转对应商品详情
         */
        itemView.setRepeatClickListener {
            val currentTimeMillis = System.currentTimeMillis()
            if (currentTimeMillis - (shoppingCartAdapter?.lastSystemTimeMillisToItem ?: 0) < 800) {
                return@setRepeatClickListener
            }
            shoppingCartAdapter?.lastSystemTimeMillisToItem = currentTimeMillis
            jumpGoodsDetails(
                spuCode = productBean.spuCode,
                skuCode = productBean.skuId.ifEmpty { productBean.skuCode },
                sourceFrom = sourceName,
                isGift = 1 == productBean.openSearch
            )

            val tag = itemView.tag as Int
            if (tag != mantlePosition && mantlePosition != -1) {
                shoppingCartAdapter?.notifyItemChanged(mantlePosition)
                mantlePosition = -1
            }
        }
        /**
         * 换活动
         */
        binding.libOrderFragmentShoppingCartSwitchAction.setRepeatClickListener {
            itemListener?.onActionSwitch(productBean)
        }
        /**
         * 商品勾选状态设置
         */
        mCheckBox?.setRepeatClickListener {
            itemListener?.onCheckStatus(mCheckBox?.isChecked == true, productBean = productBean)
        }
    }

    //拦截超库存
    private fun interceptMax(count: Int, productBean: ProductBean): Int {
        val maxVal = productBean.stockAmount
        return if (count > maxVal) {
            maxVal
        } else {
            count
        }
    }

    /**
     * 修改商品数量
     */
    @SuppressLint("SetTextI18n")
    private fun dialogEditor(count: Int, productBean: ProductBean, position: Int) {
        val countMax = productBean.stockAmount
        val manager =
            (FragmentComponentManager.findActivity(itemView.context) as AppCompatActivity).supportFragmentManager
        SisypheFragmentDialog<Unit>(
            layoutRes = R.layout.lib_order_dialog_shoppingcart_editor,
            isCanceledOnTouchOutside = true
        ) { _, view, dialog ->
            val content =
                view.findViewById<EditText>(R.id.lib_order_dialog_shoppingcart_editor_content)
            val sub = view.findViewById<ImageView>(R.id.lib_order_dialog_shoppingcart_editor_sub)
            val add = view.findViewById<ImageView>(R.id.lib_order_dialog_shoppingcart_editor_add)
            content?.setText("$count")
            if (count <= 1) {
                sub.setImageResource(R.drawable.lib_order_dialog_shoppingcart_editor_ic_sub)
            } else {
                sub.setImageResource(R.drawable.lib_order_dialog_shoppingcart_editor_ic_sub_enable)
            }
            if (count >= countMax) {
                add.setImageResource(R.drawable.lib_order_dialog_shoppingcart_editor_ic_add)
            } else {
                add.setImageResource(R.drawable.lib_order_dialog_shoppingcart_editor_ic_add_enable)
            }

            content.addTextChangedListener(object : TextWatcher {
                override fun beforeTextChanged(
                    s: CharSequence?,
                    start: Int,
                    count: Int,
                    after: Int
                ) {
                }

                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}

                override fun afterTextChanged(s: Editable?) {
                    if ("" == s.toString()) {
                        sub.setImageResource(R.drawable.lib_order_dialog_shoppingcart_editor_ic_sub)
                        add.setImageResource(R.drawable.lib_order_dialog_shoppingcart_editor_ic_add)
                        return
                    }
                    val currentCount = s.toString().toInt()
                    if (currentCount <= 1) {
                        sub.setImageResource(R.drawable.lib_order_dialog_shoppingcart_editor_ic_sub)
                    } else {
                        sub.setImageResource(R.drawable.lib_order_dialog_shoppingcart_editor_ic_sub_enable)
                    }
                    if (currentCount >= countMax) {
                        add.setImageResource(R.drawable.lib_order_dialog_shoppingcart_editor_ic_add)
                    } else {
                        add.setImageResource(R.drawable.lib_order_dialog_shoppingcart_editor_ic_add_enable)
                    }
                    if (currentCount <= 0 || currentCount > countMax) {
                        if (System.currentTimeMillis() - (shoppingCartAdapter?.lastSystemTimeMillisToCount
                                ?: 0) > 800
                        ) {
                            binding.root.context.toast("数量超出范围")
                        }
                        shoppingCartAdapter?.lastSystemTimeMillisToCount =
                            System.currentTimeMillis()
                        if (currentCount <= 0) {
                            content.setText("1")
                        } else {
                            content.setText("$countMax")
                        }
                    }
                    var index = s.toString().length
                    if (index == 0) {
                        index = 1
                    }

                    try {
                        content.setSelection(index)
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }

                }

            })

            var clickTime = 0L
            view.findViewById<TextView>(R.id.lib_order_dialog_shoppingcart_editor_btn_commit)
                ?.apply {
                    setOnClickListener {
                        if (content.text.toString().isEmpty()) {
                            val currentTimeMillis = System.currentTimeMillis()
                            if (currentTimeMillis - clickTime > 600) {
                                Toast.makeText(mContext, "请输入购买数量", Toast.LENGTH_SHORT)
                                    .show()
                                clickTime = currentTimeMillis
                            }
                        } else {
                            val editCount = content.text.toString().toInt()
                            itemListener?.onCountChange(editCount, productBean, position)
                            dialog.dismiss()
                        }
                    }
                }
            view.findViewById<TextView>(R.id.lib_order_dialog_shoppingcart_editor_btn_cancel)
                ?.apply {
                    setOnClickListener {
                        dialog.dismiss()
                    }
                }
            sub.setRepeatClickListener {
                if (content.text.toString().trim() == "") {
                    return@setRepeatClickListener
                }
                val editCount = content.text.toString().toInt()
                if (editCount <= 1) {
                    Toast.makeText(mContext, "数量不能再少啦", Toast.LENGTH_SHORT).show()
                    return@setRepeatClickListener
                }
                content.setText((editCount - 1).toString())
            }
            add.setRepeatClickListener {
                if (content.text.toString().trim() == "") {
                    return@setRepeatClickListener
                }
                val editCount = (content.text.toString().toInt()) + 1
                content.setText(editCount.toString())

            }

        }.open(manager)
    }

    /**
     * 处理收藏与删除蒙层
     */
    @SuppressLint("ClickableViewAccessibility")
    fun dealMantleToCollectionOrDelListener(
        position: Int,
        productBean: ProductBean
    ) {
        binding.libOrderFragmentShoppingCartItemMantle.visibility = View.GONE
        itemView.tag = position
        //正常商品
        binding.libOrderFragmentShoppingCartItemMantleCollection.setRepeatClickListener {
            itemListener?.onCollectionOrDel(true, productBean, true)
            shoppingCartAdapter?.notifyItemChanged(mantlePosition)
            mantlePosition = -1
        }

        itemView.setOnLongClickListener {
            // 图书&&未在失效区
//            if (productBean.goodsType == 1 && !productBean.isInvalid) {
            val productBeans = shoppingCartAdapter?.getAllProducts() ?: mutableListOf()
            productBeans.forEach {
                it.isMantle = false
            }
            productBean.isMantle = true
            binding.libOrderFragmentShoppingCartItemMantle.visibility = View.VISIBLE
            binding.libOrderFragmentShoppingCartItemMantle.viewTreeObserver.addOnGlobalLayoutListener {
                createMantleBean(
                    binding.libOrderFragmentShoppingCartItemMantleCollection,
                    binding.libOrderFragmentShoppingCartItemMantleDel
                )
            }

            mantlePosition = position
//            }
            true
        }
        binding.libOrderFragmentShoppingCartItemMantleDel.setRepeatClickListener {
            itemListener?.onCollectionOrDel(false, productBean, true)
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

    override fun onClick(v: View) {
    }

    /**
     * 这里因为把 ViewHolder 没有写到 adapter 中作为内部类，所以对事件写了一个回调的抽象方法。
     * 如果不想这样写，你可以在以下方式中选其一：
     * 1. 将 ViewHolder 写到 Adapter 中作为内部类，这样你就可以访问 Adapter 中的一些方法属性了；
     * 2. 或者，你把 ItemView & ItemChildView 的事件放到 Adapter 中的 onBindViewHolder() 方法中设置。
     */
    abstract fun onNeedCalculate()

    private fun setBgStyle(normalGoodsStyle: NormalGoodsStyle) {
        binding.libOrderFragmentShoppingCartNormal.apply {
            var marginTop = 0
            when (normalGoodsStyle) {
                NormalGoodsStyle.HAS_NOT_ACTIVITY -> {
                    // 6f 应为使用的是group的圆角，所以要剪掉
                    marginTop = (12f - 6f).roundPx()
                }

                NormalGoodsStyle.HAS_ACTIVITY_FIRST -> {
                    marginTop = 16f.roundPx()
                }

                NormalGoodsStyle.BEHIND_COMBINATION -> {
                    marginTop = 8f.roundPx()
                }

                NormalGoodsStyle.HAS_ACTIVITY_OTHER -> {
                    marginTop = 4f.roundPx()
                }

                NormalGoodsStyle.FAILURE_ZONE -> {
                    // 6f 应为使用的是group的圆角，所以要剪掉
                    marginTop = (12f - 6f).roundPx()
                }

            }
            (layoutParams as ConstraintLayout.LayoutParams).apply {
                // 12f是书封的顶部阴影，所以要减掉
                setMargins(0, (marginTop - 12f.roundPx()), 0, 0)
            }
        }
    }
}
