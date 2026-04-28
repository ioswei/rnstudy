package com.sisyphe.market.activity.adapter

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Color
import android.graphics.Rect
import android.graphics.Typeface
import android.text.SpannableString
import android.text.SpannableStringBuilder
import android.text.Spanned
import android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
import android.text.style.ForegroundColorSpan
import android.text.style.StyleSpan
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.alibaba.android.arouter.launcher.ARouter
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.view.BookStackView
import com.sisyphe.gaea.pojo.topic.SearchBookSearchType
import com.sisyphe.gaea.pojo.topic.TopicListEntity
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibMarketAdapterThemeSearchBookSearchNoDataItemBinding
import com.sisyphe.mobile.databinding.LibMarketAdapterThemeSearchResultListBinding
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.roundPx
import dagger.hilt.android.qualifiers.ActivityContext
import javax.inject.Inject

/**
 * 主题列表页数据适配器
 */
class ThemeSearchBookSearchResultListAdapter @Inject constructor(@ActivityContext private val mContext: Context) :
    RecyclerView.Adapter<RecyclerView.ViewHolder>() {
    private val arrayList = mutableListOf<TopicListEntity>()

    //搜索的关键词
    private var mKeyWord: String = ""

    companion object {
        const val ITEM_NORMAL = 0
        const val ITEM_NO_DATA = 1
    }

    override fun getItemViewType(position: Int): Int {
        return when (arrayList[position].itemType) {
            SearchBookSearchType.ITEM_NORMAL -> {
                ITEM_NORMAL
            }

            SearchBookSearchType.ITEM_NO_DATA -> {
                ITEM_NO_DATA
            }

        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {

        return when (viewType) {
            ITEM_NORMAL -> NormalHolder(
                LibMarketAdapterThemeSearchResultListBinding.inflate(
                    LayoutInflater.from(parent.context),
                    parent,
                    false
                )
            )

            ITEM_NO_DATA -> NoDataHolder(
                LibMarketAdapterThemeSearchBookSearchNoDataItemBinding.inflate(
                    LayoutInflater.from(parent.context),
                    parent,
                    false
                )
            )

            else -> NormalHolder(LibMarketAdapterThemeSearchResultListBinding.inflate(LayoutInflater.from(parent.context), parent, false))
        }
    }


    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        if (holder is NormalHolder) {

            if (arrayList.size > position) {
                val item = arrayList[position]
                holder.binding.libMarketAdapterSearchHistoryListSubTitle.text = item.categoryPath
                holder.binding.libMarketAdapterSearchHistoryListBookCount.text = String.format("共%s本", item.amount)

                //路径标题
                val positionArrayCategory = getTextPosition(mKeyWord, item.categoryPath)
                if (positionArrayCategory[0] != -1) {
                    val ssb = SpannableStringBuilder(item.categoryPath).apply {
                        setSpan(
                            ForegroundColorSpan(Color.parseColor("#c50000")),
                            positionArrayCategory[0],
                            positionArrayCategory[1],
                            Spanned.SPAN_INCLUSIVE_INCLUSIVE
                        )
                    }
                    holder.binding.libMarketAdapterSearchHistoryListSubTitle.text = ssb
                } else {
                    holder.binding.libMarketAdapterSearchHistoryListSubTitle.text = item.categoryPath
                }

                //标题
                val positionArray = getTextPosition(mKeyWord, item.tagName)
                if (positionArray[0] != -1) {
                    val ssb = SpannableStringBuilder(item.tagName).apply {
                        setSpan(
                            ForegroundColorSpan(Color.parseColor("#c50000")),
                            positionArray[0],
                            positionArray[1],
                            Spanned.SPAN_INCLUSIVE_INCLUSIVE
                        )
                    }
                    holder.binding.libMarketAdapterSearchHistoryListTitle.text = ssb
                } else {
                    holder.binding.libMarketAdapterSearchHistoryListTitle.text = item.tagName
                }


                holder.binding.libMarketAdapterSearchHistoryListBackgroundView.setRepeatClickListener {

                    ARouter.getInstance().build(Router.ActivityScope.ThemeSearchBookThemeListActivity)
                        .withString(CommonConstant.BundleKey.CATEGORY_CODE, item.tagCode)
                        .navigation()

                }
                holder.binding.libMarketAdapterSearchHistoryListBookImage.apply {
                    val imageList = arrayListOf<String?>()
                    item.appImgUrl?.forEach {
                        imageList.add(it)
                    }

                    var width = 62f
                    var height = 94f

                    if (item.tagName.length > 11) {
                        width = 52f
                        height = 80f
                    }

                    render(
                        imageList, BookStackView.BookStackType.BOTTOM_BASE_PERSPECTIVE,
                        bookStackSize = BookStackView.BookStackSize.CUSTOM,
                        size = BookStackView.Size(width, height)
                    )
                    setSpacing(12u)
                }
            }
            when (position % 6) {
                0 -> holder.binding.libMarketAdapterSearchHistoryListBackgroundView.setBackgroundColor(
                    ContextCompat.getColor(
                        mContext,
                        R.color.lib_framework_ic_color_recommend0
                    )
                )

                1 -> holder.binding.libMarketAdapterSearchHistoryListBackgroundView.setBackgroundColor(
                    ContextCompat.getColor(
                        mContext,
                        R.color.lib_framework_ic_color_recommend1
                    )
                )

                2 -> holder.binding.libMarketAdapterSearchHistoryListBackgroundView.setBackgroundColor(
                    ContextCompat.getColor(
                        mContext,
                        R.color.lib_framework_ic_color_recommend2
                    )
                )

                3 -> holder.binding.libMarketAdapterSearchHistoryListBackgroundView.setBackgroundColor(
                    ContextCompat.getColor(
                        mContext,
                        R.color.lib_framework_ic_color_recommend3
                    )
                )

                4 -> holder.binding.libMarketAdapterSearchHistoryListBackgroundView.setBackgroundColor(
                    ContextCompat.getColor(
                        mContext,
                        R.color.lib_framework_ic_color_recommend4
                    )
                )

                5 -> holder.binding.libMarketAdapterSearchHistoryListBackgroundView.setBackgroundColor(
                    ContextCompat.getColor(
                        mContext,
                        R.color.lib_framework_ic_color_recommend5
                    )
                )

                else -> holder.binding.libMarketAdapterSearchHistoryListBackgroundView.setBackgroundColor(
                    ContextCompat.getColor(
                        mContext,
                        R.color.lib_framework_ic_color_recommend0
                    )
                )
            }
        } else if (holder is NoDataHolder) {
            val text = String.format("没有找到与 %s 相关的话题", mKeyWord)
            val spannableString = SpannableString(text)
            // BOLD加粗，ITALIC斜体，BOLD_ITALIC加粗+斜体，NORMAL普通
            val styleSpan = StyleSpan(Typeface.BOLD)
            val textLength = mKeyWord.length
            spannableString.setSpan(styleSpan, 6, 6 + textLength, SPAN_EXCLUSIVE_EXCLUSIVE)
            holder.binding.libMarketAdapterThemeSearchBookSearchNoDataItemTitle.text = spannableString
        }
    }


    override fun onAttachedToRecyclerView(recyclerView: RecyclerView) {
        super.onAttachedToRecyclerView(recyclerView)
        val layoutManager = recyclerView.layoutManager
        if (layoutManager is GridLayoutManager) {
            layoutManager.spanSizeLookup = object : GridLayoutManager.SpanSizeLookup() {
                override fun getSpanSize(position: Int): Int {
                    return try {
                        when (arrayList[position].itemType) {
                            SearchBookSearchType.ITEM_NORMAL -> {
                                1
                            }

                            SearchBookSearchType.ITEM_NO_DATA -> {
                                2
                            }
                        }
                    } catch (e: Exception) {
                        1
                    }
                }
            }
        }


        // 动态设置spanSizeLookup后，页面会错乱，所以要动态的实现addItemDecoration 方法，确定位置
        recyclerView.addItemDecoration(object : RecyclerView.ItemDecoration() {
            override fun getItemOffsets(outRect: Rect, view: View, parent: RecyclerView, state: RecyclerView.State) {
                super.getItemOffsets(outRect, view, parent, state)
                val position = parent.getChildAdapterPosition(view)
                this@ThemeSearchBookSearchResultListAdapter.getItemViewType(position)
                if (arrayList[position].itemType != SearchBookSearchType.ITEM_NORMAL) {
                    if (0 != position) {
                        outRect.top = 22.roundPx()
                        outRect.left = 5.roundPx()
                        outRect.right = 5.roundPx()
                    }
                    return
                }
                outRect.top = 18.roundPx()
                outRect.left = 5.roundPx()
                outRect.right = 5.roundPx()
            }
        })
    }


    override fun getItemCount(): Int {
        return arrayList.size
    }


    /**
     * 定位匹配字符所在的位置
     */
    private fun getTextPosition(keyWord: String, original: String): Array<Int> {
        val array = arrayOf(0, 0)
        array[0] = original.indexOf(keyWord)
        array[1] = array[0] + keyWord.length
        return array
    }


    @SuppressLint("NotifyDataSetChanged")
    fun insertData(arrayList: MutableList<TopicListEntity>, keyWord: String) {
        this.arrayList.clear()
        this.arrayList.addAll(arrayList)
        this.mKeyWord = keyWord
        notifyDataSetChanged()
    }

    @SuppressLint("NotifyDataSetChanged")
    fun addData(arrayList: MutableList<TopicListEntity>, keyWord: String) {
        this.mKeyWord = keyWord
        this.arrayList.addAll(arrayList)
        notifyDataSetChanged()
    }

    /**
     * 没有数据的时候显示推荐的数据进入
     */
    @SuppressLint("NotifyDataSetChanged")
    fun addNoData(arrayList: MutableList<TopicListEntity>, keyWord: String) {
        this.mKeyWord = keyWord
        this.arrayList.clear()
        this.arrayList.add(TopicListEntity(itemType = SearchBookSearchType.ITEM_NO_DATA))
        this.arrayList.addAll(arrayList)
        notifyDataSetChanged()
    }


    private inner class NormalHolder(val binding: LibMarketAdapterThemeSearchResultListBinding) : RecyclerView.ViewHolder(binding.root)

    private inner class NoDataHolder(val binding: LibMarketAdapterThemeSearchBookSearchNoDataItemBinding) : RecyclerView.ViewHolder(binding.root)


}