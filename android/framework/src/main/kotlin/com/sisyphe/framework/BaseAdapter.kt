package com.sisyphe.framework

import android.content.Context
import android.view.View
import androidx.recyclerview.widget.RecyclerView

/**
 * 基础迭代器
 */
abstract class BaseAdapter<T, VH : RecyclerView.ViewHolder?>(protected var mData: MutableList<T>?, var mContext: Context) : RecyclerView.Adapter<VH>() {

    var mViewClickListener: OnViewClickListener<T>? = null

    /**
     * 点击控件监听
     *
     * @param <T>
    </T> */
    interface OnViewClickListener<T> {
        fun onClick(position: Int, item: T, view: View?)
    }

}
