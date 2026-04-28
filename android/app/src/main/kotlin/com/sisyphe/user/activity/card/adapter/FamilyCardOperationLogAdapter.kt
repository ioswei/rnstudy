package com.sisyphe.user.activity.card.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.sisyphe.gaea.pojo.response.CardLogBean
import com.sisyphe.mobile.databinding.LibUserAdapterCardOperationLogBinding

class FamilyCardOperationLogAdapter : RecyclerView.Adapter<RecyclerView.ViewHolder>() {
    private var allList: MutableList<CardLogBean> = mutableListOf()

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return CardViewHolder(LibUserAdapterCardOperationLogBinding.inflate(LayoutInflater.from(parent.context), parent, false))
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        if (holder is CardViewHolder) {
            val item = allList[position]
            holder.binding.libUserActivityCardOperationLogRightName.text = item.createTime
            holder.binding.libUserViewLine.visibility = if (position == 0) View.GONE else View.VISIBLE
            holder.binding.libUserActivityCardOperationLogLeftName.text = item.logContent
        }
    }

    override fun getItemCount(): Int {
        return allList.size
    }

    fun addData(data: MutableList<CardLogBean>? = null) {
        data?.let {
            allList.addAll(it)
            notifyDataSetChanged()
        }
    }

    private class CardViewHolder(val binding: LibUserAdapterCardOperationLogBinding) : RecyclerView.ViewHolder(binding.root)
}