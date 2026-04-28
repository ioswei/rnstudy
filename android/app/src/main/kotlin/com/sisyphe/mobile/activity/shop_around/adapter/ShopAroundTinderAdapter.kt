package com.sisyphe.mobile.activity.shop_around.adapter

import android.content.Context
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.sisyphe.gaea.pojo.response.ShopAroundChildrenRecommendListResponse
import com.sisyphe.mobile.activity.shop_around.ShopAroundTinderViewPagerViewItem
import kotlinx.coroutines.CoroutineScope


/**
 * CalendarAnimGestureAdapter 数据
 */
class ShopAroundTinderAdapter(
    private val mContext: Context,
    var stationCode: String = "",
    var lifecycleScope: CoroutineScope,
    var isDisLike: (isDisLike: Boolean, spuCode: String) -> Unit,
    var isCollect: (isCollect: Boolean, spuCode: String) -> Unit,
) :
    RecyclerView.Adapter<ShopAroundTinderAdapter.MHolder>() {

    var lastRcmndId: String = ""
    var lastRcmndReqId: String = ""
    var rcmndType: String = ""

    /**
     * 数据集合
     */
    private var mArrayLists: MutableList<ShopAroundChildrenRecommendListResponse.ShopAroundChildrenRecommendListItem.childrenRecommendListItem> =
        mutableListOf()

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MHolder {
        val shopAroundTinderViewPagerViewItem = ShopAroundTinderViewPagerViewItem(mContext)
        // 设置布局参数
        shopAroundTinderViewPagerViewItem.layoutParams = ViewGroup.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.MATCH_PARENT
        )
        return MHolder(shopAroundTinderViewPagerViewItem)
    }


    override fun onBindViewHolder(holder: MHolder, position: Int) {
        val shopAroundTinderViewPagerViewItem = holder.itemView as ShopAroundTinderViewPagerViewItem
        shopAroundTinderViewPagerViewItem.update(mArrayLists[position],
            lifecycleScope = lifecycleScope,
            stationCode = stationCode,
            lastRcmndId = lastRcmndId,
            rcmndType = rcmndType,
            lastRcmndReqId = lastRcmndReqId,
            isDisLike = { isDisLike, spuCode ->
                this.isDisLike.invoke(isDisLike, spuCode)
            }, isCollect = { isCollect, spuCode ->
                this.isCollect.invoke(isCollect, spuCode)
            }
        )
    }

    /**
     * 重置数据
     */
    fun reseatData(
        dataList: MutableList<ShopAroundChildrenRecommendListResponse.ShopAroundChildrenRecommendListItem.childrenRecommendListItem>,
        lastRcmndId: String = "", lastRcmndReqId: String = "", rcmndType: String = ""
    ) {
        this.lastRcmndId = lastRcmndId
        this.lastRcmndReqId = lastRcmndReqId
        this.rcmndType = rcmndType
        mArrayLists.clear()
        mArrayLists.addAll(dataList)
        notifyDataSetChanged()
    }


    /**
     * 插入数据
     */
    fun insetData(
        dataList: MutableList<ShopAroundChildrenRecommendListResponse.ShopAroundChildrenRecommendListItem.childrenRecommendListItem>,
        lastRcmndId: String = "", lastRcmndReqId: String = "", rcmndType: String = ""
    ) {
        this.lastRcmndId = lastRcmndId
        this.lastRcmndReqId = lastRcmndReqId
        val oldDataSize = mArrayLists.size
        mArrayLists.addAll(dataList)
        notifyItemInserted(oldDataSize)
    }

    fun getData(): MutableList<ShopAroundChildrenRecommendListResponse.ShopAroundChildrenRecommendListItem.childrenRecommendListItem> {
        return mArrayLists
    }


    override fun getItemCount(): Int {
        return mArrayLists.size
    }


    class MHolder(itemView: ShopAroundTinderViewPagerViewItem) : RecyclerView.ViewHolder(itemView)


}