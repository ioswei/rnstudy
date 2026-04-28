package com.sisyphe.market.fragment.adapter

import android.content.Context
import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.Typeface
import android.text.Spannable
import android.text.style.StyleSpan
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.text.buildSpannedString
import androidx.fragment.app.FragmentManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.RecyclerView.ViewHolder
import com.sisyphe.gaea.entity.ProductGroupResponse
import com.sisyphe.mobile.databinding.LibMarketAdapterProductGroupListBinding
import com.sisyphe.toolkit.pick
import dagger.hilt.android.qualifiers.ActivityContext
import java.math.BigDecimal
import javax.inject.Inject
import kotlin.math.abs

/**
 * 商品组弹窗分组-列表适配器
 */
class ProductGroupListAdapter @Inject constructor(@ActivityContext private val context: Context) : RecyclerView.Adapter<ViewHolder>() {

    private val arrayList = arrayListOf<ProductGroupResponse.ProductGroupEntity>()

    private var skuCode: String = ""

    private lateinit var fm: FragmentManager

    private var block: (itemClickType: ItemClickType, List<ProductGroupPurchaseEntity>, ProductGroupResponse.ProductGroupEntity) -> Unit = { _, _, _ -> }

    fun setOnItemClickListener(block: (itemClickType: ItemClickType, List<ProductGroupPurchaseEntity>, ProductGroupResponse.ProductGroupEntity) -> Unit) {
        this.block = block
    }

    enum class ItemClickType {
        CLICK_ADD_TO_SHOPPING_CART,
        CLICK_PRESALE_PURCHASE,
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return Holder(LibMarketAdapterProductGroupListBinding.inflate(LayoutInflater.from(parent.context), parent, false))
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        if (holder is Holder) {
            val bean = arrayList[position]
            holder.binding.libMarketAdapterProductGroupListTitle.text = String.format("%s", bean.comboName)

            val selectEntityList = bean.comboGroupList.pick {
                val targetEntity = it.comboGroupDetails.find { goodsEntity -> goodsEntity.isCheck } ?: it.comboGroupDetails[0]
                ProductGroupPurchaseEntity(
                    comboName = bean.comboName,
                    count = it.optionalNum,
                    spuCode = targetEntity.spuCode,
                    comboGroupName = it.comboGroupName,
                    comboCode = it.comboCode,
                    skuCode = targetEntity.skuCode,
                    comboGroupCode = it.comboGroupCode,
                    price = targetEntity.salePrice,
                )
            }

            var priceBigDecimal = BigDecimal(0.00)
            selectEntityList.forEach {
                priceBigDecimal = priceBigDecimal.add(BigDecimal(it.price).multiply(BigDecimal(it.count)))
            }
            val totalPrice = priceBigDecimal.minus(BigDecimal(bean.comboPrice)).setScale(2, BigDecimal.ROUND_HALF_EVEN).toDouble()

            var totalCount = 0
            selectEntityList.forEach {
                totalCount += it.count
            }

            holder.binding.libMarketAdapterProductGroupListCount.text = buildSpannedString {
                append("共 ")
                append("$totalCount", StyleSpan(Typeface.BOLD), Spannable.SPAN_EXCLUSIVE_EXCLUSIVE)
                append(" 件，组合价：")
            }
            holder.binding.libMarketAdapterProductGroupListMoney.text = String.format("%.2f", bean.comboPrice)
            holder.binding.libMarketAdapterProductGroupListDiscount.text = String.format("立减 %.2f", abs(totalPrice))

            when (bean.comboPreSaleControl) {
                ProductGroupResponse.ProductGroupEntity.ComboProductStatus.PRESALE -> {
                    holder.binding.libMarketAdapterProductGroupListSureButton.apply {
                        text = "预售购买"
                        isEnabled = true
                        backgroundTintList = ColorStateList.valueOf(Color.parseColor("#00511D"))
                        setOnClickListener {
                            block.invoke(ItemClickType.CLICK_PRESALE_PURCHASE, selectEntityList, bean)
                        }
                    }
                }
                ProductGroupResponse.ProductGroupEntity.ComboProductStatus.ADD_COMBO -> {
                    holder.binding.libMarketAdapterProductGroupListSureButton.apply {
                        text = "加入购物车"
                        isEnabled = true
                        backgroundTintList = ColorStateList.valueOf(Color.parseColor("#00511D"))
                        setOnClickListener {
                            block.invoke(ItemClickType.CLICK_ADD_TO_SHOPPING_CART, selectEntityList, bean)
                        }
                    }
                }
                ProductGroupResponse.ProductGroupEntity.ComboProductStatus.STOCK_NOT_ENOUGH -> {
                    holder.binding.libMarketAdapterProductGroupListSureButton.apply {
                        text = "库存不足"
                        isEnabled = false
                        backgroundTintList = ColorStateList.valueOf(Color.parseColor("#CCCCCC"))
                        setOnClickListener {
                        }
                    }
                }
                ProductGroupResponse.ProductGroupEntity.ComboProductStatus.ADVANCE_NOT_STARTED -> {
                    holder.binding.libMarketAdapterProductGroupListSureButton.apply {
                        text = "预售未开始"
                        isEnabled = false
                        backgroundTintList = ColorStateList.valueOf(Color.parseColor("#CCCCCC"))
                        setOnClickListener {
                        }
                    }
                }
            }

            holder.productGroupListProductListAdapter.apply {
                setOnItemChangeListener {
                    this@ProductGroupListAdapter.notifyItemChanged(position)
                }
                setData(bean.comboGroupList, skuCode, fm)
            }
        }
    }

    data class ProductGroupPurchaseEntity(
        val comboName: String,
        val count: Int,
        val spuCode: String,
        val comboGroupName: String,
        val comboCode: String,
        val skuCode: String,
        val comboGroupCode: String,
        val price: Double,
    )

    override fun getItemCount(): Int {
        return arrayList.size
    }

    fun setData(arrayList: List<ProductGroupResponse.ProductGroupEntity>, skuCode: String, fm: FragmentManager) {
        this.skuCode = skuCode
        this.fm = fm
        this.arrayList.apply {
            clear()
            addAll(arrayList)
        }

        notifyDataSetChanged()
    }

    inner class Holder(val binding: LibMarketAdapterProductGroupListBinding) : ViewHolder(binding.root) {

        val productGroupListProductListAdapter by lazy { ProductGroupListProductListAdapter(context) }

        init {
            with(binding.libMarketAdapterProductGroupListRecyclerView) {
                layoutManager = LinearLayoutManager(context, LinearLayoutManager.HORIZONTAL, false)
                adapter = productGroupListProductListAdapter
            }
        }

    }
}