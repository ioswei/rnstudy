package com.sisyphe.mirror.fragment.adapter

import android.content.Context
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.util.TypedValue
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.content.res.ResourcesCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.RecyclerView.ViewHolder
import com.alibaba.android.arouter.launcher.ARouter
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.gaea.entity.StoreInfoEntity
import com.sisyphe.gaea.pojo.mirror.response.CampaignMirrorStoreListResponse
import com.sisyphe.mobile.R
import com.sisyphe.mirror.utils.MirrorJump
import com.sisyphe.mobile.databinding.LibMirrorAdapterMirrorStoreHeaderBinding
import com.sisyphe.mobile.databinding.LibMirrorAdapterMirrorStoreListBinding
import com.sisyphe.mobile.databinding.LibMirrorAdapterMirrorStoreListTitleBinding
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.limit
import com.sisyphe.toolkit.px
import com.sisyphe.toolkit.roundPx
import dagger.hilt.android.qualifiers.ActivityContext
import kotlinx.coroutines.*
import java.util.*
import javax.inject.Inject

/**
 * 镜像店门店列表 Adapter
 * @see [com.sisyphe.mirror.fragment.MirrorStoreIndexFragment]
 */
class MirrorStoreListAdapter @Inject constructor(@ActivityContext private val context: Context) : RecyclerView.Adapter<ViewHolder>(), CoroutineScope by MainScope() {

    private var arrayList = arrayListOf<StoreInfoEntity>()

    //初音未来-本地活动
    private var campaignMirrorStoreList = arrayListOf<CampaignMirrorStoreListResponse.CampaignMirrorStoreEntity>()

    private var onRefreshClickListener: () -> Unit = {}

    private var onCampaignStoreListCollapsedListener: (CampaignState) -> Unit = {}

    private val campaignMirrorStoreListAdapter by lazy { CampaignMirrorStoreListAdapter(context) }

    enum class CampaignState {
        COLLAPSED,
        EXPANDED
    }


    fun setOnRefreshClickListener(onRefreshClickListener: () -> Unit) {
        this.onRefreshClickListener = onRefreshClickListener
    }

    fun setOnCampaignStoreListCollapsedListener(onCampaignStoreListCollapsedListener: (CampaignState) -> Unit) {
        this.onCampaignStoreListCollapsedListener = onCampaignStoreListCollapsedListener
    }

    companion object {
        private const val ITEM_TITLE = 0
        private const val ITEM_STORE = 1
        private const val ITEM_FOOT = 2

        /**
         * o2o引导
         */
        private const val ITEM_HEADER = 3
        private const val ITEM_EMPTY = 4
    }

