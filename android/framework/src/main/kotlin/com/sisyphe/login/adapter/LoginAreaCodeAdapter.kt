package com.sisyphe.login.adapter

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.sisyphe.framework.databinding.LibLoginDialogAreaCodeItemBinding

class LoginAreaCodeAdapter(arrayList: List<AreaCode>) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private val mDatas: MutableList<AreaCode> = ArrayList()

    private var onItemClickListener: OnItemClickListener? = null

    init {
        mDatas.addAll(arrayList)
    }

    fun setOnItemClickListener(listener: OnItemClickListener?) {
        onItemClickListener = listener
    }

    override fun onCreateViewHolder(viewGroup: ViewGroup, i: Int): RecyclerView.ViewHolder {
        return Holder(LibLoginDialogAreaCodeItemBinding.inflate(LayoutInflater.from(viewGroup.context), viewGroup, false))
    }

    override fun onBindViewHolder(viewHolder: RecyclerView.ViewHolder, pos: Int) {
        if (viewHolder is Holder) {
            val areaCode = mDatas[pos]
            val desc = areaCode.desc
            val isSelect = areaCode.isSelect()
            viewHolder.binding.tvAreaCodeVal.text = desc
            if (isSelect) {
                viewHolder.binding.tvAreaCodeVal.setTextColor(Color.parseColor("#ff333333"))
            } else {
                viewHolder.binding.tvAreaCodeVal.setTextColor(Color.parseColor("#ff999999"))
            }
            if (onItemClickListener != null) {
                viewHolder.binding.root.setOnClickListener {
                    onItemClickListener!!.onItemClick(
                        viewHolder.itemView,
                        updateData(pos),
                        pos
                    )
                }
                viewHolder.itemView.setOnLongClickListener { v: View? ->
                    onItemClickListener!!.onItemLongClick(viewHolder.itemView, updateData(pos), pos)
                    false
                }
            }
        }
    }

    override fun getItemCount(): Int {
        return mDatas.size
    }

    fun addData(pos: Int) {
        notifyItemInserted(pos)
    }

    fun updateData(pos: Int): List<AreaCode> {
        for (i in mDatas.indices) {
            val areaCode = mDatas[i]
            if (i == pos) {
                areaCode.setSelect(true)
            } else {
                areaCode.setSelect(false)
            }
        }
        notifyDataSetChanged()
        return mDatas
    }

    interface OnItemClickListener {
        fun onItemClick(view: View?, datas: List<AreaCode>, position: Int)
        fun onItemLongClick(view: View?, datas: List<AreaCode>, position: Int)
    }

    class AreaCode {

        var desc: String? = null
        var areaVal: String? = null
        var select: Boolean = false

        @JvmName("getDesc1")
        fun getDesc(): String? {
            return desc
        }

        @JvmName("setDesc1")
        fun setDesc(desc: String?) {
            this.desc = desc
        }

        @JvmName("getAreaVal1")
        fun getAreaVal(): String? {
            return areaVal
        }

        @JvmName("setAreaVal1")
        fun setAreaVal(areaVal: String?) {
            this.areaVal = areaVal
        }

        fun isSelect(): Boolean {
            return select
        }

        @JvmName("setSelect1")
        fun setSelect(isSelect: Boolean) {
            select = isSelect
        }
    }

    inner class Holder(val binding: LibLoginDialogAreaCodeItemBinding) : RecyclerView.ViewHolder(binding.root)

}

