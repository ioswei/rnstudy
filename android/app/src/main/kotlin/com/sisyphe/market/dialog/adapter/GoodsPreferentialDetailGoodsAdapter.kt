package com.sisyphe.market.dialog.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.sisyphe.framework.appendAuthorName
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.jumpGoodsDetails
import com.sisyphe.gaea.entity.ActivityGiftGoodsEntity
import com.sisyphe.gaea.entity.GoodsActivityEntity
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibMarketAdapterGoodsPreferentialDetailExcitationCouponBinding
import com.sisyphe.mobile.databinding.LibMarketAdapterGoodsPreferentialDetailGoodsBinding
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.computeTextLen
import com.sisyphe.toolkit.roundPx
import com.sisyphe.toolkit.toast
import dagger.hilt.android.qualifiers.ActivityContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale
import javax.inject.Inject

/**
 * 活动详情-满赠、换购
 */
class GoodsPreferentialDetailGoodsAdapter @Inject constructor(@ActivityContext private val context: Context) : RecyclerView.Adapter<RecyclerView.ViewHolder>(), CoroutineScope by MainScope() {

    private var sourceName: String = ""

    fun setSourceName(sourceName: String) {
        this.sourceName = sourceName
    }

    /**
     * 是否只是查看商品
     */
    private var isOnlyLook: Boolean = false

    fun isOnlyLook(isOnlyLook: Boolean) {
        this.isOnlyLook = isOnlyLook
    }

    private var block: (Int) -> Unit = { }

    fun setBlock(block: (Int) -> Unit) {
        this.block = block
    }

    /**
     * 是否图书商品详情页选赠品
     */
    private var isProductDetailPage: Boolean = false

    fun isProductDetailPage(isProductDetailPage: Boolean) {
        this.isProductDetailPage = isProductDetailPage
    }

    var goodsActivityEntity: GoodsActivityEntity? = null

    val items = arrayListOf<ActivityGiftGoodsEntity>()

    private val giftNormalBeans = arrayListOf<ActivityGiftGoodsEntity>()

    private val giftCouponBeans = arrayListOf<ActivityGiftGoodsEntity>()

    private var addNum: Int = 0

