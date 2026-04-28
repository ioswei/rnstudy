package com.sisyphe.order.dialog

import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.DialogFragment
import androidx.fragment.app.FragmentManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.pocket.doraemon.screenHeight
import com.pocket.doraemon.screenWidth
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.gaea.entity.shoppingcart.ProductBean
import com.sisyphe.mobile.R
import com.sisyphe.order.activity.adapter.ShoppingCart2StockDialogAdapter
import com.sisyphe.mobile.databinding.LibOrderDialogShoppingCartStockBinding
import com.sisyphe.toolkit.roundPx
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.MainScope

/**
 * 购物车库存不足过滤
 */
class ShoppingCart2StockDialog : DialogFragment(), CoroutineScope by MainScope() {
    private var onDialogListener: OnDialogListener? = null
    private var mainBinding: LibOrderDialogShoppingCartStockBinding? = null
    private val mAdapter by lazy { ShoppingCart2StockDialogAdapter() }
    private val mLayoutManager = LinearLayoutManager(context, RecyclerView.VERTICAL, false)

    companion object {
        fun instance(): ShoppingCart2StockDialog {
            return ShoppingCart2StockDialog()
        }
    }


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setStyle(STYLE_NO_TITLE, R.style.Theme_AppCompat_Dialog)
        isCancelable = true
    }

    override fun onStart() {
        val dialog = dialog
        if (null != dialog) {
            val window = dialog.window
            if (null != window) {
                window.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
                val layoutParams = window.attributes
                layoutParams.width = screenWidth - 76f.roundPx()
                layoutParams.height = (screenHeight * 0.51f).toInt()
                layoutParams.gravity = Gravity.CENTER
                window.setWindowAnimations(R.style.lib_order_dialog_scale_anim)
                window.attributes = layoutParams
            }
        }
        super.onStart()
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        mainBinding = LibOrderDialogShoppingCartStockBinding.inflate(inflater, container, false)
        return mainBinding?.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        mainBinding?.libOrderDialogShoppingCartStockRecyclerView.apply {
            this?.layoutManager = mLayoutManager
            this?.adapter = mAdapter
        }


        mainBinding?.libOrderDialogShoppingCartStockConfirm?.setRepeatClickListener {
            onDialogListener?.onSure()
            dismissAllowingStateLoss()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        mainBinding = null
    }

    /**
     * @param stockOutOfLimitList 库存超限商品列表
     * @param quantityOutOfLimitList 购买数量超限商品列表
     */
    fun updateData(stockOutOfLimitList: MutableList<ProductBean>?, quantityOutOfLimitList: MutableList<ProductBean>?) {
        val mData = mutableListOf<Any>()
        if (!quantityOutOfLimitList.isNullOrEmpty()) {
            mData.add("以下商品加购数超限购数量，请重新选择")
            mData.addAll(quantityOutOfLimitList)
        }
        if (!stockOutOfLimitList.isNullOrEmpty()) {
            mData.add("以下商品加购数超库存数量，请重新选择")
            mData.addAll(stockOutOfLimitList)
        }
        mAdapter.addAllData(mData)
    }

    fun show(fragmentManager: FragmentManager, onDialogListener: OnDialogListener?) {
        this.onDialogListener = onDialogListener
        fragmentManager.beginTransaction().add(this, tag).commitAllowingStateLoss()
    }

    interface OnDialogListener {
        fun onSure()
    }
}