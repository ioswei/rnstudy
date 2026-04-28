package com.sisyphe.market.dialog.adapter

import android.graphics.BitmapFactory
import android.text.Spannable
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.text.buildSpannedString
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.RecyclerView.ViewHolder
import com.sisyphe.framework.IOneKeyAddCartDialogGlue
import com.sisyphe.framework.appendAuthorName
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.jumpGoodsDetails
import com.sisyphe.framework.utils.ProductActivityUtil
import com.sisyphe.framework.utils.setDrawableRes
import com.sisyphe.framework.view.CenterImageSpan
import com.sisyphe.gaea.entity.GoodsEntity
import com.sisyphe.gaea.entity.SkuEntity
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibMarketAdapterCustomWebOneKeyPurchaseDialogBinding
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.toast
import java.util.Locale
import javax.inject.Inject

/**
 * 一键加购弹窗
 */
class OneKeyAddCartDialogAdapter @Inject constructor() : RecyclerView.Adapter<ViewHolder>() {

    private val arrayList = arrayListOf<GoodsEntity>()

    var comeFromType: IOneKeyAddCartDialogGlue.ComeFromType? = null

    private var onPropertiesClickListener: (goodsEntity: GoodsEntity, currentSkuCode: String?, count: UInt, block: (SkuEntity, Int) -> Unit) -> Unit =
        { _, _, _, _ -> }

    private var onItemDataChangeListener: (arrayList: ArrayList<GoodsEntity>) -> Unit = {}

    private var onRenderCallbackListener: (arrayList: ArrayList<GoodsEntity>) -> Unit = {}

    fun setOnPropertiesClickListener(onPropertiesClickListener: (goodsEntity: GoodsEntity, currentSkuCode: String?, count: UInt, block: (SkuEntity, Int) -> Unit) -> Unit) {
        this.onPropertiesClickListener = onPropertiesClickListener
    }

    fun setOnItemDataChangeListener(onItemDataChangeListener: (arrayList: ArrayList<GoodsEntity>) -> Unit) {
        this.onItemDataChangeListener = onItemDataChangeListener
    }

    fun setOnRenderCallbackListener(onRenderCallbackListener: (arrayList: ArrayList<GoodsEntity>) -> Unit) {
        this.onRenderCallbackListener = onRenderCallbackListener
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return Holder(
            LibMarketAdapterCustomWebOneKeyPurchaseDialogBinding.inflate(
                LayoutInflater.from(
                    parent.context
                ), parent, false
            )
        )
    }

