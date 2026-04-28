package com.sisyphe.market.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.alibaba.android.arouter.facade.annotation.Autowired
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.gaea.viewModel.ChildrenHallViewModel
import com.gaea.viewModel.ProductViewModel
import com.gaea.viewModel.ShoppingCartViewModel
import com.sisyphe.framework.IProductDetailDialogGlue
import com.sisyphe.framework.LoginJumpUtils
import com.sisyphe.gaea.entity.childrens.request.ChildrenHallBrandProductListRequest
import com.sisyphe.gaea.entity.childrens.response.ChildrenHallBrandListResponse
import com.sisyphe.gauge.selector.GaugeSelectorDialog
import com.sisyphe.gauge.selector.GaugeSelectorDialog.OnAddShoppingCartListenerCallback
import com.sisyphe.mobile.databinding.LibMarketFragmentChildrenHallBrandProductListBinding
import com.sisyphe.market.fragment.adapter.ChildrenHallBrandProductListAdapter
import com.sisyphe.market.glue.ProductDetailDialogGlueImpl
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Glue
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.toast
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@Route(path = Router.FragmentScope.childrenHallBrandProductListFragment, name = "少儿馆商品列表")
@AndroidEntryPoint
class ChildrenHallBrandProductListFragment : Fragment() {

    @Autowired(name = CommonConstant.BundleKey.CATEGORY_TYPE)
    lateinit var rankTypeEnum: ChildrenHallBrandListResponse.RankTypeEnum


    @Autowired(name = CommonConstant.BundleKey.CATEGORY_NAME)
    lateinit var rankTitle: String

    private var binding: LibMarketFragmentChildrenHallBrandProductListBinding? = null

    private val childrenHallViewModel: ChildrenHallViewModel by viewModels()

    @Inject
    lateinit var childrenHallBrandProductListAdapter: ChildrenHallBrandProductListAdapter

    @Autowired(name = Glue.productDetailDialog)
    lateinit var productDetailDialogGlueImpl: ProductDetailDialogGlueImpl

    private val productViewModel: ProductViewModel by viewModels()

    private val shoppingCartViewModel: ShoppingCartViewModel by viewModels()

    private var pageNum: Int = 1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        ARouter.getInstance().inject(this)
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        binding = LibMarketFragmentChildrenHallBrandProductListBinding.inflate(inflater, container, false)
        return binding?.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding?.libMarketFragmentChildrenHallBrandProductListRefreshView?.apply {
            setOnRefreshListener {
                binding?.libMarketFragmentChildrenHallBrandProductListRefreshView?.setEnableLoadMore(true)
                pageNum = 1
                requestChildrenHallBrandProductList()
            }
            setOnLoadMoreListener {
                pageNum++
                requestChildrenHallBrandProductList(isAppend = true)
            }
        }

        binding?.libMarketFragmentChildrenHallBrandProductListRecyclerView?.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = childrenHallBrandProductListAdapter.apply {
                setOnItemClickListener {
                    LoginJumpUtils.isLoginJump(context) {
//                        productDetailDialogGlueImpl.glue(
//                            dialogEntrance = IProductDetailDialogGlue.DialogEntrance.ENTRANCE_PRODUCT_LIST_ADD_SHOPPING_CART,
//                            spuCode = it.spuCode,
//                            fm = childFragmentManager,
//                            sourceName = "",
//                        ) {
//                            setProductViewModel(productViewModel)
//                            setShoppingCartViewModel(shoppingCartViewModel)
//                            setOnAddShoppingCartListener { isSuccess, count ->
//                                if (isSuccess) {
//                                    context.toast("已加入购物车")
//                                } else {
//                                    context.toast("加入购物车失败")
//                                }
//                            }
//                        }

                        GaugeSelectorDialog().open(
                            childFragmentManager,
                            spuCode = it.spuCode,
                            usageChannel = "CART",
                            onAddShoppingCartListener = object : OnAddShoppingCartListenerCallback {
                                override fun onAddShoppingCartListener(
                                    isSuccess: Boolean,
                                    count: Int
                                ) {
                                    if (isSuccess) {
                                        context.toast("已加入购物车")
                                    } else {
                                        context.toast("加入购物车失败")
                                    }
                                }
                            }
                        )
                    }
                }
            }
        }

        requestChildrenHallBrandProductList()
    }

    /**
     * 获取少儿馆榜单商品列表
     */
    private fun requestChildrenHallBrandProductList(isAppend: Boolean = false) {
        if (pageNum <= 10) {
            binding?.libMarketFragmentChildrenHallBrandProductListRefreshView?.setEnableLoadMore(true)
            childrenHallViewModel.getChildrenHallBrandProductList(ChildrenHallBrandProductListRequest(pageNum = pageNum, rankTypeEnum = rankTypeEnum)).observe(viewLifecycleOwner) { response ->
                binding?.libMarketFragmentChildrenHallBrandProductListRefreshView?.finishRefresh()
                binding?.libMarketFragmentChildrenHallBrandProductListRefreshView?.finishLoadMore()
                response.response?.let {
                    if (isAppend) {
                        childrenHallBrandProductListAdapter.append(it.data.records)
                    } else {
                        childrenHallBrandProductListAdapter.insert(it.data.records)
                    }

                    if (!it.data.hasNextPage) {
                        binding?.libMarketFragmentChildrenHallBrandProductListRefreshView?.setEnableLoadMore(false)
                    }
                } ?: response.errorResponse?.let {
                    context?.toast(it.errorMessage)
                }
            }
        } else {
            binding?.libMarketFragmentChildrenHallBrandProductListRefreshView?.apply {
                finishLoadMore()
                setEnableLoadMore(false)
            }
        }
    }
}