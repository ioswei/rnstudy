package com.sisyphe.order.dialog

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.sisyphe.gaea.entity.OrderDiscountInfoDTOEntity
import com.sisyphe.mobile.databinding.LibOrderAdapterFlexDiscountDetailViewBinding
import com.sisyphe.mobile.databinding.LibOrderFlexDiscountDetailViewBinding
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.MainScope
import java.util.*

class FlexDiscountDetailView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs), CoroutineScope by MainScope() {

    private val binding = LibOrderFlexDiscountDetailViewBinding.inflate(LayoutInflater.from(context), this)

    init {
        layoutParams = LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT)
    }

    fun setData(dataList: MutableList<OrderDiscountInfoDTOEntity>) {
        val arrayList = dataList.filter { 3 != it.discountType && 6 != it.discountType && 4 != it.discountType && 0.0 != it.discountAmount }
        with(binding.libOrderFlexDiscountDetailViewRecyclerView) {
            layoutManager = LinearLayoutManager(context)
            adapter = object : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

                override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
                    return Holder(LibOrderAdapterFlexDiscountDetailViewBinding.inflate(LayoutInflater.from(parent.context), parent, false))
                }

                override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
                    if (holder is Holder) {
                        val orderDiscountInfoDTOEntity = arrayList[position]
                        holder.binding.libOrderAdapterFlexDiscountDetailViewTitle.text = String.format(Locale.CHINA, "%s", orderDiscountInfoDTOEntity.discountDesc)
                        holder.binding.libOrderAdapterFlexDiscountDetailViewPrice.text = String.format(Locale.CHINA, "%.2f", orderDiscountInfoDTOEntity.discountAmount)
                    }
                }

                override fun getItemCount(): Int {
                    return arrayList.size
                }

                inner class Holder(val binding: LibOrderAdapterFlexDiscountDetailViewBinding) : RecyclerView.ViewHolder(binding.root)
            }
        }
    }

    override fun setVisibility(visibility: Int) {
//        when (visibility) {
//            View.VISIBLE -> {
//
//            }
//            View.GONE, View.INVISIBLE -> {
//
//            }
//        }

        super.setVisibility(visibility)
    }

}