    fun getArrayList(): ArrayList<GoodsEntity> = arrayList

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val bean = arrayList[position]
        if (holder is Holder) {
            val skuEntity = if (bean.exts.size > 1) {
                val currentSelectIndex = bean.oneKeyPurchaseEntity.currentSelectIndex
                if (-1 == currentSelectIndex) {
                    null
                } else {
                    bean.exts[currentSelectIndex]
                }
            } else if (bean.exts.size == 1) {
                bean.exts[0]
            } else {
                null
            }

            holder.binding.libMarketAdapterCustomOneKeyPurchaseDialogActivityView.visibility = View.GONE
            holder.binding.libMarketAdapterCustomOneKeyPurchaseDialogStepView.visibility = View.GONE
            holder.binding.libMarketAdapterCustomOneKeyPurchaseDialogPresaleStatus.visibility = View.GONE
            holder.binding.libMarketAdapterCustomOneKeyPurchaseDialogShortage.visibility = View.GONE
            holder.binding.libMarketAdapterCustomOneKeyPurchaseDialogHaltSales.visibility = View.GONE
            holder.binding.libMarketAdapterCustomOneKeyPurchaseDialogMoneySymbol.visibility = View.GONE
            holder.binding.libMarketAdapterCustomOneKeyPurchaseDialogMoney.visibility = View.GONE
            holder.binding.libMarketAdapterCustomOneKeyPurchaseDialogAuthor.visibility = View.GONE
            holder.binding.libMarketAdapterCustomOneKeyPurchaseDialogPress.visibility = View.GONE

            with(holder.binding.libMarketAdapterCustomOneKeyPurchaseDialogMoney) {
                text = if (null == skuEntity) {
                    /* 当下标为-1时表示该商品存在多规格但未选中 */
                    val minPrice = bean.minSalePrice
                    val maxPrice = bean.maxSalePrice
                    if (minPrice == maxPrice) {
                        String.format("%s", minPrice)
                    } else {
                        String.format("%s-%s", minPrice, maxPrice)
                    }
                } else {
                    String.format(Locale.CHINA, "%.2f", skuEntity.salePrice)
                }

                if (text.isNotEmpty()) {
                    holder.binding.libMarketAdapterCustomOneKeyPurchaseDialogMoneySymbol.visibility = View.VISIBLE
                    visibility = View.VISIBLE
                } else {
                    holder.binding.libMarketAdapterCustomOneKeyPurchaseDialogMoneySymbol.visibility = View.GONE
                    visibility = View.GONE
                }
            }

            with(holder.binding.libMarketAdapterCustomOneKeyPurchaseDialogActivityView) {
                ProductActivityUtil.setProductActivities(this, bean.goodsActivityDTOS)
                visibility =
                    if (0 == bean.goodsActivityDTOS.size) {
                        View.GONE
                    } else {
                        View.VISIBLE
                    }
            }

            holder.binding.libMarketAdapterCustomOneKeyPurchaseDialogTitle.apply {
                //文章详情、视频详情一键购买商品列表 特色标签处理（标签已处理)
                val productName = bean.appShowName
                text = if (bean.spuSubjectTag != null) {
                    //添加标签
                    buildSpannedString {
                        if (bean.spuSubjectTag?.hasSisypheMade == true) {
                            //西西弗出品
                            append(
                                " ", CenterImageSpan(
                                    context, BitmapFactory.decodeResource(
                                        context.resources,
                                        com.sisyphe.framework.R.drawable.lib_framework_sisyphe_book_content_large_product,
                                        BitmapFactory.Options()
                                    )
                                ), Spannable.SPAN_INCLUSIVE_EXCLUSIVE
                            )
                        } else if (bean.spuSubjectTag?.hasExclusiveCultural == true) {
                            //独家文创
                            append(
                                " ", CenterImageSpan(
                                    context, BitmapFactory.decodeResource(
                                        context.resources,
                                        com.sisyphe.framework.R.drawable.lib_framework_sisyphe_book_content_large_culture,
                                        BitmapFactory.Options()
                                    )
                                ), Spannable.SPAN_INCLUSIVE_EXCLUSIVE
                            )
                        } else if (bean.spuSubjectTag?.hasExclusiveChannel == true) {
                            //独家渠道
                            append(
                                " ", CenterImageSpan(
                                    context, BitmapFactory.decodeResource(
                                        context.resources,
                                        com.sisyphe.framework.R.drawable.lib_framework_sisyphe_book_content_large_channel,
                                        BitmapFactory.Options()
                                    )
                                ), Spannable.SPAN_INCLUSIVE_EXCLUSIVE
                            )
                        }
                        //添加商品名称
                        append("  $productName")
                    }
                } else {
                    buildSpannedString {
                        //展示预售标签
                        append("$productName")
                    }
                }

                maxLines = if (bean.spuType == 3) {
                    1
                } else {
                    2
                }
            }

            with(holder.binding.libMarketAdapterCustomOneKeyPurchaseDialogSkuProperties) {
                if (null == skuEntity) {
                    text = String.format("%s", "请选择规格")
                    visibility = View.VISIBLE
                } else {
                    if (bean.exts.size > 1) {
                        text = String.format("%s", skuEntity.primaryProperty)
                        visibility = View.VISIBLE
                    } else {
                        visibility = View.GONE
                    }
                }

                setRepeatClickListener {
                    onPropertiesClickListener.invoke(
                        bean,
                        skuEntity?.skuCode,
                        bean.oneKeyPurchaseEntity.currentNumber
                    ) { skuEntity, currentCount ->
                        /* 使用选中的skuEntity和列表的skuEntity匹配，算出当前选中的是第几个规格 */
                        bean.exts.forEachIndexed { index, it ->
                            if (skuEntity.skuCode == it.skuCode) {
                                bean.oneKeyPurchaseEntity.currentSelectIndex = index
                                bean.oneKeyPurchaseEntity.currentNumber = currentCount.toUInt()
                                bean.appImgUrl = skuEntity.imgUrl
                            }
                        }
                        /* 选择完属性后默认选中该商品 */
                        bean.oneKeyPurchaseEntity.checkButtonStatus =
                            GoodsEntity.CheckButtonStatus.CHECKED
                        /* 选择完属性后通知外部重新计算商品总价和数量 */
                        onItemDataChangeListener.invoke(arrayList)
                        notifyItemChanged(position)
                    }
                }
            }

            with(holder.binding.libMarketAdapterCustomOneKeyPurchaseDialogCover) {
                setImageUrl(
                    url = if (skuEntity?.imgUrl.isNullOrEmpty()) {
                        bean.appImgUrl
                    } else {
                        skuEntity?.imgUrl
                    },
                    localDrawableRes = null,
                    spuType = bean.spuType,
                    placeDrawableRes = null,
                    errorDrawableRes = null
                )
                setShowPresale(false)
                bean.spuSubjectTag?.let { setShowOperateTag(isShow = true, tagBean = it) }
                if (bean.spuType == 3) {
                    setBookRatio(1f)
                } else {
                    setBookRatio()
                }
            }
            with(holder.binding.libMarketAdapterCustomOneKeyPurchaseDialogAuthor) {
                text = bean.authorAdapter.appendAuthorName()
                visibility = if (bean.authorAdapter.isNotEmpty() && bean.spuType == 1) {
                    View.VISIBLE
                } else {
                    View.GONE
                }
            }

            with(holder.binding.libMarketAdapterCustomOneKeyPurchaseDialogPress) {
                val pressName = bean.pressInfo.pressName
                text = String.format("%s", pressName)
                visibility = if (pressName.isNotEmpty() && bean.spuType == 1) {
                    View.VISIBLE
                } else {
                    View.GONE
                }
            }

            if (0 == skuEntity?.appChannelOpen) {
                /* App销售渠道未开放 */
                with(holder.binding.libMarketAdapterCustomOneKeyPurchaseDialogSelectButton) {
                    setRepeatClickListener { }
                    this.setImageResource(R.mipmap.lib_market_ic_selected_d)
                    bean.oneKeyPurchaseEntity.checkButtonStatus = GoodsEntity.CheckButtonStatus.UNAVAILABLE
                }
                with(holder.binding.libMarketAdapterCustomOneKeyPurchaseDialogPresaleStatus) {
                    setDrawableRes(
                        rightDrawableRes = if (comeFromType != IOneKeyAddCartDialogGlue.ComeFromType.CUSTOM_PAGE) {
                            R.drawable.lib_framework_ic_load_more_yellow
                        } else {
                            null
                        }
                    )
                    visibility = View.VISIBLE
                    text = String.format("%s", "暂未开售")
                    setRepeatClickListener {
                        if (comeFromType != IOneKeyAddCartDialogGlue.ComeFromType.CUSTOM_PAGE) {
                            jumpGoodsDetails(
                                spuCode = bean.spuCode,
                                sourceFrom = comeFromType?.describe + "一键加购"
                            )
                        }
                    }
                }
            } else if (0 == bean.spuPublishStatus) {
                /* 已下架 */
                with(holder.binding.libMarketAdapterCustomOneKeyPurchaseDialogSelectButton) {
                    setRepeatClickListener { }
                    this.setImageResource(R.mipmap.lib_market_ic_selected_d)
                    bean.oneKeyPurchaseEntity.checkButtonStatus =
                        GoodsEntity.CheckButtonStatus.UNAVAILABLE
                }

                with(holder.binding.libMarketAdapterCustomOneKeyPurchaseDialogCover) {
                    setImageUrl(
                        url = "",
                        localDrawableRes = null,
                        spuType = bean.spuType,
                        placeDrawableRes = null,
                        errorDrawableRes = null
                    )
                    setShowPresale(false)
                    bean.spuSubjectTag?.let { setShowOperateTag(isShow = true, tagBean = it) }
                    if (bean.spuType == 3) {
                        setBookRatio(1f)
                    } else {
                        setBookRatio()
                    }
                }
                with(holder.binding.libMarketAdapterCustomOneKeyPurchaseDialogShortage) {
                    visibility = View.VISIBLE
                    text = String.format("%s", "已失效")
                }
            } else if (bean.ifSoldOut == true) {
                /* 缺货 */
                with(holder.binding.libMarketAdapterCustomOneKeyPurchaseDialogSelectButton) {
                    setRepeatClickListener { }
                    this.setImageResource(R.mipmap.lib_market_ic_selected_d)
                    bean.oneKeyPurchaseEntity.checkButtonStatus =
                        GoodsEntity.CheckButtonStatus.UNAVAILABLE
                }
                holder.binding.libMarketAdapterCustomOneKeyPurchaseDialogSkuProperties.apply {
                    visibility = View.GONE
                }

                with(holder.binding.libMarketAdapterCustomOneKeyPurchaseDialogShortage) {
                    visibility = View.VISIBLE
                    text = String.format("%s", "缺货")
                }
            } else {
                if (0 == skuEntity?.onSale || 2 == skuEntity?.onSale) {
                    /* 未开售 || 已停售 || app渠道未开启 */
                    //未开售（停售显示未开售）
                    with(holder.binding.libMarketAdapterCustomOneKeyPurchaseDialogSelectButton) {
                        setRepeatClickListener { }
                        this.setImageResource(R.mipmap.lib_market_ic_selected_d)
                        bean.oneKeyPurchaseEntity.checkButtonStatus =
                            GoodsEntity.CheckButtonStatus.UNAVAILABLE
                    }

                    if (0 == skuEntity.onSale) {
                        /* 未开售 */
                        with(holder.binding.libMarketAdapterCustomOneKeyPurchaseDialogPresaleStatus) {
                            setDrawableRes(
                                rightDrawableRes = if (comeFromType != IOneKeyAddCartDialogGlue.ComeFromType.CUSTOM_PAGE) {
                                    R.drawable.lib_framework_ic_load_more_yellow
                                } else {
                                    null
                                }
                            )
                            visibility = View.VISIBLE
                            text = String.format("%s", "暂未开售")
                            setRepeatClickListener {
                                if (comeFromType != IOneKeyAddCartDialogGlue.ComeFromType.CUSTOM_PAGE) {
                                    jumpGoodsDetails(
                                        spuCode = bean.spuCode,
                                        sourceFrom = comeFromType?.describe + "一键加购"
                                    )
                                }
                            }
                        }
                    } else {
                        holder.binding.libMarketAdapterCustomOneKeyPurchaseDialogHaltSales.apply {
                            setDrawableRes(
                                rightDrawableRes = if (comeFromType != IOneKeyAddCartDialogGlue.ComeFromType.CUSTOM_PAGE) {
                                    R.drawable.lib_framework_ic_go_gray_10
                                } else {
                                    null
                                }
                            )
                            visibility = View.VISIBLE
                            text = String.format(
                                "%s",
                                if (skuEntity.onSaleCopyrighting.isNullOrEmpty()) {
                                    "暂未开售"
                                } else {
                                    skuEntity.onSaleCopyrighting
                                }
                            )
                            setRepeatClickListener {
                                if (comeFromType != IOneKeyAddCartDialogGlue.ComeFromType.CUSTOM_PAGE) {
                                    jumpGoodsDetails(
                                        spuCode = bean.spuCode,
                                        sourceFrom = comeFromType?.describe + "一键加购"
                                    )
                                }
                            }
                        }
                    }
                } else {
                    /* 已开售 */
                    if (0 == bean.spuAdvanceSale) {
                        /* 非预售 */
                        if (null == skuEntity) {
                            with(holder.binding.libMarketAdapterCustomOneKeyPurchaseDialogSelectButton) {
                                setRepeatClickListener {
                                    context.toast("请选择规格")
                                }
                                this.setImageResource(R.drawable.lib_market_ic_selected_n)
                                bean.oneKeyPurchaseEntity.checkButtonStatus =
                                    GoodsEntity.CheckButtonStatus.UNCHECKED_WITHOUT_PROPERTIES
                            }
                        } else {
                            with(holder.binding.libMarketAdapterCustomOneKeyPurchaseDialogSelectButton) {
                                setRepeatClickListener {
                                    when (bean.oneKeyPurchaseEntity.checkButtonStatus) {
                                        GoodsEntity.CheckButtonStatus.CHECKED -> {
                                            bean.oneKeyPurchaseEntity.checkButtonStatus =
                                                GoodsEntity.CheckButtonStatus.UNCHECKED
                                        }

                                        GoodsEntity.CheckButtonStatus.UNCHECKED -> {
                                            bean.oneKeyPurchaseEntity.checkButtonStatus =
                                                GoodsEntity.CheckButtonStatus.CHECKED
                                        }

                                        GoodsEntity.CheckButtonStatus.UNAVAILABLE -> {

                                        }

                                        GoodsEntity.CheckButtonStatus.UNCHECKED_WITHOUT_PROPERTIES -> {

                                        }
                                    }
                                    onItemDataChangeListener.invoke(arrayList)
                                    notifyItemChanged(position)
                                }
                                when (bean.oneKeyPurchaseEntity.checkButtonStatus) {
                                    GoodsEntity.CheckButtonStatus.CHECKED -> {
                                        this.setImageResource(R.drawable.lib_market_ic_selected_s)
                                    }

                                    GoodsEntity.CheckButtonStatus.UNCHECKED -> {
                                        this.setImageResource(R.drawable.lib_market_ic_selected_n)
                                    }

                                    GoodsEntity.CheckButtonStatus.UNAVAILABLE -> {

                                    }

                                    GoodsEntity.CheckButtonStatus.UNCHECKED_WITHOUT_PROPERTIES -> {
                                        this.setImageResource(R.drawable.lib_market_ic_selected_n)
                                    }
                                }
                            }

                            with(holder.binding.libMarketAdapterCustomOneKeyPurchaseDialogAuthor) {
                                text = bean.authorAdapter.appendAuthorName()
                                visibility = if (bean.authorAdapter.isNotEmpty() && bean.spuType == 1) {
                                    View.VISIBLE
                                } else {
                                    View.GONE
                                }
                            }

                            with(holder.binding.libMarketAdapterCustomOneKeyPurchaseDialogPress) {
                                val pressName = bean.pressInfo.pressName
                                text = String.format("%s", pressName)
                                visibility = if (pressName.isNotEmpty() && bean.spuType == 1) {
                                    View.VISIBLE
                                } else {
                                    View.GONE
                                }
                            }

                            holder.binding.libMarketAdapterCustomOneKeyPurchaseDialogStepView.visibility = View.VISIBLE
                        }
                    } else {
                        /* 预售 */
                        if (null == skuEntity) {
                            with(holder.binding.libMarketAdapterCustomOneKeyPurchaseDialogSelectButton) {
                                setRepeatClickListener {
                                    context.toast("请选择规格")
                                }
                                this.setImageResource(R.drawable.lib_market_ic_selected_n)
                                bean.oneKeyPurchaseEntity.checkButtonStatus =
                                    GoodsEntity.CheckButtonStatus.UNCHECKED_WITHOUT_PROPERTIES
                            }
                        } else {
                            if (0 == skuEntity.advanceStatus) {
                                /* 预售未开始 */
                                with(holder.binding.libMarketAdapterCustomOneKeyPurchaseDialogSelectButton) {
                                    setRepeatClickListener {
                                    }
                                    this.setImageResource(R.mipmap.lib_market_ic_selected_d)
                                    bean.oneKeyPurchaseEntity.checkButtonStatus =
                                        GoodsEntity.CheckButtonStatus.UNAVAILABLE
                                }

                                with(holder.binding.libMarketAdapterCustomOneKeyPurchaseDialogAuthor) {
                                    text = bean.authorAdapter.appendAuthorName()
                                    visibility = if (bean.authorAdapter.isNotEmpty() && bean.spuType == 1) {
                                        View.VISIBLE
                                    } else {
                                        View.GONE
                                    }
                                }

                                with(holder.binding.libMarketAdapterCustomOneKeyPurchaseDialogPress) {
                                    val pressName = bean.pressInfo.pressName
                                    text = String.format("%s", pressName)
                                    visibility = if (pressName.isNotEmpty() && bean.spuType == 1) {
                                        View.VISIBLE
                                    } else {
                                        View.GONE
                                    }
                                }
                                if (comeFromType == IOneKeyAddCartDialogGlue.ComeFromType.CUSTOM_PAGE) {
                                    holder.binding.libMarketAdapterCustomOneKeyPurchaseDialogShortage.apply {
                                        visibility = View.VISIBLE
                                        text = String.format("%s", "预售未开始")
                                    }
                                } else {
                                    with(holder.binding.libMarketAdapterCustomOneKeyPurchaseDialogPresaleStatus) {
                                        visibility = View.VISIBLE
                                        text = String.format("%s", "预售未开始")
                                        setRepeatClickListener {
                                            jumpGoodsDetails(
                                                spuCode = bean.spuCode,
                                                sourceFrom = comeFromType?.describe + "一键加购"
                                            )
                                        }
                                    }
                                }
                            } else {
                                /* 预售中 */
                                with(holder.binding.libMarketAdapterCustomOneKeyPurchaseDialogSelectButton) {
                                    setRepeatClickListener {
                                        when (bean.oneKeyPurchaseEntity.checkButtonStatus) {
                                            GoodsEntity.CheckButtonStatus.CHECKED -> {
                                                bean.oneKeyPurchaseEntity.checkButtonStatus =
                                                    GoodsEntity.CheckButtonStatus.UNCHECKED
                                            }

                                            GoodsEntity.CheckButtonStatus.UNCHECKED -> {
                                                bean.oneKeyPurchaseEntity.checkButtonStatus =
                                                    GoodsEntity.CheckButtonStatus.CHECKED
                                            }

                                            GoodsEntity.CheckButtonStatus.UNAVAILABLE -> {

                                            }

                                            GoodsEntity.CheckButtonStatus.UNCHECKED_WITHOUT_PROPERTIES -> {

                                            }
                                        }
                                        onItemDataChangeListener.invoke(arrayList)
                                        notifyItemChanged(position)
                                    }
                                    when (bean.oneKeyPurchaseEntity.checkButtonStatus) {
                                        GoodsEntity.CheckButtonStatus.CHECKED -> {
                                            this.setImageResource(R.drawable.lib_market_ic_selected_s)
                                        }

                                        GoodsEntity.CheckButtonStatus.UNCHECKED -> {
                                            this.setImageResource(R.drawable.lib_market_ic_selected_n)
                                        }

                                        GoodsEntity.CheckButtonStatus.UNAVAILABLE -> {

                                        }

                                        GoodsEntity.CheckButtonStatus.UNCHECKED_WITHOUT_PROPERTIES -> {
                                            this.setImageResource(R.drawable.lib_market_ic_selected_n)
                                        }
                                    }
                                }

                                with(holder.binding.libMarketAdapterCustomOneKeyPurchaseDialogAuthor) {
                                    text = bean.authorAdapter.appendAuthorName()
                                    visibility = if (bean.authorAdapter.isNotEmpty() && bean.spuType == 1) {
                                        View.VISIBLE
                                    } else {
                                        View.GONE
                                    }
                                }

                                with(holder.binding.libMarketAdapterCustomOneKeyPurchaseDialogPress) {
                                    val pressName = bean.pressInfo.pressName
                                    text = String.format("%s", pressName)
                                    visibility = if (pressName.isNotEmpty() && bean.spuType == 1) {
                                        View.VISIBLE
                                    } else {
                                        View.GONE
                                    }
                                }
                                holder.binding.libMarketAdapterCustomOneKeyPurchaseDialogStepView.visibility = View.VISIBLE
                            }
                        }
                    }
                }

                with(holder.binding.libMarketAdapterCustomOneKeyPurchaseDialogCover) {
                    setImageUrl(
                        url = if (skuEntity?.imgUrl.isNullOrEmpty()) {
                            bean.appImgUrl
                        } else {
                            skuEntity?.imgUrl
                        },
                        localDrawableRes = null,
                        spuType = bean.spuType,
                        placeDrawableRes = null,
                        errorDrawableRes = null
                    )
//                    setShowPresale(0 != bean.spuAdvanceSale)

                    // 文章详情、视频详情一键购买商品列表 运营标签处理（标签已处理)
                    bean.spuSubjectTag?.let { setShowOperateTag(isShow = true, tagBean = it) }
                    if (bean.spuType == 3) {
                        setBookRatio(1f)
                    } else {
                        setBookRatio()
                    }
                }

//                holder.binding.libMarketAdapterCustomOneKeyPurchaseDialogMoneySymbol.visibility =
//                    View.VISIBLE
//                holder.binding.libMarketAdapterCustomOneKeyPurchaseDialogMoney.visibility =
//                    View.VISIBLE
                with(holder.binding.libMarketAdapterCustomOneKeyPurchaseDialogStepView) {
                    setNotify(true)
                    enableEditor(true)
                    when {
                        bean.ifSoldOut == true -> {
                            //缺货判断（缺货显示1，不能编辑）
                            setMax(1)
                            setMin(1)
                        }

                        skuEntity?.stockAmount == 0 -> {
                            setMax(0)
                            setMin(0)
                        }

                        else -> {
                            setMax(
                                if (CommonConstant.BUY_LIMIT_COUNT >= (skuEntity?.stockAmount
                                        ?: 0)
                                ) skuEntity?.stockAmount ?: 0 else CommonConstant.BUY_LIMIT_COUNT
                            )
                            setMin(1)
                        }
                    }
                    text(bean.oneKeyPurchaseEntity.currentNumber.toInt())
                    setOnCounterListener(
                        onSub = {
                        },
                        onAdd = {
                        },
                        onEdit = {
                            bean.oneKeyPurchaseEntity.currentNumber = it.toUInt()
                            onItemDataChangeListener.invoke(arrayList)
                        }
                    )
                }
            }
            //处理预售
            holder.binding.libMarketAdapterCustomOneKeyPurchaseDialogPresale.apply {
                visibility = if (0 != bean.spuAdvanceSale) {
                    View.VISIBLE
                } else {
                    View.GONE
                }
            }
        }
    }

    override fun getItemCount(): Int {
        return arrayList.size
    }

    inner class Holder(val binding: LibMarketAdapterCustomWebOneKeyPurchaseDialogBinding) :
        ViewHolder(binding.root)

    fun insert(arrayList: ArrayList<GoodsEntity>) {
        this.arrayList.apply {
            clear()
            addAll(arrayList)
        }

        this.arrayList.forEach {
            if (it.exts.size > 1) {
                it.oneKeyPurchaseEntity.currentSelectIndex = -1
            } else {
                it.oneKeyPurchaseEntity.currentSelectIndex = 0
            }
        }

        this.arrayList.forEach {
            if (0 == it.spuPublishStatus || 0 == it.onSaleStatus || it.ifSoldOut == true) {
                /* 下架、 缺货 、未开售 */
                it.oneKeyPurchaseEntity.checkButtonStatus =
                    GoodsEntity.CheckButtonStatus.UNAVAILABLE
            } else {
                if (-1 == it.oneKeyPurchaseEntity.currentSelectIndex && it.ifSoldOut != true && 0 != it.spuPublishStatus) {
                    //排除单规格，已失效和缺货
                    /* 未选择规格 */
                    it.oneKeyPurchaseEntity.checkButtonStatus =
                        GoodsEntity.CheckButtonStatus.UNCHECKED_WITHOUT_PROPERTIES
                } else {
                    if (0 == it.exts[0].advanceSale) {
                        /* 非预售 */
                        it.oneKeyPurchaseEntity.checkButtonStatus =
                            GoodsEntity.CheckButtonStatus.CHECKED
                    } else {
                        if (0 == it.exts[0].advanceStatus) {
                            /* 预售未开始 */
                            it.oneKeyPurchaseEntity.checkButtonStatus =
                                GoodsEntity.CheckButtonStatus.UNAVAILABLE
                        } else {
                            /* 预售中 */
                            it.oneKeyPurchaseEntity.checkButtonStatus =
                                GoodsEntity.CheckButtonStatus.CHECKED
                        }
                    }
                }
            }
        }

        onRenderCallbackListener.invoke(this.arrayList)
        onItemDataChangeListener.invoke(this.arrayList)

        notifyItemRangeChanged(0, arrayList.size)
    }

    fun isHighAllLegallyItem(isHigh: Boolean) {
        if (isHigh) {
            this.arrayList.filter { GoodsEntity.CheckButtonStatus.UNCHECKED == it.oneKeyPurchaseEntity.checkButtonStatus && -1 != it.oneKeyPurchaseEntity.currentSelectIndex }
                .forEach {
                    it.oneKeyPurchaseEntity.checkButtonStatus =
                        GoodsEntity.CheckButtonStatus.CHECKED
                }
        } else {
            this.arrayList.filter { GoodsEntity.CheckButtonStatus.CHECKED == it.oneKeyPurchaseEntity.checkButtonStatus }
                .forEach {
                    it.oneKeyPurchaseEntity.checkButtonStatus =
                        GoodsEntity.CheckButtonStatus.UNCHECKED
                }
        }

        onRenderCallbackListener.invoke(this.arrayList)
        onItemDataChangeListener.invoke(this.arrayList)

        notifyItemRangeChanged(0, arrayList.size)
    }
}