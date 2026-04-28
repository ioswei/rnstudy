package com.sisyphe.user.view

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.constraintlayout.widget.ConstraintLayout
import com.alibaba.android.arouter.launcher.ARouter
import com.pocket.doraemon.screenWidth
import com.sisyphe.framework.Cache
import com.sisyphe.framework.LoginJumpUtils
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.gaea.pojo.response.UserCouponNumResponse
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.poseidon.Poseidon
import com.sisyphe.toolkit.calculateAxis
import com.sisyphe.mobile.databinding.LibUserFragmentBodyCartTabViewBinding
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.*

/**
 * 用户中心-购物车、我的订单、优惠券按钮控件
 */
@AndroidEntryPoint
class UserHomeBodyCartTabView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs), CoroutineScope by MainScope() {

    private var binding: LibUserFragmentBodyCartTabViewBinding? = null

    private val entityBeans = mutableMapOf<String, Any>()

    companion object {
        private const val ENTITY_KEY_COUPON = "entity_key_coupon"
    }

    private var onViewInflateListener: (IntArray) -> Unit = {}

    fun setOnViewInflateListener(onViewInflateListener: (IntArray) -> Unit) {
        this.onViewInflateListener = onViewInflateListener
    }

    /**
     * 重新计算位置
     */
    fun reInflate() {
        binding?.libUserFragmentBodyCoupon?.apply {
            launch(Dispatchers.IO) {
                delay(1000L)
                val position = calculateAxis(this@apply)

                withContext(Dispatchers.Main) {
                    onViewInflateListener(position)
                }
            }
        }
    }

    init {
        binding = LibUserFragmentBodyCartTabViewBinding.inflate(LayoutInflater.from(context), this, true)

        layoutParams = ViewGroup.LayoutParams(screenWidth, ViewGroup.LayoutParams.WRAP_CONTENT)

        initView()
    }

    private fun initView() {
        binding?.libUserFragmentBodyCart?.setRepeatClickListener {
            if (authorization()) {
                jumShoppingCar()
            }
        }
        binding?.libUserFragmentBodyOrder?.setRepeatClickListener {
            if (authorization()) {
                jumpOrderList()
            }
        }
        binding?.libUserFragmentBodyCoupon?.apply {
            launch(Dispatchers.IO) {
                delay(1000L)
                val position = calculateAxis(this@apply)

                withContext(Dispatchers.Main) {
                    onViewInflateListener(position)
                }
            }

            setRepeatClickListener {
                if (authorization()) {
                    val entity = entityBeans[ENTITY_KEY_COUPON]
                    jumpCouponList(entity)
                }
            }
        }

        binding?.libUserFragmentBodyFootPrint?.apply {
            setRepeatClickListener {
                if (authorization()) {
                    jumpFootprint()
                }
            }
        }
    }

    /**
     * 检查授权
     */
    fun authorization(): Boolean {
        val token = Poseidon.getString(CommonConstant.SpKey.AUTHORIZATION)
        return if (token.isEmpty()) {
            context?.let { LoginJumpUtils.oneKeyLogin(it) }
            false
        } else {
            true
        }
    }

    /**
     * 跳转购物车
     */
    private fun jumShoppingCar() {
        ARouter.getInstance().build(Router.ActivityScope.shoppingCart).navigation()
    }

    /**
     * 跳转订单列表
     * @param index: 0:全部订单，1待付款，2待发货，3待签收，4退货/售后
     * */
    private fun jumpOrderList() {
        ARouter.getInstance()
            .build(Router.ActivityScope.orderListActivity)
            .withInt(CommonConstant.BundleKey.POSITION, 0)
            .navigation()

        /*订单列表,点击统计*/
        var userCode = ""
        val token = Poseidon.getString(CommonConstant.SpKey.AUTHORIZATION)
        if (token.isNotEmpty()) {
            userCode = Cache.userInfo?.userCode ?: ""
        }
    }

    /**
     * 跳转优惠券列表页
     * */
    private fun jumpCouponList(countBean: Any?) {
        val couponNumBean = when (countBean) {
            null -> {
                UserCouponNumResponse.DataBean()
            }

            is UserCouponNumResponse.DataBean -> {
                countBean
            }

            else -> {
                null
            }
        }
        val userInfo = Cache.userInfo
        ARouter.getInstance().build(Router.ActivityScope.couponListActivity)
            .withInt(
                CommonConstant.BundleKey.COUPON_NUM, couponNumBean?.unusedDiscountedPrice
                    ?: 0
            )
            .withInt(
                CommonConstant.BundleKey.USEEDCOUPON_NUM, couponNumBean?.usedDiscountedPrice
                    ?: 0
            )
            .withInt(
                CommonConstant.BundleKey.OVERDEUCOUPON_NUM, couponNumBean?.expiredSpecialPrice
                    ?: 0
            )
            .withString(CommonConstant.BundleKey.MEMBERCODE, userInfo?.userCode)
            .navigation()
    }

    /**
     * 跳转足迹列表
     */
    private fun jumpFootprint() {
        ARouter.getInstance().build(Router.ActivityScope.myFootprintActivity).navigation()
    }

    private fun showCount(view: TextView, count: Int) {
        if (count > 0) {
            val countVal = if (count > 99) {
                " 99+ "
            } else {
                " $count "
            }
            view.text = countVal
            view.visibility = View.VISIBLE
        } else {
            view.visibility = View.GONE
        }
    }


    fun update(entities: MutableMap<String, Any>) {
        if (entities[ENTITY_KEY_COUPON] != null) {
            val entity = entities[ENTITY_KEY_COUPON] as UserCouponNumResponse.DataBean
            entityBeans[ENTITY_KEY_COUPON] = entity
        }

        this.requestLayout()
    }

    override fun onDetachedFromWindow() {
        super.onDetachedFromWindow()
        cancel()
    }


}