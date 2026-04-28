package com.sisyphe.search.adapter

import android.annotation.SuppressLint
import android.content.Context

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.alibaba.android.arouter.launcher.ARouter
import com.sisyphe.framework.R
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.databinding.LibSearchAdapterThemeViewBinding
import com.sisyphe.framework.view.BookStackView
import com.sisyphe.gaea.pojo.response.BestMatchResponse
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.troy.Trojan

class SearchThemeAdapter(
    private val mContext: Context,
    private var arrayList: MutableList<BestMatchResponse.TagBean>
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private val trojan by lazy { Trojan.getFactory(this::class.java) }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return Holder(LibSearchAdapterThemeViewBinding.inflate(LayoutInflater.from(parent.context), parent, false))
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        trojan.debug("onBindViewHolder: $position")
        if (holder is Holder) {
            if (arrayList.size > position) {
                val item = arrayList[position]
                holder.binding.libSearchAdapterTopicBookCount.text = String.format("共%s本", item.amount)
                holder.binding.libSearchAdapterTopicBookName.text = item.tagName
                holder.binding.root.setRepeatClickListener {
                    //  .withString(CommonConstant.BundleKey.TAG_CODE, item.tagCode)
                    //                            .withString(CommonConstant.BundleKey.CATEGORY_CODE, item.firstCategoryCode)
                    //                            .withString(CommonConstant.BundleKey.CATEGORY_NAME, item.tagName)
                    //                            .navigation()
                    ARouter.getInstance().build(Router.ActivityScope.ThemeSearchBookThemeListActivity)
                        .withString(CommonConstant.BundleKey.CATEGORY_CODE, item.tagCode)
                        .navigation()
                }
                holder.binding.libSearchAdapterTopicBook.apply {
                    val imageList = arrayListOf<String?>()
                    item.appImgUrl?.forEach { imgUrl ->
                        imageList.add(imgUrl)
                    }
                    setShowShadow(false)
                    setSpacing(2u)
                    setRoundCorner(2u)
                    render(
                        imageList,
                        BookStackView.BookStackType.BOTTOM_BASE_PERSPECTIVE,
                        BookStackView.BookStackSize.CUSTOM,
                        BookStackView.Size(43f, 61f)
                    )
                }
            }
            when (position % 6) {
                0 -> holder.binding.libSearchAdapterTopicBookView.setBackgroundColor(ContextCompat.getColor(mContext, R.color.lib_framework_ic_color_recommend0))
                1 -> holder.binding.libSearchAdapterTopicBookView.setBackgroundColor(ContextCompat.getColor(mContext, R.color.lib_framework_ic_color_recommend1))
                2 -> holder.binding.libSearchAdapterTopicBookView.setBackgroundColor(ContextCompat.getColor(mContext, R.color.lib_framework_ic_color_recommend2))
                3 -> holder.binding.libSearchAdapterTopicBookView.setBackgroundColor(ContextCompat.getColor(mContext, R.color.lib_framework_ic_color_recommend3))
                4 -> holder.binding.libSearchAdapterTopicBookView.setBackgroundColor(ContextCompat.getColor(mContext, R.color.lib_framework_ic_color_recommend4))
                5 -> holder.binding.libSearchAdapterTopicBookView.setBackgroundColor(ContextCompat.getColor(mContext, R.color.lib_framework_ic_color_recommend5))
                else -> holder.binding.libSearchAdapterTopicBookView.setBackgroundColor(ContextCompat.getColor(mContext, R.color.lib_framework_ic_color_recommend0))
            }
        }
    }

    override fun getItemCount(): Int {
        return arrayList.size
    }

    @SuppressLint("NotifyDataSetChanged")
    fun notifyData(beans: MutableList<BestMatchResponse.TagBean>) {
        arrayList = beans
        notifyDataSetChanged()
    }

    inner class Holder(val binding: LibSearchAdapterThemeViewBinding) : RecyclerView.ViewHolder(binding.root)
}