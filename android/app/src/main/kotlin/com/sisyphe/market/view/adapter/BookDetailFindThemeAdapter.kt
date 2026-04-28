package com.sisyphe.market.view.adapter

import android.annotation.SuppressLint
import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.alibaba.android.arouter.launcher.ARouter
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.view.BookStackView
import com.sisyphe.gaea.pojo.market.response.ListTopicBySpuResponse
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibMarketAdapterBookDetailFindThemeBinding
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.roundPx

class BookDetailFindThemeAdapter(
    private val mContext: Context
): RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private val items = mutableListOf<ListTopicBySpuResponse.TopicListEntity>()

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return MyViewHolder(LibMarketAdapterBookDetailFindThemeBinding.inflate(LayoutInflater.from(parent.context), parent, false))
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val item = items[position]
        if (holder is MyViewHolder) {
            if (position == 0) {
                holder.binding.root.setPadding(16f.roundPx(), 0, 0, 0)
            } else {
                holder.binding.root.setPadding(0, 0, 0, 0)
            }
            item.appImgUrl?.let {
                val imageList = arrayListOf<String?>()
                it.forEach { imgUrl ->
                    imageList.add(imgUrl)
                }
                holder.binding.libMarketAdapterBookDetailFindThemeBook.render(imageList)
            }
            holder.binding.libMarketAdapterBookDetailFindThemeCount.text = String.format("共%s本", item.amount)
            holder.binding.libMarketAdapterBookDetailFindThemeName.text = item.fullTagName
            holder.binding.root.setRepeatClickListener {
                ARouter.getInstance().build(Router.ActivityScope.ThemeSearchBookThemeListActivity)
                    .withString(CommonConstant.BundleKey.CATEGORY_CODE, item.tagCode)
                    .navigation()
            }
            holder.binding.libMarketAdapterBookDetailFindThemeBook.apply {
                setSpacing(12u)
                val imageList = arrayListOf<String?>()
                item.appImgUrl?.forEach { imgUrl ->
                    imageList.add(imgUrl)
                }
                render(imageList, BookStackView.BookStackType.BOTTOM_BASE_PERSPECTIVE)
            }
            when (position % 6) {
                0 -> holder.binding.libMarketAdapterBookDetailFindThemeView.setBackgroundColor(ContextCompat.getColor(mContext, R.color.lib_framework_ic_color_recommend0))
                1 -> holder.binding.libMarketAdapterBookDetailFindThemeView.setBackgroundColor(ContextCompat.getColor(mContext, R.color.lib_framework_ic_color_recommend1))
                2 -> holder.binding.libMarketAdapterBookDetailFindThemeView.setBackgroundColor(ContextCompat.getColor(mContext, R.color.lib_framework_ic_color_recommend2))
                3 -> holder.binding.libMarketAdapterBookDetailFindThemeView.setBackgroundColor(ContextCompat.getColor(mContext, R.color.lib_framework_ic_color_recommend3))
                4 -> holder.binding.libMarketAdapterBookDetailFindThemeView.setBackgroundColor(ContextCompat.getColor(mContext, R.color.lib_framework_ic_color_recommend4))
                5 -> holder.binding.libMarketAdapterBookDetailFindThemeView.setBackgroundColor(ContextCompat.getColor(mContext, R.color.lib_framework_ic_color_recommend5))
                else -> holder.binding.libMarketAdapterBookDetailFindThemeView.setBackgroundColor(ContextCompat.getColor(mContext, R.color.lib_framework_ic_color_recommend0))
            }
        }
    }

    override fun getItemCount(): Int {
        return items.size
    }

    inner class MyViewHolder(val binding: LibMarketAdapterBookDetailFindThemeBinding): RecyclerView.ViewHolder(binding.root)

    @SuppressLint("NotifyDataSetChanged")
    fun setData(data: MutableList<ListTopicBySpuResponse.TopicListEntity>) {
        items.apply {
            clear()
            addAll(data)
        }
        notifyDataSetChanged()
    }
}