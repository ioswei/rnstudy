package com.sisyphe.mirror.adapter

import android.text.TextUtils
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.utils.PinYinUtils
import com.sisyphe.gaea.pojo.response.CityListResponse
import com.sisyphe.mobile.databinding.LibMirrorAdapterSelectCityBinding
import javax.inject.Inject

class SelectCityAdapter @Inject constructor() : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private val items = mutableListOf<CityListResponse.CityBean>()

    private var clickBlock: (CityListResponse.CityBean) -> Unit = {}

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return MyViewHolder(LibMirrorAdapterSelectCityBinding.inflate(LayoutInflater.from(parent.context), parent, false))
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val item = items[position]
        if (holder is MyViewHolder) {
            var initial = ""
            var preInitial = ""
            if (!TextUtils.isEmpty(item.cityAddressName)) {
                initial = PinYinUtils.tinyPinyin(item.cityAddressName).substring(0, 1)
            }
            if (position == 0) {
                holder.binding.libMirrorAdapterSelectCityIndicatorView.visibility = View.VISIBLE
            } else {
                if (!TextUtils.isEmpty(items[position - 1].cityAddressName)) {
                    preInitial = PinYinUtils.tinyPinyin(items[position - 1].cityAddressName).substring(0, 1)
                }
                if (initial == preInitial) {
                    holder.binding.libMirrorAdapterSelectCityIndicatorView.visibility = View.GONE
                    holder.binding.libMirrorAdapterSelectCityLine.visibility = View.VISIBLE
                } else {
                    holder.binding.libMirrorAdapterSelectCityIndicatorView.visibility = View.VISIBLE
                    holder.binding.libMirrorAdapterSelectCityLine.visibility = View.GONE
                }

            }

            holder.binding.libMirrorAdapterSelectCityNameTv.text = item.cityAddressName.replace("#", "")
            holder.binding.libMirrorAdapterSelectCityInitialTv.text = initial
            holder.binding.root.setRepeatClickListener {
                clickBlock.invoke(item)
            }
        }
    }

    override fun getItemCount(): Int {
        return items.size
    }

    inner class MyViewHolder(val binding: LibMirrorAdapterSelectCityBinding) : RecyclerView.ViewHolder(binding.root)

    fun setData(data: MutableList<CityListResponse.CityBean>) {
        items.apply {
            clear()
            addAll(data)
        }
    }

    fun setClickBlock(clickBlock: ((CityListResponse.CityBean) -> Unit)) {
        this.clickBlock = clickBlock
    }

    fun getPositionItem(position: Int): CityListResponse.CityBean {
        return items[position]
    }
}