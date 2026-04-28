package com.sisyphe.order.activity.shopping.communal.adapter

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Color
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import androidx.annotation.CallSuper
import androidx.recyclerview.widget.RecyclerView
import com.sisyphe.mobile.R
import com.sisyphe.order.activity.shopping.communal.bean.ICartItem
import com.sisyphe.order.activity.shopping.communal.holder.CartViewHolder
import com.sisyphe.order.activity.shopping.communal.listener.OnCheckChangeListener
import com.sisyphe.order.activity.shopping.communal.listener.OnChildCollapsingChangeListener

abstract class CartAdapter<VH : CartViewHolder>(
    var mContext: Context?,
    var mData: MutableList<ICartItem>? = mutableListOf(),
    var mIsManager: Boolean = false,
    private var isAutoCheck: Boolean = true,
    private var isCanCollapsing: Boolean = false
) : RecyclerView.Adapter<VH>(), OnChildCollapsingChangeListener {

    internal var onCheckChangeListener: OnCheckChangeListener? = null

    fun isCanCollapsing(): Boolean {
        return isCanCollapsing
    }

    fun isAutoCheck(): Boolean {
        return isAutoCheck
    }

    @SuppressLint("NotifyDataSetChanged")
    fun setCanCollapsing(canCollapsing: Boolean) {
        isCanCollapsing = canCollapsing
        if (mData != null) {
            notifyDataSetChanged()
        }
    }

    @SuppressLint("NotifyDataSetChanged")
    fun setCanAutoCheck(canCheck: Boolean) {
        isAutoCheck = canCheck
        if (mData != null) {
            notifyDataSetChanged()
        }
    }

    fun setOnCheckChangeListener(checkChangeListener: OnCheckChangeListener?) {
        onCheckChangeListener = checkChangeListener
        onCheckChangeListener?.onCalculateChanged(null)
    }

    @Override
    @CallSuper
    override fun onBindViewHolder(holder: VH, position: Int) {
        val cartItemBean = mData?.get(position)
        holder.bindData(cartItemBean)
        if (holder.mCheckBox != null && isAutoCheck) {
            holder.mCheckBox?.setOnClickListener(
                cartItemBean?.itemType?.let {
                    OnCheckBoxClickListener(
                        position,
                        it
                    )
                }
            )
            if (holder.mCheckBox?.isChecked != cartItemBean?.isChecked) {
                holder.mCheckBox?.isChecked = cartItemBean?.isChecked == true
            }
        }
        if (mData?.size == 1) {
            //购物车列表只有一条数据
            holder.itemView.setBackgroundResource(R.drawable.lib_order_shopping_cart_item_ic_corner_shape_white_all)
        } else if (ICartItem.TYPE_GROUP == cartItemBean?.itemType || ICartItem.TYPE_COMBINATION_HEAD == cartItemBean?.itemType) {
            //购物车列表分组Bar
            holder.itemView.setBackgroundResource(R.drawable.lib_order_shopping_cart_item_ic_corner_shape_white_top)
        } else if (
        //失效商品标题
            ICartItem.TYPE_INVALID_TITLE == cartItemBean?.itemType
            //购物车商品为空
            || ICartItem.TYPE_CHILD_EMPTY == cartItemBean?.itemType
            //推荐商品标题
            || ICartItem.TYPE_GRID_TITLE == cartItemBean?.itemType
            //推荐商品列表
            || ICartItem.TYPE_GRID == cartItemBean?.itemType
        ) {
            holder.itemView.setBackgroundColor(Color.TRANSPARENT)
        } else if (!isNotNormalItem(position)) {
            //购物车列表正常商品和活动商品
            holder.itemView.setBackgroundColor(Color.WHITE)
        } else {
            //购物车列表最后一条商品
            holder.itemView.setBackgroundResource(R.drawable.lib_order_shopping_cart_item_ic_corner_shape_white_bottom)
        }

        if (isCanCollapsing) {
            if (ICartItem.TYPE_CHILD == cartItemBean?.itemType) {
                changeItemViewShow(holder.itemView, cartItemBean.isCollapsing)
            }
            if (ICartItem.TYPE_GROUP == cartItemBean?.itemType) {
                bindItemViewCollapsingListener(holder.itemView, position)
            }
        } else {
            if (ICartItem.TYPE_CHILD == cartItemBean?.itemType) {
                if (holder.itemView.visibility != View.VISIBLE) changeItemViewShow(
                    holder.itemView, false
                )
            }
        }
    }

    @Override
    override fun onBindViewHolder(holder: VH, position: Int, payloads: List<Any>) {
        if (payloads.isEmpty()) {
            this.onBindViewHolder(holder, position)
        } else {
            if (PAYLOAD_CHECKBOX == payloads[0] as Int) {
                if (holder.mCheckBox != null && isAutoCheck) {
                    if (holder.mCheckBox?.isChecked !== mData?.get(position)?.isChecked) {
                        holder.mCheckBox?.isChecked = mData?.get(position)?.isChecked == true
                    }
                }
            } else if (PAYLOAD_COLLAPSING == payloads[0] as Int) {
                if (ICartItem.TYPE_CHILD == mData?.get(position)?.itemType) {
                    changeItemViewShow(
                        holder.itemView,
                        mData?.get(position)?.isCollapsing == true
                    )
                }
            }
        }
    }

    /**
     * 是否是非正常商品
     */
    private fun isNotNormalItem(position: Int): Boolean {
        val len = mData?.size ?: 0
        if (len <= 0) {
            return false
        }
        if (position == len - 1) {
            return true
        }
        val cartItemBean = mData?.get(position + 1)
        if (cartItemBean?.itemType == ICartItem.TYPE_GROUP
            || cartItemBean?.itemType == ICartItem.TYPE_INVALID_TITLE
            || cartItemBean?.itemType == ICartItem.TYPE_CHILD_EMPTY
            || cartItemBean?.itemType == ICartItem.TYPE_GRID_TITLE
            || cartItemBean?.itemType == ICartItem.TYPE_GRID
            || cartItemBean?.itemType == ICartItem.TYPE_COMBINATION_HEAD
        ) {
            return true
        }
        return false
    }

    /**
     * 给 itemView 设置点击展开折叠事件
     * 如果想把事件的触发设置到其他控件或者其他方式触发，请重写下面方法
     *
     * @param itemView 事件源
     * @param position 事件源的下标
     */
    private fun bindItemViewCollapsingListener(itemView: View, position: Int) {
        itemView.setOnClickListener { onGroupItemClickCollapsibleChild(mData, position) }
    }

    /**
     * 折叠 itemView
     *
     * @param itemView childItem
     * @param hide     是否隐藏
     */
    private fun changeItemViewShow(itemView: View, hide: Boolean) {
        val layoutParams: RecyclerView.LayoutParams =
            itemView.layoutParams as RecyclerView.LayoutParams
        if (hide) {
            itemView.visibility = View.GONE
            layoutParams.height = 0
            layoutParams.width = 0
        } else {
            layoutParams.height = ViewGroup.LayoutParams.WRAP_CONTENT
            layoutParams.width = ViewGroup.LayoutParams.MATCH_PARENT
            itemView.visibility = View.VISIBLE
        }
        itemView.layoutParams = layoutParams
    }

    private inner class OnCheckBoxClickListener(
        var mPosition: Int,
        var mItemType: Int
    ) :
        View.OnClickListener {
        override fun onClick(v: View) {
            if (onCheckChangeListener != null) {
                onCheckChangeListener?.onCheckedChanged(
                    mData,
                    mPosition,
                    (v as CheckBox).isChecked,
                    mItemType
                )
                onCheckChangeListener?.onCalculateChanged(mData?.get(mPosition))
            }
        }
    }

    /**
     * delete all checked item
     */
    fun removeChecked() {
        val max = (mData?.size ?: 0) - 1
        for (i in max downTo 0) {
            if (mData?.get(i)?.isChecked == true) {
                mData?.removeAt(i)
                notifyItemRemoved(i)
                notifyItemRangeChanged(i, mData?.size ?: 0)
            }
        }
        if (onCheckChangeListener != null) {
            onCheckChangeListener?.onCalculateChanged(null)
        }
    }

    /**
     * 移除其中一条 childItem
     *
     * @param position
     */
    fun removeChild(position: Int) {
        var isLastOne = false
        if (ICartItem.TYPE_GROUP == mData?.get(position - 1)?.itemType &&
            (position + 1 == mData?.size ||
                    ICartItem.TYPE_GROUP == mData?.get(position + 1)?.itemType)
        ) {
            isLastOne = true
        }
        if (mData?.get(position)?.isChecked == true) {
            mData?.removeAt(position)
            notifyItemRemoved(position)
            mData?.size?.let { notifyItemRangeChanged(position, it) }
            if (isLastOne) {
                mData?.removeAt(position - 1)
                notifyItemRemoved(position - 1)
                mData?.size?.let { notifyItemRangeChanged(position - 1, it) }
            }
            if (onCheckChangeListener != null) {
                onCheckChangeListener?.onCalculateChanged(null)
            }
        } else {
            if (!isLastOne) {
                //当删除一条未被勾选的条目时，去让组条目做出相应的变化
                if (onCheckChangeListener != null) {
                    mData?.get(position)?.itemType?.let {
                        onCheckChangeListener?.onCheckedChanged(
                            mData,
                            position,
                            true,
                            it
                        )
                    }
                }
            }
            mData?.removeAt(position)
            notifyItemRemoved(position)
            mData?.size?.let { notifyItemRangeChanged(position, it) }
            if (isLastOne) {
                mData?.removeAt(position - 1)
                notifyItemRemoved(position - 1)
                mData?.size?.let { notifyItemRangeChanged(position - 1, it) }
            }
        }
    }

    /**
     * make all item's status change
     *
     * @param isCheck
     */
    @SuppressLint("NotifyDataSetChanged")
    fun checkedAll(isCheck: Boolean) {
        //是否有条目状态被改变的标志。如果没有就不再执行刷新和条目统计。
        var noOneChange = true
        val len = mData?.size ?: 0
        for (i in 0 until len) {
            if (mData?.get(i)?.isChecked != isCheck) {
                mData?.get(i)?.isChecked = isCheck
                noOneChange = false
            }
        }
        if (!noOneChange) {
            notifyDataSetChanged()
            if (onCheckChangeListener != null) {
                onCheckChangeListener?.onCalculateChanged(null)
            }
        }
    }

    @SuppressLint("NotifyDataSetChanged")
    fun setNewData(data: List<ICartItem>?) {
        mData?.clear()
        addData(data)
        notifyDataSetChanged()
    }

    @SuppressLint("NotifyDataSetChanged")
    fun addNewData(data: List<ICartItem>?) {
        addData(data)
        notifyDataSetChanged()
    }

    private fun addData(data: List<ICartItem>?) {
        data?.let { mData?.addAll(it) }
        if (onCheckChangeListener != null) {
            onCheckChangeListener?.onCalculateChanged(null)
        }
    }

    private fun addItem(addPosition: Int, itemBean: ICartItem) {
        mData?.add(addPosition, itemBean)

        //通知演示插入动画
        notifyItemInserted(addPosition)

        //通知数据与界面重新绑定
        notifyItemRangeChanged(addPosition, mData?.size ?: (0 - addPosition))
    }

    override fun onGroupItemClickCollapsibleChild(beans: List<ICartItem?>?, position: Int) {
        val collapsing: Boolean = !(beans?.get(position)?.isCollapsing ?: false)
        beans?.get(position)?.isCollapsing = collapsing
        val len = beans?.size ?: 0
        for (i in position + 1 until len) {
            if (beans?.get(i)?.itemType == ICartItem.TYPE_GROUP) {
                break
            } else if (beans?.get(i)?.itemType == ICartItem.TYPE_CHILD) {
                if (beans[i]?.isCollapsing != collapsing) {
                    beans[i]?.isCollapsing = collapsing
                    notifyItemChanged(i)
                }
            }
        }
    }

    override fun getItemViewType(position: Int): Int {
        return mData?.get(position)?.itemType ?: -1
    }

    override fun getItemCount(): Int {
        return mData?.size ?: 0
    }

    /**
     * 获取 Adapter 的真实数据
     * @return
     */
    fun getData(): List<ICartItem?>? {
        return mData
    }

    companion object {
        const val PAYLOAD_CHECKBOX = 0x000001
        const val PAYLOAD_COLLAPSING = 0x000002
    }
}
