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
import com.sisyphe.toolkit.TimeUtil
import com.sisyphe.toolkit.roundPx
import com.sisyphe.toolkit.toast
import com.sisyphe.mobile.R
import com.sisyphe.user.activity.card.dialog.CardDetailEditDialog
import com.sisyphe.mobile.databinding.LibUserAdapterCardNullBinding
import com.sisyphe.mobile.databinding.LibUserAdapterFamilyCardDetailBinding
import com.sisyphe.mobile.databinding.LibUserAdapterFamilyCardRecordBinding
import com.sisyphe.mobile.databinding.LibUserAdapterFamilyCardSetBinding
import com.sisyphe.mobile.databinding.LibUserAdapterFamilyCardTitleBinding

/**
 * 亲情卡详情
 */
class FamilyCardDetailAdapter(val activity: AppCompatActivity) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private var mContext: Context? = null
    var storedValueCard: StoredValueCardEntity? = StoredValueCardEntity()
    var cardDetailSetEntity: CardDetailSetEntity? = CardDetailSetEntity()
    var storedValueCardRecords: MutableList<StoredValueCardRecordEntity>? = mutableListOf()
    var isNoMore = false
    private var allList: MutableList<Any> = mutableListOf()
    private var lookNumberDialog: CardDetailEditDialog? = null
    private var backBlock: ((Int) -> Unit)? = null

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
                    LibUserAdapterFamilyCardDetailBinding.inflate(
                        LayoutInflater.from(parent.context),
                        parent,
                        false
                    )
                )
            }

            ITEM_TITLE -> {
                CardTitleViewHolder(
                    LibUserAdapterFamilyCardTitleBinding.inflate(
                        LayoutInflater.from(
                            parent.context
                        ), parent, false
                    )
                )
            }

            ITEM_RECORD -> {
                CardRecordViewHolder(
                    LibUserAdapterFamilyCardRecordBinding.inflate(
                        LayoutInflater.from(
                            parent.context
                        ), parent, false
                    )
                )
            }

            ITEM_SET -> {
                CardSetViewHolder(
                    LibUserAdapterFamilyCardSetBinding.inflate(
                        LayoutInflater.from(parent.context),
                        parent,
                        false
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

            else -> {
                CardRecordViewHolder(
                    LibUserAdapterFamilyCardRecordBinding.inflate(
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
                    holder.binding.libUserAdapterFamilyCardTitle.text = "消费明细"
                }
            }

        }


    }

    private fun bindingCard(holder: CardViewHolder, position: Int) {
        if (allList[position] is StoredValueCardEntity) {
            holder.setData()
            val item: StoredValueCardEntity = allList[position] as StoredValueCardEntity

            holder.binding.libUserAdapterFamilyCardDetailLimitValue.apply {
                val limitValue = if (item.subAccountLimit == 0.00) {
                    "无限制"
                } else {
                    String.format("%.2f元", item.subAccountLimit)
                }
                text = "每日消费限额：${limitValue}"
            }
            holder.binding.libUserAdapterFamilyCardDetailGiftName.apply {
                if (item.detailQueryMode == "PRIMARY_QUERY_SUB") {
                    val name = if (item.subAccountRealName == "") {
                        "未实名"
                    } else {
                        item.subAccountRealName
                    }

                    text = "持卡人：$name"
                } else if (item.detailQueryMode == "SUB_QUERY_SUB") {
                    val name = if (item.primaryAccountRealName == "") {
                        "未实名"
                    } else {
                        item.primaryAccountRealName
                    }
                    text = "赠卡人：$name"
                }
            }

            val drawable = mContext?.resources?.let {
                ResourcesCompat.getDrawable(
                    it,
                    R.drawable.lib_framework_card_pld,
                    null
                )
            }

            holder.binding.libUserAdapterFamilyCardDetailBg.loadSrcImage(
                url = item.frontImgAddr ?: "",
                R.drawable.lib_framework_card_pld,
                R.drawable.lib_framework_card_pld
            )

            if (item.remainderBalance == 0.00 && item.subAccountLimit == 0.00) {
                holder.binding.libUserAdapterFamilyCardDetailMoneyCl.visibility = View.INVISIBLE
            } else {
                holder.binding.libUserAdapterFamilyCardDetailMoneyCl.visibility = View.VISIBLE
            }
            holder.binding.libUserAdapterFamilyCardDetailMoney.text =
                BigDecimalUtils.formatPrice(item.remainderBalance.toString())
            if ((item.certificateCode?.length ?: 0) > 16) {
                holder.binding.libUserAdapterFamilyCardDetailNumber.setTextSize(
                    TypedValue.COMPLEX_UNIT_DIP,
                    10f
                )
            } else {
                holder.binding.libUserAdapterFamilyCardDetailNumber.setTextSize(
                    TypedValue.COMPLEX_UNIT_DIP,
                    12f
                )
            }
            when (item.certificateType) {
                "ELECTRONIC_CARD" -> {
                    holder.binding.libUserAdapterFamilyCardDetailType.apply {
                        visibility = View.VISIBLE
                        text = "电子卡"
                    }
                }

                "ENTITY_CARD" -> {
                    holder.binding.libUserAdapterFamilyCardDetailType.apply {
                        visibility = View.VISIBLE
                        text = "实体卡"
                    }
                }

                else -> {
                    holder.binding.libUserAdapterFamilyCardDetailType.apply {
                        visibility = View.GONE
                    }
                }
            }
            item.certificateCode?.let {
                holder.binding.libUserAdapterFamilyCardDetailNumber.apply {
                    text = when {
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
                    isSelected = false
                }
            }
            if (item.certificateCode.isNullOrEmpty()) {
                holder.binding.libUserAdapterFamilyCardDetailBarCode.visibility = View.GONE
            } else {
                holder.binding.libUserAdapterFamilyCardDetailBarCode.visibility = View.VISIBLE
                holder.binding.libUserAdapterFamilyCardDetailBarCodeImageView.setImageBitmap(
                    QRCodeCreate.createBarCode(item.certificateCode)
                )
            }

            when {
                !item.controlDetails?.filter { str -> str == "BLOCK" }.isNullOrEmpty() -> {
                    holder.binding.libUserAdapterFamilyCardDetailHint.apply {
                        text = "该卡已被冻结，如需解冻请联系客服或前往门店联系工作人员"
                        visibility = View.VISIBLE
                        Handler().postDelayed({
                            requestFocus()
                        }, 200)
                    }
                }

                !item.controlDetails?.filter { str -> str == "LOCK" }.isNullOrEmpty() -> {
                    holder.binding.libUserAdapterFamilyCardDetailHint.apply {
                        text = "该卡已被锁定，如需解锁请点击下方功能按钮进行操作。"
                        visibility = View.VISIBLE
                        Handler().postDelayed({
                            requestFocus()
                        }, 200)
                    }
                }

                !item.controlDetails?.filter { str -> str == "LOSS" }.isNullOrEmpty() -> {
                    holder.binding.libUserAdapterFamilyCardDetailHint.apply {
                        text = "该卡已挂失，如需解除挂失请点击下方功能按钮进行操作。"
                        visibility = View.VISIBLE
                        Handler().postDelayed({
                            requestFocus()
                        }, 200)
                    }
                }

                else -> {
                    holder.binding.libUserAdapterFamilyCardDetailHint.visibility = View.GONE
                }
            }

            holder.binding.libUserAdapterFamilyCardDetailRule.visibility =
                if (item.content.isNullOrEmpty()) {
                    View.GONE
                } else {
                    holder.binding.libUserAdapterFamilyCardDetailRuleContent.text = item.content
                    View.VISIBLE
                }
            holder.binding.libUserAdapterFamilyCardDetailEdit.setRepeatClickListener {
                if (holder.binding.libUserAdapterFamilyCardDetailNumber.isSelected) {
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
                        holder.binding.libUserAdapterFamilyCardDetailNumber.apply {
                            isSelected = true
                            text = item.certificateCode ?: ""
                        }
                        holder.binding.libUserAdapterFamilyCardDetailEdit.setImageDrawable(mContext?.resources?.let {
                            ResourcesCompat.getDrawable(
                                it,
                                R.drawable.lib_user_ic_copy,
                                null
                            )
                        })
                        lookNumberDialog?.dismiss()
                    }
                    lookNumberDialog?.show(
                        (mContext as AppCompatActivity).supportFragmentManager,
                        "lookNumberDialog"
                    )
                }
            }
        }
    }

    @SuppressLint("SetTextI18n")
    private fun bindingCardRecord(holder: CardRecordViewHolder, position: Int) {
        if (allList[position] is StoredValueCardRecordEntity) {
            val item: StoredValueCardRecordEntity = allList[position] as StoredValueCardRecordEntity
            holder.binding.libUserAdapterFamilyCardRecordTitle.text = item.titleName
            holder.binding.libUserAdapterFamilyCardRecordMoney.text =
                BigDecimalUtils.formatPrice(item.amount)
            if ((item.flowDirection ?: "") == "FLOW_IN") {
                holder.binding.libUserAdapterFamilyCardRecordMoneyLabel.text = "+"
                holder.binding.libUserAdapterFamilyCardRecordMoneyLabel.setTextColor(Color.parseColor("#048726"))
                holder.binding.libUserAdapterFamilyCardRecordMoney.setTextColor(Color.parseColor("#048726"))
            } else {
                holder.binding.libUserAdapterFamilyCardRecordMoneyLabel.text = "-"
                holder.binding.libUserAdapterFamilyCardRecordMoneyLabel.setTextColor(Color.parseColor("#E91231"))
                holder.binding.libUserAdapterFamilyCardRecordMoney.setTextColor(Color.parseColor("#E91231"))
            }
            // 有原因&&是对应的类型
            if ((item.jobOperationType == "RECHARGE_ADJUSTMENT_INCREASED" ||
                        item.jobOperationType == "RECHARGE_ADJUSTMENT_REDUCED" ||
                        item.jobOperationType == "CONSUME_ADJUSTMENT_INCREASED" ||
                        item.jobOperationType == "CONSUME_ADJUSTMENT_REDUCED") &&
                !item.externalReasonStr.isNullOrEmpty()
            ) {
                holder.binding.libUserAdapterFamilyCardRecordDescribe.text =
                    "调整原因：${item.externalReasonStr}"
            } else {
                holder.binding.libUserAdapterFamilyCardRecordDescribe.visibility = View.GONE
            }
            holder.binding.libUserAdapterFamilyCardRecordTime.text =
                item.createTime?.let { TimeUtil.getDateFromDate(it, "yyyy-MM-dd HH:mm:ss") }
            holder.binding.libUserAdapterFamilyCardRecordBalance.text =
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
            val buttonWidth = (screenWidth - 32f.roundPx() - 12f.roundPx()) / 2
            val cardEntity = cardDetailSetEntity.cardEntity
            holder.binding.libUserAdapterFamilyCardSetModifyPassword.visibility = View.GONE
            holder.binding.libUserAdapterFamilyCardSetForgetPassword.visibility = View.GONE
            holder.binding.libUserAdapterFamilyCardSetLoss.visibility = View.GONE
            holder.binding.libUserAdapterFamilyCardSetUnbind.visibility = View.GONE

            holder.binding.libUserAdapterFamilyCardSetLimit.visibility = View.GONE
            holder.binding.libUserAdapterFamilyCardSetLogoff.visibility = View.GONE
            holder.binding.libUserAdapterFamilyCardSetRecords.visibility = View.GONE


            if (cardEntity?.certificateStatus == "NORMAL") {
                if (cardEntity.detailQueryMode == "PRIMARY_QUERY_SUB") {
                    //主卡视角
                    holder.binding.libUserAdapterFamilyCardSetLimit.apply {
                        layoutParams.width = buttonWidth
                        visibility = View.VISIBLE
                    }
                    holder.binding.libUserAdapterFamilyCardSetLogoff.apply {
                        layoutParams.width = buttonWidth
                        visibility = View.VISIBLE
                    }
                    holder.binding.libUserAdapterFamilyCardSetRecords.apply {
                        layoutParams.width = buttonWidth
                        visibility = View.VISIBLE
                    }
                } else if (cardEntity.detailQueryMode == "SUB_QUERY_SUB") {
                    //副卡视角
                    holder.binding.libUserAdapterFamilyCardSetModifyPassword.apply {
                        layoutParams.width = buttonWidth
                        visibility = View.VISIBLE
                    }
                    holder.binding.libUserAdapterFamilyCardSetRecords.apply {
                        layoutParams.width = buttonWidth
                        visibility = View.VISIBLE
                    }
                    holder.binding.libUserAdapterFamilyCardSetForgetPassword.apply {
                        layoutParams.width = buttonWidth
                        visibility = View.VISIBLE
                    }
                    holder.binding.libUserAdapterFamilyCardSetLoss.apply {
                        layoutParams.width = buttonWidth
                        visibility = if (cardEntity.certificateType == "ELECTRONIC_CARD") {
                            View.GONE
                        } else {
                            View.VISIBLE
                        }
                    }
                    holder.binding.libUserAdapterFamilyCardSetUnbind.apply {
                        layoutParams.width = buttonWidth
                        visibility = if (cardEntity.certificateType == "ELECTRONIC_CARD" || cardEntity.certificateType == "ENTITY_CARD") {
                            View.GONE
                        } else {
                            View.VISIBLE
                        }
                    }

                    when {
                        cardEntity.controlDetails.isNullOrEmpty() -> {
                            holder.binding.libUserAdapterFamilyCardSetLoss.apply {
                                layoutParams.width = buttonWidth
                                visibility = if (cardEntity.certificateType == "ELECTRONIC_CARD") {
                                    View.GONE
                                } else {
                                    View.VISIBLE
                                }
                            }
                            holder.binding.libUserAdapterFamilyCardSetLossName.apply {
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
                            holder.binding.libUserAdapterFamilyCardSetLoss.apply {
                                layoutParams.width = buttonWidth
                                visibility = if (cardEntity.certificateType == "ELECTRONIC_CARD") {
                                    View.GONE
                                } else {
                                    View.VISIBLE
                                }
                            }
                            holder.binding.libUserAdapterFamilyCardSetLossName.apply {
                                text = "解除挂失"
                                setDrawableRes(
                                    leftDrawableRes = R.drawable.lib_user_ic_unloss,
                                    drawablePadding = 4f
                                )
                            }
                        }

                        else -> {
                            holder.binding.libUserAdapterFamilyCardSetLoss.visibility = View.GONE
                        }
                    }
                }
            }


            //展开收起
//            holder.binding.libUserAdapterFamilyCardSetFold.apply {
//                visibility = View.GONE
//            }

            holder.binding.libUserAdapterFamilyCardSetLimit.setRepeatClickListener {
                backBlock?.invoke(CLICK_LIMIT)
            }
            holder.binding.libUserAdapterFamilyCardSetLogoff.setRepeatClickListener {
                backBlock?.invoke(CLICK_LOGOFF)
            }
            holder.binding.libUserAdapterFamilyCardSetRecords.setRepeatClickListener {
                //区分主副卡视角（主卡走新逻辑，副卡走老逻辑）
                if (cardEntity?.detailQueryMode == "SUB_QUERY_SUB") {
                    backBlock?.invoke(CLICK_SUB_RECORDS)
                } else if (cardEntity?.detailQueryMode == "PRIMARY_QUERY_SUB") {
                    backBlock?.invoke(CLICK_RECORDS)
                }
            }

            holder.binding.libUserAdapterFamilyCardSetModifyPassword.setRepeatClickListener {
                backBlock?.invoke(CLICK_MODIFY_PASSWORD)
            }
            holder.binding.libUserAdapterFamilyCardSetForgetPassword.setRepeatClickListener {
                backBlock?.invoke(CLICK_FORGET_PASSWORD)
            }
            holder.binding.libUserAdapterFamilyCardSetLoss.setRepeatClickListener {
                if (holder.binding.libUserAdapterFamilyCardSetLossName.text.toString() == "挂失") {
                    backBlock?.invoke(CLICK_LOSS)
                } else {
                    backBlock?.invoke(CLICK_UN_LOSS)
                }
            }
            holder.binding.libUserAdapterFamilyCardSetUnbind.setRepeatClickListener {
                backBlock?.invoke(CLICK_UNBIND)
            }
        }
    }


    private class CardViewHolder(val binding: LibUserAdapterFamilyCardDetailBinding) :
        RecyclerView.ViewHolder(binding.root) {

        private var mLineHeight: Int = 0

        fun setData() {
            binding.libUserAdapterFamilyCardDetailRuleContent.let {
                it.viewTreeObserver.addOnPreDrawListener(object :
                    ViewTreeObserver.OnPreDrawListener {
                    override fun onPreDraw(): Boolean {
                        it.viewTreeObserver.removeOnPreDrawListener(this)
                        mLineHeight = it.lineHeight
                        binding.libUserAdapterFamilyCardDetailRuleContent.height = 0
                        return false
                    }
                })
            }
            binding.libUserAdapterFamilyCardDetailRuleLabel.apply {
                setRepeatClickListener {
                    isSelected = !isSelected
                    setTextViewFold(
                        binding.libUserAdapterFamilyCardDetailRuleContent,
                        mLineHeight,
                        binding.libUserAdapterFamilyCardDetailRuleContent.height > 0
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

    private class CardRecordViewHolder(val binding: LibUserAdapterFamilyCardRecordBinding) :
        RecyclerView.ViewHolder(binding.root)

    private class CardTitleViewHolder(val binding: LibUserAdapterFamilyCardTitleBinding) :
        RecyclerView.ViewHolder(binding.root)

    private class CardNullViewHolder(val binding: LibUserAdapterCardNullBinding) :
        RecyclerView.ViewHolder(binding.root)

    private class CardNoMoreViewHolder(val binding: LibFrameworkAdapterNoMoreDataBinding) :
        RecyclerView.ViewHolder(binding.root)

    private class CardSetViewHolder(val binding: LibUserAdapterFamilyCardSetBinding) :
        RecyclerView.ViewHolder(binding.root)

    fun setBackBlock(backBlock: ((Int) -> Unit)? = null) {
        this.backBlock = backBlock
    }

    companion object {
        const val ITEM_CARD = 0
        const val ITEM_TITLE = 1
        const val ITEM_RECORD = 2
        const val ITEM_NULL = 3
        const val ITEM_NO_MORE = 4
        const val ITEM_SET = 5

        const val CLICK_MODIFY_PASSWORD = 0
        const val CLICK_FORGET_PASSWORD = 1
        const val CLICK_RECORDS = 2
        const val CLICK_LOSS = 3
        const val CLICK_UN_LOSS = 4
        const val CLICK_UNBIND = 5

        const val CLICK_LIMIT = 6
        const val CLICK_LOGOFF = 7
        const val CLICK_SUB_RECORDS = 8
    }

    /**
     * 阅读卡设置
     */
    data class CardDetailSetEntity(
        var cardEntity: StoredValueCardEntity? = null,
        var isSelect: Boolean = false
    )


}