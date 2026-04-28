package com.sisyphe.im.widget

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.fragment.app.FragmentManager
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.gaea.viewModel.ProductViewModel
import com.gaea.viewModel.ShoppingCartViewModel
import com.sisyphe.framework.R
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.databinding.LibImDialogGoodsLayoutBinding
import com.sisyphe.framework.view.FailedView
import com.sisyphe.framework.widget.BaseDialogFragment
import com.sisyphe.gaea.entity.shoppingcart.ProductBean
import com.sisyphe.gaea.pojo.market.response.MarketProductResponse
import com.sisyphe.gaea.pojo.response.RobotCatListResponse
import com.sisyphe.gaea.pojo.user.request.FavoriteGoodsListRequest
import com.sisyphe.im.adapter.GoodsListAdapter
import com.sisyphe.im.bean.GoodsBean

import com.sisyphe.framework.networkAvailable
import com.sisyphe.toolkit.roundPx
import com.sisyphe.toolkit.toast

/**
 *Created by chm
 *on 2020/11/10
 */
class GoodsDialog(context: Context) : BaseDialogFragment() {

    private val productViewModel: ProductViewModel by viewModels()

    private val shoppingCartViewModel: ShoppingCartViewModel by viewModels()

    private val goodsListAdapter by lazy { GoodsListAdapter(context) }

    private var indicatorList: MutableList<String> = mutableListOf(*context.resources.getStringArray(R.array.lib_im_indicator_tab))

    private var mDialogCallBack: (position: Int, data: GoodsBean) -> Unit = { _, _ -> }

    fun setOnDialogCallback(mDialogCallBack: (position: Int, data: GoodsBean) -> Unit) {
        this.mDialogCallBack = mDialogCallBack
    }

    /**
     * 默认加载页
     */
    private var pageNum = 1

    /**
     * 默认是购物车 0:购物车 1:收藏
     */
    private var type = 0

    private var binding: LibImDialogGoodsLayoutBinding? = null

    override fun getHeight(): Int {
        return 582f.roundPx()
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        binding = LibImDialogGoodsLayoutBinding.inflate(inflater, container, false)
        return binding?.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initRefreshView()
        initFailed()
        initIndicator()
        refreshData()
    }

    override fun onDestroy() {
        binding = null
        super.onDestroy()
    }

    private fun initRefreshView() {
        binding?.libImOrderSmartRefresh?.setEnableRefresh(false)
        binding?.libImOrderSmartRefresh?.setOnLoadMoreListener {
            pageNum++
            loadData()
        }

        binding?.libImOrderList?.apply {
            this.layoutManager = LinearLayoutManager(context)
            this.adapter = goodsListAdapter
        }

        with(goodsListAdapter) {
            this.mOnItemClick = object : GoodsListAdapter.OnItemClickListener {
                override fun onItemClick(position: Int, data: GoodsBean) {
                    mDialogCallBack(position, data)
                    this@GoodsDialog.dismiss()
                }
            }
        }
    }

    private fun initIndicator() {
//        binding?.libImMagicIndicator?.apply {
//            initMagicIndicator(context, this, indicatorList, indicatorStyle = CommonTabAdapter.INDICATOR_STYLE_TWO, selectTextSize = 16f, unSelectTextSize = 16f) {
//                if (it != type) {
//                    type = it
//                    refreshData()
//                    this.onPageScrolled(it, 0f, 0)
//                }
//            }
//        }
        binding?.libImDialogGoodLayoutTabShoppingcart?.apply {
            setRepeatClickListener {
                dealTabSwitchSelect(this.text.toString())
            }
        }
        binding?.libImDialogGoodLayoutTabCollect?.apply {
            setRepeatClickListener {
                dealTabSwitchSelect(this.text.toString())
            }
        }
    }

