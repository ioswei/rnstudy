package com.sisyphe.user.activity.card.adapter

import android.annotation.SuppressLint
import android.content.Context
import android.os.CountDownTimer
import android.util.SparseArray
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.content.res.ResourcesCompat
import androidx.fragment.app.FragmentManager
import androidx.recyclerview.widget.RecyclerView
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.image.loadImage
import com.sisyphe.framework.image.loadSrcImage
import com.sisyphe.framework.utils.NumericalCovertUtil
import com.sisyphe.framework.view.showNormalDialog
import com.sisyphe.gaea.entity.StoredValueCardEntity
import com.sisyphe.toolkit.px
import com.sisyphe.toolkit.toast
import com.sisyphe.mobile.R
import com.sisyphe.user.activity.card.CardOnItemClickListener
import com.sisyphe.user.activity.card.dialog.FamilyCardGetCardDialog
import com.sisyphe.user.activity.card.dialog.showFamilyCardGetNotifyDialog
import com.sisyphe.user.activity.card.dialog.showFamilyCardGetSuccessNotifyDialog
import com.sisyphe.mobile.databinding.LibUserAdapterCardPackagesCardItemBinding
import net.center.blurview.ShapeBlurView
import net.center.blurview.enu.BlurMode


/**
 * 储值卡列表
 */
