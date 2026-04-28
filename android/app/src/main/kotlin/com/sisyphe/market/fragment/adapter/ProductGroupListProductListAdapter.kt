package com.sisyphe.market.fragment.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.fragment.app.FragmentManager
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.RecyclerView.ViewHolder
import com.sisyphe.framework.jumpGoodsDetails
import com.sisyphe.gaea.entity.ProductGroupResponse
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibMarketAdapterProductGroupListProductListDivideBinding
import com.sisyphe.mobile.databinding.LibMarketProductGroupListProductListBinding
import com.sisyphe.toolkit.insert

class ProductGroupListProductListAdapter(private val context: Context) : RecyclerView.Adapter<ViewHolder>() {

    private val arrayList = arrayListOf<ProductGroupResponse.ProductGroupEntity.ProductGroupComponentEntity>()

    private var skuCode: String = ""

    private lateinit var fm: FragmentManager

    private var block: () -> Unit = {}

    fun setOnItemChangeListener(block: () -> Unit) {
        this.block = block
    }

    companion object {
        private const val ITEM_NORMAL = 0
        private const val ITEM_DIVIDE = 1
        private const val ITEM_EMPTY = 2
    }

    override fun getItemViewType(position: Int): Int {
        return when (arrayList[position].type) {
            0 -> {
                ITEM_NORMAL
            }

            1 -> {
                ITEM_DIVIDE
            }

            else -> {
                ITEM_EMPTY
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return when (viewType) {
            ITEM_NORMAL -> {
                Holder(LibMarketProductGroupListProductListBinding.inflate(LayoutInflater.from(parent.context), parent, false))
            }

            ITEM_DIVIDE -> {
                DivideHolder(LibMarketAdapterProductGroupListProductListDivideBinding.inflate(LayoutInflater.from(parent.context), parent, false))
            }

            else -> {
                EmptyHolder(View(parent.context))
            }
        }
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        when (holder) {
            is Holder -> {
                val bean = arrayList[position]

                val productGroupGoodsEntity = bean.comboGroupDetails.find { it.isCheck } ?: bean.comboGroupDetails[0].apply { isCheck = true }

                with(holder.binding.libMarketProductGroupListProductListCover) {
                    setImageUrl(url = productGroupGoodsEntity.imgUrl, localDrawableRes = R.mipmap.lib_framework_new_book_pld, spuType = 1)
                    setShowPresale(productGroupGoodsEntity.advanceSale == 1)
                }

                holder.binding.libMarketProductGroupListProductListCover.setOnClickListener {
                    jumpGoodsDetails(
                        spuCode = productGroupGoodsEntity.spuCode,
                        skuCode = productGroupGoodsEntity.skuCode,
                        sourceFrom = "商品页",
                    )
                }

                holder.binding.libMarketProductGroupListProductListName.text = String.format("%s", productGroupGoodsEntity.appShowName)

                if (productGroupGoodsEntity.primaryProperty.isNotEmpty()) {
                    holder.binding.libMarketProductGroupListProductListProperties.apply {
                        text = String.format("%s", productGroupGoodsEntity.primaryProperty)
                        visibility = View.VISIBLE
                    }

                    holder.binding.libMarketProductGroupListProductListNumber.apply {
                        layoutParams = (this.layoutParams as ConstraintLayout.LayoutParams).apply {
                            topToBottom = R.id.lib_market_product_group_list_product_list_properties
                        }
                    }
                } else {
                    holder.binding.libMarketProductGroupListProductListProperties.visibility = View.GONE

                    holder.binding.libMarketProductGroupListProductListNumber.apply {
                        layoutParams = (this.layoutParams as ConstraintLayout.LayoutParams).apply {
                            topToBottom = R.id.lib_market_product_group_list_product_list_name
                        }
                    }
                }

                holder.binding.libMarketProductGroupListProductListNumber.text = String.format("x%d", bean.optionalNum)

                holder.binding.libMarketProductGroupListProductListSwitch.apply {
                    visibility = if (1 == productGroupGoodsEntity.soldOut) {
                        View.VISIBLE
                    } else {
                        View.INVISIBLE
                    }
                }

                if (skuCode == productGroupGoodsEntity.skuCode) {
                    holder.binding.libMarketProductGroupListProductListIsCurrent.visibility = View.VISIBLE
                } else {
                    holder.binding.libMarketProductGroupListProductListIsCurrent.visibility = View.GONE
                }
            }

            is DivideHolder -> {

            }

            is EmptyHolder -> {
                holder.itemView.visibility = View.GONE
            }
        }
    }

    override fun getItemCount(): Int {
        return arrayList.size
    }

    fun setData(arrayList: List<ProductGroupResponse.ProductGroupEntity.ProductGroupComponentEntity>, skuCode: String, fm: FragmentManager) {
        this.skuCode = skuCode
        this.fm = fm
        this.arrayList.apply {
            clear()
            addAll(arrayList)
        }

        this.arrayList.insert(ProductGroupResponse.ProductGroupEntity.ProductGroupComponentEntity(type = 1))

        notifyDataSetChanged()
    }

    inner class Holder(val binding: LibMarketProductGroupListProductListBinding) : ViewHolder(binding.root)

    inner class DivideHolder(val binding: LibMarketAdapterProductGroupListProductListDivideBinding) : ViewHolder(binding.root)

    inner class EmptyHolder(itemView: View) : ViewHolder(itemView)
}