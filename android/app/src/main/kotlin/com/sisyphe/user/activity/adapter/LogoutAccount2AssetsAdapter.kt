package com.sisyphe.user.activity.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibUserAdapterLogoutAccountAssetsItemBinding

/**
 * 注销账号清单适配器
 */
class LogoutAccount2AssetsAdapter : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private var arrayList: MutableList<AssetBean> = mutableListOf()
    private var mListener: AdapterClickListener? = null

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return MyViewHolder(LibUserAdapterLogoutAccountAssetsItemBinding.inflate(LayoutInflater.from(parent.context), parent, false))
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        if (holder is MyViewHolder) {
            val assetBean = arrayList[position]
            val rid = if (assetBean.isPress) {
                R.drawable.lib_user_logout_account_assets_ico_press
            } else {
                R.drawable.lib_user_logout_account_assets_ico_waring
            }
            holder.binding.libUserAdapterLogoutAccountAssetsItemIco.setImageResource(rid)
            holder.binding.libUserAdapterLogoutAccountAssetsItemTitle.text = assetBean.title
            holder.binding.libUserAdapterLogoutAccountAssetsItemDesc.text = assetBean.desc
            if (assetBean.isShowDetailJump) {
                holder.binding.libUserAdapterLogoutAccountAssetsItemMoreDetail.visibility = View.VISIBLE
            } else {
                holder.binding.libUserAdapterLogoutAccountAssetsItemMoreDetail.visibility = View.GONE
            }

            holder.binding.libUserAdapterLogoutAccountAssetsItemMoreDetail.setRepeatClickListener {
                //唤起弹出
                mListener?.onDetailConfirm(position)
            }
        }
    }

    override fun getItemCount(): Int {
        return arrayList.size
    }

    override fun getItemViewType(position: Int): Int {
        return position
    }

    fun addAllData(mList: MutableList<AssetBean>) {
        this.arrayList.addAll(mList)
        notifyItemRangeChanged(0, arrayList.size)
    }

    fun updateAllData(mList: MutableList<AssetBean>) {
        this.arrayList.clear()
        this.arrayList.addAll(mList)
        notifyItemRangeChanged(0, arrayList.size)
    }

    fun getAllData(): MutableList<AssetBean> {
        return this.arrayList
    }

    fun setAdapterClickListener(listener: AdapterClickListener) {
        mListener = listener
    }

    private class MyViewHolder(val binding: LibUserAdapterLogoutAccountAssetsItemBinding) : RecyclerView.ViewHolder(binding.root)

    class AssetBean(val title: String, val desc: String, var isPress: Boolean, val isShowDetailJump: Boolean)

    interface AdapterClickListener {
        fun onDetailConfirm(position: Int)
    }

}