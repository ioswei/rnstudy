package com.sisyphe.user.activity.adapter

import android.annotation.SuppressLint
import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.mobile.databinding.LibUserAdapterLogoutAccountRetainItemBinding

/**
 * 注销账号挽留页适配器
 */
class LogoutAccount2RetainAdapter : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private var arrayList: MutableList<RetainBean> = mutableListOf()
    private var mListener: AdapterClickListener? = null

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return MyViewHolder(LibUserAdapterLogoutAccountRetainItemBinding.inflate(LayoutInflater.from(parent.context), parent, false))
    }

    @SuppressLint("SetTextI18n")
    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        if (holder is MyViewHolder) {
            val assetBean = arrayList[position]
            val type = assetBean.type

            holder.binding.libUserAdapterLogoutAccountRetainItemNormalLayout.visibility = View.VISIBLE
            holder.binding.libUserAdapterLogoutAccountRetainItemNotifyModel.visibility = View.GONE
            if (type == 3 && itemCount == 1) {
                holder.binding.libUserAdapterLogoutAccountRetainItemTitle.setTextColor(Color.parseColor("#000000"))
            } else if (type == 3) {
                holder.binding.libUserAdapterLogoutAccountRetainItemNotifyModel.text = assetBean.title + "：" + assetBean.desc
                holder.binding.libUserAdapterLogoutAccountRetainItemNotifyModel.visibility = View.VISIBLE
                holder.binding.libUserAdapterLogoutAccountRetainItemNormalLayout.visibility = View.GONE
            } else {
                holder.binding.libUserAdapterLogoutAccountRetainItemTitle.setTextColor(Color.parseColor("#046626"))
            }
            holder.binding.libUserAdapterLogoutAccountRetainItemTitle.text = assetBean.title
            holder.binding.libUserAdapterLogoutAccountRetainItemMore.text = assetBean.moreTitle
            holder.binding.libUserAdapterLogoutAccountRetainItemDesc.text = assetBean.desc
            if (assetBean.isShowMoreJump) {
                holder.binding.libUserAdapterLogoutAccountRetainItemMore.visibility = View.VISIBLE
            } else {
                holder.binding.libUserAdapterLogoutAccountRetainItemMore.visibility = View.GONE
            }

            holder.binding.libUserAdapterLogoutAccountRetainItemMore.setRepeatClickListener {
                //跳转去兑换/去查看
                mListener?.onMoreJumpListener(assetBean.type)
            }
        }
    }

    override fun getItemCount(): Int {
        return arrayList.size
    }

    override fun getItemViewType(position: Int): Int {
        return position
    }

    fun addAllData(mList: MutableList<RetainBean>) {
        this.arrayList.clear()
        this.arrayList.addAll(mList)
        notifyItemRangeChanged(0, arrayList.size)
    }

    fun setAdapterClickListener(listener: AdapterClickListener) {
        mListener = listener
    }

    private class MyViewHolder(val binding: LibUserAdapterLogoutAccountRetainItemBinding) : RecyclerView.ViewHolder(binding.root)

    /**
     * @param title:标题
     * desc：描述文案
     * moreTitle: 去兑换积分/去查看优惠券
     * isShowMoreJump: 是否显示跳转（积分商城/优惠券列表）
     * type: 1、账户为会员身份 2、积分 3、优惠券
     */
    class RetainBean(val title: String, val desc: String, val moreTitle: String, val isShowMoreJump: Boolean, val type: Int)

    interface AdapterClickListener {
        fun onMoreJumpListener(type: Int)
    }

}