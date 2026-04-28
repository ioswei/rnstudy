package com.sisyphe.user.activity.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.sisyphe.mobile.databinding.LibUserAdapterLogoutAccountDialogItemBinding

/**
 * 注销账号清除确认弹出适配器
 */
class LogoutAccount2DialogAdapter : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private var arrayList: MutableList<DialogBean> = mutableListOf()

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return MyViewHolder(LibUserAdapterLogoutAccountDialogItemBinding.inflate(LayoutInflater.from(parent.context), parent, false))
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        if (holder is MyViewHolder) {
            val dialogBean = arrayList[position]
            val title = dialogBean.title
            val desc = dialogBean.desc
            if (title != null && title != "") {
                holder.binding.libUserAdapterLogoutAccountDialogItemTitleLayout.visibility = View.VISIBLE
                holder.binding.libUserAdapterLogoutAccountDialogItemTitle.text = title
            } else {
                holder.binding.libUserAdapterLogoutAccountDialogItemTitleLayout.visibility = View.GONE
            }
            holder.binding.libUserAdapterLogoutAccountDialogItemDesc.text = desc
        }
    }

    override fun getItemCount(): Int {
        return arrayList.size
    }

    override fun getItemViewType(position: Int): Int {
        return position
    }

    fun addAllData(mList: MutableList<DialogBean>) {
        this.arrayList.addAll(mList)
        notifyItemRangeChanged(0, arrayList.size)
    }

    private class MyViewHolder(val binding: LibUserAdapterLogoutAccountDialogItemBinding) : RecyclerView.ViewHolder(binding.root)

    class DialogBean(val title: String, val desc: String)

}