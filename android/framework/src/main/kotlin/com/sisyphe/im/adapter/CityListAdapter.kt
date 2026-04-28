package com.sisyphe.im.adapter

import android.content.Context
import android.text.TextUtils
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.recyclerview.widget.RecyclerView
import com.sisyphe.framework.R
import com.sisyphe.framework.utils.PinYinUtils
import com.sisyphe.gaea.pojo.response.CityListResponse
import dagger.hilt.android.qualifiers.ActivityContext
import javax.inject.Inject

/**
 *Created by chm
 *on 2020/11/16
 */
class CityListAdapter @Inject constructor(@ActivityContext val context: Context) : RecyclerView.Adapter<CityListAdapter.ViewHolder>() {

    private var datas = mutableListOf<CityListResponse.CityBean>()

    var listener: OnCityItemClickListener? = null

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return ViewHolder(LayoutInflater.from(context).inflate(R.layout.lib_im_adapter_city_list_item, parent, false))
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        var initial = ""
        var preInitial = ""
        if (!TextUtils.isEmpty(datas[position].cityAddressName)) {
            initial = PinYinUtils.tinyPinyin(datas[position].cityAddressName).substring(0, 1)
        }
        if (position == 0) {
            holder.indicatorView.visibility = View.VISIBLE
        } else {
            if (!TextUtils.isEmpty(datas[position - 1].cityAddressName)) {
                preInitial = PinYinUtils.tinyPinyin(datas[position - 1].cityAddressName).substring(0, 1)
            }
            if (initial == preInitial) {
                holder.indicatorView.visibility = View.GONE
                holder.cityLine.visibility = View.VISIBLE
            } else {
                holder.indicatorView.visibility = View.VISIBLE
                holder.cityLine.visibility = View.GONE
            }

        }

        holder.cityNameTv.text = datas[position].cityAddressName.replace("#", "")
        holder.initialTv.text = initial
        holder.itemView.setOnClickListener {
            listener?.onClick(datas[position])
        }
    }

    fun loadData(list: MutableList<CityListResponse.CityBean>) {
        datas = list
        notifyDataSetChanged()
    }

    override fun getItemCount(): Int {
        return datas.size
    }

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val indicatorView: ConstraintLayout = itemView.findViewById(R.id.lib_im_adapter_city_list_item_indicator_view)
        val initialTv: TextView = itemView.findViewById(R.id.lib_im_city_initial_tv)
        val cityNameTv: TextView = itemView.findViewById(R.id.lib_im_city_name_tv)
        val cityLine: View = itemView.findViewById(R.id.lib_im_city_line)
    }

    interface OnCityItemClickListener {
        fun onClick(cityBean: CityListResponse.CityBean)
    }

}