    /**
     * 提交数据是获取活动赠品
     */
    fun getNormalGoodsBeans(): List<ActivityGiftGoodsEntity> {
        return giftNormalBeans
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return if (viewType == GiftType.GIFT_NORMAL.index) {
            MyViewHolder(LibMarketAdapterGoodsPreferentialDetailGoodsBinding.inflate(LayoutInflater.from(parent.context), parent, false))
        } else {
            ExcitationCouponViewHolder(LibMarketAdapterGoodsPreferentialDetailExcitationCouponBinding.inflate(LayoutInflater.from(parent.context), parent, false))
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val item = items[position]
        if (holder is MyViewHolder) {
            holder.binding.libMarketAdapterGoodsPreferentialDetailGoodsGroupRoot.apply {
                if (sourceName == Router.FragmentScope.shoppingCartFragment) {
                    setPadding(0, 0, 0, 0)
                } else {
                    setPadding(0, 0, 0, 10.roundPx())
                }
            }
            holder.binding.libMarketAdapterGoodsPreferentialDetailGoodsGroupTitleContent.apply {
                if (sourceName == Router.FragmentScope.shoppingCartFragment) {
                    setPadding(0, 6.roundPx(), 0, 6.roundPx())
                } else {
                    setPadding(0, 4.roundPx(), 0, 12.roundPx())
                }
            }
            holder.binding.libMarketAdapterGoodsPreferentialDetailGoodsGroupTitle.apply {
                visibility = if (item.isShowGroupTitle) {
                    View.VISIBLE
                } else {
                    View.GONE
                }
                if (isOnlyLook) {
                    setPadding(16.roundPx(), 0, 0, 0)
                } else if (sourceName == Router.FragmentScope.shoppingCartFragment) {
                    setPadding(6.roundPx(), 0, 0, 0)
                } else {
                    setPadding(0, 0, 0, 0)
                }
            }
            holder.binding.libMarketAdapterGoodsPreferentialDetailGoodsGroupTitleDiv.apply {
                visibility = if (isProductDetailPage || isOnlyLook) {
                    //只查看或者商品详情分组标题直接靠左
                    View.GONE
                } else {
                    View.VISIBLE
                }
            }

            when (goodsActivityEntity?.conditionActivityType) {
                "EXCHANGE_PURCHASE" -> { // 换购
                    holder.binding.libMarketAdapterGoodsPreferentialDetailGoodsStepView.visibility =
                        View.VISIBLE
                    holder.binding.libMarketAdapterGoodsPreferentialDetailGoodsPrice.visibility =
                        View.VISIBLE
                    holder.binding.libMarketAdapterGoodsPreferentialDetailGoodsState.visibility =
                        View.VISIBLE
                    holder.binding.libMarketAdapterGoodsPreferentialDetailGoodsNum.visibility =
                        View.GONE
                    holder.binding.libMarketAdapterGoodsPreferentialDetailGoodsNotEnoughTwo.visibility =
                        View.GONE
                }

                "REACH_GIFT", "EACH_REACH_GIFT" -> { // 满赠
                    holder.binding.libMarketAdapterGoodsPreferentialDetailGoodsStepView.visibility =
                        View.GONE
                    holder.binding.libMarketAdapterGoodsPreferentialDetailGoodsPrice.visibility =
                        View.GONE
                    holder.binding.libMarketAdapterGoodsPreferentialDetailGoodsState.visibility =
                        View.GONE
                    holder.binding.libMarketAdapterGoodsPreferentialDetailGoodsNum.apply {
                        visibility = if (isOnlyLook) {
                            View.GONE
                        } else {
                            View.VISIBLE
                        }
                        text = "x${item.recommendAmount}"
                    }
                    item.currentNumberLocal = item.recommendAmount
                    holder.binding.libMarketAdapterGoodsPreferentialDetailGoodsNotEnoughTwo.visibility = View.VISIBLE
                    holder.itemView.setRepeatClickListener {
                        jumpGoodsDetails(
                            skuCode = item.skuCode,
                            spuCode = item.spuCode,
                            sourceFrom = this@GoodsPreferentialDetailGoodsAdapter.sourceName,
                        )
                    }
                }
            }
            // 选择按钮
            val selectIcon = if (0 < item.stockAmount && item.disable != true) {
                if (item.selected) {
                    R.drawable.lib_market_ic_selected_s
                } else {
                    if (addNum < (goodsActivityEntity?.categoryAmountMaxLimit ?: 0)) {
                        R.drawable.lib_market_ic_selected_n
                    } else {
                        R.drawable.lib_market_ic_selected_d
                    }
                }
            } else {
                R.drawable.lib_market_ic_selected_d
            }
            holder.binding.libMarketAdapterGoodsPreferentialDetailGoodsSelector.apply {
                setImageResource(selectIcon)
                visibility = if (isOnlyLook) {
                    View.GONE
                } else {
                    View.VISIBLE
                }
                setRepeatClickListener {
                    updateAddNum(position)
                }
            }

            // 预售标签
            holder.binding.libMarketAdapterGoodsPreferentialDetailGoodsCover.setShowPresale(false)
            val spuType = item.spuType
            // 封面
            holder.binding.libMarketAdapterGoodsPreferentialDetailGoodsCover.apply {
                setImageUrl(
                    url = item.imgUrl,
                    localDrawableRes = null,
                    spuType = spuType
                )
                setShowStyleTwo(spuType)
            }

            // 标题
            holder.binding.libMarketAdapterGoodsPreferentialDetailGoodsTitle.apply {
                text = String.format("%s", item.appShowName)
                maxLines = if (spuType == 3) 1 else 2
            }

            // 作者
            holder.binding.libMarketAdapterGoodsPreferentialDetailGoodsAuthor.visibility = View.GONE
            // 出版社
            holder.binding.libMarketAdapterGoodsPreferentialDetailGoodsPublisher.visibility =
                View.GONE
            // 规格
            holder.binding.libMarketAdapterGoodsPreferentialDetailGoodsSelectParams.visibility =
                View.GONE
            holder.binding.libMarketAdapterGoodsPreferentialDetailGoodsSelectParams.apply {
                visibility = if ((item.skuProperty ?: "").isEmpty()) {
                    View.GONE
                } else {
                    View.VISIBLE
                }
                text = String.format("%s", item.skuProperty ?: "")
            }
            if (item.spuType == 1 || item.spuType == 4) {
                /*书*/
                // 作者
                holder.binding.libMarketAdapterGoodsPreferentialDetailGoodsAuthor.apply {
                    visibility = View.VISIBLE
                    text = item.authorAdapter.appendAuthorName()
                }
                // 出版社
                holder.binding.libMarketAdapterGoodsPreferentialDetailGoodsPublisher.apply {
                    visibility = View.VISIBLE
                    text = String.format("%s", item.pressName ?: "")
                }
            }
            holder.binding.libMarketAdapterGoodsPreferentialDetailGoodsTitle.apply {
                maxLines = if ((item.spuType == 1 || item.spuType == 4) &&
                    holder.binding.libMarketAdapterGoodsPreferentialDetailGoodsSelectParams.visibility == View.VISIBLE
                ) {
                    1
                } else {
                    2
                }
            }
            when (goodsActivityEntity?.conditionActivityType) {
                "EXCHANGE_PURCHASE" -> { // 换购
                    // 价格
                    holder.binding.libMarketAdapterGoodsPreferentialDetailGoodsMoney.text = String.format(Locale.CHINA, "%.2f", item.discount)

                    val priceOld = String.format(Locale.CHINA, "¥%.2f", item.price)
                    holder.binding.libMarketAdapterGoodsPreferentialDetailGoodsMoneyOld.text = priceOld
                    holder.binding.libMarketAdapterGoodsPreferentialDetailGoodsMoneyOldLine.text = priceOld
                    holder.binding.libMarketAdapterGoodsPreferentialDetailGoodsMoneyDescribe.visibility = View.GONE
                    holder.binding.libMarketAdapterGoodsPreferentialDetailGoodsMoneyDescribeTwo.visibility = View.GONE
                    // 处理换购价是否折行，第一次进入在异步方法中计算并保存状态，之后刷新使用保存的状态。这样可以避免刷新闪烁的问题
                    item.other?.let {
                        if (item.other == "-1") {
                            holder.binding.libMarketAdapterGoodsPreferentialDetailGoodsMoneyDescribe.visibility =
                                View.VISIBLE
                        } else {
                            holder.binding.libMarketAdapterGoodsPreferentialDetailGoodsMoneyDescribeTwo.visibility =
                                View.VISIBLE
                        }
                    } ?: run {
                        launch(Dispatchers.IO) {
                            delay(100)
                            withContext(Dispatchers.Main) {
                                val widthOne =
                                    holder.binding.libMarketAdapterGoodsPreferentialDetailGoodsPrice.measuredWidth
                                val widthTwo =
                                    holder.binding.libMarketAdapterGoodsPreferentialDetailGoodsMoneyDescribeTwo.computeTextLen(
                                        "换购价"
                                    )
                                val widthThree =
                                    holder.binding.libMarketAdapterGoodsPreferentialDetailGoodsMoneySymbol.measuredWidth
                                val widthFour =
                                    holder.binding.libMarketAdapterGoodsPreferentialDetailGoodsMoney.computeTextLen(item.discount.toString())
                                val widthFive = holder.binding.libMarketAdapterGoodsPreferentialDetailGoodsMoneyOld.computeTextLen(priceOld)
                                val priceAllWidth =
                                    widthOne - widthTwo - widthThree - widthFour - widthFive - 3f.roundPx()
                                if (priceAllWidth <= 0) {
                                    item.other = "-1"
                                    holder.binding.libMarketAdapterGoodsPreferentialDetailGoodsMoneyDescribe.visibility =
                                        View.VISIBLE
                                } else {
                                    item.other = "1"
                                    holder.binding.libMarketAdapterGoodsPreferentialDetailGoodsMoneyDescribeTwo.visibility =
                                        View.VISIBLE
                                }
                            }
                        }
                    }
                    // 计步器
                    holder.binding.libMarketAdapterGoodsPreferentialDetailGoodsStepView.apply {
                        if (goodsActivityEntity?.singleCategoryAmountMaxLimit == -1 || item.stockAmount < (goodsActivityEntity?.singleCategoryAmountMaxLimit ?: 0)) {
                            setMaxToastStr("商品数量超过库存上限")
                        } else {
                            setMaxToastStr("此换购商品数量超过换购上限")
                        }
                        setNotify(true)
                        setMax(
                            when {
                                (goodsActivityEntity?.singleCategoryAmountMaxLimit ?: 0) > item.stockAmount -> {
                                    item.stockAmount
                                }

                                goodsActivityEntity?.singleCategoryAmountMaxLimit == -1 -> {
                                    item.stockAmount
                                }

                                else -> {
                                    goodsActivityEntity?.singleCategoryAmountMaxLimit ?: 0
                                }
                            }
                        )
                        setMin(
                            if ((goodsActivityEntity?.singleCategoryAmountMaxLimit ?: 0) == 0) {
                                setMaxAddEnable(true)
                                0
                            } else {
                                setMaxAddEnable(false)
                                1
                            }
                        )
                        setOnCounterListener(
                            onSub = {
                                item.currentNumberLocal = it
                            },
                            onAdd = {
                                item.currentNumberLocal = it
                            }
                        )
                        if (item.currentNumberLocal > (goodsActivityEntity?.singleCategoryAmountMaxLimit ?: 0) && goodsActivityEntity?.singleCategoryAmountMaxLimit != -1) {
                            text("${goodsActivityEntity?.singleCategoryAmountMaxLimit ?: 0}")
                            item.currentNumberLocal =
                                goodsActivityEntity?.singleCategoryAmountMaxLimit ?: 0
                        } else {
                            item.currentNumberLocal.let {
                                if (it > 0) {
                                    text(it)
                                } else {
                                    text(1)
                                }
                            }
                        }
                    }
                }

                "REACH_GIFT", "EACH_REACH_GIFT" -> {
                    // 满赠
                    holder.binding.libMarketAdapterGoodsPreferentialDetailGoodsMoneyDescribe.visibility =
                        View.GONE
                    holder.binding.libMarketAdapterGoodsPreferentialDetailGoodsMoneyDescribeTwo.visibility =
                        View.GONE
                    holder.binding.libMarketAdapterGoodsPreferentialDetailGoodsPublisher.visibility =
                        View.GONE
                }
            }

            // 售罄
            if (item.stockAmount <= 0) {
                when (goodsActivityEntity?.conditionActivityType) {
                    "EXCHANGE_PURCHASE" -> {
                        //显示缺货，隐藏计步器、规格
                        holder.binding.libMarketAdapterGoodsPreferentialDetailGoodsShortage.apply {
                            visibility = View.VISIBLE
                            text = "缺货"
                        }
                        holder.binding.libMarketAdapterGoodsPreferentialDetailGoodsStepView.visibility =
                            View.GONE
                        holder.binding.libMarketAdapterGoodsPreferentialDetailGoodsSelectParams.visibility =
                            View.GONE
                    }

                    "REACH_GIFT", "EACH_REACH_GIFT" -> {
                        holder.binding.libMarketAdapterGoodsPreferentialDetailGoodsNum.visibility =
                            View.GONE
                        holder.binding.libMarketAdapterGoodsPreferentialDetailGoodsNotEnoughTwo.visibility =
                            View.VISIBLE
                    }
                }
            } else {
                when (goodsActivityEntity?.conditionActivityType) {
                    "EXCHANGE_PURCHASE" -> {
                        //隐藏缺货，显示计步器、规格
                        holder.binding.libMarketAdapterGoodsPreferentialDetailGoodsShortage.visibility =
                            View.GONE
                        holder.binding.libMarketAdapterGoodsPreferentialDetailGoodsStepView.visibility =
                            View.VISIBLE
                    }

                    "REACH_GIFT", "EACH_REACH_GIFT" -> {
                        holder.binding.libMarketAdapterGoodsPreferentialDetailGoodsNum.visibility =
                            if (isOnlyLook || item.disable == true) {
                                View.GONE
                            } else {
                                View.VISIBLE
                            }
                        holder.binding.libMarketAdapterGoodsPreferentialDetailGoodsNotEnoughTwo.visibility =
                            View.GONE
                    }
                }
            }
        } else if (holder is ExcitationCouponViewHolder) {
            holder.binding.libMarketAdapterGoodsPreferentialDetailExcitationCouponGroupRoot.apply {
                if (sourceName == Router.FragmentScope.shoppingCartFragment) {
                    setPadding(0, 0, 0, 0)
                } else {
                    setPadding(0, 0, 0, 10.roundPx())
                }
            }
            holder.binding.libMarketAdapterGoodsPreferentialDetailExcitationCouponGroupTitleContent.apply {
                if (sourceName == Router.FragmentScope.shoppingCartFragment) {
                    setPadding(0, 6.roundPx(), 0, 6.roundPx())
                } else {
                    setPadding(0, 4.roundPx(), 0, 12.roundPx())
                }
            }
            //分组标题展示（纯UI展示逻辑）
            holder.binding.libMarketAdapterGoodsPreferentialDetailExcitationCouponGroupTitle.apply {
                visibility = if (item.isShowGroupTitle) {
                    View.VISIBLE
                } else {
                    View.GONE
                }
                if (isOnlyLook) {
                    setPadding(16.roundPx(), 0, 0, 0)
                } else if (sourceName == Router.FragmentScope.shoppingCartFragment) {
                    setPadding(6.roundPx(), 0, 0, 0)
                } else {
                    setPadding(0, 0, 0, 0)
                }
            }
            //分组标题，左侧间距处理（纯UI展示逻辑）
            holder.binding.libMarketAdapterGoodsPreferentialDetailExcitationCouponGroupTitleDiv.apply {
                visibility = if (isProductDetailPage || isOnlyLook) {
                    //只查看或者商品详情分组标题直接靠左
                    View.GONE
                } else {
                    View.VISIBLE
                }
            }
            //激励选中按钮占位处理
            holder.binding.libMarketAdapterGoodsPreferentialDetailExcitationCouponSelector.apply {
                val isSimpleShow = !(((giftNormalBeans.size > 0) && (giftCouponBeans.size > 0)))
                visibility = if (isSimpleShow || isOnlyLook) {
                    View.GONE
                } else {
                    View.VISIBLE
                }
            }
            if (item.stockAmount <= 0) {
                //显示已领完
                holder.binding.libMarketAdapterGoodsPreferentialDetailExcitationCouponOver.visibility = View.VISIBLE
            } else {
                //隐藏已领完
                holder.binding.libMarketAdapterGoodsPreferentialDetailExcitationCouponOver.visibility = View.GONE
            }
            if (item.recommendAmount != 0) {
                holder.binding.libMarketAdapterGoodsPreferentialDetailExcitationCouponNum.visibility = View.VISIBLE
                holder.binding.libMarketAdapterGoodsPreferentialDetailExcitationCouponNum.text =
                    String.format("x%s", item.recommendAmount.toString())
            } else {
                holder.binding.libMarketAdapterGoodsPreferentialDetailExcitationCouponNum.visibility = View.INVISIBLE
            }

            // 标题
            holder.binding.libMarketAdapterGoodsPreferentialDetailExcitationCouponDisplayName.text =
                String.format("%s", item.appShowName)
        }
    }

    override fun getItemCount(): Int {
        return items.size
    }

    override fun getItemViewType(position: Int): Int {
        val item = items[position]

        return when (item.giftTypeEnum) {
            GiftType.GIFT_NORMAL.enumVal -> {
                //默认正常赠品
                GiftType.GIFT_NORMAL.index
            }

            GiftType.GIFT_COUPON.enumVal -> {
                //激励-发券
                GiftType.GIFT_COUPON.index
            }

            GiftType.GIFT_AWAY.enumVal -> {
                //激励-赠品
                GiftType.GIFT_AWAY.index
            }

            GiftType.GIFT_CODE.enumVal -> {
                //激励-资格码
                GiftType.GIFT_CODE.index
            }

            else -> GiftType.GIFT_NORMAL.index
        }
    }

    // 更新选择
    private fun updateAddNum(position: Int? = null) {
        val beans = items.filter {
            it.giftTypeEnum == GiftType.GIFT_NORMAL.enumVal
        }

        val item = if (position != null && position < beans.size) {
            beans[position]
        } else {
            null
        }
        item?.let {
            if (!item.selected && item.disable != true) {
                // 如果商品可操作，并且已勾选数量没有超过上限
                if (0 < item.stockAmount && addNum < (goodsActivityEntity?.categoryAmountMaxLimit ?: 0)) {
                    // 如果没有设置单个商品数量上限，默认上限为库存
                    val singleMax = if (item.stockAmount >= item.recommendAmount) {
                        item.recommendAmount
                    } else {
                        0
                    }
                    // 如果单个商品数量没有超过上线
                    if (item.currentNumberLocal <= singleMax) {
                        item.selected = true
                    } else {
                        when (goodsActivityEntity?.conditionActivityType) {
                            "EXCHANGE_PURCHASE" -> {
                                context.toast("数字超过该商品换购数量上限，不能勾选")
                            }

                            "REACH_GIFT", "EACH_REACH_GIFT" -> {
                                context.toast("数字超过满赠商品数量上限，不能勾选")
                            }
                        }
                    }
                } else if (addNum >= (goodsActivityEntity?.categoryAmountMaxLimit ?: 0)) {
                    when (goodsActivityEntity?.conditionActivityType) {
                        "EXCHANGE_PURCHASE" -> {
                            context.toast("最多可换${goodsActivityEntity?.categoryAmountMaxLimit ?: 0}件")
                        }

                        "REACH_GIFT", "EACH_REACH_GIFT" -> {
                            context.toast("最多可选${goodsActivityEntity?.categoryAmountMaxLimit ?: 0}件，请取消已选赠品后再选择其他赠品")
                        }
                    }
                }
            } else {
                item.selected = false
            }
        }
        addNum = 0
        items.forEach {
            if (it.giftTypeEnum != "COUPON" && it.selected && it.stockAmount > 0) {
                addNum += 1
            }
        }
        block.invoke(addNum)
        notifyDataSetChanged()
    }


    fun setData(data: List<ActivityGiftGoodsEntity>?) {
        data?.forEach {
            if (it.giftTypeEnum == GiftType.GIFT_NORMAL.enumVal) {
                giftNormalBeans.add(it)
            } else {
                it.selected = true
                giftCouponBeans.add(it)
            }
        }
        if (giftNormalBeans.size > 0 && giftCouponBeans.size > 0) {
            //展示分组标题
            giftNormalBeans[0].isShowGroupTitle = true
            giftCouponBeans[0].isShowGroupTitle = true
        }
        items.clear()
        items.addAll(giftNormalBeans)
        items.addAll(giftCouponBeans)
        updateAddNum()
        notifyDataSetChanged()
    }

    inner class MyViewHolder(val binding: LibMarketAdapterGoodsPreferentialDetailGoodsBinding) :
        RecyclerView.ViewHolder(binding.root)

    inner class ExcitationCouponViewHolder(val binding: LibMarketAdapterGoodsPreferentialDetailExcitationCouponBinding) :
        RecyclerView.ViewHolder(binding.root)

    enum class GiftType(val index: Int, val enumVal: String, val description: String) {
        GIFT_NORMAL(index = 0, enumVal = "REAL_GIFT", description = "正常赠品"),
        GIFT_COUPON(index = 1, enumVal = "COUPON", description = "激励-发券"),
        GIFT_AWAY(index = 2, enumVal = "GIVE_AWAY", description = "激励-赠品"),
        GIFT_CODE(index = 3, enumVal = "QUALIFICATION_CODE", description = " 激励-资格码"),
    }
}