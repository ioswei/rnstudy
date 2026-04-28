package com.sisyphe.mirror.adapter

import android.annotation.SuppressLint
import android.graphics.Color
import android.text.SpannableStringBuilder
import android.text.Spanned
import android.text.TextPaint
import android.text.style.StyleSpan
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.gaea.pojo.response.AssociationalResponse
import com.sisyphe.mobile.databinding.LibMirrorAdapterStoreSelectBookHistoryBinding
import com.sisyphe.mobile.databinding.LibMirrorAdapterStoreSelectBookWorksBinding
import com.sisyphe.search.storage.SearchStoreBookHistoryEntity

class StoreSelectBookSearchAdapter : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private var items = mutableListOf<Any>()
    private var historyItems = mutableListOf<SearchStoreBookHistoryEntity>()
    private var wordsItems = mutableListOf<AssociationalResponse.AssociationalDTO>()

    private var searchStr: String = ""

    private var clickBlock: ((ClickType, Any) -> Unit)? = null

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return when (viewType) {
            0 -> {
                HistoryViewHolder(LibMirrorAdapterStoreSelectBookHistoryBinding.inflate(LayoutInflater.from(parent.context), parent, false))
            }

            else -> {
                WorksViewHolder(LibMirrorAdapterStoreSelectBookWorksBinding.inflate(LayoutInflater.from(parent.context), parent, false))
            }
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        when (holder) {
            is HistoryViewHolder -> {
                val item: SearchStoreBookHistoryEntity = items[position] as SearchStoreBookHistoryEntity
                holder.binding.libMirrorAdapterStoreSelectBookHistoryContent.text = item.keyword
                holder.binding.root.setRepeatClickListener {
                    clickBlock?.invoke(ClickType.CLICK_HISTORY, item)
                }
            }

            is WorksViewHolder -> {
                val item: AssociationalResponse.AssociationalDTO = items[position] as AssociationalResponse.AssociationalDTO
                val keyWord = item.associationalWord
                val positionArray = position(searchStr, keyWord)
                if (-1 != positionArray[0]) {
                    val ssb = SpannableStringBuilder(keyWord).apply {
                        val span = object : StyleSpan(android.graphics.Typeface.BOLD) {
                            override fun updateDrawState(ds: TextPaint) {
                                super.updateDrawState(ds)
                                ds.color = Color.parseColor("#046626")
                                ds.isUnderlineText = false
                                ds.clearShadowLayer()
                            }
                        }
                        setSpan(span, positionArray[0], positionArray[1], Spanned.SPAN_INCLUSIVE_INCLUSIVE)
                    }
                    holder.binding.libMirrorAdapterStoreSelectBookWorksContent.text = ssb
                } else {
                    holder.binding.libMirrorAdapterStoreSelectBookWorksContent.text = keyWord
                }
                holder.binding.root.setRepeatClickListener {
                    clickBlock?.invoke(ClickType.CLICK_WORDS, item)
                }
            }
        }
    }

    override fun getItemCount(): Int {
        items.apply {
            clear()
            addAll(historyItems)
            addAll(wordsItems)
        }
        return items.size
    }

    override fun getItemViewType(position: Int): Int {
        return when (items[position]) {
            is SearchStoreBookHistoryEntity -> 0
            else -> 1
        }
    }

    inner class HistoryViewHolder(val binding: LibMirrorAdapterStoreSelectBookHistoryBinding) : RecyclerView.ViewHolder(binding.root)

    inner class WorksViewHolder(val binding: LibMirrorAdapterStoreSelectBookWorksBinding) : RecyclerView.ViewHolder(binding.root)

    @SuppressLint("NotifyDataSetChanged")
    fun setHistoryData(data: MutableList<SearchStoreBookHistoryEntity>? = mutableListOf()) {
        wordsItems.clear()
        historyItems.apply {
            clear()
            data?.let { addAll(it) }
        }
        notifyDataSetChanged()
    }

    @SuppressLint("NotifyDataSetChanged")
    fun setWordsData(data: MutableList<AssociationalResponse.AssociationalDTO>?, searchStr: String) {
        this.searchStr = searchStr
        historyItems.clear()
        wordsItems.apply {
            clear()
            data?.let { addAll(it) }
        }
        notifyDataSetChanged()
    }

    fun setClickBlock(clickBlock: ((ClickType, Any) -> Unit)) {
        this.clickBlock = clickBlock
    }

    /**
     * 定位匹配字符所在的位置
     *
     * @return associatedKeyWord 在 keyWord 中的位置
     */
    private fun position(associatedKeyWord: String, keyWord: String): Array<Int> {
        val array = arrayOf(0, 0)
        array[0] = keyWord.indexOf(associatedKeyWord)
        array[1] = array[0] + associatedKeyWord.length
        return array
    }

    enum class ClickType(type: Int, value: String) {
        CLICK_HISTORY(0, "历史记录"),
        CLICK_WORDS(1, "推荐词"),
    }
}