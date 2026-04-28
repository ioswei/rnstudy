package com.sisyphe.user.activity.card.adapter

import android.annotation.SuppressLint
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.graphics.Color
import android.os.Handler
import android.util.TypedValue
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.ViewTreeObserver
import android.view.animation.Animation
import android.view.animation.Transformation
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.res.ResourcesCompat
import androidx.recyclerview.widget.RecyclerView
import com.alibaba.android.arouter.launcher.ARouter
import com.pocket.doraemon.screenWidth
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.databinding.LibFrameworkAdapterNoMoreDataBinding
import com.sisyphe.framework.image.loadSrcImage
import com.sisyphe.framework.utils.QRCodeCreate
import com.sisyphe.framework.utils.setDrawableRes
import com.sisyphe.framework.view.FailedView
import com.sisyphe.gaea.entity.StoredValueCardEntity
import com.sisyphe.gaea.entity.StoredValueCardRecordEntity
import com.sisyphe.toolkit.BigDecimalUtils
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.TimeUtil
import com.sisyphe.toolkit.roundPx
import com.sisyphe.toolkit.toast
import com.sisyphe.mobile.R
import com.sisyphe.user.activity.card.dialog.CardDetailEditDialog
import com.sisyphe.user.activity.card.dialog.FamilyCardDetailScreenDialog
import com.sisyphe.mobile.databinding.LibUserAdapterCardDetailBinding
import com.sisyphe.mobile.databinding.LibUserAdapterCardNullBinding
import com.sisyphe.mobile.databinding.LibUserAdapterCardRecordBinding
import com.sisyphe.mobile.databinding.LibUserAdapterCardSetBinding
import com.sisyphe.mobile.databinding.LibUserAdapterCardTitleBinding
import com.sisyphe.mobile.databinding.LibUserWindowValueCardScreenItemBinding

/**
 * 储值卡记录
 */
