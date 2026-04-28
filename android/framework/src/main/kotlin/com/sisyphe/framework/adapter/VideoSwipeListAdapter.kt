package com.sisyphe.framework.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.alibaba.android.arouter.launcher.ARouter
import com.sisyphe.framework.R
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.databinding.LibFrameworkVideoListItemBinding
import com.sisyphe.framework.image.loadSrcImage
import com.sisyphe.gaea.pojo.read.entity.VideoBaseBean
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.covertStandPlayTime
import com.sisyphe.toolkit.roundPx

class VideoSwipeListAdapter(
    private val showPraise: Boolean = false,
    private val isUserMaster: Boolean = true,
    private val block: ((Int, VideoBaseBean) -> Unit)? = null
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {
    private var mContext: Context? = null
    private var mItems: MutableList<VideoBaseBean> = mutableListOf()

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        mContext = parent.context
        val binding = LibFrameworkVideoListItemBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return MyViewHolder(binding)
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        if (holder is MyViewHolder) {
            val item = mItems[position]
            when (position) {
                0 -> {
                    if (mItems.size == 1) {
                        holder.mViewBinding.libFrameworkLayoutVideoContainer.setPadding(6f.roundPx(), 16f.roundPx(), 6f.roundPx(), 16f.roundPx())
                    } else {
                        holder.mViewBinding.libFrameworkLayoutVideoContainer.setPadding(6f.roundPx(), 16f.roundPx(), 6f.roundPx(), 8f.roundPx())
                    }
                }

                mItems.size - 1 -> {
                    holder.mViewBinding.libFrameworkLayoutVideoContainer.setPadding(6f.roundPx(), 8f.roundPx(), 6f.roundPx(), 16f.roundPx())
                }

                else -> {
                    holder.mViewBinding.libFrameworkLayoutVideoContainer.setPadding(6f.roundPx(), 8f.roundPx(), 6f.roundPx(), 8f.roundPx())
                }
            }
            holder.mViewBinding.libFrameworkLayoutVideoDuration.text = covertStandPlayTime(item.videoDuration)
            holder.mViewBinding.libFrameworkLayoutVideoTitle.text = item.videoTitle
            holder.mViewBinding.libFrameworkLayoutVideoDate.text = item.operationTime
            holder.mViewBinding.libFrameworkLayoutVideoCover.loadSrcImage(
                url = item.videoImgUrl,
                errorResource = R.drawable.lib_comments_video_comment_pld,
                placeResource = R.drawable.lib_comments_video_comment_pld
            )
            holder.mViewBinding.libFrameworkLayoutVideoPraise.visibility = if (showPraise) View.VISIBLE else View.GONE
            holder.mViewBinding.libFrameworkLayoutVideoCollection.visibility = if (showPraise) View.GONE else View.VISIBLE
            holder.mViewBinding.libFrameworkLayoutVideoContainer.setRepeatClickListener {
                ARouter.getInstance().build(Router.ActivityScope.videoDetail)
                    .withString(CommonConstant.BundleKey.VIDEO_ID, item.videoId)
                    .navigation()
            }
            holder.mViewBinding.btnDelete.setRepeatClickListener {
                block?.invoke(position, item)
            }
            if (isUserMaster) {
                holder.mViewBinding.btnDeleteContainer.visibility = View.VISIBLE
            } else {
                holder.mViewBinding.btnDeleteContainer.visibility = View.GONE
            }
        }
    }

    override fun getItemCount(): Int {
        return mItems.size
    }

    inner class MyViewHolder(val mViewBinding: LibFrameworkVideoListItemBinding) : RecyclerView.ViewHolder(mViewBinding.root)

    fun insertData(data: MutableList<VideoBaseBean>?) {
        mItems.clear()
        data?.let {
            mItems.addAll(it)
        }
        notifyDataSetChanged()
    }

    fun addData(data: MutableList<VideoBaseBean>?) {
        data?.let {
            mItems.addAll(it)
        }
        notifyDataSetChanged()
    }
}