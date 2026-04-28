package com.sisyphe.framework.view

import android.content.Context
import android.graphics.Color
import android.graphics.Rect
import android.util.AttributeSet
import android.util.TypedValue
import android.view.LayoutInflater
import android.view.View
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.content.res.ResourcesCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.alibaba.android.arouter.launcher.ARouter
import com.sisyphe.framework.R
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.databinding.LibFrameworkViewCouponBinding
import com.sisyphe.framework.image.loadSrcImage
import com.sisyphe.framework.utils.setDrawableRes
import com.sisyphe.framework.view.adapter.CouponViewAdapter
import com.sisyphe.gaea.entity.GoodsActivityEntity
import com.sisyphe.gaea.pojo.response.CouponResponseX
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.roundPx

class CouponView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs) {

    private var mCouponEntity: CouponResponseX.ListBean? = null
    private var mEntity: GoodsActivityEntity? = null
    private var binding: LibFrameworkViewCouponBinding? = null
    private var clickBlock: ((ClickType, Any) -> Unit)? = null
    private var fromType: FromType = FromType.TYPE_GOODS_DETAIL
    private var mAdapter: CouponViewAdapter? = null

    init {
        binding = LibFrameworkViewCouponBinding.inflate(LayoutInflater.from(context), this, true)
    }

