package com.sisyphe.comments.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.sisyphe.framework.BaseAdapter
import com.sisyphe.framework.R
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.gaea.pojo.response.RefundReasonListResponseX

/**
 * 评论举报原因列表
 */
class CommentsReportAdapter(private val mItems: ArrayList<RefundReasonListResponseX.DataBean>, private val context: Context) :
    BaseAdapter<RefundReasonListResponseX.DataBean, RecyclerView.ViewHolder>(mItems, context) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val mItemView: View = LayoutInflater.from(parent.context).inflate(R.layout.lib_comments_item_report, parent, false)
        return MyViewHolder(mItemView)
    }

    override fun getItemCount(): Int {
        return mItems.size
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        if (holder is MyViewHolder) {
            val mItem: RefundReasonListResponseX.DataBean = mItems[position]
            holder.tvContent.text = mItem.content
            holder.tvContent.setRepeatClickListener {
                mViewClickListener?.onClick(position, mItem, holder.tvContent)
            }
        }
    }

    inner class MyViewHolder(mItemView: View) : RecyclerView.ViewHolder(mItemView) {
        val tvContent: TextView = mItemView.findViewById(R.id.lib_comments_tv_content)
    }

}