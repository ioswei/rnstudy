package com.sisyphe.framework.view.adapter

import androidx.recyclerview.widget.RecyclerView

abstract class CategoryScreenAdapter<T>(block: ((position: Int, entity: T, isSelected: Boolean) -> Unit)? = null) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    abstract fun setData(items: MutableList<T>)

    abstract fun setSelectEntity(item: T)
}