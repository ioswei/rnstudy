package com.sisyphe.mirror.fragment

import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.alibaba.android.arouter.facade.annotation.Autowired
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.gaea.viewModel.ProductViewModel
import com.gaea.viewModel.ShoppingCartViewModel
import com.poseidon.Poseidon
import com.sisyphe.framework.networkAvailable
import com.sisyphe.framework.utils.MirrorEnum
import com.sisyphe.framework.view.FailedView
import com.sisyphe.framework.view.SearchTitleXView
import com.sisyphe.gaea.exec.entity.ErrorType
import com.sisyphe.gaea.pojo.mirror.request.MirrorStoreNewRequest
import com.sisyphe.gaea.pojo.mirror.response.MirrorStoreNewResponse
import com.sisyphe.mirror.adapter.StoreDynamicAdapter
import com.sisyphe.mirror.view.DynamicDetailDialog
import com.sisyphe.mirror.viewModel.MirrorDetailViewModel
import com.sisyphe.mobile.databinding.LibMirrorFragmentWinWillDynamicBinding
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.toast
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@Route(path = Router.FragmentScope.winWillStoreDynamicFragment, name = "问闻书店-店铺动态")
@AndroidEntryPoint
class WinWillStoreDynamicFragment : Fragment() {

    private var binding: LibMirrorFragmentWinWillDynamicBinding? = null

    @Inject
    lateinit var mirrorDetailViewModel: MirrorDetailViewModel

    private val productViewModel: ProductViewModel by viewModels()

    private val shoppingCartViewModel: ShoppingCartViewModel by viewModels()

    @Autowired(name = CommonConstant.BundleKey.STORE_CURRENT_CODE)
    @JvmField
    var storeCurrentCode: String? = null

    @Autowired(name = CommonConstant.BundleKey.STORE_CURRENT_TYPE)
    @JvmField
    var storeType: String? = null

    private var pageNum = 1

    private val mAdapter by lazy {
        StoreDynamicAdapter(storeType = this.storeType, block = { _, item ->
            activity?.let { context ->
                DynamicDetailDialog(
                    context as AppCompatActivity,
                    childFragmentManager,
                    productViewModel = productViewModel,
                    shoppingCartViewModel = shoppingCartViewModel,
                    true,
                    storeCurrentCode,
                    item.arrivalTime
                ).open(childFragmentManager)
            }
        })
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        ARouter.getInstance().inject(this)
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        binding = LibMirrorFragmentWinWillDynamicBinding.inflate(inflater, container, false)
        binding?.libMirrorFragmentWinWillStoreTitle?.apply {
            setStateBarVisible(View.VISIBLE)
            if (storeType == Router.ActivityScope.travelStoreHome) {
                setThemeStyle(styleType = SearchTitleXView.IconColor.White1)
            } else {
                setThemeStyle(styleType = SearchTitleXView.IconColor.WinWill)
            }
            isOnlyShow(true)
            setHintStr("搜索店内商品")
            setRightIcon(true)
            setClickBlock { clickType, _ ->
                when (clickType) {
                    SearchTitleXView.CLICK_BACK -> {
                        activity?.finish()
                    }

                    SearchTitleXView.CLICK_CONTENT -> {
                        ARouter.getInstance()
                            .build(Router.ActivityScope.mirrorSearchGoods)
                            .withInt(
                                CommonConstant.BundleKey.SOURCE_FROM, if (storeType == Router.ActivityScope.travelStoreHome) {
                                    MirrorEnum.StoreTypeEnum.TRAVEL.type
                                } else {
                                    MirrorEnum.StoreTypeEnum.WINWILL.type
                                }
                            )//2023-01-11解决旅行店跳转bug MirrorEnum.StoreTypeEnum.WINWILL.type
                            .withString(
                                CommonConstant.BundleKey.STORE_CURRENT_CODE,
                                storeCurrentCode
                            )
                            .navigation()
                    }

                    SearchTitleXView.CLICK_RIGHT -> {
                        ARouter.getInstance().build(Router.ActivityScope.shoppingCart)
                            .navigation()
                    }
                }
            }
        }
        return binding?.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        ARouter.getInstance().inject(this)
        binding?.libMirrorStoreDynamicRecycler?.apply {
            layoutManager = LinearLayoutManager(context, RecyclerView.VERTICAL, false)
            mAdapter.storeCurrentCode = storeCurrentCode
            adapter = mAdapter
        }

        initFailed()
        binding?.smartRefresh?.setEnableRefresh(true)
        binding?.smartRefresh?.setOnRefreshListener { loadData(true) }
        binding?.smartRefresh?.setOnLoadMoreListener {
            loadData(false)
        }
        loadData(true)
        if (storeType == Router.ActivityScope.travelStoreHome) {
            binding?.viewBg?.visibility = View.GONE
        } else {
            binding?.viewBg?.visibility = View.VISIBLE
        }
    }

