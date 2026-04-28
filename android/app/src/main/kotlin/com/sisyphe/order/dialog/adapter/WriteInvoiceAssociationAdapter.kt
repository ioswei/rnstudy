package com.sisyphe.order.dialog.adapter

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
import com.sisyphe.gaea.entity.ListCompanyResponse
import com.sisyphe.mobile.databinding.LibOrderItemWriteInvoiceAssociationBinding

class WriteInvoiceAssociationAdapter: RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private val items = mutableListOf<ListCompanyResponse.CompanyBean>()
    private var associatedKeyWord = ""
    private var clickBlock: ((ListCompanyResponse.CompanyBean) -> Unit)? = null

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return MyViewHolder(LibOrderItemWriteInvoiceAssociationBinding.inflate(LayoutInflater.from(parent.context), parent, false))
    }

    override fun getItemCount(): Int {
        return items.size
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val item = items.getOrNull(position)
        if (holder is MyViewHolder) {
            val keyWord = item?.buyerName ?: ""
            val positionArray = position(associatedKeyWord, keyWord)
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
                holder.binding.libOrderItemWriteInvoiceAssociationCompany.text = ssb
            } else {
                holder.binding.libOrderItemWriteInvoiceAssociationCompany.text = keyWord
            }
            holder.binding.libOrderItemWriteInvoiceAssociationCode.text = item?.buyerTaxpayerId
            holder.itemView.setRepeatClickListener {
                item?.let { clickBlock?.invoke(it) }
            }
        }
    }

    private inner class MyViewHolder(val binding: LibOrderItemWriteInvoiceAssociationBinding): RecyclerView.ViewHolder(binding.root)

    @SuppressLint("NotifyDataSetChanged")
    fun setData(associatedKeyWord: String, data: MutableList<ListCompanyResponse.CompanyBean>) {
        this.associatedKeyWord = associatedKeyWord
        items.apply {
            clear()
            addAll(data)
        }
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

    /**
     * 设置点击回调
     */
    fun setClickBlock(clickBlock: ((ListCompanyResponse.CompanyBean) -> Unit)) {
        this.clickBlock = clickBlock
    }
}