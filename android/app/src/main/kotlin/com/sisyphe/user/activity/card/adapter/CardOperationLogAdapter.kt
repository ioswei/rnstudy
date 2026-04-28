package com.sisyphe.user.activity.card.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.sisyphe.gaea.pojo.response.CardLogBean
import com.sisyphe.mobile.databinding.LibUserAdapterCardOperationLogBinding

class CardOperationLogAdapter : RecyclerView.Adapter<RecyclerView.ViewHolder>() {
    private var allList: MutableList<CardLogBean> = mutableListOf()

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return CardViewHolder(LibUserAdapterCardOperationLogBinding.inflate(LayoutInflater.from(parent.context), parent, false))
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        if (holder is CardViewHolder) {
            val item = allList[position]
            holder.binding.libUserActivityCardOperationLogRightName.text = item.createTime
            holder.binding.libUserViewLine.visibility = if (position == 0) View.GONE else View.VISIBLE
            holder.binding.libUserActivityCardOperationLogLeftName.text = when (item.certificateOperationType) {
                CardLogBean.OperationType.SET_PASSWORD.operateType -> CardLogBean.OperationType.SET_PASSWORD.operateMessage
                CardLogBean.OperationType.PAUSE_ACTIVE.operateType -> CardLogBean.OperationType.PAUSE_ACTIVE.operateMessage
                CardLogBean.OperationType.CANCEL_PAUSE_ACTIVE.operateType -> CardLogBean.OperationType.CANCEL_PAUSE_ACTIVE.operateMessage
                CardLogBean.OperationType.BLOCK.operateType -> CardLogBean.OperationType.BLOCK.operateMessage
                CardLogBean.OperationType.CANCEL_BLOCK.operateType -> CardLogBean.OperationType.CANCEL_BLOCK.operateMessage
                CardLogBean.OperationType.INVALID.operateType -> CardLogBean.OperationType.INVALID.operateMessage
                CardLogBean.OperationType.CREATE.operateType -> CardLogBean.OperationType.CREATE.operateMessage
                CardLogBean.OperationType.BUNDLE.operateType -> CardLogBean.OperationType.BUNDLE.operateMessage
                CardLogBean.OperationType.UNBUNDLE.operateType -> CardLogBean.OperationType.UNBUNDLE.operateMessage
                CardLogBean.OperationType.ACTIVE.operateType -> CardLogBean.OperationType.ACTIVE.operateMessage
                CardLogBean.OperationType.RESET_PASSWORD.operateType -> CardLogBean.OperationType.RESET_PASSWORD.operateMessage
                CardLogBean.OperationType.SEND_SMS_RESET_PASSWORD.operateType -> CardLogBean.OperationType.SEND_SMS_RESET_PASSWORD.operateMessage
                CardLogBean.OperationType.CHANGE_PASSWORD.operateType -> CardLogBean.OperationType.CHANGE_PASSWORD.operateMessage
                CardLogBean.OperationType.LOSS.operateType -> CardLogBean.OperationType.LOSS.operateMessage
                CardLogBean.OperationType.CANCEL_LOSS.operateType -> CardLogBean.OperationType.CANCEL_LOSS.operateMessage
                CardLogBean.OperationType.LOCK.operateType -> CardLogBean.OperationType.LOCK.operateMessage
                CardLogBean.OperationType.CANCEL_LOCK.operateType -> CardLogBean.OperationType.CANCEL_LOCK.operateMessage
                CardLogBean.OperationType.EXCHANGE_OUT.operateType -> CardLogBean.OperationType.EXCHANGE_OUT.operateMessage
                CardLogBean.OperationType.EXCHANGE_IN.operateType -> CardLogBean.OperationType.EXCHANGE_IN.operateMessage
                CardLogBean.OperationType.MODIFY_SUB_ACCOUNT_LIMIT.operateType -> item.memo
                else -> "未知"
            }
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