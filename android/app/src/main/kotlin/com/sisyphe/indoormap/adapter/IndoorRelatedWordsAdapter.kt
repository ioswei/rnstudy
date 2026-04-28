package com.sisyphe.indoormap.adapter

import android.graphics.Color
import android.text.SpannableStringBuilder
import android.text.Spanned
import android.text.TextPaint
import android.text.style.StyleSpan
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.RecyclerView.ViewHolder
import androidx.room.util.newStringBuilder
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.gaea.pojo.response.AssociationalResponse
import com.sisyphe.mobile.databinding.LibIndoorAdapterRelatedWordsBinding
import javax.inject.Inject

/**
 * 门店地图页关联词列表
 */
class IndoorRelatedWordsAdapter @Inject constructor() : RecyclerView.Adapter<ViewHolder>() {

    private val arrayList = arrayListOf<AssociationalResponse.AssociationalDTO>()

    private var onClickListener: (AssociationalResponse.AssociationalDTO) -> Unit = {}

    fun setOnClickListener(onClick: (AssociationalResponse.AssociationalDTO) -> Unit) {
        this.onClickListener = onClick
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return Holder(LibIndoorAdapterRelatedWordsBinding.inflate(LayoutInflater.from(parent.context), parent, false))
    }

    override fun getItemCount(): Int {
        return arrayList.size
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        if (holder is Holder) {
            val bean = arrayList[position]

            val tokenizerStringBuffer = newStringBuilder()
            bean.associationalTag.forEach { tokenizerStringBuffer.append(it) }

            matchingRelatedTokenizer(bean.associationalWord, tokenizerStringBuffer.toString(), holder.binding.libIndoorAdapterRelatedWordsContent)

            holder.binding.root.setRepeatClickListener {
                onClickListener(bean)
            }
        }
    }

    private fun matchingRelatedTokenizer(keyWords: String, relatedTokenizer: String, textView: TextView) {
        val positionArray = position(relatedTokenizer, keyWords)
        if (-1 != positionArray[0]) {
            val ssb = SpannableStringBuilder(keyWords).apply {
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
            textView.text = ssb
        } else {
            textView.text = keyWords
        }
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

    inner class Holder(val binding: LibIndoorAdapterRelatedWordsBinding) : ViewHolder(binding.root)

    fun insert(arrayList: ArrayList<AssociationalResponse.AssociationalDTO>) {
        this.arrayList.apply {
            clear()
            addAll(arrayList)
        }

        notifyDataSetChanged()
//        notifyItemChanged(0, this.arrayList.size)
    }

    fun clear() {
        this.arrayList.clear()
        notifyDataSetChanged()
//        notifyItemChanged(0, this.arrayList.size)

//        notifyItemRangeInserted(0, this.arrayList.size)
//        this.arrayList.clear()
    }
}