package com.sisyphe.framework.view.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.sisyphe.framework.R
import com.sisyphe.gaea.entity.MapBean

/**
 *Created by chm
 *on 2020/11/16
 */

class MapAdapter(val context: Context) : RecyclerView.Adapter<MapAdapter.ViewHolder>() {

    private var datas = mutableListOf<MapBean>()

    var listener: OnMapClickListener? = null

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return ViewHolder(LayoutInflater.from(context).inflate(R.layout.lib_im_adapter_map_list_item, parent, false))
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val bean = datas[position]
        holder.mapNameTv.text = bean.name
        holder.itemView.setOnClickListener {
            listener?.onClick(bean)
        }
    }

    fun loadData(list: MutableList<MapBean>) {
        datas = list
        notifyDataSetChanged()
    }


    override fun getItemCount(): Int {
        return datas.size
    }

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val mapNameTv: TextView = itemView.findViewById(R.id.lib_im_map_title)
    }

    interface OnMapClickListener {
        fun onClick(map: MapBean)
    }

}