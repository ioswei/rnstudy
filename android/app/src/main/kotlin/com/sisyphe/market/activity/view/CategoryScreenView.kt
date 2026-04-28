package com.sisyphe.market.activity.view

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import android.view.animation.AnimationUtils
import android.widget.RelativeLayout
import androidx.recyclerview.widget.LinearLayoutManager
import com.pocket.doraemon.statusBarHeight
import com.sisyphe.framework.workmanager.storage.MarketCategoryBean
import com.sisyphe.market.activity.view.adapter.CategoryScreenAdapter
import com.sisyphe.mobile.databinding.LibMarketActivityProductCategoryScreenBinding
import com.sisyphe.market.viewModel.CategoryViewModel
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

/**
 * 商品分类筛选
 */
@AndroidEntryPoint
class CategoryScreenView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0
) : RelativeLayout(context, attrs, defStyleAttr) {

    private var mOnScreenClickListener: OnScreenClickListener? = null

    private val mCategoryScreenAdapter by lazy { CategoryScreenAdapter(context, "", categoryViewModel) }

    private val mCategoryBeans: MutableList<MarketCategoryBean> = mutableListOf()

    @Inject
    lateinit var categoryViewModel: CategoryViewModel

    private var binding = LibMarketActivityProductCategoryScreenBinding.inflate(LayoutInflater.from(context), this, true)

    init {
        initRecyclerView()
        setOnClickListener()
    }

    private fun initRecyclerView() {
        binding.libMarketActivityProductCategoryScreenRecyclerView.setPadding(0, statusBarHeight(), 0, 0)
        with(binding.libMarketActivityProductCategoryScreenRecyclerView) {
            layoutManager = LinearLayoutManager(context)
            adapter = mCategoryScreenAdapter
        }
    }

    fun setOnClickListener() {
        binding.libMarketActivityProductCategoryScreenShadow.setOnClickListener {
            dissmiss()
            mOnScreenClickListener?.onDismiss()
        }

        mCategoryScreenAdapter.setOnTagItemClickListener(object : CategoryScreenAdapter.OnTagItemClickListener {
            override fun onTagItemClick(categoryCode: String, categoryName: String, isSelected: Boolean) {
                if (mOnScreenClickListener != null) {
                    mOnScreenClickListener?.onTagItemClick(categoryCode, categoryName, isSelected)
                    dissmiss()
                }
            }

        })
    }

    fun setBindView(categoryBeans: MutableList<MarketCategoryBean>?) {
        if (categoryBeans == null || categoryBeans.size == 0) {
            return
        }
        mCategoryBeans.clear()
        mCategoryBeans.addAll(categoryBeans)
        mCategoryBeans.let { mCategoryScreenAdapter.setData(it, null) }
    }

    fun setOnScreenClickListener(clickListener: OnScreenClickListener) {
        mOnScreenClickListener = clickListener
    }

    private fun dealSelected(categoryCode: String?) {
        if (categoryCode == null) {
            return
        }
        mCategoryBeans.let { mCategoryScreenAdapter.setData(it, categoryCode) }
    }

    fun show(categoryCode: String?) {
        dealSelected(categoryCode)
        this.visibility = View.VISIBLE
        // 向左边移入
        animation = AnimationUtils.makeInAnimation(context, false)
        animation.duration = 100
    }

    fun dissmiss() {
        this.visibility = View.GONE
        // 向右边移出
        animation = AnimationUtils.makeOutAnimation(context, true)
        animation.duration = 100
    }

    interface OnScreenClickListener {
        fun onDismiss()

        fun onTagItemClick(cactegoryCode: String, categoryName: String, isSelected: Boolean)
    }
}