class CardDetailAdapter(val activity: AppCompatActivity, val mScreenBlock: (StoredValueCardEntity, isQueryAll: Boolean) -> Unit) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private var mContext: Context? = null
    var storedValueCard: StoredValueCardEntity? = StoredValueCardEntity()
    private var cardDetailSetEntity: CardDetailSetEntity? = CardDetailSetEntity()
    var storedValueCardRecords: MutableList<StoredValueCardRecordEntity>? = mutableListOf()
    var isNoMore = false
    private var allList: MutableList<Any> = mutableListOf()
    private var lookNumberDialog: CardDetailEditDialog? = null
    private var backBlock: ((Int) -> Unit)? = null

    private val screenValueCardList = mutableListOf<StoredValueCardEntity>()

    private var familyCardDetailScreenDialog: FamilyCardDetailScreenDialog? = null

    //亲情卡开关
    private var isFamilyCardEnable = false

    fun setScreenValueCard(cardList: MutableList<StoredValueCardEntity>) {
        screenValueCardList.clear()
        screenValueCardList.addAll(cardList)
    }


    override fun getItemCount(): Int {
        allList.clear()
        storedValueCard?.let {
            allList.add(it)
            cardDetailSetEntity?.cardEntity = it
        }
        cardDetailSetEntity?.let {
            it.cardEntity = storedValueCard
            allList.add(it)
        }
        allList.add(ITEM_TITLE)
        if (!storedValueCardRecords.isNullOrEmpty()) {
            storedValueCardRecords?.let {
                allList.addAll(it)
            }
        } else {
            allList.add(ITEM_NULL)
        }
        if (isNoMore) {
            allList.add(ITEM_NO_MORE)
        }
        return allList.size
    }

    override fun getItemViewType(position: Int): Int {
        return when (allList[position]) {
            is StoredValueCardEntity -> ITEM_CARD
            is CardDetailSetEntity -> ITEM_SET
            is StoredValueCardRecordEntity -> ITEM_RECORD
            is Int -> allList[position] as Int
            else -> ITEM_RECORD
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        mContext = parent.context
        return when (viewType) {
            ITEM_CARD -> {
                CardViewHolder(
                    LibUserAdapterCardDetailBinding.inflate(
                        LayoutInflater.from(parent.context),
                        parent,
                        false
                    )
                )
            }

            ITEM_TITLE -> {
                CardTitleViewHolder(
                    LibUserAdapterCardTitleBinding.inflate(
                        LayoutInflater.from(
                            parent.context
                        ), parent, false
                    )
                )
            }

            ITEM_RECORD -> {
                CardRecordViewHolder(
                    LibUserAdapterCardRecordBinding.inflate(
                        LayoutInflater.from(
                            parent.context
                        ), parent, false
                    )
                )
            }

            ITEM_NULL -> {
                CardNullViewHolder(
                    LibUserAdapterCardNullBinding.inflate(
                        LayoutInflater.from(parent.context),
                        parent,
                        false
                    )
                )
            }

            ITEM_NO_MORE -> {
                CardNoMoreViewHolder(
                    LibFrameworkAdapterNoMoreDataBinding.inflate(
                        LayoutInflater.from(
                            parent.context
                        ), parent, false
                    )
                )
            }

            ITEM_SET -> {
                CardSetViewHolder(
                    LibUserAdapterCardSetBinding.inflate(
                        LayoutInflater.from(parent.context),
                        parent,
                        false
                    )
                )
            }

            else -> {
                CardRecordViewHolder(
                    LibUserAdapterCardRecordBinding.inflate(
                        LayoutInflater.from(
                            parent.context
                        ), parent, false
                    )
                )
            }
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        when (getItemViewType(position)) {
            ITEM_CARD -> {
                bindingCard(holder as CardViewHolder, position)
            }

            ITEM_RECORD -> {
                bindingCardRecord(holder as CardRecordViewHolder, position)
            }

            ITEM_NULL -> {
                bindingCardNull(holder as CardNullViewHolder, position)
            }

            ITEM_NO_MORE -> {
                bindingCardNoMore(holder as CardNoMoreViewHolder)
            }

            ITEM_SET -> {
                bindingCardSet(holder as CardSetViewHolder, position)
            }

            ITEM_TITLE -> {
                if (holder is CardTitleViewHolder) {
                    holder.binding.libUserAdapterDetailRecordScreen.apply {
                        visibility = if ((storedValueCard?.subValueCardDetailDTOList?.size ?: 0) > 0) {
                            View.VISIBLE
                        } else {
                            View.GONE
                        }
                        setRepeatClickListener {
                            familyCardDetailScreenDialog = FamilyCardDetailScreenDialog(screenValueCardList, block = { _, item, name ->
                                val isQueryAll = name == "全部"
                                val tagVal = holder.binding.libUserAdapterDetailRecordScreen.tag
                                if (tagVal != null && tagVal == item.certificateCode) {
                                    //不处理
                                } else {
                                    mScreenBlock.invoke(item, isQueryAll)
                                }

                                holder.binding.libUserAdapterDetailRecordScreen.apply {
                                    text = name
                                    tag = item.certificateCode
                                }
                            })
                            familyCardDetailScreenDialog?.show(activity.supportFragmentManager, "familyScreenDialog")
                        }
                    }
                }
            }
        }


    }

    /**
     * 合并处理已领取和待领取的亲情卡数据
     */
    private fun dealFamilyCardData(item: StoredValueCardEntity): MutableList<StoredValueCardEntity> {
        //融合处理的亲情卡数据
        val fusionFamilyCardList = mutableListOf<StoredValueCardEntity>()
        //已领取的亲情卡
        val actionFamilyCardList = item.subValueCardDetailDTOList
        actionFamilyCardList.forEach { it.isGetFamilyCard = true }
        //待领取的亲情卡
        val unActionFamilyCardList = item.awaitGetValueCardDetailDTOList
        fusionFamilyCardList.addAll(actionFamilyCardList)
        if (unActionFamilyCardList != null) {
            fusionFamilyCardList.addAll(unActionFamilyCardList)
        }
        return fusionFamilyCardList
    }

    private fun dealFamilyCardShowName(cardNameView: TextView, bean: StoredValueCardEntity) {
        cardNameView.apply {
            visibility = View.VISIBLE
            if (bean.isGetFamilyCard) {
                if (bean.subAccountRealName == "") {
                    val certificateCode = bean.certificateCode
                    if ((certificateCode?.length ?: 0) > 0) {
                        val start = (certificateCode?.length ?: 0) - 4
                        val end = certificateCode?.length ?: 0
                        val desc = "****${certificateCode?.substring(start, end)}"
                        text = desc
                    }

                } else {
                    text = bean.subAccountRealName
                }
            } else {
                text = "待领取"
            }
        }
    }

    private fun bindingCard(holder: CardViewHolder, position: Int) {
        if (allList[position] is StoredValueCardEntity) {
            holder.setData()
            val item: StoredValueCardEntity = allList[position] as StoredValueCardEntity

//            holder.binding.libUserAdapterDetailCardFamilyContainer.apply {
//                visibility = if (item.cardType == "GIFT_CARD") {
//                    View.GONE
//                } else {
//                    View.VISIBLE
//                }
//            }

            //处理亲情卡数据
            val fusionFamilyCardList = dealFamilyCardData(item)
            val cardCount = fusionFamilyCardList.size
            holder.binding.libUserAdapterDetailCardFamilyContainerCount.apply {
                text = if (cardCount == 0) {
                    "还未赠送亲情卡"
                } else {
                    "已赠送 $cardCount 张亲情卡"
                }
            }
            holder.binding.libUserAdapterDetailCardFamilyCard1Name.visibility = View.GONE
            holder.binding.libUserAdapterDetailCardFamilyCard2Name.visibility = View.GONE
            holder.binding.libUserAdapterDetailCardFamilyCard3Name.visibility = View.GONE

            holder.binding.libUserAdapterDetailCardFamilyCard1.setImageResource(R.drawable.lib_user_shape_transparent)
            holder.binding.libUserAdapterDetailCardFamilyCard2.setImageResource(R.drawable.lib_user_shape_transparent)
            holder.binding.libUserAdapterDetailCardFamilyCard3.setImageResource(R.drawable.lib_user_shape_transparent)

            holder.binding.libUserAdapterDetailCardFamilyCard1.tag = null
            holder.binding.libUserAdapterDetailCardFamilyCard2.tag = null
            holder.binding.libUserAdapterDetailCardFamilyCard3.tag = null

            holder.binding.libUserAdapterDetailCardFamilyCard1.isEnabled = true
            holder.binding.libUserAdapterDetailCardFamilyCard2.isEnabled = true
            holder.binding.libUserAdapterDetailCardFamilyCard3.isEnabled = true
            fusionFamilyCardList.forEachIndexed { index, bean ->
                when (index) {
                    0 -> {
                        holder.binding.libUserAdapterDetailCardFamilyCard1.apply {
                            tag = bean
                            loadSrcImage(
                                url = bean.frontImgAddr ?: "",
                                placeResource = R.drawable.lib_framework_card_pld,
                                errorResource = R.drawable.lib_framework_card_pld
                            )
                            if (!bean.isGetFamilyCard) {
                                isEnabled = false
                            }
                        }
                        dealFamilyCardShowName(holder.binding.libUserAdapterDetailCardFamilyCard1Name, bean)
                    }

                    1 -> {
                        holder.binding.libUserAdapterDetailCardFamilyCard2.apply {
                            tag = bean
                            loadSrcImage(
                                url = bean.frontImgAddr ?: "",
                                placeResource = R.drawable.lib_framework_card_pld,
                                errorResource = R.drawable.lib_framework_card_pld
                            )
                            if (!bean.isGetFamilyCard) {
                                isEnabled = false
                            }
                        }
                        dealFamilyCardShowName(holder.binding.libUserAdapterDetailCardFamilyCard2Name, bean)
                    }

                    2 -> {
                        holder.binding.libUserAdapterDetailCardFamilyCard3.apply {
                            tag = bean
                            loadSrcImage(
                                url = bean.frontImgAddr ?: "",
                                placeResource = R.drawable.lib_framework_card_pld,
                                errorResource = R.drawable.lib_framework_card_pld
                            )
                            if (!bean.isGetFamilyCard) {
                                isEnabled = false
                            }
                        }
                        dealFamilyCardShowName(holder.binding.libUserAdapterDetailCardFamilyCard3Name, bean)
                    }
                }
            }

            holder.binding.libUserAdapterDetailCardFamilyCard1.setRepeatClickListener {
                if (holder.binding.libUserAdapterDetailCardFamilyCard1.tag != null) {
                    // 跳转亲情卡详情
                    val tag = holder.binding.libUserAdapterDetailCardFamilyCard1.tag
                    if (tag is StoredValueCardEntity) {
                        ARouter.getInstance().build(Router.ActivityScope.familyCardDetails).withString(
                            CommonConstant.BundleKey.STORED_VALUE_CARD_ID, tag.certificateCode
                        ).navigation()
                    }
                } else if (!item.canGiftingFamilyCard && item.detailQueryMode == "PRIMARY_QUERY_PRIMARY") {
                    mContext?.toast("卡片状态异常，无法赠送亲情卡")
                } else {
                    //弹窗显示开通亲情卡
                    backBlock?.invoke(CLICK_FAMILY)
                }
            }
            holder.binding.libUserAdapterDetailCardFamilyCard2.setRepeatClickListener {
                if (holder.binding.libUserAdapterDetailCardFamilyCard2.tag != null) {
                    // 跳转亲情卡详情
                    val tag = holder.binding.libUserAdapterDetailCardFamilyCard2.tag
                    if (tag is StoredValueCardEntity) {
                        ARouter.getInstance().build(Router.ActivityScope.familyCardDetails).withString(
                            CommonConstant.BundleKey.STORED_VALUE_CARD_ID, tag.certificateCode
                        ).navigation()
                    }
                } else if (!item.canGiftingFamilyCard && item.detailQueryMode == "PRIMARY_QUERY_PRIMARY") {
                    mContext?.toast("卡片状态异常，无法赠送亲情卡")
                } else {
                    //弹窗显示开通亲情卡
                    backBlock?.invoke(CLICK_FAMILY)
                }
            }
            holder.binding.libUserAdapterDetailCardFamilyCard3.setRepeatClickListener {
                if (holder.binding.libUserAdapterDetailCardFamilyCard3.tag != null) {
                    // 跳转亲情卡详情
                    val tag = holder.binding.libUserAdapterDetailCardFamilyCard3.tag
                    if (tag is StoredValueCardEntity) {
                        ARouter.getInstance().build(Router.ActivityScope.familyCardDetails).withString(
                            CommonConstant.BundleKey.STORED_VALUE_CARD_ID, tag.certificateCode
                        ).navigation()
                    }
                } else if (!item.canGiftingFamilyCard && item.detailQueryMode == "PRIMARY_QUERY_PRIMARY") {
                    mContext?.toast("卡片状态异常，无法赠送亲情卡")
                } else {
                    //弹窗显示开通亲情卡
                    backBlock?.invoke(CLICK_FAMILY)
                }
            }

            holder.binding.libUserAdapterDetailCardFamilyContainer.apply {
                visibility = if (isFamilyCardEnable && item.cardType != "GIFT_CARD") {
                    View.VISIBLE
                } else {
                    View.GONE
                }
            }

            holder.binding.libUserAdapterDetailCartEdit.apply {
                if (tag is Int) {
                    setImageDrawable(mContext?.resources?.let {
                        ResourcesCompat.getDrawable(
                            it,
                            tag as Int,
                            null
                        )
                    })
                }

            }


            holder.binding.libUserAdapterDetailCartBg.loadSrcImage(
                url = item.frontImgAddr ?: "",
                placeResource = R.drawable.lib_framework_card_pld,
                errorResource = R.drawable.lib_framework_card_pld,
            )
            holder.binding.libUserAdapterDetailCartMoney.text =
                BigDecimalUtils.formatPrice(item.balance)
            if ((item.certificateCode?.length ?: 0) > 16) {
                holder.binding.libUserAdapterDetailCartNumber.setTextSize(
                    TypedValue.COMPLEX_UNIT_DIP,
                    10f
                )
            } else {
                holder.binding.libUserAdapterDetailCartNumber.setTextSize(
                    TypedValue.COMPLEX_UNIT_DIP,
                    12f
                )
            }
            when (item.certificateType) {
                "ELECTRONIC_CARD" -> {
                    holder.binding.libUserAdapterDetailCartType.apply {
                        visibility = View.VISIBLE
                        text = "电子卡"
                    }
                }

                "ENTITY_CARD" -> {
                    holder.binding.libUserAdapterDetailCartType.apply {
                        visibility = View.VISIBLE
                        text = "实体卡"
                    }
                }

                else -> {
                    holder.binding.libUserAdapterDetailCartType.apply {
                        visibility = View.GONE
                    }
                }
            }
            item.certificateCode?.let {
                holder.binding.libUserAdapterDetailCartNumber.apply {
                    val tagVal = if (holder.binding.libUserAdapterDetailCartEdit.tag is Int) {
                        holder.binding.libUserAdapterDetailCartEdit.tag as Int
                    } else {
                        R.drawable.lib_user_ic_close_eye
                    }
                    text = if (tagVal == R.drawable.lib_user_ic_copy) {
                        it
                    } else {
                        when {
                            it.length == 2 -> {
                                "*${it.substring(it.length - 1)}"
                            }

                            it.length in 3..6 -> {
                                "${
                                    it.substring(0, it.length - 2).replace(Regex("[0-9]"), "*")
                                }${it.substring(it.length - 2)}"
                            }

                            it.length > 6 -> {
                                "${
                                    it.substring(0, it.length - 4).replace(Regex("[0-9]"), "*")
                                }${it.substring(it.length - 4)}"
                            }

                            else -> {
                                ""
                            }
                        }
                    }
                    isSelected = false
                }
            }
            if (item.certificateCode.isNullOrEmpty()) {
                holder.binding.libUserAdapterDetailCartBarCode.visibility = View.GONE
            } else {
                holder.binding.libUserAdapterDetailCartBarCode.visibility = View.VISIBLE
                holder.binding.libUserAdapterDetailCartBarCodeImageView.setImageBitmap(
                    QRCodeCreate.createBarCode(item.certificateCode)
                )
            }

            when {
                !item.controlDetails?.filter { str -> str == "BLOCK" }.isNullOrEmpty() -> {
                    holder.binding.libUserAdapterDetailCartHint.apply {
                        text = "该卡已被冻结，如需解冻请联系客服或前往门店联系工作人员"
                        visibility = View.VISIBLE
                        Handler().postDelayed({
                            requestFocus()
                        }, 200)
                    }
                }

                !item.controlDetails?.filter { str -> str == "LOCK" }.isNullOrEmpty() -> {
                    holder.binding.libUserAdapterDetailCartHint.apply {
                        text = "该卡已被锁定，如需解锁请点击下方功能按钮进行操作。"
                        visibility = View.VISIBLE
                        Handler().postDelayed({
                            requestFocus()
                        }, 200)
                    }
                }

                !item.controlDetails?.filter { str -> str == "LOSS" }.isNullOrEmpty() -> {
                    holder.binding.libUserAdapterDetailCartHint.apply {
                        text = "该卡已挂失，如需解除挂失请点击下方功能按钮进行操作。"
                        visibility = View.VISIBLE
                        Handler().postDelayed({
                            requestFocus()
                        }, 200)
                    }
                }

                else -> {
                    holder.binding.libUserAdapterDetailCartHint.visibility = View.GONE
                }
            }
            holder.binding.libUserAdapterDetailCartRule.visibility =
                if (item.content.isNullOrEmpty()) {
                    View.GONE
                } else {
                    holder.binding.libUserAdapterDetailCartRuleContent.text = item.content
                    View.VISIBLE
                }
            holder.binding.libUserAdapterDetailCartEdit.setRepeatClickListener {
                val tagVal = if (holder.binding.libUserAdapterDetailCartEdit.tag is Int) {
                    holder.binding.libUserAdapterDetailCartEdit.tag as Int
                } else {
                    R.drawable.lib_user_ic_close_eye
                }

                if (tagVal == R.drawable.lib_user_ic_copy) {
                    val cm =
                        mContext?.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                    val mClipData = ClipData.newPlainText("Label", item.certificateCode)
                    cm.setPrimaryClip(mClipData)
                    mContext?.toast("复制卡号成功")
                } else {
                    lookNumberDialog = CardDetailEditDialog(
                        CardDetailEditDialog.ShowType.SHOW_CARD_NUMBER,
                        item.certificateCode ?: ""
                    ) {
                        holder.binding.libUserAdapterDetailCartNumber.apply {
                            isSelected = true
                            text = item.certificateCode ?: ""
                        }
                        holder.binding.libUserAdapterDetailCartEdit.apply {
                            setImageDrawable(mContext?.resources?.let {
                                ResourcesCompat.getDrawable(
                                    it,
                                    R.drawable.lib_user_ic_copy,
                                    null
                                )
                            })
                            tag = R.drawable.lib_user_ic_copy
                        }
                        lookNumberDialog?.dismiss()
                    }
                    lookNumberDialog?.show(
                        (mContext as AppCompatActivity).supportFragmentManager,
                        "lookNumberDialog"
                    )
                }
            }
//            holder.binding.libUserAdapterDetailCartRuleLabel.setRepeatClickListener {
//                holder.binding.libUserAdapterDetailCartRuleContent.visibility =
//                    if (holder.binding.libUserAdapterDetailCartRuleContent.visibility == View.VISIBLE) {
//                        View.GONE
//                    } else {
//                        View.VISIBLE
//                    }
//            }
        }
    }

    @SuppressLint("SetTextI18n")
    private fun bindingCardRecord(holder: CardRecordViewHolder, position: Int) {
        if (allList[position] is StoredValueCardRecordEntity) {
            val item: StoredValueCardRecordEntity = allList[position] as StoredValueCardRecordEntity
            holder.binding.libUserAdapterDetailRecordTitle.text = item.titleName
            holder.binding.libUserAdapterDetailRecordMoney.text =
                BigDecimalUtils.formatPrice(item.amount)
            if ((item.flowDirection ?: "") == "FLOW_IN") {
                holder.binding.libUserAdapterDetailRecordMoneyLabel.text = "+"
                holder.binding.libUserAdapterDetailRecordMoneyLabel.setTextColor(Color.parseColor("#048726"))
                holder.binding.libUserAdapterDetailRecordMoney.setTextColor(Color.parseColor("#048726"))
            } else {
                holder.binding.libUserAdapterDetailRecordMoneyLabel.text = "-"
                holder.binding.libUserAdapterDetailRecordMoneyLabel.setTextColor(Color.parseColor("#E91231"))
                holder.binding.libUserAdapterDetailRecordMoney.setTextColor(Color.parseColor("#E91231"))
            }
            // 有原因&&是对应的类型
            if ((item.jobOperationType == "RECHARGE_ADJUSTMENT_INCREASED" ||
                        item.jobOperationType == "RECHARGE_ADJUSTMENT_REDUCED" ||
                        item.jobOperationType == "CONSUME_ADJUSTMENT_INCREASED" ||
                        item.jobOperationType == "CONSUME_ADJUSTMENT_REDUCED") &&
                !item.externalReasonStr.isNullOrEmpty()
            ) {
                holder.binding.libUserAdapterDetailRecordDescribe.text =
                    "调整原因：${item.externalReasonStr}"
            } else {
                holder.binding.libUserAdapterDetailRecordDescribe.visibility = View.GONE
            }
            holder.binding.libUserAdapterDetailRecordTime.text =
                item.createTime?.let { TimeUtil.getDateFromDate(it, "yyyy-MM-dd HH:mm:ss") }
            holder.binding.libUserAdapterDetailRecordBalance.text =
                "卡余额：${BigDecimalUtils.formatPrice(item.balance)} 元"
        }
    }

    private fun bindingCardNull(holder: CardNullViewHolder, position: Int) {
        holder.binding.libUserAdapterDetailNullContent.apply {
            setFailedDataTips("暂无明细")
            setFailedType(FailedView.FAILED_DATA)
            setViewBackGround(Color.parseColor("#00000000"))
        }
        holder.binding.root.setBackgroundColor(Color.parseColor("#00000000"))
    }

    private fun bindingCardNoMore(holder: CardNoMoreViewHolder) {
        holder.binding.libFrameworkAdapterNoMoreDataContent.text = "- 到底了 -"
    }

    private fun bindingCardSet(holder: CardSetViewHolder, position: Int) {
        val cardDetailSetEntity = allList[position]
        if (cardDetailSetEntity is CardDetailSetEntity) {
            cardDetailSetEntity.isSelect = true
            var realButtonNum = 0
            var showButtonNum = 0
            val buttonWidth = (screenWidth - 32f.roundPx() - 12f.roundPx()) / 2
            val showButtonMaxNum = if (cardDetailSetEntity.isSelect) {
                7
            } else {
                2
            }
            val cardEntity = cardDetailSetEntity.cardEntity
            holder.binding.libUserAdapterCardSetModifyPasswordCl.visibility = View.GONE
            holder.binding.libUserAdapterCardSetForgetPasswordCl.visibility = View.GONE
            holder.binding.libUserAdapterCardSetUnbindCl.visibility = View.GONE
            holder.binding.libUserAdapterCardSetLossCl.visibility = View.GONE
            holder.binding.libUserAdapterCardSetUnlockCl.visibility = View.GONE
            holder.binding.libUserAdapterCardSetRecordsCl.visibility = View.GONE

            if (cardEntity?.certificateStatus == "NORMAL") {
                if (cardEntity.controlDetails?.filter { str -> str == "BLOCK" }.isNullOrEmpty()) {
                    holder.binding.libUserAdapterCardSetModifyPasswordCl.apply {
                        layoutParams.width = buttonWidth
                        visibility = View.VISIBLE
                        showButtonNum += 1
                        realButtonNum += 1
                    }
                    holder.binding.libUserAdapterCardSetForgetPasswordCl.apply {
                        layoutParams.width = buttonWidth
                        visibility = View.VISIBLE
                        showButtonNum += 1
                        realButtonNum += 1
                    }
                }

                if (!cardEntity.controlDetails?.filter { str -> str == "LOCK" }.isNullOrEmpty() &&
                    cardEntity.controlDetails?.filter { str -> str == "BLOCK" }.isNullOrEmpty()
                ) {
                    /*锁定且非冻结*/
                    holder.binding.libUserAdapterCardSetUnlockCl.apply {
                        layoutParams.width = buttonWidth
                        visibility = if (showButtonNum < showButtonMaxNum) {
                            showButtonNum += 1
                            View.VISIBLE
                        } else {
                            View.GONE
                        }
                        realButtonNum += 1
                    }
                }

                when {
                    cardEntity.controlDetails.isNullOrEmpty() -> {
                        holder.binding.libUserAdapterCardSetLossCl.apply {
                            layoutParams.width = buttonWidth
                            visibility = if (showButtonNum < showButtonMaxNum) {
                                showButtonNum += 1
                                View.VISIBLE
                            } else {
                                View.GONE
                            }

                            visibility = if (cardEntity.certificateType == "ELECTRONIC_CARD") {
                                View.GONE
                            } else {
                                View.VISIBLE
                            }
                            realButtonNum += 1
                        }
                        holder.binding.libUserAdapterCardSetLoss.apply {
                            setDrawableRes(
                                leftDrawableRes = R.drawable.lib_user_ic_loss,
                                drawablePadding = 4f
                            )
                            text = "挂失"
                        }
                    }

                    !cardEntity.controlDetails?.filter { str -> str == "LOSS" }.isNullOrEmpty() &&
                            cardEntity.controlDetails?.filter { str -> str == "BLOCK" }
                                .isNullOrEmpty() -> {
                        /*挂失且非冻结*/
                        holder.binding.libUserAdapterCardSetLossCl.apply {
                            layoutParams.width = buttonWidth
                            visibility = if (showButtonNum < showButtonMaxNum) {
                                showButtonNum += 1
                                View.VISIBLE
                            } else {
                                View.GONE
                            }
                            visibility = if (cardEntity.certificateType == "ELECTRONIC_CARD") {
                                View.GONE
                            } else {
                                View.VISIBLE
                            }
                            realButtonNum += 1
                        }
                        holder.binding.libUserAdapterCardSetLoss.apply {
                            text = "解除挂失"
                            setDrawableRes(
                                leftDrawableRes = R.drawable.lib_user_ic_unloss,
                                drawablePadding = 4f
                            )
                        }
                    }

                    else -> {
                        holder.binding.libUserAdapterCardSetLossCl.visibility = View.GONE
                    }
                }
                holder.binding.libUserAdapterCardSetUnbindCl.apply {
                    layoutParams.width = buttonWidth
                    visibility = if (showButtonNum < showButtonMaxNum) {
                        showButtonNum += 1
                        View.VISIBLE
                    } else {
                        View.GONE
                    }
                    //年后版本展示修改：https://project.sisyphe.tech/pjm/projects/DEV2024-1/backlog/65adc819d965329f8f52565e  DEV2024-1-5929
                    visibility = if (cardEntity.certificateType == "ELECTRONIC_CARD") {
                        View.GONE
                    } else {
                        View.VISIBLE
                    }
                    realButtonNum += 1
                }
            }
            holder.binding.libUserAdapterCardSetFamily.apply {
                layoutParams.width = buttonWidth
                visibility = if ((isFamilyCardEnable && cardEntity?.cardType != "GIFT_CARD") && showButtonNum < showButtonMaxNum) {
                    showButtonNum += 1
                    View.VISIBLE
                } else {
                    View.GONE
                }
                realButtonNum += 1
            }
            holder.binding.libUserAdapterCardSetRecordsCl.apply {
                layoutParams.width = buttonWidth
                visibility = if (showButtonNum < showButtonMaxNum) {
                    showButtonNum += 1
                    View.VISIBLE
                } else {
                    View.GONE
                }
                realButtonNum += 1
            }

            /*
            holder.binding.libUserAdapterCardSetFold.apply {
                visibility = if (realButtonNum > 2) {
                    View.VISIBLE
                } else {
                    View.GONE
                }
            }
             */

            holder.binding.libUserAdapterCardSetModifyPasswordCl.setRepeatClickListener {
                backBlock?.invoke(CLICK_MODIFY_PASSWORD)
            }
            holder.binding.libUserAdapterCardSetForgetPasswordCl.setRepeatClickListener {
                backBlock?.invoke(CLICK_FORGET_PASSWORD)
            }
            holder.binding.libUserAdapterCardSetUnlockCl.setRepeatClickListener {
                backBlock?.invoke(CLICK_LOCK)
            }
            holder.binding.libUserAdapterCardSetLossCl.setRepeatClickListener {
                if (holder.binding.libUserAdapterCardSetLoss.text.toString() == "挂失") {
                    backBlock?.invoke(CLICK_LOSS)
                } else {
                    backBlock?.invoke(CLICK_UN_LOSS)
                }
            }
            holder.binding.libUserAdapterCardSetUnbindCl.setRepeatClickListener {
                backBlock?.invoke(CLICK_UNBIND)
            }
            holder.binding.libUserAdapterCardSetRecordsCl.setRepeatClickListener {
                backBlock?.invoke(CLICK_RECORDS)
            }
            holder.binding.libUserAdapterCardSetFamily.setRepeatClickListener {
                if (cardEntity?.canGiftingFamilyCard == false && cardEntity.detailQueryMode == "PRIMARY_QUERY_PRIMARY") {
                    mContext?.toast("卡片状态异常，无法赠送亲情卡")
                } else {
                    backBlock?.invoke(CLICK_FAMILY)
                }
            }
            holder.binding.libUserAdapterCardSetFold.apply {
                visibility = View.GONE
                /*
                isSelected = cardDetailSetEntity.isSelect
                text = if (cardDetailSetEntity.isSelect) {
                    "收起"
                } else {
                    "更多功能"
                }
                setRepeatClickListener {
                    cardDetailSetEntity.isSelect = !isSelected
                    notifyItemChanged(position)
                }
                 */
            }
        }
    }

    private class CardViewHolder(val binding: LibUserAdapterCardDetailBinding) :
        RecyclerView.ViewHolder(binding.root) {

        private var mLineHeight: Int = 0

        fun setData() {
            binding.libUserAdapterDetailCartRuleContent.let {
                it.viewTreeObserver.addOnPreDrawListener(object :
                    ViewTreeObserver.OnPreDrawListener {
                    override fun onPreDraw(): Boolean {
                        it.viewTreeObserver.removeOnPreDrawListener(this)
                        mLineHeight = it.lineHeight
                        binding.libUserAdapterDetailCartRuleContent.height = 0
                        return false
                    }
                })
            }
            binding.libUserAdapterDetailCartRuleLabel.apply {
                setRepeatClickListener {
                    isSelected = !isSelected
                    setTextViewFold(
                        binding.libUserAdapterDetailCartRuleContent,
                        mLineHeight,
                        binding.libUserAdapterDetailCartRuleContent.height > 0
                    )
                }
            }
        }

        private fun setTextViewFold(
            mView: TextView,
            mLineHeight: Int,
            isFold: Boolean
        ) {
            val isFoldHeight = 0
            val noFoldHeight = mView.lineCount * mLineHeight
            mView.clearAnimation()  //清除动画
            val tempHeight = if (isFold) {
                isFoldHeight - noFoldHeight
            } else {
                noFoldHeight - isFoldHeight
            }
            val startHeight = if (isFold) {
                noFoldHeight
            } else {
                isFoldHeight
            }
            val animation: Animation = object : Animation() {
                /**
                 * nterpolatedTime 为当前动画帧对应的相对时间，值总在0-1之间
                 */
                override fun applyTransformation(interpolatedTime: Float, t: Transformation?) {
                    // 原始长度+高度差*（从0到1的渐变）即表现为动画效果
                    mView.height = (startHeight + (tempHeight * interpolatedTime)).toInt()
                }


            }
            animation.duration = 200
            mView.startAnimation(animation)
        }

    }

    private class CardRecordViewHolder(val binding: LibUserAdapterCardRecordBinding) :
        RecyclerView.ViewHolder(binding.root)

    private class CardTitleViewHolder(val binding: LibUserAdapterCardTitleBinding) :
        RecyclerView.ViewHolder(binding.root)

    private class CardNullViewHolder(val binding: LibUserAdapterCardNullBinding) :
        RecyclerView.ViewHolder(binding.root)

    private class CardNoMoreViewHolder(val binding: LibFrameworkAdapterNoMoreDataBinding) :
        RecyclerView.ViewHolder(binding.root)

    private class CardSetViewHolder(val binding: LibUserAdapterCardSetBinding) :
        RecyclerView.ViewHolder(binding.root)

    fun setBackBlock(backBlock: ((Int) -> Unit)? = null) {
        this.backBlock = backBlock
    }

    /**
     * 设置亲情卡开关
     */
    fun setFamilyCardEnable(familyCardEnable: Boolean) {
        isFamilyCardEnable = familyCardEnable
    }

    companion object {
        const val ITEM_CARD = 0
        const val ITEM_TITLE = 1
        const val ITEM_RECORD = 2
        const val ITEM_NULL = 3
        const val ITEM_NO_MORE = 4
        const val ITEM_SET = 5

        const val CLICK_MODIFY_PASSWORD = 0
        const val CLICK_FAMILY = 1
        const val CLICK_FORGET_PASSWORD = 2
        const val CLICK_RECORDS = 3
        const val CLICK_LOSS = 4
        const val CLICK_UNBIND = 5
        const val CLICK_LOCK = 6
        const val CLICK_UN_LOSS = 7
    }

    /**
     * 阅读卡设置
     */
    data class CardDetailSetEntity(
        var cardEntity: StoredValueCardEntity? = null,
        var isSelect: Boolean = false
    )

    class ValueCardAdapter : RecyclerView.Adapter<RecyclerView.ViewHolder>() {
        private val items = mutableListOf<StoredValueCardEntity>()
        private var mBlock: (MutableList<StoredValueCardEntity>, StoredValueCardEntity) -> Unit? = { _, _ -> }
        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
            return ViewHolder(LibUserWindowValueCardScreenItemBinding.inflate(LayoutInflater.from(parent.context), parent, false))
        }

        override fun getItemCount(): Int {
            return items.size
        }

        override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
            if (holder is ViewHolder) {
                val subAccountRealName = items[position].subAccountRealName
                val certificateCode = items[position].certificateCode
                val accountLevel = items[position].accountLevel

                if (accountLevel == "PRIMARY_ACCOUNT") {
                    //当前阅读卡（主卡）
                    holder.binding.libUserWindowValueCardScreenItemTitle.text = "当前阅读卡"
                } else if (subAccountRealName == "") {
                    if ((certificateCode?.length ?: 0) > 0) {
                        val i = (certificateCode?.length ?: 0) - 5
                        val desc = "****${certificateCode?.substring(i, certificateCode.length - 1)}"
                        holder.binding.libUserWindowValueCardScreenItemTitle.text = "亲情卡(${desc})"
                    }

                } else {
                    holder.binding.libUserWindowValueCardScreenItemTitle.text = "${subAccountRealName}的亲情卡"
                }
                holder.binding.libUserWindowValueCardScreenItemSelect.apply {
                    visibility = if (items[position].isCheck) {
                        View.VISIBLE
                    } else {
                        View.INVISIBLE
                    }
                }

                holder.itemView.setRepeatClickListener {
                    items.forEach {
                        it.isCheck = false
                    }
                    items[position].isCheck = true
                    mBlock.invoke(items, items[position])
                }

            }

        }

        fun setData(valueItems: MutableList<StoredValueCardEntity>, block: (MutableList<StoredValueCardEntity>, StoredValueCardEntity) -> Unit) {
            mBlock = block
            this.items.clear()
            this.items.addAll(valueItems)
            notifyDataSetChanged()
        }

        private class ViewHolder(val binding: LibUserWindowValueCardScreenItemBinding) : RecyclerView.ViewHolder(binding.root)

    }


}