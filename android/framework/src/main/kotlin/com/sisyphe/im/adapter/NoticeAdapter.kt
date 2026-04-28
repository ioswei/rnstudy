package com.sisyphe.im.adapter

import android.content.Context
import android.text.TextUtils
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.ViewTreeObserver
import androidx.recyclerview.widget.RecyclerView
import com.sisyphe.framework.R
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.databinding.LibMessageItemNoticeLayoutBinding
import com.sisyphe.framework.databinding.LibMessageItemNoticeLayoutOrderBinding
import com.sisyphe.framework.image.loadSrcImage
import com.sisyphe.gaea.entity.LinkEnums
import com.sisyphe.gaea.pojo.response.NoticeMessageResponse
import com.sisyphe.toolkit.TimeUtil
import dagger.hilt.android.qualifiers.ActivityContext
import java.util.Locale
import javax.inject.Inject

class NoticeAdapter @Inject constructor(@ActivityContext private val context: Context) : RecyclerView.Adapter<NoticeAdapter.ViewHolder>() {

    private var arrayList = arrayListOf<NoticeMessageResponse.NoticeBean>()

    private var onItemClickListener: (Int, NoticeMessageResponse.NoticeBean) -> Unit = { _, _ -> }

    private var onItemDeleteListener: (Int, NoticeMessageResponse.NoticeBean) -> Unit = { _, _ -> }

    fun setOnItemClickListener(onItemClick: (Int, NoticeMessageResponse.NoticeBean) -> Unit) {
        this.onItemClickListener = onItemClick
    }

    fun setOnItemDeleteListener(onItemDelete: (Int, NoticeMessageResponse.NoticeBean) -> Unit) {
        this.onItemDeleteListener = onItemDelete
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return ViewHolder(LibMessageItemNoticeLayoutOrderBinding.inflate(LayoutInflater.from(parent.context), parent, false))
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val bean = arrayList[position]
        holder.binding.libMessageNoticeContentTv.text = bean.content
        when (bean.tag) {
            1 -> {
                holder.binding.libMessageNoticeImg.setImageResource(R.drawable.lib_message_sisyphe_icon)
                holder.binding.libMessageNoticeTypeTv.text = "官方消息"
            }

            2 -> {
                holder.binding.libMessageNoticeImg.setImageResource(R.drawable.lib_message_vip_icon)
                holder.binding.libMessageNoticeTypeTv.text = "会员消息"
            }

            5 -> {
                holder.binding.libMessageNoticeImg.setImageResource(R.mipmap.lib_message_order_icon)
                holder.binding.libMessageNoticeTypeTv.text = "订单消息"
            }

            7 -> {
                holder.binding.libMessageNoticeImg.setImageResource(R.mipmap.lib_message_notice_icon)
                holder.binding.libMessageNoticeTypeTv.text = "系统通知"
            }

            else -> {}
        }

        val imageUrl = bean.imageUrl
        if (imageUrl.isNotEmpty() && "null" != imageUrl.lowercase(Locale.CHINA)) {
            holder.binding.libMessageItemNoticeLayoutCoverImage.loadSrcImage(url = imageUrl, radius = 4)

            holder.binding.libMessageItemNoticeLayoutCoverImage.visibility = View.VISIBLE
        } else {
            holder.binding.libMessageItemNoticeLayoutCoverImage.visibility = View.GONE
        }

        val title = bean.title
        if (title.isNotEmpty()) {
            with(holder.binding.libMessageItemNoticeLayoutTitle) {
                text = title
                visibility = View.VISIBLE
            }
        } else {
            holder.binding.libMessageItemNoticeLayoutTitle.visibility = View.GONE
        }

        with(holder.binding.libMessageNoticeContentTv) {
            this.viewTreeObserver.addOnGlobalLayoutListener(object : ViewTreeObserver.OnGlobalLayoutListener {
                override fun onGlobalLayout() {
                    holder.binding.libMessageNoticeContentTv.viewTreeObserver.removeOnGlobalLayoutListener(this)
                    if (bean.tag == 1 || bean.tag == 7) {
                        holder.binding.libMessageNoticeContentTv.maxLines = 1000
                    }
                }
            })
        }

        if (bean.status == 0) {
            holder.binding.libMessageRedCircleTv.visibility = View.VISIBLE
        } else {
            holder.binding.libMessageRedCircleTv.visibility = View.GONE
        }

        if (bean.linkType == LinkEnums.NONE.name) {
            holder.binding.libMessageMoreLayout.visibility = View.GONE
        } else {
            holder.binding.libMessageMoreLayout.visibility = View.VISIBLE
        }

        holder.binding.libMessageNoticeLayout.setRepeatClickListener {
            setReadInLocal(position)
            onItemClickListener(position, bean)
        }

        holder.binding.libMessageItemNoticeLayoutDeleteButton.setRepeatClickListener {
            onItemDeleteListener(position, bean)
        }
        val time = bean.createTime
        if (!TextUtils.isEmpty(time)) {
            holder.binding.libMessageNoticeTimeTv.text =
                TimeUtil.convertDateToString(TimeUtil.convertStringToDate(time, TimeUtil.MYYYYM_MDDHHMMSS_FORMAT), TimeUtil.MYYYY_MM_DD_FORMAT)
        }
    }

    override fun getItemCount(): Int {
        return arrayList.size
    }

    override fun getItemViewType(position: Int): Int {
        return position
    }

    fun setData(list: ArrayList<NoticeMessageResponse.NoticeBean>) {
        this.arrayList.apply {
            clear()
            addAll(list)
        }

        notifyDataSetChanged()
    }

    fun addData(list: MutableList<NoticeMessageResponse.NoticeBean>) {
        this.arrayList.apply {
            addAll(list)
        }
        notifyDataSetChanged()
    }

    private fun setReadInLocal(position: Int) {
        if (position <= this.arrayList.size - 1) {
            this.arrayList[position].status = 1
        }
        notifyItemChanged(position)
    }

    /**
     * 将所有消息设置成已读
     */
    fun changeRedStatus() {
        this.arrayList.filter { it.status == 0 }.forEach { it.status = 1 }
        notifyDataSetChanged()
    }

    fun deleteItem(bean: NoticeMessageResponse.NoticeBean) {
        arrayList.remove(bean)
        notifyDataSetChanged()
    }

    fun checkMessageStatus(): Boolean {
        return !this.arrayList.any { it.status == 0 }
    }

    inner class ViewHolder(val binding: LibMessageItemNoticeLayoutOrderBinding) : RecyclerView.ViewHolder(binding.root)
}