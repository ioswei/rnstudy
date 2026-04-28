package com.sisyphe.market.view.adapter

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.sisyphe.gaea.entity.PropertyValuesLocalEntity
import com.sisyphe.gaea.entity.SkuEntity
import com.sisyphe.gaea.entity.SkuPropertiesEntity
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibMarketAdapterPurchaseWithStationerySpecificationsBinding
import com.sisyphe.mobile.databinding.LibMarketAdapterSkuPropertiesValuesBinding
import com.zhy.view.flowlayout.FlowLayout
import com.zhy.view.flowlayout.TagAdapter
import kotlinx.coroutines.*
import java.util.concurrent.CopyOnWriteArrayList
import javax.inject.Inject

/**
 * 规格列表展示
 */
class PurchaseWithStationerySpecificationsAdapter @Inject constructor() : RecyclerView.Adapter<RecyclerView.ViewHolder>(), CoroutineScope by MainScope() {

    private var onItemClick: (Int?, Int?, CopyOnWriteArrayList<SkuPropertiesEntity>, CopyOnWriteArrayList<SkuEntity>) -> Unit = { _, _, _, _ -> }

    fun setOnItemClickListener(onItemClick: (Int?, Int?, CopyOnWriteArrayList<SkuPropertiesEntity>, CopyOnWriteArrayList<SkuEntity>) -> Unit) {
        this.onItemClick = onItemClick
    }

    private val arrayList = CopyOnWriteArrayList<SkuPropertiesEntity>()

    /**
     * 商品sku集合
     */
    private var allSkus = CopyOnWriteArrayList<SkuEntity>()

