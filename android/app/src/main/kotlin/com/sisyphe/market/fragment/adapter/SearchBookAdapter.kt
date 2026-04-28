package com.sisyphe.market.fragment.adapter

import android.annotation.SuppressLint
import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.fragment.app.FragmentManager
import androidx.recyclerview.widget.RecyclerView
import com.alibaba.android.arouter.facade.annotation.Autowired
import com.alibaba.android.arouter.launcher.ARouter
import com.gaea.viewModel.ProductViewModel
import com.gaea.viewModel.ShoppingCartViewModel
import com.poseidon.Poseidon
import com.sisyphe.framework.IProductDetailDialogGlue
import com.sisyphe.framework.LoginJumpUtils
import com.sisyphe.framework.jumpGoodsDetails
import com.sisyphe.framework.trackLambda
import com.sisyphe.framework.view.GoodsListVerticalItemView
import com.sisyphe.gaea.entity.GoodsEntity
import com.sisyphe.gauge.selector.GaugeSelectorDialog
import com.sisyphe.gauge.selector.GaugeSelectorDialog.OnAddShoppingCartListenerCallback
import com.sisyphe.mobile.databinding.LibMarketChildrenSearchResultListViewBinding
import com.sisyphe.search.SearchSession
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Glue
import com.sisyphe.toolkit.toast
import dagger.hilt.android.qualifiers.ActivityContext
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import javax.inject.Inject

class SearchBookAdapter @Inject constructor(@ActivityContext private val context: Context) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    var sourceName: String = ""

    private val arrayList: MutableList<GoodsEntity> by lazy { mutableListOf() }

    @Autowired(name = Glue.productDetailDialog)
    @JvmField
    var iSkuBottomSheetGlue: IProductDetailDialogGlue? = null

    var fragmentManager: FragmentManager? = null

    var productViewModel: ProductViewModel? = null

    var shoppingCartViewModel: ShoppingCartViewModel? = null


    private var searchStr: String? = ""  //搜索关键词

    private var sourceFrom: String? = ""  //搜索来源

    private var abTestValue: String? = ""

    init {
        ARouter.getInstance().inject(this)
    }

    /**
     * 设置搜索关键词，用于埋点
     */
    fun setSearchStr(searchStr: String?) {
        this.searchStr = searchStr
    }

    /**
     * 设置搜索来源，用于埋点
     */
    fun setSourceFrom(sourceFrom: String?) {
        this.sourceFrom = sourceFrom
    }

    fun setAbTestValue(abTestValue: String?) {
        this.abTestValue = abTestValue ?: ""
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return Holder(LibMarketChildrenSearchResultListViewBinding.inflate(LayoutInflater.from(parent.context), parent, false))
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val bean = arrayList[position]
        if (holder is Holder) {
            holder.binding.libSearchAdapterBookListContent.apply {
                setShowChildStyle(true)
                setIsShowOperateTag(true)
                setIsShowSpecialTag(true)
                setData(bean)
                sourceName = this@SearchBookAdapter.sourceName
                setClickBlock { clickType, goodsEntity ->
                    when (clickType) {
                        GoodsListVerticalItemView.ClickType.TYPE_ADD_CART -> {
                            if (LoginJumpUtils.isLoginJump(context, true)) {
                                if (goodsEntity.ifExpired == true) {
                                    context.toast("商品已下架")
                                } else {
                                    goodsEntity.spuCode.let { it1 ->
                                        fragmentManager?.let { it3 ->
                                            productViewModel?.let { productViewModel ->
                                                shoppingCartViewModel?.let { shoppingCartViewModel ->
//                                                    iSkuBottomSheetGlue?.glue(
//                                                        dialogEntrance = IProductDetailDialogGlue.DialogEntrance.ENTRANCE_PRODUCT_LIST_ADD_SHOPPING_CART,
//                                                        spuCode = it1,
//                                                        sourceName = this@SearchBookAdapter.sourceName,
//                                                        fm = it3
//                                                    ) {
//                                                        setProductViewModel(productViewModel)
//                                                        setShoppingCartViewModel(shoppingCartViewModel)
//                                                        setOnAddShoppingCartListener { isSuccess, count ->
//                                                            if (isSuccess) {
//                                                                context.toast("已加入购物车")
//                                                            } else {
//                                                                context.toast("加入购物车失败")
//                                                            }
//                                                        }
//                                                    }

                                                    GaugeSelectorDialog().open(
                                                        it3,
                                                        spuCode = it1,
                                                        usageChannel = "CART",
                                                        onAddShoppingCartListener = object :
                                                            OnAddShoppingCartListenerCallback {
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
                                }
                            }
                        }

                        GoodsListVerticalItemView.ClickType.TYPE_GO_DETAIL -> {
                            jumpGoodsDetails(
                                spuCode = goodsEntity.spuCode,
                                sourceFrom = sourceName,
                                sourceFromComponent = "童书馆_搜索框",
                                isGift = 1 == goodsEntity.openSearch
                            )
                            Poseidon.putString(CommonConstant.EXTRA_SEARCH_SPU_CODE, goodsEntity.spuCode)
                            Poseidon.putInt(CommonConstant.EXTRA_SEARCH_GUESS_WHAT_PAGE_NUM, 1)

                            trackLambda("SearchResultPageSearchResultCardClick") {
                                buildJsonObject {
                                    put("SearchWord", searchStr)
                                    put("CurrentTab", "商品")
                                    put("IsExistBestMatch", "否")
                                    put("IsBestMatch", "否")
                                    put("SearchResultType", "商品")
                                    put("SearchResultCode", bean.id)
                                    put("SearchResultName", bean.spuName)
                                    put("DisplaySortNo", position + 1)
                                    put("SearchSession", SearchSession.getSessionId(SearchSession.SearchClassType.CHILDREN_CULTURAL))
                                    put("SearchRoutine", abTestValue)
                                }
                            }
                        }
                    }
                    false
                }
            }

            trackLambda("SearchResultPageSearchResultCardView") {
                buildJsonObject {
                    put("SearchWord", searchStr)
                    put("CurrentTab", "商品")
                    put("IsExistBestMatch", "否")
                    put("IsBestMatch", "否")
                    put("SearchResultType", "商品")
                    put("SearchResultCode", bean.id)
                    put("SearchResultName", bean.spuName)
                    put("DisplaySortNo", position + 1)
                    put("SearchSession", SearchSession.getSessionId(SearchSession.SearchClassType.CHILDREN_CULTURAL))
                    put("SearchRoutine", abTestValue)
                }
            }
        }
    }

    override fun getItemCount(): Int {
        return arrayList.size
    }

    @SuppressLint("NotifyDataSetChanged")
    fun insertData(arrayList: MutableList<GoodsEntity>) {
        this.arrayList.clear()
        this.arrayList.addAll(arrayList)
        notifyDataSetChanged()
    }

    @SuppressLint("NotifyDataSetChanged")
    fun addData(arrayList: MutableList<GoodsEntity>) {
        this.arrayList.addAll(arrayList)
        notifyDataSetChanged()
    }

    inner class Holder(var binding: LibMarketChildrenSearchResultListViewBinding) : RecyclerView.ViewHolder(binding.root)
}