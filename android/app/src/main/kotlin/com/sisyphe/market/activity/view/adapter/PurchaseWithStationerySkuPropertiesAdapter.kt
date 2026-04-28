package com.sisyphe.market.activity.view.adapter

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.sisyphe.gaea.entity.PropertyValuesLocalEntity
import com.sisyphe.gaea.entity.SkuPropertiesEntity
import com.sisyphe.mobile.R
import com.zhy.view.flowlayout.FlowLayout
import com.zhy.view.flowlayout.TagAdapter
import com.zhy.view.flowlayout.TagFlowLayout

class PurchaseWithStationerySkuPropertiesAdapter(
    private val arrayList: MutableList<SkuPropertiesEntity>,
    private val block: (MutableList<SkuPropertiesEntity>) -> Unit
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    init {
        /* 启动时如果只有一个sku组合则立马回调 */
        if (0 != arrayList.count { 0 != it.propertyValuesLocal?.count { value -> value.isSelect == true } }) {
            block.invoke(arrayList)
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return Holder(LayoutInflater.from(parent.context).inflate(R.layout.lib_market_adapter_purchase_with_stationery_sku_properties, parent, false))
    }

    override fun getItemCount(): Int = arrayList.size

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val skuProperties = arrayList[position]
        if (holder is Holder) {
            holder.propertiesName?.text = skuProperties.propertyName

            holder.propertiesRecyclerView?.apply {
                setMaxSelectCount(1)
                adapter = object : TagAdapter<PropertyValuesLocalEntity>(skuProperties.propertyValuesLocal) {
                    override fun getView(parent: FlowLayout?, position: Int, dataBean: PropertyValuesLocalEntity?): View {
                        val tv = LayoutInflater.from(parent?.context).inflate(R.layout.lib_market_adapter_sku_properties_values, parent, false)
                        if (dataBean != null) {
                            var skuStr = dataBean.value ?: ""
                            tv.findViewById<TextView?>(R.id.lib_market_adapter_sku_properties_values_name)?.apply {
                                text = skuStr.replace("(下架)", "").replace("(无组合)", "")
                                if (skuStr.contains("(下架)") || skuStr.contains("(无组合)")) {
                                    setTextColor(Color.parseColor("#B2B2B2"))
                                    setBackgroundResource(R.drawable.lib_market_sku_properties_value_off_shelf_shape)
                                } else {
                                    if (true == dataBean.isSelect) {
                                        setTextColor(Color.parseColor("#FFE91331"))
                                        setBackgroundResource(R.drawable.lib_market_sku_properties_value_selected_shape)
                                    } else {
                                        setTextColor(Color.parseColor("#7A7A7A"))
                                        setBackgroundResource(R.drawable.lib_market_sku_properties_value_unselected_shape)
                                    }
                                }
                            }
                        }
                        return tv
                    }
                }

                setOnTagClickListener { _, p, _ ->
                    block.invoke(arrayList)
                    true
                }

                setOnSelectListener {
                    if (null != it && it.isNotEmpty()) {
                        val p = (it as HashSet).toArray()[0] as Int
                        if (!skuProperties.propertyValuesLocal?.get(p)?.value?.contains("(下架)")!! && !skuProperties.propertyValuesLocal?.get(p)?.value?.contains(
                                "(无组合)"
                            )!!
                        ) {
                            var isSelector = skuProperties.propertyValuesLocal?.get(p)?.isSelect
                            skuProperties.propertyValuesLocal?.filter { entity -> entity.isSelect == true }?.forEach { entity -> entity.isSelect = false }
//                            skuProperties.propertyValuesLocal?.get(p)?.isSelect = true
                            if (isSelector == null) {
                                skuProperties.propertyValuesLocal?.get(p)?.isSelect = true
                            } else {
                                skuProperties.propertyValuesLocal?.get(p)?.isSelect = !isSelector
                            }
                            holder.propertiesRecyclerView.adapter.notifyDataChanged()
                        }
                    }
                }
            }
        }
    }

    inner class Holder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val propertiesName = itemView.findViewById<TextView?>(R.id.lib_market_adapter_purchase_with_stationery_sku_properties_name)
        val propertiesRecyclerView = itemView.findViewById<TagFlowLayout?>(R.id.lib_market_adapter_purchase_with_stationery_sku_properties_values)
    }
}