    /**
     * 选中商品sku集合
     */
    private var selSkus = CopyOnWriteArrayList<SkuEntity>()

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return MyViewHolder(LibMarketAdapterPurchaseWithStationerySpecificationsBinding.inflate(LayoutInflater.from(parent.context), parent, false))
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val item = arrayList[position]
        if (holder is MyViewHolder) {
            holder.binding.libMarketAdapterPurchaseWithStationerySpecificationsName.text = item.propertyName
            holder.binding.libMarketAdapterPurchaseWithStationerySpecificationsValues.apply {
                setMaxSelectCount(1)
                adapter = object : TagAdapter<PropertyValuesLocalEntity>(item.propertyEntities) {
                    override fun getView(parent: FlowLayout?, position: Int, dataBean: PropertyValuesLocalEntity?): View {
                        val valuesBinding = LibMarketAdapterSkuPropertiesValuesBinding.inflate(LayoutInflater.from(parent?.context), parent, false)
                        if (dataBean != null) {
                            valuesBinding.libMarketAdapterSkuPropertiesValuesName.apply {
                                text = dataBean.value
                                // 下架或者无组合
                                if (dataBean.isPublish || dataBean.isProperty) {
                                    setTextColor(Color.parseColor("#CCCCCC"))
                                    setBackgroundResource(R.drawable.lib_market_sku_properties_value_off_shelf_shape)
                                } else {
                                    when {
                                        true == dataBean.isSelect -> {
                                            setTextColor(Color.parseColor("#046626"))
                                            setBackgroundResource(R.drawable.lib_market_sku_properties_value_selected_shape)
                                        }

                                        dataBean.isSoldOut -> {
                                            setTextColor(Color.parseColor("#CCCCCC"))
                                            setBackgroundResource(R.drawable.lib_market_sku_properties_value_off_shelf_shape)
                                        }

                                        else -> {
                                            setTextColor(Color.parseColor("#7A7A7A"))
                                            setBackgroundResource(R.drawable.lib_market_sku_properties_value_unselected_shape)
                                        }
                                    }
                                }
                            }
                            valuesBinding.libMarketAdapterSkuPropertiesValuesState.apply {
                                setBackgroundResource(R.drawable.lib_market_selector_shape_green_gray)
                                val propertyName = when {
                                    dataBean.isPublish -> {
                                        visibility = View.INVISIBLE
                                        "下架"
                                    }

                                    dataBean.isSale == 0 -> {
                                        setBackgroundResource(R.drawable.lib_market_shape_yellow_radius_2)
                                        visibility = View.VISIBLE
                                        "即将开售"
                                    }

                                    dataBean.isSoldOut -> {
                                        visibility = View.VISIBLE
                                        "缺货"
                                    }

                                    dataBean.isProperty -> {
                                        visibility = View.VISIBLE
                                        "无组合"
                                    }

                                    else -> {
                                        visibility = View.GONE
                                        ""
                                    }
                                }
                                text = propertyName
                                // 下架或者无组合
                                isSelected = if (dataBean.isPublish || dataBean.isProperty) {
                                    false
                                } else {
                                    dataBean.isSelect ?: false
                                }
                            }
                        }
                        return valuesBinding.root
                    }
                }

                setOnTagClickListener { _, childPosition, _ ->
                    // 如果该规格是正常状态，并且被选中，那么该规格所在的组也被选中，否则相反（规格组是否被选中，用于做sku筛选）
                    if (item.propertyEntities?.get(childPosition)?.isChoice == true) {
                        item.propertyEntities?.let {
                            item.isSelected = false
                            for (i in 0 until it.size) {
                                if (i == childPosition) {
                                    it[i].isSelect = !(it[i].isSelect ?: false)
                                } else {
                                    it[i].isSelect = false
                                }
                                if (it[i].isSelect == true) {
                                    item.isSelected = true
                                }
                            }
                            launch(Dispatchers.IO) {
                                refreshData()
                                withContext(Dispatchers.Main) {
                                    onItemClick.invoke(position, childPosition, arrayList, selSkus)
                                    notifyDataSetChanged()
                                }
                            }
                        }
                    }
                    true
                }
            }
        }
    }

    override fun getItemCount(): Int {
        return arrayList.size
    }

    inner class MyViewHolder(val binding: LibMarketAdapterPurchaseWithStationerySpecificationsBinding) : RecyclerView.ViewHolder(binding.root)

    /**
     * 设置数据
     *
     * @param defaultSelectPropertyName 默认选中规格名称
     */
    fun setData(data: MutableList<SkuPropertiesEntity>, skus: MutableList<SkuEntity>? = null, defaultSelectPropertyName: String? = null) {
        arrayList.apply {
            clear()
            addAll(data)
        }
        allSkus.clear()
        skus?.let {
            allSkus.addAll(it)
        }
        launch(Dispatchers.IO) {
            initSelectData(defaultSelectPropertyName)
            refreshData(true)
            withContext(Dispatchers.Main) {
                notifyDataSetChanged()
                onItemClick.invoke(null, null, arrayList, selSkus)
            }
        }
    }

    /**
     * 初始化默认选中规格
     *
     * @param defaultSelectPropertyName 默认选中规格名称
     */
    private fun initSelectData(defaultSelectPropertyName: String? = null) {
        // 将默认选中规格的数据设置进入全部数据中
        arrayList.forEach { propertyGroup ->
            propertyGroup.propertyEntities?.forEach { property ->
                // 修改已选择的规格(进入界面时传入的默认规格)
                if (getSkuContainsProperty(defaultSelectPropertyName, property.value)) {
                    if (propertyGroup.isSelected == true) {
                        propertyGroup.propertyEntities?.forEach {
                            it.isSelect = false
                        }
                    }
                    property.isSelect = true
                } else {
                    property.isSelect = false
                }

                // 处理包含选中规格的sku
                val nowSelSkus = selSkus.filter { sku -> (property.isSelect == true && getSkuContainsProperty(sku.primaryProperty, property.value)) }
                if (nowSelSkus.isNotEmpty()) {
                    selSkus.apply {
                        clear()
                        addAll(nowSelSkus)
                    }
                }
            }
            propertyGroup.isSelected = propertyGroup.propertyEntities?.any { property -> property.isSelect == true }
        }
    }

    /**
     * 选择某个规格后，刷新数据
     *
     * @param isInitData 是否初始化数据
     */
    private fun refreshData(isInitData: Boolean = false) {
        selSkus.apply {
            clear()
            addAll(allSkus)
        }
        arrayList.forEach { propertyGroup ->
            propertyGroup.propertyEntities?.forEach { property ->
                // 正常sku个数
                val normalSkuCount = setPropertyState(propertyGroup, property)

                // 如果正常的sku个数为1&&只有一个sku&&第一次打开规格选择=则默认选中该规格，
//                if (normalSkuCount == 1 && allSkus.size == 1 && propertyGroup.propertyEntities?.size == 1 && isInitData) {
//                    propertyGroup.isSelected = true
//                    property.isSelect = true
//                }

                // 处理包含选中规格的sku
                val nowSelSkus = selSkus.filter { sku -> (property.isSelect == true && getSkuContainsProperty(sku.primaryProperty, property.value)) }
                if (nowSelSkus.isNotEmpty()) {
                    selSkus.apply {
                        clear()
                        addAll(nowSelSkus)
                    }
                }
            }
        }
    }

    /**
     * 设置规格状态
     *
     * @param propertyGroup 规格组
     * @param property 规格
     * @return 当前规格的正常suk个数
     */
    private fun setPropertyState(propertyGroup: SkuPropertiesEntity, property: PropertyValuesLocalEntity): Int {
        // 正常sku个数
        var normalSkuCount = 0
        // 是否下架
        property.isPublish = true
        // 是否售罄
        property.isSoldOut = true
        // 是否无组合
        property.isProperty = true
        // 是否未开售
        property.isSale = 1

        // 遍历所有sku
        allSkus.forEach { sku ->

            var isContain = true

            // 判断当前sku是否包含已选择的规格(遍历所有已选规格&&非同类型规格&&当前sku不包含)
            arrayList.filter { it.isSelected == true && it.propertyName != propertyGroup.propertyName }.forEach { selectPropertyGroup ->
                selectPropertyGroup.propertyEntities?.filter { it.isSelect == true }?.forEach { selectProperty ->
                    if (!getSkuContainsProperty(sku.primaryProperty, selectProperty.value)) {
                        isContain = false
                    }
                }
            }

            // 判断当前规格是否有缺货或下架（包含已选择规格的所有sku）
            if (isContain) {
                if (getSkuContainsProperty(sku.primaryProperty, property.value)) {
                    // 上架状态, 2：已上架   1：上架中   0：下架
                    if (sku.publishStatus == 2) {
                        property.isPublish = false
                    }
                    // 是否售罄   0：未售罄  1：已售罄",
                    if (sku.soldOut == 0 || sku.stockAmount > 0) {
                        property.isSoldOut = false
                    }
                    // 是否无组合
                    property.isProperty = false
                    // 是否未开售 0：未开售  1：已开售 2：已停售
                    property.isSale = sku.onSale

                    // 如果该规格上架且有组合
                    if (!property.isPublish && !property.isProperty) {
                        normalSkuCount += 1
                    }
                }
            }
        }
        return normalSkuCount
    }

    /**
     * 获取sku的规格中是否包含这个规格
     *
     * @param skuProperties sku中的规格字符串（通过“-”连接的很多个规格名称）
     * @param propertyName 要判断的规格
     */
    private fun getSkuContainsProperty(skuProperties: String?, propertyName: String?): Boolean {
        if ((propertyName?.contains("-") == true) || (skuProperties?.contains("-") == true)) {
            if (allSkus.any { skuEntity -> skuEntity.primaryProperty == propertyName }) {
                /* 所有sku中某个sku直接等于规格 */
                return (skuProperties == propertyName)
            } else if (propertyName?.contains("-") != true) {
                /* 规格包含“-” */
                return skuProperties?.split("-")?.any { it == propertyName } == true
            } else if (propertyName.let { skuProperties?.contains(it) } == true) {
                /* 传入sku包含规格 */
                return true
            }
        } else {
            skuProperties?.split("-")?.forEach { selectPropertyName ->
                if (selectPropertyName == propertyName) {
                    return true
                }
            }
        }
        return false
    }
}