    fun setData(entity: Any) {
        if (entity is CouponResponseX.ListBean) {
            mCouponEntity = entity
        } else if (entity is GoodsActivityEntity) {
            mEntity = entity
        }

        val isReceive = mEntity?.receive ?: false
        val discountValueColor = mEntity?.discountValueColor ?: mCouponEntity?.discountValueColor
        val displayNameColor = mEntity?.displayNameColor ?: mCouponEntity?.displayNameColor
        val receiveDateColor = mEntity?.receiveDateColor ?: mCouponEntity?.receiveDateColor
        val discount =
            if (!mEntity?.discount.isNullOrEmpty()) {
                mEntity?.discount ?: "0"
            } else if (!mCouponEntity?.discount.isNullOrEmpty()) {
                mCouponEntity?.discount ?: "0"
            } else {
                "0"
            }
        val contentStr = when ((mEntity?.couponShowType ?: mCouponEntity?.couponShowType)) {
            GoodsActivityEntity.CouponShowType.FULL_QUANTITY_FREE -> discount
            GoodsActivityEntity.CouponShowType.EXCHANGE -> "兑换券"
            else -> discount
        }

        binding?.libFrameworkViewCouponGoods?.apply {
            visibility = View.GONE
        }
        binding?.libFrameworkViewCouponCover?.apply {
            ResourcesCompat.getDrawable(context.resources, R.mipmap.lib_framework_ic_coupon_bg, null)?.let {
                this.loadSrcImage(
                    url = mCouponEntity?.pictureUrl ?: mEntity?.backgroundImage ?: "",
                    placeDrawable = it,
                    errorDrawable = it
                )
            }
        }
        binding?.libFrameworkViewCouponTitle?.apply {
            if (displayNameColor != null && displayNameColor != "") {
                setTextColor(Color.parseColor(displayNameColor))
            }
            setTextSize(
                TypedValue.COMPLEX_UNIT_DIP, when (fromType) {
                    FromType.TYPE_ORDER_CONFIRM -> 12f
                    else -> 13f
                }
            )
            text = mEntity?.visibleName ?: mCouponEntity?.visibleName
        }
        binding?.libFrameworkViewCouponDescribe?.apply {
            setTextSize(
                TypedValue.COMPLEX_UNIT_DIP, when (fromType) {
                    FromType.TYPE_ORDER_CONFIRM -> 8f
                    else -> 10f
                }
            )
            text = mEntity?.visibleDescription ?: mCouponEntity?.couponMemo
        }
        binding?.libFrameworkViewCouponContentLabelOne?.apply {
            if (displayNameColor != null && displayNameColor != "") {
                setTextColor(Color.parseColor(discountValueColor))
            }
            setTextSize(TypedValue.COMPLEX_UNIT_DIP, getLabelOneSize(contentStr))
        }
        binding?.libFrameworkViewCouponContentLabelTwo?.apply {
            if (displayNameColor != null && displayNameColor != "") {
                setTextColor(Color.parseColor(discountValueColor))
            }
            setTextSize(TypedValue.COMPLEX_UNIT_DIP, getLabelTwoSize(contentStr))
            if (contentStr.isNotBlank()) {
                setPadding(

                    if (contentStr.last() == ' ') {
                        0
                    } else {
                        2f.roundPx()
                    }, 0, 0, if (contentStr.length > 1) {
                        4f.roundPx()
                    } else {
                        6f.roundPx()
                    }
                )
            }

        }
        /* 优惠 */
        binding?.libFrameworkViewCouponContent?.apply {
            if (displayNameColor != null && displayNameColor != "") {
                setTextColor(Color.parseColor(discountValueColor))
            }
            text = contentStr
            setTextSize(TypedValue.COMPLEX_UNIT_DIP, getContentSize(contentStr))
            visibility = when ((mEntity?.couponShowType ?: mCouponEntity?.couponShowType)) {
                GoodsActivityEntity.CouponShowType.FULL_QUANTITY_FREE,
                GoodsActivityEntity.CouponShowType.EXCHANGE -> View.GONE

                else -> View.VISIBLE
            }
            requestLayout()
        }
        /* 部分 */
        binding?.libFrameworkViewCouponPart?.apply {
            val activityRuleConditionDTO = mEntity?.activityRuleConditionDTO ?: mCouponEntity?.activityRuleConditionDTO
            val activityRuleResultItemDTO = mEntity?.activityRuleResultItemDTO ?: mCouponEntity?.activityRuleResultItemDTO
            val couponType = mEntity?.conditionActivityType ?: mCouponEntity?.couponType
            visibility = if (couponType == "FULL_QUANTITY_DISCOUNT"
                && (activityRuleResultItemDTO?.type == "PRODUCT_PRICE_ASC" || activityRuleResultItemDTO?.type == "PRODUCT_PRICE_DESC")
                && (activityRuleResultItemDTO.amountLimit ?: 0.0) < (activityRuleConditionDTO?.compareValue ?: 0.0)
            ) {
                if (displayNameColor != null && displayNameColor != "") {
                    setTextColor(Color.parseColor(discountValueColor))
                }
                /* 满数量折扣券 */
                View.VISIBLE
            } else {
                View.GONE
            }
        }
        binding?.libFrameworkViewCouponContentTwo?.apply {
            if (displayNameColor != null && displayNameColor != "") {
                setTextColor(Color.parseColor(discountValueColor))
            }
            text = contentStr
            visibility = when ((mEntity?.couponShowType ?: mCouponEntity?.couponShowType)) {
                GoodsActivityEntity.CouponShowType.FULL_QUANTITY_FREE,
                GoodsActivityEntity.CouponShowType.EXCHANGE -> View.VISIBLE

                else -> View.GONE
            }
            requestLayout()
        }
        binding?.libFrameworkViewCouponContentLabelOne?.apply {
            visibility = if ((mEntity?.couponShowType
                    ?: mCouponEntity?.couponShowType) == GoodsActivityEntity.CouponShowType.TYPE_CASH
            ) {
                View.VISIBLE
            } else {
                View.GONE
            }
        }
        binding?.libFrameworkViewCouponContentLabelTwo?.apply {
            visibility = if ((mEntity?.couponShowType
                    ?: mCouponEntity?.couponShowType) == GoodsActivityEntity.CouponShowType.TYPE_DISCOUNT
            ) {
                View.VISIBLE
            } else {
                View.GONE
            }
        }
        binding?.libFrameworkViewCouponDate?.apply {
            if (receiveDateColor != null && receiveDateColor != "") {
                setTextColor(Color.parseColor(receiveDateColor))
            }
            setTextSize(
                TypedValue.COMPLEX_UNIT_DIP, when (fromType) {
                    FromType.TYPE_GOODS_DETAIL -> 10f
                    FromType.TYPE_SHOPPING_CART -> 9f
                    FromType.TYPE_ORDER_CONFIRM -> 9f
                    FromType.TYPE_COUPON_LIST,
                    FromType.TYPE_GIVE -> 11f

                    FromType.TYPE_INTEGRAL_EXCHANGE -> 10f
                }
            )
            setPadding(
                0, when (fromType) {
                    FromType.TYPE_ORDER_CONFIRM -> 2f.roundPx()
                    FromType.TYPE_SHOPPING_CART -> 2f.roundPx()
                    else -> 4f.roundPx()
                }, 0, 0
            )

            val contentSrt = "有效期：${
                mEntity?.timeText ?: if ((mCouponEntity?.startTime?.length ?: 0) > 10 && (mCouponEntity?.endTime?.length ?: 0) > 10) {
                    "${mCouponEntity?.startTime?.replace("-", ".")}至${
                        mCouponEntity?.endTime?.replace("-", ".")
                    }"
                } else {
                    ""
                }
            }"
            text = contentSrt
        }
        binding?.libFrameworkViewCouponState?.apply {
            visibility = if (fromType == FromType.TYPE_COUPON_LIST) {
                if (mCouponEntity?.couponStatus == "1") {
                    GONE
                } else {
                    VISIBLE
                }
            } else {
                GONE
            }
            setImageResource(
                if (mCouponEntity?.couponStatus == "2") {
                    R.mipmap.lib_framework_ic_coupon_overdue
                } else {
                    R.mipmap.lib_framework_ic_coupon_used
                }
            )
        }
        binding?.libFrameworkViewCouponBottomBg?.apply {
            visibility = if (fromType == FromType.TYPE_INTEGRAL_EXCHANGE || fromType == FromType.TYPE_GIVE) {
                View.GONE
            } else {
                View.VISIBLE
            }
        }
        binding?.libFrameworkViewCouponBottom?.apply {
            visibility = if (fromType == FromType.TYPE_INTEGRAL_EXCHANGE || fromType == FromType.TYPE_GIVE) {
                View.GONE
            } else {
                View.VISIBLE
            }
        }
        binding?.libFrameworkViewCouponGoodsBg?.apply {
            visibility = View.GONE
        }
        binding?.libFrameworkViewCouponRuleLabel?.apply {
            setRepeatClickListener {
                isSelected = !isSelected
                binding?.libFrameworkViewCouponDescribe?.visibility = if (isSelected) {
                    View.VISIBLE
                } else {
                    View.GONE
                }
            }
        }

        /* 点击领取/适用商品 */
        binding?.libFrameworkViewCouponReceive?.apply {
            visibility = when (fromType) {
                FromType.TYPE_ORDER_CONFIRM,
                FromType.TYPE_GIVE -> {
                    GONE
                }

                else -> {
                    VISIBLE
                }
            }
            isSelected = isReceive
            text = if (isReceive) {
                setPadding(0, 0, 0, 0)
                "适用商品"
            } else {
                setPadding(11f.roundPx(), 0, 11f.roundPx(), 0)
                "点击领取"
            }
            setDrawableRes(
                rightDrawableRes = if (isReceive) R.drawable.lib_framework_ic_go_green else null,
                drawablePadding = if (isReceive) 6f else 0f
            )
            setRepeatClickListener {
                if (isReceive) {
                    mEntity?.let { clickBlock?.invoke(ClickType.TYPE_DETAIL, it) }
                } else {
                    mEntity?.let { clickBlock?.invoke(ClickType.TYPE_RECEIVE, it) }
                }
            }
        }

        /* 可叠加 */
        binding?.libFrameworkViewCouponSuperposition?.apply {
            visibility = if (fromType == FromType.TYPE_ORDER_CONFIRM && mEntity?.superposition == true) {
                View.VISIBLE
            } else {
                View.GONE
            }
        }

        /* 购物车进入设置布局 */
        if (fromType == FromType.TYPE_SHOPPING_CART) {
            initViewFromShoppingCart(mEntity)
        } else if (fromType == FromType.TYPE_COUPON_LIST) {
            initViewFromCouponList(mCouponEntity)
        }

        binding?.root?.setRepeatClickListener {
            when (fromType) {
                FromType.TYPE_COUPON_LIST -> {
                    mCouponEntity?.let { clickBlock?.invoke(ClickType.TYPE_DETAIL, it) }
                }

                else -> {}
            }
        }
    }

    /**
     * 从购物车进入初始化布局
     */
    private fun initViewFromShoppingCart(mEntity: GoodsActivityEntity?) {
        binding?.libFrameworkViewCouponGoodsBg?.visibility = View.VISIBLE
        binding?.libFrameworkViewCouponGoods?.visibility = View.VISIBLE
        binding?.libFrameworkViewCouponGoodsConditionDivide?.visibility = View.VISIBLE

        binding?.libFrameworkViewCouponBottomBg?.visibility = View.GONE
        binding?.libFrameworkViewCouponBottom?.visibility = View.GONE
        binding?.libFrameworkViewCouponCover?.visibility = View.GONE
        /* 已选 多少 件 */
        binding?.libFrameworkViewCouponGoodsCount?.apply {
            text = "${mEntity?.checkGoodsAdaptationCount ?: "0"}"
        }
        /* 小计 多少 元 */
        binding?.libFrameworkViewCouponGoodsPrice?.apply {
            text = String.format("%.2f", (mEntity?.checkGoodsAdaptationPrice ?: "0.00").toFloat())
        }
        /* 是否满足用券条件 */
        binding?.libFrameworkViewCouponGoodsCondition?.apply {
            text = when (mEntity?.activityDiscountType) {
                "1" -> {
                    "还差￥${String.format("%.2f", (mEntity.checkGoodsAdaptationDiscount).toFloat())}元可用"
                }

                "2" -> {
                    "还差${String.format("%.0f", (mEntity.checkGoodsAdaptationDiscount).toFloat())}件可用"
                }

                else -> {
                    "已满足用券条件"
                }
            }
            isSelected = (mEntity?.isFold != true)
        }
        binding?.libFrameworkViewCouponGoodsConditionGo?.setRepeatClickListener {
            mEntity?.isFold = binding?.libFrameworkViewCouponGoodsCondition?.isSelected ?: false
            binding?.libFrameworkViewCouponGoodsCondition?.isSelected = !(binding?.libFrameworkViewCouponGoodsCondition?.isSelected ?: false)
            binding?.libFrameworkViewCouponGoodsList?.visibility = if (mEntity?.isFold == true) {
                binding?.libFrameworkViewCouponGoodsBg?.setImageResource(R.mipmap.lib_framework_ic_coupon_bg_two)
                View.GONE
            } else {
                binding?.libFrameworkViewCouponGoodsBg?.setImageResource(R.mipmap.lib_framework_ic_coupon_bg_three)
                View.VISIBLE
            }
        }
        /* 商品列表 */
        binding?.libFrameworkViewCouponGoodsList?.apply {
            visibility = if (mEntity?.isFold == true) {
                binding?.libFrameworkViewCouponGoodsBg?.setImageResource(R.mipmap.lib_framework_ic_coupon_bg_two)
                View.GONE
            } else {
                binding?.libFrameworkViewCouponGoodsBg?.setImageResource(R.mipmap.lib_framework_ic_coupon_bg_three)
                View.VISIBLE
            }
            if (mAdapter == null) {
                mAdapter = CouponViewAdapter()

                layoutManager = LinearLayoutManager(context, RecyclerView.HORIZONTAL, false)
                adapter = mAdapter
                addItemDecoration(object : RecyclerView.ItemDecoration() {
                    override fun getItemOffsets(outRect: Rect, view: View, parent: RecyclerView, state: RecyclerView.State) {
                        outRect.right = 12f.roundPx()
                    }
                })
            }
            mAdapter?.apply {
                setData(mEntity?.goodsAdaptations)
                setClickBlock { checked, productBean ->
                    clickBlock?.invoke(ClickType.TYPE_GOODS_CHECK, mutableMapOf("checked" to checked, "productBean" to productBean))
                }
            }
        }
        /* 已领取图标 */
        binding?.libFrameworkViewCouponReceived?.apply {
            visibility = if (mEntity?.receive == true) {
                View.VISIBLE
            } else {
                View.GONE
            }
        }
        /* 点击领取 */
        binding?.libFrameworkViewCouponReceive?.apply {
            visibility = if (mEntity?.receive == true) {
                View.GONE
            } else {
                View.VISIBLE
            }
        }
        /* 再逛逛 */
        binding?.libFrameworkViewCouponGoodsMore?.apply {
            text = if (mEntity?.activityDiscountType == "1" || mEntity?.activityDiscountType == "2") {
                "去凑单"
            } else {
                "再逛逛"
            }
            setRepeatClickListener {
                mEntity?.let { clickBlock?.invoke(ClickType.TYPE_DETAIL, it) }
            }
        }
    }

    /**
     * 从我的优惠券列表进入初始化布局
     */
    private fun initViewFromCouponList(mCouponEntity: CouponResponseX.ListBean?) {
        binding?.libFrameworkViewCouponReceive?.apply {
            visibility = if (mCouponEntity?.hasShowUse == true) {
                VISIBLE
            } else {
                GONE
            }
            isSelected = false
            text = "去使用"
            setDrawableRes()
            setRepeatClickListener {
                ARouter.getInstance()
                    .build(Router.ActivityScope.goodsPreferentialDetailActivity)
                    .withParcelable(
                        CommonConstant.BundleKey.GOODS_ACTIVITY, GoodsActivityEntity(
                            activityCode = mCouponEntity?.couponActivityCode,
                            couponInfoCode = mCouponEntity?.couponCode ?: "",
                            conditionActivityType = mCouponEntity?.couponType ?: "",
                        )
                    )
                    .withString(CommonConstant.BundleKey.GOODS_ACTIVITY_CODE, mCouponEntity?.couponActivityCode)
                    .withString(CommonConstant.BundleKey.SOURCE_FROM, Router.ActivityScope.couponListActivity)
                    .navigation()
            }
        }
    }

    fun setBlock(block: ((ClickType, Any) -> Unit)? = null) {
        clickBlock = block
    }

    fun setFromType(fromType: FromType) {
        this.fromType = fromType
    }

    /**
     * 获取“￥"符号大小
     */
    private fun getLabelOneSize(contentSrt: String): Float {
        return when (fromType) {
            FromType.TYPE_ORDER_CONFIRM -> {
                if (contentSrt.length < 4) {
                    11f
                } else {
                    9f
                }
            }

            else -> {
                if (contentSrt.length < 4) {
                    12f
                } else {
                    10f
                }
            }
        }
    }

    /**
     * 获取数字大小
     */
    private fun getContentSize(contentSrt: String): Float {
        return when (fromType) {
            FromType.TYPE_ORDER_CONFIRM -> {
                if ((contentSrt.length) < 4) {
                    24f
                } else if (contentSrt.length < 5) {
                    21f
                } else {
                    18f
                }
            }

            else -> {
                if (contentSrt.length < 4) {
                    30f
                } else if (contentSrt.length < 5) {
                    24f
                } else {
                    20f
                }
            }
        }
    }

    /**
     * 获取”折“字大小
     */
    private fun getLabelTwoSize(contentSrt: String): Float {
        return when (fromType) {
            FromType.TYPE_ORDER_CONFIRM -> {
                if (contentSrt.length < 4) {
                    11f
                } else {
                    9f
                }
            }

            else -> {
                if (contentSrt.length < 4) {
                    12f
                } else {
                    10f
                }
            }
        }
    }

    enum class ClickType(val value: Int, val describe: String) {
        TYPE_RECEIVE(0, "领取优惠券"),
        TYPE_DETAIL(1, "进入详情"),
        TYPE_GOODS_CHECK(2, "商品选中"),
    }

    enum class FromType(val value: Int, val describe: String) {
        TYPE_GOODS_DETAIL(0, "商品详情"),
        TYPE_SHOPPING_CART(1, "购物车"),
        TYPE_ORDER_CONFIRM(2, "订单确认"),
        TYPE_COUPON_LIST(3, "我的优惠券"),
        TYPE_INTEGRAL_EXCHANGE(4, "兑换券包详情"),
        TYPE_GIVE(5, "优惠券赠送"),
    }

}