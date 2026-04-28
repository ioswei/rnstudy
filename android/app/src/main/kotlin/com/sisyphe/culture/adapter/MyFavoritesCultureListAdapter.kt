package com.sisyphe.culture.adapter

import android.annotation.SuppressLint
import android.content.Context
import android.text.SpannableString
import android.text.Spanned
import android.text.style.LeadingMarginSpan
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.content.res.ResourcesCompat
import androidx.recyclerview.widget.RecyclerView
import com.alibaba.android.arouter.launcher.ARouter
import com.sisyphe.mobile.databinding.LibCultureAdapterMyFavoritesCultureListBinding
import com.sisyphe.framework.R
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.image.loadSrcImage
import com.sisyphe.gaea.entity.CultureActivityEntity
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.computeTextLen
import com.sisyphe.toolkit.roundPx
import dagger.hilt.android.qualifiers.ActivityContext
import javax.inject.Inject

/**
 * 我收藏的活动
 */
class MyFavoritesCultureListAdapter @Inject constructor(@ActivityContext private val context: Context) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    val items = mutableListOf<CultureActivityEntity>()

    private var mLastLongClickPosition = 0

    // 点击事件回调 参数：类型|当前Item|角标
    private var mClickBlock: ((Int, CultureActivityEntity, Int) -> Unit)? = null

    var isUserMaster = true

    var from: String = ""

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return MyViewHolder(LibCultureAdapterMyFavoritesCultureListBinding.inflate(LayoutInflater.from(parent.context), parent, false))
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, @SuppressLint("RecyclerView") position: Int) {
        if (holder is MyViewHolder) {
            val item = items.filter { entity -> entity.isFavorites }[position]
            if (item.userDelete) {
                holder.binding.libCultureAdapterMyFavoritesCultureListCancelCollect.libFrameworkCancelCollectConstraintLayout.visibility = View.VISIBLE
            } else {
                holder.binding.libCultureAdapterMyFavoritesCultureListCancelCollect.libFrameworkCancelCollectConstraintLayout.visibility = View.GONE
            }
            val areaStr = item.areaCity.replace("市", "").let {
                if (it.length > 4) {
                    "${it.substring(0, 3)}..."
                } else {
                    it
                }
            }
            ResourcesCompat.getDrawable(context.resources, R.mipmap.lib_framework_pld_book_corner, null)?.let {
                holder.binding.libCultureAdapterMyFavoritesCultureListCover.loadSrcImage(
                    url = item.placardImg ?: "",
                    placeDrawable = it,
                    errorDrawable = it,
                    radius = 2
                )
            }

            holder.binding.libCultureAdapterMyFavoritesCultureListTitle.text = getSpannableString(
                areaStr,
                holder.binding.libCultureAdapterMyFavoritesCultureListTitle,
                item.activityName ?: ""
            )
            val timeStr = if ((item.activityStartTime?.length ?: 0) > 16 && (item.activityEndTime?.length ?: 0) > 16) {
                "${item.activityStartTime?.substring(0, 10)?.replace("-", ".")} ${item.activityStartTime?.substring(11, 16)} - ${item.activityEndTime?.substring(11, 16)}"
            } else {
                ""
            }

            holder.binding.libCultureAdapterMyFavoritesCultureListTime.text = timeStr
            holder.binding.libCultureAdapterMyFavoritesCultureListLocation.text = item.addressDetail
            holder.binding.libCultureAdapterMyFavoritesCultureListArea.apply {
                visibility = if (areaStr.length > 1) {
                    View.VISIBLE
                } else {
                    View.GONE
                }
                text = areaStr
            }
            holder.binding.libCultureAdapterMyFavoritesCultureListButton.setRepeatClickListener {
                ARouter.getInstance()
                    .build(Router.ActivityScope.cultureDetail)
                    .withString(CommonConstant.BundleKey.ACTIVITY_ID, item.activityId)
                    .navigation()
            }

            holder.itemView.setOnLongClickListener {
                onLongClickListener(item, position, true)
                mLastLongClickPosition = position
                true
            }

            holder.binding.libCultureAdapterMyFavoritesCultureListButton.setOnLongClickListener {
                onLongClickListener(item, position, true)

                true
            }

            holder.binding.libCultureAdapterMyFavoritesCultureListCancelCollect.libFrameworkCancelCollectConstraintLayout.setRepeatClickListener {
                onLongClickListener(item, position, false)
            }


            holder.binding.libCultureAdapterMyFavoritesCultureListCancelCollect.libFrameworkPersonalCollectionCancelCollectImageview.setRepeatClickListener {
                mClickBlock?.invoke(0, item, position)
            }

        }
    }

    fun pageChangeListener() {
        items.forEach {
            if (it.userDelete) {
                it.userDelete = false
            }
        }
        notifyDataSetChanged()
    }

    private fun onLongClickListener(entity: CultureActivityEntity, position: Int, isChecked: Boolean) {
        if (isUserMaster) {
            restoreLastLongClickState(position)
            entity.userDelete = isChecked
            mLastLongClickPosition = position
            notifyItemChanged(position)
        }
    }

    private fun restoreLastLongClickState(position: Int) {
        if (position != mLastLongClickPosition && items.size - 1 >= mLastLongClickPosition) {
            val item = items[mLastLongClickPosition]
            if (item.userDelete) {
                item.userDelete = false
                notifyItemChanged(mLastLongClickPosition)
            }
        }
    }

    override fun getItemCount(): Int {
        return items.filter { entity -> entity.isFavorites }.size
    }

    private inner class MyViewHolder(val binding: LibCultureAdapterMyFavoritesCultureListBinding) : RecyclerView.ViewHolder(binding.root)

    @SuppressLint("NotifyDataSetChanged")
    fun setData(data: MutableList<CultureActivityEntity>? = null) {
        items.clear()
        data?.let { items.addAll(it) }
        notifyDataSetChanged()
    }

    @SuppressLint("NotifyDataSetChanged")
    fun addData(data: MutableList<CultureActivityEntity>? = null) {
        data?.let { items.addAll(it) }
        notifyDataSetChanged()
    }

    /**
     * 设置点击时间回调
     */
    fun setClickBlock(clickBlock: ((Int, CultureActivityEntity, Int) -> Unit)? = null) {
        mClickBlock = clickBlock
    }

    /**
     * 首行缩进的SpannableString
     *
     * @param label 标签信息
     * @param labelView 标签View
     * @param description 描述信息
     */
    private fun getSpannableString(label: String, labelView: TextView, description: String): SpannableString {
        val spannableString = SpannableString(description)
        val marginSpanSize = (labelView.computeTextLen(label) + 35f.roundPx()).let {
            if (it > 60f.roundPx()) {
                it.toInt()
            } else {
                60f.roundPx()
            }
        } //文字宽度+ 背景padding4dp+间隔2dp
        val leadingMarginSpan: LeadingMarginSpan = LeadingMarginSpan.Standard(marginSpanSize, 0) //仅首行缩进
        spannableString.setSpan(leadingMarginSpan, 0, description.length, Spanned.SPAN_INCLUSIVE_EXCLUSIVE)
        return spannableString
    }

}