class CardAdapter(val fragmentManager: FragmentManager?, var cardType: Int) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private var mContext: Context? = null
    private val mCardItems = mutableListOf<Any>()
    private var mOnItemClickListener: CardOnItemClickListener? = null


    private val countDownMap: SparseArray<CountDownTimer> = SparseArray()

    private val resetTime = "00:00:00"

    fun setOnItemClickListener(onItemClickListener: CardOnItemClickListener) {
        this.mOnItemClickListener = onItemClickListener
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        mContext = parent.context
        val mainBinding = LibUserAdapterCardPackagesCardItemBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ViewHolder(mainBinding)
    }

    override fun getItemCount(): Int {
        return mCardItems.size
    }

    @SuppressLint("ResourceType")
    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        if (position >= mCardItems.size) {
            return
        }

        val cardEntity: StoredValueCardEntity? = if (position < mCardItems.size) {
            mCardItems[position] as StoredValueCardEntity
        } else {
            null
        }

        val isAmount = cardEntity?.isValueOrGiftTotalAmountEntity
        val accountType = cardEntity?.accountType
        val status = cardEntity?.certificateControlStatusEnum ?: ""

        if (holder is ViewHolder) {
            //亲情卡容器
            holder.binding.libUserAdapterCardPackagesCardItemCardFamilyCard.visibility = View.GONE

            //卡片余额
            holder.binding.libUserAdapterCardPackagesCardItemCardMoneyLayout.visibility = View.VISIBLE

            //金额卡片
            holder.binding.libUserAdapterCardPackagesCardItemMoneyLayout.visibility = View.GONE
            holder.binding.libUserAdapterCardPackagesCardItemCardLayout.visibility = View.GONE

            //亲情卡标签
            holder.binding.libUserAdapterCardPackagesCardItemCardFamilyTag.visibility = View.GONE

            if (isAmount == true) {
                val itemTitle = if (cardType == VALUE_CARD) {
                    "总余额"
                } else {
                    "总余额"
                }
                holder.binding.libUserAdapterCardPackagesCardItemMoneyTitle.text = itemTitle
                holder.binding.libUserAdapterCardPackagesCardItemFamilyContainer.visibility = View.GONE
                // 储值卡总金额
                var cardTotalAmount = "0.00"
                if (accountType == "ACCOUNT_PREPAID_CARD") {
                    cardTotalAmount = NumericalCovertUtil.dealDecimalAndIntegerString2Double(
                        cardEntity.prepaidTotalBalance?.toDouble() ?: 0.0, 2
                    )
                    holder.binding.libUserAdapterCardPackagesCardItemNormalTitle.text = "阅读卡"
                    holder.binding.libUserAdapterCardPackagesCardItemFamilyContainer.apply {
                        if (cardEntity.familyTotalQuantity > 0) {
                            visibility = View.VISIBLE
                            holder.binding.libUserAdapterCardPackagesCardItemFamilyCount.text = "${cardEntity.familyTotalQuantity}张"
                        }
                    }
                    holder.binding.libUserAdapterCardPackagesCardItemNormalCount.text = "${cardEntity.prepaidTotalQuantity}张"
                } else if (accountType == "ACCOUNT_GIFT_CARD") {
                    cardTotalAmount = NumericalCovertUtil.dealDecimalAndIntegerString2Double(
                        cardEntity.giftTotalBalance?.toDouble() ?: 0.0, 2
                    )
                    holder.binding.libUserAdapterCardPackagesCardItemNormalTitle.text = "礼品卡"

                    holder.binding.libUserAdapterCardPackagesCardItemNormalCount.text = "${cardEntity.giftTotalQuantity}张"
                }

                holder.binding.libUserAdapterCardPackagesCardItemMoneyLayout.visibility = View.VISIBLE
                holder.binding.libUserAdapterCardPackagesCardItemMoneyAmount.text = cardTotalAmount
            } else if (cardEntity?.isFamilyCard == true) {
                //亲情卡(待领卡)
                //卡片余额
                holder.binding.libUserAdapterCardPackagesCardItemCardMoneyLayout.visibility = View.GONE
                val cardBalance = NumericalCovertUtil.dealDecimalAndIntegerString2Double(
                    cardEntity.balance?.toDouble() ?: 0.0, 2
                )
                val frontImgUrl = cardEntity.frontImgAddr
                holder.binding.libUserAdapterCardPackagesCardItemCardLayout.visibility = View.VISIBLE
                holder.binding.libUserAdapterCardPackagesCardItemCardMoney.text = cardBalance

                holder.binding.libUserAdapterCardPackagesCardItemCardFamilyCard.visibility = View.VISIBLE

                val nickName = if (cardEntity.nickName != "" && cardEntity.nickName.length > 5) {
                    "${cardEntity.nickName.substring(0, 5)}..."
                } else {
                    cardEntity.nickName
                }
                holder.binding.libUserAdapterCardPackagesCardItemCardFamilyCardNickname.text = "${nickName}(${cardEntity.realName})送你的亲情卡"
                // 亲情卡倒计时处理
                //处理倒计时
                dealCountTime(holder, cardEntity.expireTimeCountdown, position)

                //加载亲情卡封面图片(图片加载完成重新高斯迷糊，防止图片未加载完成就高斯模糊出现白色模糊)
                holder.binding.libUserAdapterCardPackagesCardItemCardImage.loadImage(
                    url = frontImgUrl ?: "",
                    placeResource = R.drawable.lib_framework_card_pld,
                    errorResource = R.drawable.lib_framework_card_pld,
                    block = { _, _ ->
                        //处理高斯模糊
                        holder.binding.libUserAdapterCardPackagesCardItemCardFamilyCardBlur.refreshView(
                            ShapeBlurView.build(mContext).setBlurMode(BlurMode.MODE_RECTANGLE)
                                .setCornerRadius(8.px())
                        )
                    }
                )

                //加载头像
                holder.binding.libUserAdapterCardPackagesCardItemCardFamilyCardAvatar.loadSrcImage(
                    url = cardEntity.avatarUrl,
                    placeResource = R.drawable.lib_framework_share_children_read_plan_avatar_bg,
                    errorResource = R.drawable.lib_framework_share_children_read_plan_avatar_bg
                )

            } else {
                // 卡片金额
                val cardBalance = NumericalCovertUtil.dealDecimalAndIntegerString2Double(
                    cardEntity?.balance?.toDouble() ?: 0.0, 2
                )
                // 亲情卡限额
                val remainderBalance = NumericalCovertUtil.dealDecimalAndIntegerString2Double(
                    cardEntity?.remainderBalance ?: 0.0, 2
                )

                val frontImgUrl = cardEntity?.frontImgAddr
                holder.binding.libUserAdapterCardPackagesCardItemCardLayout.visibility = View.VISIBLE
                holder.binding.libUserAdapterCardPackagesCardItemCardMoney.apply {
                    if (cardEntity?.accountLevel == "SUB_ACCOUNT") {
                        //亲情卡副卡视角
                        if (cardEntity.subAccountLimit == 0.00 && cardEntity.remainderBalance == 0.00) {
                            holder.binding.libUserAdapterCardPackagesCardItemCardMoneyLayout.visibility = View.GONE
                        } else {
                            holder.binding.libUserAdapterCardPackagesCardItemCardMoneyLayout.visibility = View.VISIBLE
                        }
                        text = remainderBalance
                    } else {
                        // 正常
                        text = cardBalance
                    }
                }

                holder.binding.libUserAdapterCardPackagesCardItemCardMoneyTitle.apply {
                    text = if (cardEntity?.accountLevel == "SUB_ACCOUNT") {
                        "今日可用余额："
                    } else {
                        "当前余额："
                    }
                }

                holder.binding.libUserAdapterCardPackagesCardItemCardImage.loadSrcImage(
                    url = frontImgUrl ?: "",
                    placeResource = R.drawable.lib_framework_card_pld,
                    errorResource = R.drawable.lib_framework_card_pld
                )

                holder.binding.libUserAdapterCardPackagesCardItemCardFamilyTag.visibility = View.GONE
                holder.binding.libUserAdapterCardPackagesCardItemCardFamilyTag1.visibility = View.GONE
                holder.binding.libUserAdapterCardPackagesCardItemCardFamilyTag.apply {
                    visibility = if (cardEntity?.accountLevel == "PRIMARY_ACCOUNT" && cardEntity.familyQuantity > 0) {
                        //亲情（主）卡
                        View.VISIBLE
                    } else {
                        View.GONE
                    }
                }
                holder.binding.libUserAdapterCardPackagesCardItemCardFamilyTag1.apply {
                    visibility = if (cardEntity?.accountLevel == "SUB_ACCOUNT") {
                        //亲情（副）卡
                        View.VISIBLE
                    } else {
                        View.GONE
                    }
                }
                if (cardEntity?.accountLevel == "PRIMARY_ACCOUNT" && cardEntity.familyQuantity > 0) {
                    holder.binding.libUserAdapterCardPackagesCardItemCardFamilyTagCount.apply {
                        visibility = View.VISIBLE
                        text = "含${cardEntity.familyQuantity}张亲情卡"
                    }
                } else {
                    holder.binding.libUserAdapterCardPackagesCardItemCardFamilyTagCount.apply {
                        visibility = View.GONE
                    }
                }

                //当前卡片
                holder.binding.libUserAdapterCardPackagesCardItemCardStatus.visibility = View.VISIBLE
                holder.binding.libUserAdapterCardPackagesCardItemCardStatusMantle.visibility = View.VISIBLE
                when (status) {
                    "BLOCK" -> {
                        //冻结
                        setStatusDrawableLeft(
                            holder.binding.libUserAdapterCardPackagesCardItemCardStatus, R.drawable.lib_user_adapter_card_packages_card_item_card_status_frozen, "已冻结"
                        )
                        holder.binding.libUserAdapterCardPackagesCardItemCardStatusMantle.setBackgroundResource(
                            R.drawable.lib_user_shape_white_card_packages_item_gray_status_mantle
                        )
                    }

                    "LOCK" -> {
                        //已锁定
                        setStatusDrawableLeft(
                            holder.binding.libUserAdapterCardPackagesCardItemCardStatus, R.drawable.lib_user_adapter_card_packages_card_item_card_status_lock, "已锁定"
                        )
                        holder.binding.libUserAdapterCardPackagesCardItemCardStatusMantle.setBackgroundResource(
                            R.drawable.lib_user_shape_white_card_packages_item_gray_status_mantle
                        )
                    }

                    "LOSS" -> {
                        //已挂失
                        setStatusDrawableLeft(
                            holder.binding.libUserAdapterCardPackagesCardItemCardStatus, R.drawable.lib_user_adapter_card_packages_card_item_card_status_loss, "已挂失"
                        )
                        holder.binding.libUserAdapterCardPackagesCardItemCardStatusMantle.setBackgroundResource(
                            R.drawable.lib_user_shape_white_card_packages_item_gray_status_mantle
                        )
                    }

                    "PAUSE_ACTIVE" -> {

                    }

                    else -> {
                        //正常
                        holder.binding.libUserAdapterCardPackagesCardItemCardStatus.visibility = View.GONE

                        holder.binding.libUserAdapterCardPackagesCardItemCardStatusMantle.setBackgroundResource(
                            R.drawable.lib_user_adapter_card_packages_card_item_card_mantle_bg
                        )
                    }
                }
            }
            holder.binding.libUserAdapterCardPackagesCardItemCardDetail.setRepeatClickListener {
                if (cardEntity?.isFamilyCard == true && holder.binding.libUserAdapterCardPackagesCardItemCardFamilyCardTime.text == resetTime) {
                    //亲情卡过期点击处理
                    mContext?.toast("领取失败，赠送已过期")
                } else {
                    cardEntity?.let { jumItemDeal(it) }
                }
            }
            holder.itemView.setRepeatClickListener {
                if (cardEntity?.isFamilyCard == true && holder.binding.libUserAdapterCardPackagesCardItemCardFamilyCardTime.text == resetTime) {
                    //亲情卡过期点击处理
                    mContext?.toast("领取失败，赠送已过期")
                } else {
                    cardEntity?.let { jumItemDeal(it) }
                }
            }

            val cardNumber = cardEntity?.certificateCode
            if (!cardNumber.isNullOrEmpty()) {
                with(holder.binding.libUserAdapterCardPackagesCardItemCardNumber) {
                    text = String.format("%s", cardNumber.desensitization())
                    visibility = View.VISIBLE
                }
                with(holder.binding.libUserAdapterCardPackagesCardItemCardType) {
                    text = when (cardEntity.certificateTypeEnum) {
                        "ENTITY_CARD" -> {
                            // 实体卡
                            visibility = View.VISIBLE
                            String.format("%s", "实体卡")
                        }

                        "ELECTRONIC_CARD" -> {
                            // 电子卡
                            visibility = View.VISIBLE
                            String.format("%s", "电子卡")
                        }

                        else -> {
                            // 未知
                            visibility = View.GONE
                            ""
                        }
                    }
                }
            } else {
                holder.binding.libUserAdapterCardPackagesCardItemCardNumber.visibility = View.GONE
            }
        }
    }

    /**
     * 储值卡脱敏
     */
    private fun String.desensitization(): String {
        return if (2 == this.trim().length) {
            "*${substring(1, 2)}"
        } else if (this.trim().length in 3..6) {
            "${"*".repeat(this.trim().length - 2)}${substring(this.trim().length - 2, this.trim().length)}"
        } else if (this.trim().length > 6) {
            "${"*".repeat(this.trim().length - 4)}${substring(this.trim().length - 4, this.trim().length)}"
        } else {
            this
        }
    }

    private fun jumItemDeal(cardEntity: StoredValueCardEntity) {
        if (cardEntity.isFamilyCard) {
            //亲情卡领卡处理
            switchDialog(1, cardEntity)
        } else {
            val isAmount = cardEntity.isValueOrGiftTotalAmountEntity
            if (isAmount != true) {
                mOnItemClickListener?.onItemClick(cardEntity)
            }
        }
    }

    private fun switchDialog(type: Int, cardEntity: StoredValueCardEntity?) {
        fragmentManager?.let {
            if (type == 1) {
                //提示
                showFamilyCardGetNotifyDialog(it, block = {
                    //跳转，设置支付密码弹窗
                    switchDialog(2, cardEntity)
                })
            } else if (type == 2) {
                //设置支付密码
                cardEntity?.let { bean ->
                    FamilyCardGetCardDialog(
                        block = { isSuccess, bean, notifyMsg ->
                            if (isSuccess) {
                                //领取成功
                                showFamilyCardGetSuccessNotifyDialog(
                                    mFragmentManager = fragmentManager,
                                    bean = bean
                                )
                            } else {
                                //领取失败
                                showNormalDialog(
                                    titleStr = "领取失败",
                                    contentStr = notifyMsg,
                                    confirmStr = "确认",
                                    mFragmentManager = fragmentManager
                                )
                            }
                        }
                    ).open(fragmentManager, bean)
                }
            }
        }
    }

    @SuppressLint("UseCompatLoadingForDrawables")
    private fun setStatusDrawableLeft(textView: TextView, rid: Int, statusVal: String) {
        val drawableLeft = textView.context?.resources?.let { ResourcesCompat.getDrawable(it, rid, null) }
        drawableLeft?.setBounds(0, 0, drawableLeft.minimumWidth, drawableLeft.minimumHeight)
        textView.setCompoundDrawables(drawableLeft, null, null, null)
        textView.text = statusVal
    }

    /**
     * 初始数据（会清楚列表数据，重新加入新的数据）
     */
    fun setData(cardItems: MutableList<StoredValueCardEntity>) {
        mCardItems.clear()
        mCardItems.addAll(cardItems)
        notifyItemRangeChanged(0, mCardItems.size)
    }

    fun getDiffPosition(certificateCode: String): Int {
        mCardItems.forEachIndexed { index, bean ->
            if (bean is StoredValueCardEntity && bean.certificateCode == certificateCode) {
                return index
            }
        }
        return 0
    }

    /**
     * 添加数据（在原有列表基础上，添加新的数据在列表后面）
     */
    fun updateData(cardItems: MutableList<Any>) {
        val startIndex = mCardItems.size
        mCardItems.addAll(cardItems)
        notifyItemRangeChanged(startIndex, mCardItems.size)
    }


    private fun dealCountTime(holder: ViewHolder, diffStamp: Long, position: Int) {
        //将前一个缓存清除
        holder.countDownTimer?.cancel()
        if (diffStamp > 0) { //判断倒计时是否结束
            holder.countDownTimer = object : CountDownTimer(diffStamp, 1000) {
                override fun onTick(millisUntilFinished: Long) {
                    holder.binding.libUserAdapterCardPackagesCardItemCardFamilyCardTime.text =
                        getDayHourMinuteSecond(millisUntilFinished)
                }

                override fun onFinish() {
                    //倒计时结束
                    holder.binding.libUserAdapterCardPackagesCardItemCardFamilyCardTime.text = resetTime
                    //是否删除
                    //removeItem(position)
                }
            }.start()
            countDownMap.put(
                holder.binding.libUserAdapterCardPackagesCardItemCardFamilyCardTime.hashCode(),
                holder.countDownTimer
            )
        } else {
            holder.binding.libUserAdapterCardPackagesCardItemCardFamilyCardTime.text = resetTime
        }
    }

    /**
     * 将毫秒数换算成 1天 00：00:00 形式
     */
    fun getDayHourMinuteSecond(time: Long): String {
        val ss = 1000
        val mi = ss * 60
        val hh = mi * 60
        val dd = hh * 24
        val day = time / dd
        val hour = (time - day * dd) / hh
        val minute = (time - day * dd - hour * hh) / mi
        val second = (time - day * dd - hour * hh - minute * mi) / ss

        val strHour = if (hour < 10) "0$hour" else "" + hour
        val strMinute = if (minute < 10) "0$minute" else "" + minute
        val strSecond = if (second < 10) "0$second" else "" + second

        return if (day == 0L) {
            "$strHour:$strMinute:$strSecond"
        } else {
            "${day}天 $strHour:$strMinute:$strSecond"
        }
    }

    /**
     * 清空资源
     */
    fun cancelAllTimers() {
        if (countDownMap == null) {
            return
        }
        var i = 0
        val length = countDownMap.size()
        while (i < length) {
            val cdt = countDownMap[countDownMap.keyAt(i)]
            cdt?.cancel()
            i++
        }
    }

    private fun removeItem(position: Int) {
        mCardItems.removeAt(position)
        notifyItemRemoved(position)
    }

    inner class ViewHolder(val binding: LibUserAdapterCardPackagesCardItemBinding) : RecyclerView.ViewHolder(binding.root) {
        var countDownTimer: CountDownTimer? = null
    }

    companion object {
        val VALUE_CARD = 1
        val GIFT_CARD = 2
    }
}