    override fun getItemViewType(position: Int): Int {
        return when (arrayList[position].type) {
            StoreInfoEntity.DataType.TYPE_TITLE -> {
                ITEM_TITLE
            }

            StoreInfoEntity.DataType.TYPE_STORE -> {
                ITEM_STORE
            }

            StoreInfoEntity.DataType.FOOT -> {
                ITEM_FOOT
            }

            StoreInfoEntity.DataType.TYPE_HEADER -> {
                ITEM_HEADER
            }

            StoreInfoEntity.DataType.DEFAULT -> {
                ITEM_EMPTY
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return when (viewType) {
            ITEM_TITLE -> {
                TitleHolder(LibMirrorAdapterMirrorStoreListTitleBinding.inflate(LayoutInflater.from(parent.context), parent, false))
            }

            ITEM_STORE -> {
                Holder(LibMirrorAdapterMirrorStoreListBinding.inflate(LayoutInflater.from(parent.context), parent, false))
            }

            ITEM_FOOT -> {
                FootHolder(TextView(context).apply {
                    layoutParams = ConstraintLayout.LayoutParams(ConstraintLayout.LayoutParams.MATCH_PARENT, 50.roundPx())
                    gravity = Gravity.CENTER
                    setTextColor(Color.parseColor("#B2B2B2"))
                    setTextSize(TypedValue.COMPLEX_UNIT_DIP, 12F)
                })
            }

            ITEM_HEADER -> {
                //本地活动
                val storeRecyclerView = LibMirrorAdapterMirrorStoreHeaderBinding.inflate(LayoutInflater.from(parent.context), parent, false)
                storeRecyclerView.libMirrorAdapterStoreHeaderStoreRecyclerView.apply {
                    layoutManager = LinearLayoutManager(context)
                    adapter = campaignMirrorStoreListAdapter
                }
                HeaderHolder(storeRecyclerView)
            }

            else -> {
                EmptyHolder(View(parent.context))
            }
        }
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val bean = arrayList[position]
        when (holder) {
            is TitleHolder -> {
                val titleName = bean.typeTitle
                holder.binding.libMirrorAdapterMirrorStoreListTitleView.text = String.format("%s", titleName)
                if ("附近暂无门店，你可以逛逛" == titleName) {
                    holder.binding.libMirrorAdapterMirrorStoreListTitleRefreshButton.visibility = View.VISIBLE
                } else {
                    holder.binding.libMirrorAdapterMirrorStoreListTitleRefreshButton.visibility = View.GONE
                }
                holder.binding.libMirrorAdapterMirrorStoreListTitleRefreshButton.setRepeatClickListener {
                    onRefreshClickListener.invoke()
                }
            }

            is Holder -> {
                holder.binding.libMirrorAdapterMirrorStoreListTitle.text = String.format("%s", bean.showName)

                holder.binding.libMirrorAdapterMirrorStoreListAddress.text =
                    String.format("%s%s%s", bean.cityAddressName, bean.areaAddressName, bean.addressDetail)

                if (bean.stationTypeText.isNotEmpty()) {
                    with(holder.binding.libMirrorAdapterMirrorStoreListTagType) {
                        text = String.format("%s", bean.stationTypeText)
                        visibility = View.VISIBLE
                    }
                } else {
                    holder.binding.libMirrorAdapterMirrorStoreListTagType.visibility = View.GONE
                }

                val color = when (bean.stationType) {
                    StoreInfoEntity.StationType.GREEN -> {
                        ResourcesCompat.getColor(context.resources, R.color.lib_mirror_store_green, null)
                    }

                    StoreInfoEntity.StationType.RED -> {
                        ResourcesCompat.getColor(context.resources, R.color.lib_mirror_store_red, null)
                    }

                    StoreInfoEntity.StationType.BLACK -> {
                        ResourcesCompat.getColor(context.resources, R.color.lib_mirror_store_black, null)
                    }

                    StoreInfoEntity.StationType.TOPIC -> {
                        ResourcesCompat.getColor(context.resources, R.color.lib_mirror_store_topic, null)
                    }

                    StoreInfoEntity.StationType.CUSTOM -> {
                        ResourcesCompat.getColor(context.resources, R.color.lib_mirror_store_custom, null)
                    }

                    StoreInfoEntity.StationType.FAST -> {
                        ResourcesCompat.getColor(context.resources, R.color.lib_mirror_store_fast, null)
                    }
                }
                holder.binding.libMirrorAdapterMirrorStoreListTagType.setTextColor(color)
                holder.binding.libMirrorAdapterMirrorStoreListTagType.background = GradientDrawable().apply {
                    cornerRadius = 8.px()
                    setColor(Color.WHITE)
                    setStroke(0.5f.roundPx(), color)
                }

                if (bean.stationLvText.isNotEmpty()) {
                    with(holder.binding.libMirrorAdapterMirrorStoreListTagOpeningDuration) {
                        text = String.format("%s", bean.stationLvText)
                        visibility = View.VISIBLE
                    }
                } else {
                    holder.binding.libMirrorAdapterMirrorStoreListTagOpeningDuration.visibility = View.GONE
                }

                if (bean.isActivity) {
                    holder.binding.libMirrorAdapterMirrorStoreListTagActivityInProgress.visibility = View.VISIBLE
                } else {
                    holder.binding.libMirrorAdapterMirrorStoreListTagActivityInProgress.visibility = View.GONE
                }

                val distance = bean.distance
                if (0f < distance && 1.0f > distance) {
                    with(holder.binding.libMirrorAdapterMirrorStoreListActionDistance) {
                        text = String.format("%.1fm", distance * 1000)
                        visibility = View.VISIBLE
                    }
                } else if (1.0f <= distance) {
                    with(holder.binding.libMirrorAdapterMirrorStoreListActionDistance) {
                        text = String.format("%.1fkm", distance)
                        visibility = View.VISIBLE
                    }
                } else {
                    holder.binding.libMirrorAdapterMirrorStoreListActionDistance.visibility = View.GONE
                }

                if (StoreInfoEntity.DataType.TYPE_STORE == bean.type && StoreInfoEntity.StoreDataFromType.NEARBY == bean.storeType) {
                    holder.binding.libMirrorAdapterMirrorStoreListActionNearestTips.visibility = View.VISIBLE
                } else {
                    holder.binding.libMirrorAdapterMirrorStoreListActionNearestTips.visibility = View.GONE
                }

                holder.binding.root.setRepeatClickListener {
                    val stationCode = bean.stationCode
                    if (bean.errStation) {
                        ARouter.getInstance().build(Router.ActivityScope.mirrorStoreDetailError)
                            .withString(CommonConstant.BundleKey.STATION_CODE, stationCode)
                            .navigation()
                    } else {
                        when (bean.mirrorType) {
                            StoreInfoEntity.MirrorType.DEFAULT -> {
                                //标准店
                                MirrorJump.jumpMirrorStoreHome(stationCode, bean.stationType)
                            }

                            StoreInfoEntity.MirrorType.TRAVEL -> {
                                //定制店-上海世茂店
                                MirrorJump.jumpMirrorTravelStoreHome(stationCode)
                            }

                            StoreInfoEntity.MirrorType.WINWILL -> {
                                //定制店-问闻书店
                                MirrorJump.jumpMirrorWinWillStoreHome(stationCode)
                            }
                        }
                    }
                }
            }

            is FootHolder -> {
                holder.view.text = "- 已显示全部门店 -"
            }

            is HeaderHolder -> {
                val hasMoreData: Boolean
                if (3 < campaignMirrorStoreList.size) {
                    hasMoreData = true
                    holder.binding.libMirrorAdapterStoreHeaderMoreView.visibility = View.VISIBLE
                } else {
                    hasMoreData = false
                    holder.binding.libMirrorAdapterStoreHeaderMoreView.visibility = View.GONE
                }

                campaignMirrorStoreListAdapter.setHasMoreData(hasMoreData)
                if (bean.isCollapsed) {
                    holder.binding.libMirrorAdapterStoreHeaderMoreText.text = String.format("还有%d个活动", campaignMirrorStoreList.size - 3)
                    holder.binding.libMirrorAdapterStoreHeaderMoreButton.imageRotate = 180F

                    campaignMirrorStoreListAdapter.insert(campaignMirrorStoreList.limit(limit = 3u))
                } else {
                    holder.binding.libMirrorAdapterStoreHeaderMoreText.text = String.format("%s", "收起")
                    holder.binding.libMirrorAdapterStoreHeaderMoreButton.imageRotate = 0F

                    campaignMirrorStoreListAdapter.insert(campaignMirrorStoreList)
                }

                holder.binding.libMirrorAdapterStoreHeaderMoreView.setOnClickListener {
                    bean.isCollapsed = !bean.isCollapsed
                    notifyItemChanged(position)
                }

                if (bean.isCollapsed) {
                    onCampaignStoreListCollapsedListener(CampaignState.COLLAPSED)
                } else {
                    onCampaignStoreListCollapsedListener(CampaignState.EXPANDED)
                }
            }
        }
    }

    override fun getItemCount(): Int {
        return arrayList.size
    }

    inner class TitleHolder(val binding: LibMirrorAdapterMirrorStoreListTitleBinding) : ViewHolder(binding.root)

    inner class Holder(val binding: LibMirrorAdapterMirrorStoreListBinding) : ViewHolder(binding.root)

    inner class FootHolder(val view: TextView) : ViewHolder(view)

    inner class HeaderHolder(val binding: LibMirrorAdapterMirrorStoreHeaderBinding) : ViewHolder(binding.root)

    inner class EmptyHolder(val view: View) : ViewHolder(view)

    /**
     * 插入镜像店访问历史
     * 这里代码有点问题，需要修复，问题原因为数据removeIf 的时候，其数据被其他持有
     * 造成ConcurrentModificationException 闪退
     * 目前暂时有synchronized 锁住
     * 后续需要优化
     */
    @Throws(ConcurrentModificationException::class)
    fun insertHistory(arrayList: ArrayList<StoreInfoEntity>) {
        if (arrayList.isNotEmpty()) {
            synchronized(this@MirrorStoreListAdapter.arrayList) {
                launch(Dispatchers.IO) {
                    /* 延迟执行，防止影响主数据插入 */
                    delay(300)
                    this@MirrorStoreListAdapter.arrayList.removeIf { StoreInfoEntity.StoreDataFromType.HISTORY == it.storeType }

                    if (this@MirrorStoreListAdapter.arrayList.any { StoreInfoEntity.StoreDataFromType.NEARBY == it.storeType }) {
                        this@MirrorStoreListAdapter.arrayList.addAll(2, arrayList)
                    } else {
                        this@MirrorStoreListAdapter.arrayList.addAll(0, arrayList)
                    }
                    withContext(Dispatchers.Main) {
                        runCatching {
                            notifyItemRangeChanged(0, this@MirrorStoreListAdapter.arrayList.size)
                        }
                    }
                }
            }
        }
    }

    fun removeHistory() {
        this.arrayList.apply {
            if (removeIf { StoreInfoEntity.StoreDataFromType.HISTORY == it.storeType }) {
                runCatching {
                    notifyItemRangeRemoved(0, 2)
                }
            }
        }
    }

    /**
     * 列表数据
     * @param arrayList 门店列表数据
     * @param currentCityIsLocationCity 当前城市是否是定位城市，用于是否将距离最近提到最上方
     * @param isRefreshData 是否刷新当前页面，由于数据是来自不同接口，可以统一刷新或者单独刷新（主要主用于本地活动，要求重新定位后不做动画，只更新界面）
     */
    fun insert(arrayList: ArrayList<StoreInfoEntity>, currentCityIsLocationCity: Boolean, isRefreshData: Boolean = true) {
        this.arrayList.apply {
            removeIf { StoreInfoEntity.StoreDataFromType.DEFAULT == it.storeType || StoreInfoEntity.StoreDataFromType.NEARBY == it.storeType || StoreInfoEntity.DataType.FOOT == it.type }
        }

        if (!this.arrayList.any { it.storeType == StoreInfoEntity.StoreDataFromType.HISTORY }) {
            this.arrayList.addAll(arrayList)
        } else {
            /* 在常逛门店之前插入距离最近的列表数据 */
            val nearbyMirrorList = arrayList.filter { StoreInfoEntity.StoreDataFromType.NEARBY == it.storeType }
            this.arrayList.addAll(0, Collections.synchronizedCollection(nearbyMirrorList))

            /* 在常逛门店之后插入全部门店的列表数据 */
            val mirrorList = arrayList.filter { StoreInfoEntity.StoreDataFromType.DEFAULT == it.storeType }
            this.arrayList.addAll(Collections.synchronizedCollection(mirrorList))
        }

        this.arrayList.add(StoreInfoEntity(type = StoreInfoEntity.DataType.FOOT))

        if (isRefreshData) {
            updateAllData()
        }

    }

    fun insertCampaignStoreList(
        arrayList: ArrayList<CampaignMirrorStoreListResponse.CampaignMirrorStoreEntity>,
        campaignMirrorStoreAddStatusListener: CampaignMirrorStoreAddStatusListener,
        showLocalCampaignAnim: Boolean = true
    ) {
        launch(Dispatchers.IO) {
            if (showLocalCampaignAnim) {
                delay(1000)
            }

            withContext(Dispatchers.Main) {
                this@MirrorStoreListAdapter.campaignMirrorStoreList.apply {
                    clear()
                    addAll(arrayList)
                }

                if (arrayList.isNotEmpty()) {
                    this@MirrorStoreListAdapter.arrayList.add(0, StoreInfoEntity(type = StoreInfoEntity.DataType.TYPE_HEADER))
                    this@MirrorStoreListAdapter.arrayList.add(0, StoreInfoEntity(type = StoreInfoEntity.DataType.TYPE_TITLE, typeTitle = "本地活动"))
                    updateAllData()
                    campaignMirrorStoreAddStatusListener.done()
                }
            }
        }
    }

    fun isGroupHeader(position: Int): Boolean {
        return try {
            arrayList[position].type == StoreInfoEntity.DataType.TYPE_TITLE
        } catch (ignore: Exception) {
            false
        }
    }

    /**
     * 获取当前 position Header 名称
     */
    fun getGroupName(position: Int): String {
        return if (position in 0 until arrayList.size) {
            try {
                arrayList[position].typeTitle
            } catch (e: Exception) {
                ""
            }
        } else {
            ""
        }
    }

    /**
     * 获取 position 之前一个 Header 名称
     */
    fun getPreviewGroupName(position: Int): String {
        var title = ""
        var length = position

        while (length > 0) {
            length--
            val storeInfoEntity = arrayList[length]
            if (StoreInfoEntity.DataType.TYPE_TITLE == storeInfoEntity.type) {
                title = storeInfoEntity.typeTitle
                break
            }
        }

        return title
    }


    fun clearAllData() {
        arrayList.clear()
        updateAllData()
    }

    fun updateAllData() {
        notifyDataSetChanged()
    }


    /**
     * o2o 本地活动数据更新状态回调
     */
    interface CampaignMirrorStoreAddStatusListener {
        fun done()
    }

}