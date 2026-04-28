package com.sisyphe.search.adapter

import android.graphics.Color
import android.text.SpannableStringBuilder
import android.text.Spanned
import android.text.TextPaint
import android.text.style.StyleSpan
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.sisyphe.framework.R
import com.sisyphe.gaea.pojo.response.AssociationalResponse

class AssociatedWordAdapter(
    private val isChildren: Boolean = false,
    private val arrayList: MutableList<AssociationalResponse.AssociationalDTO> = mutableListOf(),
    private val block: (String, Boolean, Int, AssociationalResponse.AssociationalDTO) -> Unit,
    private val blockView: (srcKeyWord: String, Int, AssociationalResponse.AssociationalDTO) -> Unit
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private var associatedKeyWord: String = ""

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return Holder(LayoutInflater.from(parent.context).inflate(R.layout.lib_search_adapter_associated_word, parent, false))
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val bean = arrayList[position]
        if (holder is Holder) {
            holder.lineView.visibility = if (position == 0) View.GONE else View.VISIBLE

            val keyWord = bean.associationalWord
            val positionArray = position(associatedKeyWord, keyWord)
            if (-1 != positionArray[0]) {
                val ssb = SpannableStringBuilder(keyWord).apply {
                    val span = object : StyleSpan(android.graphics.Typeface.BOLD) {
                        override fun updateDrawState(ds: TextPaint) {
                            super.updateDrawState(ds)
                            ds.color = if (isChildren) Color.parseColor("#9A5913") else Color.parseColor("#046626")
                            ds.isUnderlineText = false
                            ds.clearShadowLayer()
                        }
                    }
                    setSpan(span, positionArray[0], positionArray[1], Spanned.SPAN_INCLUSIVE_INCLUSIVE)
                }
                holder.wordView.text = ssb
            } else {
                holder.wordView.text = keyWord
            }

            holder.wordView.setOnClickListener {
                block(associatedKeyWord, true, position, bean)
            }

            holder.upToButton.setOnClickListener {
                block(associatedKeyWord, false, position, bean)
            }
            blockView.invoke(associatedKeyWord, position, bean)
        }
    }

    override fun getItemCount(): Int {
        return arrayList.size
    }

    inner class Holder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val lineView: View = itemView.findViewById(R.id.line_view)
        val wordView: TextView = itemView.findViewById(R.id.lib_search_adapter_associated_word_name)
        val upToButton: ImageView = itemView.findViewById(R.id.lib_search_adapter_associated_word_up_to)
    }

    fun insertData(arrayList: MutableList<AssociationalResponse.AssociationalDTO>) {
        this.arrayList.clear()
        this.arrayList.addAll(arrayList)
        notifyDataSetChanged()
    }

    fun clearData() {
        this.arrayList.clear()
        notifyDataSetChanged()
    }

    fun setKeyWord(keyWord: String) {
        this.associatedKeyWord = keyWord
        notifyDataSetChanged()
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
}