package com.sisyphe.im.adapter

import android.content.Context
import android.text.TextUtils
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.ViewTreeObserver
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.databinding.LibMessageItemMenuHeadLayoutBinding
import com.sisyphe.framework.databinding.LibMessageItemNoticeLayoutBinding
import com.sisyphe.framework.databinding.LibMessageItemOfficialEmptyLayoutBinding
import com.sisyphe.framework.databinding.LibMessageItemOfficialTitleLayoutBinding
import com.sisyphe.framework.image.loadSrcImage
import com.sisyphe.gaea.entity.LinkEnums
import com.sisyphe.gaea.pojo.response.NoticeMessageResponse
import com.sisyphe.im.bean.MessageCenterContentBean
import com.sisyphe.im.bean.MessageMenuBean
import com.sisyphe.im.bean.MessageOfficeNum
import com.sisyphe.toolkit.TimeUtil
import dagger.hilt.android.qualifiers.ActivityContext
import java.util.Locale
import javax.inject.Inject

class MessageAdapter @Inject constructor(@ActivityContext val context: Context) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    companion object {
        const val TYPE_MENU = 1
        const val TYPE_OFFICIAL = 2
        const val TYPE_EMPTY = 3
        const val TITLE = 4
    }

    private var onItemClickListener: (Int, NoticeMessageResponse.NoticeBean) -> Unit = { _, _ -> }

    private var onItemDeleteListener: (Int, NoticeMessageResponse.NoticeBean) -> Unit = { _, _ -> }

    fun setOnItemClickListener(onItemClick: (Int, NoticeMessageResponse.NoticeBean) -> Unit) {
        this.onItemClickListener = onItemClick
    }

    fun setOnItemDeleteListener(onItemDelete: (Int, NoticeMessageResponse.NoticeBean) -> Unit) {
        this.onItemDeleteListener = onItemDelete
    }

    private val menuAdapter by lazy { MenuAdapter() }

    private var arrayList = mutableListOf<MessageCenterContentBean>()


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return when (viewType) {
            TYPE_MENU -> {
                MenuViewHolder(LibMessageItemMenuHeadLayoutBinding.inflate(LayoutInflater.from(context), parent, false))
            }

            TYPE_EMPTY -> {
                EmptyViewHolder(LibMessageItemOfficialEmptyLayoutBinding.inflate(LayoutInflater.from(context), parent, false))
            }

            TYPE_OFFICIAL -> {
                OfficialViewHolder(LibMessageItemNoticeLayoutBinding.inflate(LayoutInflater.from(context), parent, false))
            }

            TITLE -> {
                TitleViewHolder(LibMessageItemOfficialTitleLayoutBinding.inflate(LayoutInflater.from(context), parent, false))
            }

            else -> {
                EmptyViewHolder(LibMessageItemOfficialEmptyLayoutBinding.inflate(LayoutInflater.from(context), parent, false))
            }
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        if (position in 0..arrayList.lastIndex) {
            val bean = arrayList[position]
            if (holder is MenuViewHolder) {
                with(holder.binding.libMessageMenuHeadListView) {
                    val data = bean.data as MutableList<MessageMenuBean>?
                    layoutManager = GridLayoutManager(context, 3)
                    adapter = menuAdapter.apply {
                        setData(data)
                    }
                }
            } else if (holder is OfficialViewHolder) {
                val data = bean.data as NoticeMessageResponse.NoticeBean
                holder.binding.libMessageNoticeContentTv.text = data.content


                val imageUrl = data.imageUrl
                if (imageUrl.isNotEmpty() && "null" != imageUrl.lowercase(Locale.CHINA)) {
                    holder.binding.libMessageItemNoticeLayoutCoverImage.loadSrcImage(url = imageUrl, radius = 4)

                    holder.binding.libMessageItemNoticeLayoutCoverImage.visibility = View.VISIBLE
                } else {
                    holder.binding.libMessageItemNoticeLayoutCoverImage.visibility = View.GONE
                }

                val title = data.title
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
                            if (data.tag == 1 || data.tag == 7) {
                                holder.binding.libMessageNoticeContentTv.maxLines = 1000
                            }
                        }
                    })
                }

                if (data.status == 0) {
                    holder.binding.libMessageRedCircleTv.visibility = View.VISIBLE
                } else {
                    holder.binding.libMessageRedCircleTv.visibility = View.GONE
                }

                if (data.linkType == LinkEnums.NONE.name) {
                    holder.binding.libMessageMoreLayout.visibility = View.GONE
                } else {
                    holder.binding.libMessageMoreLayout.visibility = View.VISIBLE
                }

                holder.binding.libMessageNoticeLayout.setRepeatClickListener {
                    setReadInLocal(position)
                    onItemClickListener(position, data)
                }

                holder.binding.libMessageItemNoticeLayoutDeleteButton.setRepeatClickListener {
                    onItemDeleteListener(position, data)
                }
                val time = data.createTime
                if (!TextUtils.isEmpty(time)) {
                    holder.binding.libMessageNoticeTimeTv.text =
                        TimeUtil.convertDateToString(TimeUtil.convertStringToDate(time, TimeUtil.MYYYYM_MDDHHMMSS_FORMAT), TimeUtil.MYYYY_MM_DD_FORMAT)
                }
            }

            if (holder is TitleViewHolder) {
                val data = bean.data as MessageOfficeNum
                val count = data.conut
                if (count != 0) {
                    holder.binding.libMessageItemOfficialTitleLayoutCount.text = String.format("%s", count)
                    holder.binding.libMessageItemOfficialTitleLayoutCount.visibility = View.VISIBLE
                    holder.binding.libMessageItemOfficialTitleLayoutPoint.visibility = View.VISIBLE
                } else {
                    holder.binding.libMessageItemOfficialTitleLayoutCount.visibility = View.INVISIBLE
                    holder.binding.libMessageItemOfficialTitleLayoutPoint.visibility = View.INVISIBLE
                }

            } else if (holder is EmptyViewHolder) {

            }
        }
    }

    /**
     * 清理红点
     */
    private fun setReadInLocal(position: Int) {
        if (position <= arrayList.size - 1) {
            val data = arrayList[position].data as NoticeMessageResponse.NoticeBean
            if (data.status != 1) {
                val officeCount = arrayList[1].data as MessageOfficeNum
                val count = officeCount.conut
                if (count > 0) {
                    officeCount.conut = count - 1
                    notifyItemChanged(1)
                }
                data.status = 1
                notifyItemChanged(position)
            }
        }
    }

    override fun getItemCount(): Int {
        return arrayList.size
    }

    override fun getItemViewType(position: Int): Int {
        return arrayList[position].enum.type
    }

    fun setData(data: MutableList<MessageCenterContentBean>) {
        arrayList = data
        notifyDataSetChanged()
    }


    fun deleteItem(position: Int) {
        arrayList.removeAt(position)
        notifyDataSetChanged()
    }

    /**
     * 菜单 View
     */
    class MenuViewHolder(val binding: LibMessageItemMenuHeadLayoutBinding) : RecyclerView.ViewHolder(binding.root)

    /**
     * 官方消息 View
     */
    class OfficialViewHolder(val binding: LibMessageItemNoticeLayoutBinding) : RecyclerView.ViewHolder(binding.root)

    /**
     * 空布局 View
     */
    class EmptyViewHolder(val binding: LibMessageItemOfficialEmptyLayoutBinding) : RecyclerView.ViewHolder(binding.root)

    /**
     * 标题
     */
    class TitleViewHolder(val binding: LibMessageItemOfficialTitleLayoutBinding) : RecyclerView.ViewHolder(binding.root)


}