    private fun dealTabSwitchSelect(tabType: String) {
        binding?.libImDialogGoodLayoutTabShoppingcart?.apply {
            setTextColor(Color.parseColor("#7A7A7A"))
            setTypeface(null, Typeface.NORMAL)
        }
        binding?.libImDialogGoodLayoutTabCollect?.apply {
            setTextColor(Color.parseColor("#7A7A7A"))
            setTypeface(null, Typeface.NORMAL)
        }
        when (tabType) {
            binding?.libImDialogGoodLayoutTabShoppingcart?.text.toString() -> {
                //购物车
                type = 0
                val layoutParams = ConstraintLayout.LayoutParams(0, 2.roundPx())
                layoutParams.bottomToBottom = ConstraintLayout.LayoutParams.PARENT_ID
                layoutParams.leftToLeft = R.id.lib_im_dialog_good_layout_tab_shoppingcart
                layoutParams.rightToRight = R.id.lib_im_dialog_good_layout_tab_shoppingcart
                binding?.libImDialogGoodLayoutTabIndicator?.layoutParams = layoutParams

                binding?.libImDialogGoodLayoutTabShoppingcart?.setTextColor(Color.parseColor("#000000"))
            }

            binding?.libImDialogGoodLayoutTabCollect?.text.toString() -> {
                //收藏
                type = 1
                val layoutParams = ConstraintLayout.LayoutParams(0, 2.roundPx())
                layoutParams.bottomToBottom = ConstraintLayout.LayoutParams.PARENT_ID
                layoutParams.leftToLeft = R.id.lib_im_dialog_good_layout_tab_collect
                layoutParams.rightToRight = R.id.lib_im_dialog_good_layout_tab_collect
                binding?.libImDialogGoodLayoutTabIndicator?.layoutParams = layoutParams

                binding?.libImDialogGoodLayoutTabCollect?.setTextColor(Color.parseColor("#000000"))
            }
        }
        refreshData()
    }

    private fun refreshData() {
        pageNum = 1
        loadData()
    }

    private fun loadData() {
        if (!context.networkAvailable()) {
            onFailed()
        } else {
            if (type == 0) {
                binding?.libImOrderSmartRefresh?.setEnableLoadMore(false)
                shoppingCartViewModel.getRobotCatList().observe(viewLifecycleOwner) {
                    val response = it.response
                    if (null != response) {
                        getShopCartSuccess(response)
                    }
                }
            } else {
                binding?.libImOrderSmartRefresh?.setEnableLoadMore(true)
                val request = FavoriteGoodsListRequest()
                request.pageNum = pageNum
                request.pageSize = 10
                productViewModel.getFavoriteGoodsList(request).observe(viewLifecycleOwner) {
                    val response = it.response
                    if (null != response) {
                        getCollectionSuccess(response)
                    }
                }
            }
        }
    }

    private fun getShopCartSuccess(response: RobotCatListResponse) {
        val dataList = mutableListOf<ProductBean>()
        response.data?.let { dataList.addAll(it) }
        goodsListAdapter.setShopCartData(dataList)
        onFailed()
    }

    private fun getCollectionSuccess(response: MarketProductResponse) {
        binding?.libImOrderSmartRefresh?.finishLoadMore()
        val dataEntity = response.data
        if (dataEntity.hasNextPage) {
            binding?.libImOrderSmartRefresh?.setEnableLoadMore(true)
        } else {
            binding?.libImOrderSmartRefresh?.setEnableLoadMore(false)
        }
        if (pageNum == 1) {
            goodsListAdapter.setCollectionData(dataEntity.records)
            binding?.libImOrderList?.layoutManager?.scrollToPosition(0)
        } else {
            goodsListAdapter.setMoreCollectionData(dataEntity.records)
        }
        onFailed()
    }

    private fun initFailed() {
        binding?.libImIncludeNetFailed?.setRefreshShow(true)
        binding?.libImIncludeNetFailed?.setFailedDataTips("这里什么都没有哦")
        binding?.libImIncludeNetFailed?.setOnRefreshClickListener(object : FailedView.OnRefreshClickListener {
            override fun onRefresh() {
                refreshData()
            }
        })
    }

    private fun onFailed(failType: Int = FailedView.FAILED_DEFAULT) {
        if (context.networkAvailable()) {
            if (goodsListAdapter.itemCount == 0) {
                if (failType == FailedView.FAILED_FAIL) {
                    binding?.libImIncludeNetFailed?.setFailedType(FailedView.FAILED_FAIL)
                } else {
                    binding?.libImIncludeNetFailed?.setFailedType(FailedView.FAILED_DATA)
                }

            } else {
                binding?.libImIncludeNetFailed?.setFailedType(FailedView.FAILED_NORMAL)
            }
        } else {
            if (goodsListAdapter.itemCount == 0) {
                binding?.libImIncludeNetFailed?.setFailedType(FailedView.FAILED_NET)
                binding?.libImIncludeNetFailed?.visibility = View.GONE
            }
            context?.toast("网络不可用，请稍后再试")
        }
    }

    fun open(fm: FragmentManager) {
        show(fm, GoodsDialog::class.simpleName)
    }

}