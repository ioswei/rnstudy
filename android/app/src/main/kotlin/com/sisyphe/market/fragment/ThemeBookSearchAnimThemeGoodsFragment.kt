package com.sisyphe.market.fragment

import android.content.Context
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.alibaba.android.arouter.facade.annotation.Autowired
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.gaea.viewModel.ProductViewModel
import com.gaea.viewModel.ShoppingCartViewModel
import com.sisyphe.framework.IProductDetailDialogGlue
import com.sisyphe.gaea.entity.GoodsEntity
import com.sisyphe.gauge.selector.GaugeSelectorDialog
import com.sisyphe.gauge.selector.GaugeSelectorDialog.OnAddShoppingCartListenerCallback
import com.sisyphe.market.activity.adapter.ThemeBookSearchThemeGoodsListAdapter
import com.sisyphe.mobile.databinding.LibMarketActivityThemeBookSearchThemeBookCoverGoodsListBinding
import com.sisyphe.market.event.ThemeBookSearchThemeListEvent
import com.sisyphe.toolkit.Glue
import com.sisyphe.toolkit.Router
import dagger.hilt.android.AndroidEntryPoint
import org.greenrobot.eventbus.EventBus
import org.greenrobot.eventbus.Subscribe
import org.greenrobot.eventbus.ThreadMode
import javax.inject.Inject


@Route(path = Router.FragmentScope.ThemeBookSearchAnimThemeGoodsFragment, name = "新版主题找书-主题商品页")
@AndroidEntryPoint
class ThemeBookSearchAnimThemeGoodsFragment : Fragment() {

    private lateinit var mBinding: LibMarketActivityThemeBookSearchThemeBookCoverGoodsListBinding

    private var mAllData: MutableList<GoodsEntity> = mutableListOf()


    @Autowired(name = Glue.productDetailDialog)
    lateinit var skuBottomSheetGlue: IProductDetailDialogGlue

    @Inject
    lateinit var mTopicDetailListAdapter: ThemeBookSearchThemeGoodsListAdapter

    private val productViewModel: ProductViewModel by viewModels()

    private val shoppingCartViewModel: ShoppingCartViewModel by viewModels()


    private var type = 0

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        mBinding = LibMarketActivityThemeBookSearchThemeBookCoverGoodsListBinding.inflate(inflater, container, false)
        return mBinding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        EventBus.getDefault().register(this)
        initView()
    }

    override fun onAttach(context: Context) {
        super.onAttach(context)
        ARouter.getInstance().inject(this)
    }


    private fun initView() {
        with(mBinding.libMarketActivityThemeBookSearchThemeBookCoverGoodsListRecyclerview) {
            layoutManager = LinearLayoutManager(activity)
            adapter = mTopicDetailListAdapter
                .apply {
                    //加购逻辑
                    itemClickListener = { goodsEntity ->
//                        skuBottomSheetGlue.glue(
//                            dialogEntrance = IProductDetailDialogGlue.DialogEntrance.ENTRANCE_PRODUCT_LIST_ADD_SHOPPING_CART,
//                            spuCode = goodsEntity.spuCode,
//                            sourceName = "主题商品列表页",
//                            fm = childFragmentManager
//                        ) {
//                            setProductViewModel(productViewModel)
//                            setShoppingCartViewModel(shoppingCartViewModel)
//                            setOnAddShoppingCartListener { isSuccess, count ->
//                                if (isSuccess) {
//                                    Toast.makeText(activity, "已加入购物车", Toast.LENGTH_SHORT).show()
//                                } else {
//                                    Toast.makeText(activity, "加入购物车失败", Toast.LENGTH_SHORT).show()
//                                }
//                            }
//                        }
                        GaugeSelectorDialog().open(
                            childFragmentManager,
                            spuCode = goodsEntity.spuCode,
                            usageChannel = "CART",
                            onAddShoppingCartListener = object : OnAddShoppingCartListenerCallback {
                                override fun onAddShoppingCartListener(
                                    isSuccess: Boolean,
                                    count: Int
                                ) {
                                    if (isSuccess) {
                                        Toast.makeText(activity, "已加入购物车", Toast.LENGTH_SHORT).show()
                                    } else {
                                        Toast.makeText(activity, "加入购物车失败", Toast.LENGTH_SHORT).show()
                                    }
                                }
                            }
                        )
                    }
                }
        }
    }


    /**
     * 主题页数据和主题商品数据是公用的同一个接口
     * 页面数据更新后需要对应提示对方进行修改
     * 排序修改后依赖对方的数据提示
     */
    @Subscribe(threadMode = ThreadMode.MAIN)
    fun onEvent(event: Any?) {
        when (event) {
            //数据同步
            is ThemeBookSearchThemeListEvent -> {
                if (event.type == 1) {
                    return
                }
                type = event.sortType
                mAllData.clear()
                mAllData.addAll(event.goodsList!!)
                mTopicDetailListAdapter.insertData(mAllData, true, event.hasData)
                if (event.needScrollToTop) {
                    //滑动到顶部
                    Handler(Looper.getMainLooper()).postDelayed({
                        (mBinding.libMarketActivityThemeBookSearchThemeBookCoverGoodsListRecyclerview.layoutManager as LinearLayoutManager).scrollToPositionWithOffset(
                            0,
                            0
                        )
                    }, 700)
                }

            }
        }
    }


}