package com.sisyphe.user.activity.integral.adapter

import android.annotation.SuppressLint
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.text.Spannable
import android.text.style.ForegroundColorSpan
import android.text.style.LeadingMarginSpan
import android.text.style.StyleSpan
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.text.buildSpannedString
import androidx.recyclerview.widget.RecyclerView
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.gaea.pojo.response.LuckyDrawRecordResponse
import com.sisyphe.toolkit.convertToTimestamp
import com.sisyphe.toolkit.roundPx
import com.sisyphe.toolkit.toast
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibUserAdapterLuckyDrawRecordsElectronBinding
import com.sisyphe.mobile.databinding.LibUserAdapterLuckyDrawRecordsEntityBinding
import java.text.SimpleDateFormat
import java.util.*

class LuckyDrawRecordsAdapter(
    val block: ((String, LuckyDrawRecordResponse.DataBean) -> Unit)? = null
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private val items = mutableListOf<LuckyDrawRecordResponse.DataBean>()

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return when (viewType) {
            ItemType.ITEM_ENTITY.type -> {
                EntityViewHolder(LibUserAdapterLuckyDrawRecordsEntityBinding.inflate(LayoutInflater.from(parent.context), parent, false))
            }

            else -> {
                ElectronViewHolder(LibUserAdapterLuckyDrawRecordsElectronBinding.inflate(LayoutInflater.from(parent.context), parent, false))
            }
        }
    }

    override fun getItemCount(): Int {
        return items.size
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        when (holder) {
            is EntityViewHolder -> {
                bindEntityData(holder, position)
            }

            is ElectronViewHolder -> {
                bindElectronData(holder, position)
            }
        }
    }

    override fun getItemViewType(position: Int): Int {
        return when (items[position].prizeType?.value) {
            "INTEGRAL", "ELECTRONIC_CARD", "COUPON" -> {
                ItemType.ITEM_ELECTRON.type
            }

            "REAL", "CUSTOM" -> {
                ItemType.ITEM_ENTITY.type
            }

            else -> {
                ItemType.ITEM_ELECTRON.type
            }
        }
    }

    inner class EntityViewHolder(val binding: LibUserAdapterLuckyDrawRecordsEntityBinding) : RecyclerView.ViewHolder(binding.root)

    inner class ElectronViewHolder(val binding: LibUserAdapterLuckyDrawRecordsElectronBinding) : RecyclerView.ViewHolder(binding.root)

    private fun bindEntityData(holder: EntityViewHolder, position: Int) {
        val item = items[position]
        holder.binding.libUserAdapterLuckyDrawRecordsEntityGrade.apply {
            setTextColor_(
                when (item.prizeGrade?.value) {
                    "ONE" -> Color.parseColor("#C50000")
                    "TWO" -> Color.parseColor("#C37510")
                    "THREE" -> Color.parseColor("#046626")
                    "FOUR" -> Color.parseColor("#165F82")
                    else -> Color.parseColor("#333333")
                }
            )
            text = when (item.prizeGrade?.value) {
                "ONE" -> "一等奖"
                "TWO" -> "二等奖"
                "THREE" -> "三等奖"
                "FOUR" -> "四等奖"
                else -> "五等奖"
            }
            setBackgroundColor_(
                when (item.prizeGrade?.value) {
                    "ONE" -> Color.parseColor("#CCFCF4F4")
                    "TWO" -> Color.parseColor("#CCFBF5EF")
                    "THREE" -> Color.parseColor("#CCECF4F0")
                    "FOUR" -> Color.parseColor("#CCE4EDFA")
                    else -> Color.parseColor("#CCEBEBEB")
                }
            )
            visibility = if (item.prizeGrade != null) {
                View.VISIBLE
            } else {
                View.GONE
            }
        }

        //实体、自定义
        holder.binding.libUserAdapterLuckyDrawRecordsEntityTitle.apply {
            text = buildSpannedString {
                if (item.prizeGrade != null) {
                    append(" ", LeadingMarginSpan.Standard(58f.roundPx(), 0), Spannable.SPAN_INCLUSIVE_INCLUSIVE)
                }
                append(item.prizeName)
            }
        }
        holder.binding.libUserAdapterLuckyDrawRecordsEntityTime.text = item.createTime?.let { dateConvert(it) }

        //处理地址
        holder.binding.libUserAdapterLuckyDrawRecordsEntityAddressInfo.visibility = View.GONE
        holder.binding.libUserAdapterLuckyDrawRecordsEntityAddAddress.visibility = View.GONE
        holder.binding.libUserAdapterLuckyDrawRecordsEntityInvalid.visibility = View.GONE

        if (item.consigneeName.isNullOrEmpty() && item.consigneeTel.isNullOrEmpty() && item.consigneeAddress.isNullOrEmpty()) {
            if (item.activityStatus?.value == "OVER") {
                //活动结束，提示：活动已结束，由于您未填写收货地址，根据活动规则，您已被视为放弃获奖资格
                holder.binding.libUserAdapterLuckyDrawRecordsEntityInvalid.visibility = View.VISIBLE
            } else {
                // 未填写
                holder.binding.libUserAdapterLuckyDrawRecordsEntityAddAddress.visibility = View.VISIBLE
            }
        } else {
            //正常收货地址展示
            holder.binding.libUserAdapterLuckyDrawRecordsEntityAddressInfo.visibility = View.VISIBLE
            holder.binding.libUserAdapterLuckyDrawRecordsEntityPersonName.apply {
                text = buildSpannedString {
                    append("收件人  ", StyleSpan(Typeface.BOLD), Spannable.SPAN_EXCLUSIVE_EXCLUSIVE)
                    append(item.consigneeName)
                }
            }

            //联系电话
            holder.binding.libUserAdapterLuckyDrawRecordsEntityPersonPhone.apply {
                text = buildSpannedString {
                    append("联系电话  ", StyleSpan(Typeface.BOLD), Spannable.SPAN_EXCLUSIVE_EXCLUSIVE)
                    append(item.consigneeTel?.let { dealPhoneDesensitization(it) })
                }
            }

            //详细地址信息
            holder.binding.libUserAdapterLuckyDrawRecordsEntityPersonAddress.apply {
                text = buildSpannedString {
                    append("收货地址  ", StyleSpan(Typeface.BOLD), Spannable.SPAN_EXCLUSIVE_EXCLUSIVE)
                    append(item.consigneeAddress)
                }
            }

            // 快递公司
            holder.binding.libUserAdapterLuckyDrawRecordsEntityPostalCompany.apply {
                text = buildSpannedString {
                    if (item.hasLogistics) {
                        append("快递公司  ", StyleSpan(Typeface.BOLD), Spannable.SPAN_EXCLUSIVE_EXCLUSIVE)
                        append(item.logisticsCompany ?: "", ForegroundColorSpan(Color.parseColor("#333333")), Spannable.SPAN_INCLUSIVE_EXCLUSIVE)
                    } else {
                        append("快递信息  ", StyleSpan(Typeface.BOLD), Spannable.SPAN_EXCLUSIVE_EXCLUSIVE)
                        append("商品准备中，快递信息稍后更新", ForegroundColorSpan(Color.parseColor("#999999")), Spannable.SPAN_INCLUSIVE_EXCLUSIVE)
                    }
                }
            }

            // 快递单号
            holder.binding.libUserAdapterLuckyDrawRecordsEntityPostalNumber.apply {
                visibility = if (item.hasLogistics) View.VISIBLE else View.GONE
                text = buildSpannedString {
                    append("快递单号  ", StyleSpan(Typeface.BOLD), Spannable.SPAN_EXCLUSIVE_EXCLUSIVE)
                    append(item.logisticsCode ?: "")
                }
            }
            holder.binding.libUserAdapterLuckyDrawRecordsEntityPostalNumberImg.apply {
                visibility = if (item.hasLogistics) View.VISIBLE else View.GONE
                setRepeatClickListener {
                    item.logisticsCode?.let { copyClipboar(context, it) }
                }
            }
        }

        // 积分抽奖记录页，描述文案修改
        holder.binding.libUserAdapterLuckyDrawRecordsEntityDesc.apply {
            if (item.remark?.isNotEmpty() == true) {
                text = item.remark
                visibility = View.VISIBLE
            } else {
                visibility = View.GONE
            }
        }

        //点击事件处理
        holder.binding.libUserAdapterLuckyDrawRecordsEntityAddressBtn.setRepeatClickListener {
            // 地址管理页面
            block?.invoke("ADDRESS_MANAGER", item)
        }
    }

    private fun bindElectronData(holder: ElectronViewHolder, position: Int) {
        val item = items[position]
        holder.binding.libUserAdapterLuckyDrawRecordsElectronGrade.apply {
            setTextColor_(
                when (item.prizeGrade?.value) {
                    "ONE" -> Color.parseColor("#C50000")
                    "TWO" -> Color.parseColor("#C37510")
                    "THREE" -> Color.parseColor("#046626")
                    "FOUR" -> Color.parseColor("#165F82")
                    else -> Color.parseColor("#333333")
                }
            )
            text = when (item.prizeGrade?.value) {
                "ONE" -> "一等奖"
                "TWO" -> "二等奖"
                "THREE" -> "三等奖"
                "FOUR" -> "四等奖"
                else -> "五等奖"
            }
            setBackgroundColor_(
                when (item.prizeGrade?.value) {
                    "ONE" -> Color.parseColor("#CCFCF4F4")
                    "TWO" -> Color.parseColor("#CCFBF5EF")
                    "THREE" -> Color.parseColor("#CCECF4F0")
                    "FOUR" -> Color.parseColor("#CCE4EDFA")
                    else -> Color.parseColor("#CCEBEBEB")
                }
            )
            visibility = if (item.prizeGrade != null) {
                View.VISIBLE
            } else {
                View.GONE
            }
        }
        // 标题
        holder.binding.libUserAdapterLuckyDrawRecordsElectronTitle.apply {
            text = buildSpannedString {
                if (item.prizeGrade != null) {
                    append(" ", LeadingMarginSpan.Standard(58f.roundPx(), 0), Spannable.SPAN_INCLUSIVE_INCLUSIVE)
                }
                append(item.prizeName)
            }
        }
        //积分、优惠券、礼品卡
        if (item.prizeType?.value == "ELECTRONIC_CARD") {
            // 兑换码
            holder.binding.libUserAdapterLuckyDrawRecordsElectronNumber.apply {
                visibility = View.VISIBLE
                text = buildSpannedString {
                    append("兑换码  ", ForegroundColorSpan(Color.parseColor("#7A7A7A")), Spannable.SPAN_INCLUSIVE_EXCLUSIVE)
                    append(item.redeemCode?.let { dealCodeNumberDesensitization(it) })
                }
            }
            holder.binding.libUserAdapterLuckyDrawRecordsEntityMore.text = "去兑换"
        } else {
            holder.binding.libUserAdapterLuckyDrawRecordsElectronNumber.visibility = View.GONE
            holder.binding.libUserAdapterLuckyDrawRecordsEntityMore.text = "去查看"
        }
        holder.binding.libUserAdapterLuckyDrawRecordsEntityTime.text = item.createTime?.let { dateConvert(it) }

        //点击事件处理
        holder.binding.libUserAdapterLuckyDrawRecordsElectronNumber.apply {
            setRepeatClickListener {
                //复制兑换码
                item.redeemCode?.let { copyClipboar(context, it) }
            }
        }
        holder.binding.libUserAdapterLuckyDrawRecordsEntityMore.setRepeatClickListener {
            when (item.prizeType?.value) {
                "INTEGRAL" -> {
                    //积分
                    block?.invoke("INTEGRAL", item)
                }

                "ELECTRONIC_CARD" -> {
                    //礼品卡
                    block?.invoke("ELECTRONIC_CARD", item)
                }

                "COUPON" -> {
                    //优惠券
                    block?.invoke("COUPON", item)
                }
            }
        }
    }

    @SuppressLint("NotifyDataSetChanged")
    fun setData(data: MutableList<LuckyDrawRecordResponse.DataBean>) {
        items.apply {
            clear()
            addAll(data)
        }
        notifyDataSetChanged()
    }

    @SuppressLint("NotifyDataSetChanged")
    fun updateData(data: MutableList<LuckyDrawRecordResponse.DataBean>) {
        items.apply {
            addAll(data)
        }
        notifyDataSetChanged()
    }

    @SuppressLint("NotifyDataSetChanged")
    fun updateOneData(data: LuckyDrawRecordResponse.DataBean) {
        var dataIndex = -1
        items.forEachIndexed { index, dataBean ->
            if (dataBean.id == data.id) {
                dataIndex = index
            }
        }
        if (dataIndex >= 0) {
            items[dataIndex] = data
        }
        notifyItemChanged(dataIndex)
    }

    /**
     * 处理卡号脱敏
     */
    private fun dealCodeNumberDesensitization(original: String): String {
        val endIndex = if (original.length <= 4) {
            0
        } else {
            original.length.minus(4)
        }
        return if (original.length <= 4) {
            original
        } else {
            "*".repeat(endIndex) + original.substring(
                startIndex = endIndex,
                endIndex = original.length
            )
        }
    }

    /**
     * 时间格式转换
     */
    private fun dateConvert(dateStr: String): String {
        val timeStamp = dateStr.convertToTimestamp()
        val sdf = SimpleDateFormat("yyyy年MM月dd日 HH:mm")//yyyy-MM-dd HH:mm:ss
        return sdf.format(Date(timeStamp))
    }

    /**
     * 复制到剪切板
     */
    private fun copyClipboar(context: Context, codeNumber: String) {
        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val mClipData = ClipData.newPlainText(
            "Label",
            codeNumber
        )
        cm.setPrimaryClip(mClipData)
        context.toast("复制成功")
    }

    /**
     * 处理电话脱敏
     */
    private fun dealPhoneDesensitization(original: String): String {
        //带区号的长度
        val originalLength = original.length
        //纯电话号码长度
        val simpleLength = original.length - 3
        //去除区号和脱敏位后的长度
        val limtLength = simpleLength - 4

        val startCount = if (limtLength >= 2) {
            // 地址管理列表区号
            limtLength / 2
        } else {
            -1
        }
        if (startCount > 0) {
            //脱敏处理
            if (simpleLength == 11) {
                val firstParagraphEndIndex = startCount + 3
                val firstParagraph =
                    original.substring(startIndex = 0, endIndex = firstParagraphEndIndex)
                val endParagraph = original.substring(
                    startIndex = firstParagraphEndIndex + 4,
                    endIndex = originalLength
                )
                return firstParagraph + "*".repeat(4) + endParagraph
            } else {
                val firstParagraphEndIndex = startCount + 3 - 1
                val firstParagraph =
                    original.substring(startIndex = 0, endIndex = firstParagraphEndIndex)
                val endParagraph = original.substring(
                    startIndex = firstParagraphEndIndex + 4,
                    endIndex = originalLength
                )
                return firstParagraph + "*".repeat(4) + endParagraph
            }
        }
        return original
    }

    enum class ItemType(val type: Int, val describe: String) {
        ITEM_ENTITY(0, "实物"),
        ITEM_ELECTRON(1, "电子"),
    }


}