    override fun onResume() {
        super.onResume()
        getCartNum()
    }

    private fun getCartNum(isShowAnimal: Boolean? = false) {
        val token = Poseidon.getString(CommonConstant.SpKey.AUTHORIZATION)
        // 判断是否登录
        if (token.isNotEmpty()) {
            shoppingCartViewModel.getShoppingCartNumber().observe(this) {
                it?.response?.let { response ->
                    binding?.libMirrorFragmentWinWillStoreTitle?.setRightNum(response.data, isShowAnimal)
                } ?: it.errorResponse?.let {
                    binding?.libMirrorFragmentWinWillStoreTitle?.setRightNum(0)
                }
            }
        }
    }

    private fun loadData(isRefresh: Boolean) {
        if (isRefresh) {
            if (!context.networkAvailable()) {//没有网络
                binding?.smartRefresh?.finishRefresh()
                onFailed(FailedView.V2_NET_FAIL)
                context?.toast("网络不可用，请稍后再试")
                return
            } else {
                pageNum = 1
            }
        } else {
            pageNum++
        }

        if (context != null) {
            val requestEntity = MirrorStoreNewRequest(
                stationCode = storeCurrentCode,
                pageNum = pageNum,
                pageSize = 10
            )

            mirrorDetailViewModel.getStoreNews(requestEntity).observe(viewLifecycleOwner) {
                binding?.smartRefresh?.apply {
                    finishLoadMore()
                    finishRefresh()
                }
                val response = it.response
                if (null != response) {
                    getSuccess(response)
                } else {
                    getFailed(it.errorResponse?.errorMessage ?: ErrorType.OTHER.errorMessage)
                }
            }
        }
    }

    private fun getSuccess(response: MirrorStoreNewResponse?) {
        val dataEntity = response?.data
        if (dataEntity == null) {
            onFailed(FailedView.V2_NO_DATA)
            return
        }
        onFailed(FailedView.FAILED_DEFAULT)
        if (binding?.smartRefresh != null) {
            if (dataEntity.hasNextPage) {
                binding?.smartRefresh?.setEnableLoadMore(true)
            } else {
                binding?.smartRefresh?.setEnableLoadMore(false)
            }
        }
        if (pageNum == 1) {
            if (binding?.smartRefresh != null) {
                binding?.smartRefresh?.finishRefresh()
            }
            mAdapter.insert(dataEntity.records)
        } else {
            if (binding?.smartRefresh != null) {
                binding?.smartRefresh?.finishLoadMore()
            }
            if (dataEntity.records.size > 0) {
                mAdapter.addData(dataEntity.records)
            }
        }
    }

    private fun getFailed(errorMsg: String) {
        if (errorMsg == "${ErrorType.NO_PERMISSION.code}") {
            onFailed(FailedView.V2_PRIVATE_DATA)
        } else {
            onFailed(FailedView.V2_FAILED_FAIL)
        }
    }

    private fun initFailed() {
        binding?.libMirrorFragmentMyProductListFailed?.setRefreshShow(true)
        binding?.libMirrorFragmentMyProductListFailed?.setOnRefreshClickListener(object : FailedView.OnRefreshClickListener {
            override fun onRefresh() {
                binding?.smartRefresh?.autoRefresh()
            }
        })
        binding?.libMirrorFragmentMyProductListFailed?.setViewBackGround(Color.TRANSPARENT)
    }

    private fun onFailed(failType: Int) {
        if (isAdded) {
            if (requireActivity().networkAvailable()) {
                if (mAdapter.itemCount == 0) {
                    when (failType) {
                        FailedView.V2_FAILED_FAIL -> {
                            binding?.libMirrorFragmentMyProductListFailed?.setFailedType(FailedView.V2_FAILED_FAIL)
                        }

                        FailedView.V2_PRIVATE_DATA -> {
                            binding?.libMirrorFragmentMyProductListFailed?.setFailedType(FailedView.V2_PRIVATE_DATA)
                        }

                        else -> {
                            binding?.libMirrorFragmentMyProductListFailed?.setFailedType(FailedView.V2_NO_DATA)
                        }
                    }

                    binding?.libMirrorStoreDynamicRecycler?.visibility = View.GONE
                } else {
                    binding?.libMirrorFragmentMyProductListFailed?.setFailedType(FailedView.FAILED_NORMAL)

                    binding?.libMirrorStoreDynamicRecycler?.visibility = View.VISIBLE
                }
            } else {
                if (mAdapter.itemCount == 0) {
                    binding?.libMirrorFragmentMyProductListFailed?.setFailedType(FailedView.V2_NET_FAIL)

                    binding?.libMirrorStoreDynamicRecycler?.visibility = View.GONE
                }
                context?.toast("网络不可用，请稍后再试")
            }
        }
    }

    override fun onDestroy() {
        binding = null
        super.onDestroy()
    }
}