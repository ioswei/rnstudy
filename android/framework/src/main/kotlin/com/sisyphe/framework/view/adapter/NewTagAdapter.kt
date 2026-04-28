package com.sisyphe.framework.view.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import com.sisyphe.framework.R
import com.sisyphe.framework.view.NewTagFlowLayout

class NewTagAdapter(val context: Context, var arrayList: ArrayList<String> = arrayListOf(), var layout: ViewGroup? = null, var isWhiteBackGround: Boolean = false) {

    private var mOnDataChangedListener: OnDataChangedListener? = null

    @Deprecated("")
    private val mCheckedPosList = HashSet<Int>()

    interface OnDataChangedListener {
        fun onChanged()
    }

    fun setOnDataChangedListener(listener: OnDataChangedListener?) {
        mOnDataChangedListener = listener
    }

    @Deprecated("")
    fun setSelectedList(vararg poses: Int) {
        val set: MutableSet<Int> = HashSet()
        for (pos in poses) {
            set.add(pos)
        }
        setSelectedList(set)
    }

    @Deprecated("")
    fun setSelectedList(set: Set<Int>?) {
        mCheckedPosList.clear()
        if (set != null) {
            mCheckedPosList.addAll(set)
        }
        notifyDataChanged()
    }

    @Deprecated("")
    fun getPreCheckedList(): MutableSet<Int> {
        return mCheckedPosList
    }


    fun getCount(): Int {
        return if (arrayList.size < 1) {
            0
        } else {
            arrayList.size + 1
        }

    }

    fun notifyDataChanged() {
        if (mOnDataChangedListener != null) mOnDataChangedListener?.onChanged()
    }

    fun getItem(position: Int): String {
        return if (position == arrayList.size) {
            ""
        } else {
            arrayList[position]
        }
    }

    fun getView(parent: NewTagFlowLayout, position: Int, t: String?): View {
        val tv = if (position == arrayList.size) {
            LayoutInflater.from(context).inflate(R.layout.lib_framework_include_flow_state_pic_view, parent, false) as ImageView
        } else {
            if (isWhiteBackGround) {
                LayoutInflater.from(context).inflate(R.layout.lib_framework_include_flow_state_new_text_view, parent, false) as TextView
            } else {
                LayoutInflater.from(context).inflate(R.layout.lib_framework_include_flow_state_text_view, parent, false) as TextView
            }
        }
        if (tv is TextView) {
            tv.text = t
        }
        return tv
    }

    fun onSelected(position: Int, view: View?) {
    }

    fun unSelected(position: Int, view: View?) {
    }

    fun setSelected(position: Int, t: String?): Boolean {
        return false
    }
}



