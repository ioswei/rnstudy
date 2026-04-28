package com.sisyphe.user.fragment.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.sisyphe.framework.LoginJumpUtils
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.view.GoodsListVerticalItemView
import com.sisyphe.gaea.entity.GoodsEntity
import com.sisyphe.toolkit.toast
import com.sisyphe.mobile.databinding.LibUserAdapterMyProductListBinding

class MyProductListAdapter(private var context: Context, val sourceName: String, private val block: (Int, GoodsEntity) -> Unit) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    var arrayList: MutableList<GoodsEntity> = mutableListOf()

    /**
     * 是否是客态(不显示预售标签)
     */
    private var isCustomer: Boolean = true

    private var mItemClickListener: ItemClickListener? = null

    lateinit var mDeleteListener: DeleteListener<GoodsEntity>

    private var mLastLongClickPosition = 0

    fun setOnItemDeleteListener(deleteListener: DeleteListener<GoodsEntity>) {
        this.mDeleteListener = deleteListener
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return Holder(LibUserAdapterMyProductListBinding.inflate(LayoutInflater.from(parent.context), parent, false))
    }

    override fun getItemCount(): Int = arrayList.filter { it.isFavorites }.size

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        if (arrayList.filter { it.isFavorites }.size <= position) {
            return
        }
        if (holder is Holder) {
            val productInfoBean = arrayList.filter { entity -> entity.isFavorites }[position]

            if (productInfoBean.userDelete) {
                holder.binding.libUserAdapterMyProductListItemCancelCollect.libFrameworkCancelCollectConstraintLayout.visibility = View.VISIBLE
            } else {
                holder.binding.libUserAdapterMyProductListItemCancelCollect.libFrameworkCancelCollectConstraintLayout.visibility = View.GONE
            }
            holder.binding.libUserAdapterMyProductListItem.apply {
                setIsShowHaltSales(true)
                setIsCustomer(isCustomer)
                //我的收藏商品列表 1、运营标签处理（标签已处理）2、特色标签处理（特色标签已处理）
                setIsShowOperateTag(true)
                setIsShowSpecialTag(true)
                setIsShowPresale(false)
                setData(productInfoBean)
                sourceName = this@MyProductListAdapter.sourceName
                setClickBlock { type, entity ->
                    when (type) {
                        GoodsListVerticalItemView.ClickType.TYPE_GO_DETAIL -> {
                            block.invoke(position, entity)
                        }

                        GoodsListVerticalItemView.ClickType.TYPE_ADD_CART -> {
                            if (LoginJumpUtils.isLoginJump(context, true)) {
                                if (entity.ifExpired == true) {
                                    context.toast("商品已下架")
                                } else {
                                    mItemClickListener?.onAddCart(entity.spuType, entity.spuCode)
                                }
                            }
                        }
                    }
                    false
                }
                setLongClickBlock { type, enty ->
                    onLongClickListener(productInfoBean, position, true)

                    false
                }

                holder.binding.libUserAdapterMyProductListItemCancelCollect.libFrameworkCancelCollectConstraintLayout.setRepeatClickListener {
                    onLongClickListener(productInfoBean, position, false)
                }
            }

            holder.binding.libUserAdapterMyProductListItemCancelCollect.libFrameworkPersonalCollectionCancelCollectImageview.setRepeatClickListener {
                mDeleteListener.delete(productInfoBean)
            }

        }
    }

    private fun onLongClickListener(entity: GoodsEntity, position: Int, isChecked: Boolean) {
        if (!isCustomer) {
            restoreLastLongClickState(position)
            entity.userDelete = isChecked
            mLastLongClickPosition = position
            notifyItemChanged(position)
            mLastLongClickPosition = position
        }
    }


    private fun restoreLastLongClickState(position: Int) {
        if (position != mLastLongClickPosition && arrayList.size - 1 >= mLastLongClickPosition) {
            val item = arrayList[mLastLongClickPosition]
            if (item.userDelete) {
                item.userDelete = false
                notifyItemChanged(mLastLongClickPosition)
            }
        }
    }

    fun setData(list: MutableList<GoodsEntity>) {
        arrayList.clear()
        arrayList.addAll(list)
        notifyDataSetChanged()
    }

    fun addData(list: MutableList<GoodsEntity>) {
        arrayList.addAll(list)
        notifyDataSetChanged()
    }

    fun setOnAddCartClickListener(listener: ItemClickListener) {
        mItemClickListener = listener
    }

    fun setIsCustomer(isCustomer: Boolean) {
        this.isCustomer = isCustomer
    }

    fun pageChangeListener() {
        arrayList.forEach {
            if (it.userDelete) {
                it.userDelete = false
                return
            }
            notifyDataSetChanged()
        }
    }

    interface ItemClickListener {
        fun onAddCart(spuType: Int, spuCode: String)
    }

    inner class Holder(val binding: LibUserAdapterMyProductListBinding) : RecyclerView.ViewHolder(binding.root)
}