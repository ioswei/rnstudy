package com.sisyphe.market.activity.adapter

import android.graphics.Color
import android.text.SpannableStringBuilder
import android.text.Spanned
import android.text.style.ForegroundColorSpan
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.sisyphe.gaea.pojo.topic.TopicListEntity
import com.sisyphe.mobile.R


/**
 * 主题找书联想词页面
 */
class ThemeSearchBookAnimAssociateAdapter(
    private val arrayList: MutableList<TopicListEntity> = mutableListOf(),
    private val block: (Boolean, TopicListEntity) -> Unit
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {
    private var keyWord: String = ""

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return Holder(LayoutInflater.from(parent.context).inflate(R.layout.lib_market_adapter_theme_search_book_associate_item, parent, false))
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val bean = arrayList[position]
        if (holder is Holder) {
            val positionArray = position(keyWord, bean.tagName)
            if (positionArray[0] != -1) {
                val ssb = SpannableStringBuilder(bean.tagName).apply {
                    setSpan(ForegroundColorSpan(Color.parseColor("#046626")), positionArray[0], positionArray[1], Spanned.SPAN_INCLUSIVE_INCLUSIVE)
                }
                holder.wordView.text = ssb
            } else {
                holder.wordView.text = bean.tagName
            }


            holder.wordView.setOnClickListener {
                block(true, bean)
            }

            holder.upToButton.setOnClickListener {
                block(false, bean)
            }
        }
    }

    override fun getItemCount(): Int {
        return arrayList.size
    }

    inner class Holder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val wordView: TextView = itemView.findViewById(R.id.lib_market_adapter_theme_search_book_associate_item_name)
        val upToButton: ImageView = itemView.findViewById(R.id.lib_market_adapter_theme_search_book_associate_item_up_to)
    }


    fun insertData(arrayList: MutableList<TopicListEntity>, keyWord: String) {
        this.arrayList.clear()
        this.arrayList.addAll(arrayList)
        this.keyWord = keyWord
        notifyDataSetChanged()
    }


    fun clearData() {
        this.arrayList.clear()
        notifyDataSetChanged()
    }


    /**
     * 定位匹配字符所在的位置
     *
     * @return associatedKeyWord 在 keyWord 中的位置
     */
    private fun position(keyWord: String, original: String): Array<Int> {
        val array = arrayOf(0, 0)
        array[0] = original.indexOf(keyWord)
        array[1] = array[0] + keyWord.length
        return array
    }
}