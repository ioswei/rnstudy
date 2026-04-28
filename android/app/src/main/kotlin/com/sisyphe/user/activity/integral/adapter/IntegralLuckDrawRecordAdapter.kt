package com.sisyphe.user.activity.integral.adapter

import android.annotation.SuppressLint
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.text.Html
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.gaea.pojo.response.LuckyDrawRecordResponse
import com.sisyphe.toolkit.*
import com.sisyphe.mobile.databinding.*
import dagger.hilt.android.qualifiers.ActivityContext
import java.text.SimpleDateFormat
import java.util.*
import javax.inject.Inject


/**
 * 我的中奖记录
 */
class IntegralLuckDrawRecordAdapter @Inject constructor(
    @ActivityContext private val context: Context,
    val block: ((String, LuckyDrawRecordResponse.DataBean) -> Unit)? = null
) :
    RecyclerView.Adapter<RecyclerView.ViewHolder>() {
    companion object {
        /**
         * 积分
         */
        const val TYPE_INTEGRAL_RECORD_INTEGRAL = 1

        /**
         * 礼品卡
         */
        const val TYPE_INTEGRAL_RECORD_CARD = 2

        /**
         * 优惠券
         */
        const val TYPE_INTEGRAL_RECORD_COUPON = 3

        /**
         * 实物
         */
        const val TYPE_INTEGRAL_RECORD_ENTITY = 4

        /**
         * 自定义
         */
        const val TYPE_INTEGRAL_RECORD_CUSTOM = 5

        /**
         * 空布局
         */
        const val TYPE_INTEGRAL_RECORD_EMPTY = 6
    }


    private var mDatas = mutableListOf<LuckyDrawRecordResponse.DataBean>()

    private var mActivityStatus: String? = null


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        when (viewType) {
            TYPE_INTEGRAL_RECORD_INTEGRAL -> {
                val itemBinding = LibUserDialogIntegralLuckyDrawRecordItemOtherBinding.inflate(
                    LayoutInflater.from(parent.context), parent, false
                )
                return OtherViewHolder(itemBinding)
            }

            TYPE_INTEGRAL_RECORD_CARD -> {
                val itemBinding = LibUserDialogIntegralLuckyDrawRecordItemOtherBinding.inflate(
                    LayoutInflater.from(parent.context),
                    parent,
                    false
                )
                return OtherViewHolder(itemBinding)
            }

            TYPE_INTEGRAL_RECORD_COUPON -> {
                val itemBinding = LibUserDialogIntegralLuckyDrawRecordItemOtherBinding.inflate(
                    LayoutInflater.from(parent.context), parent, false
                )
                return OtherViewHolder(itemBinding)
            }

            TYPE_INTEGRAL_RECORD_ENTITY, TYPE_INTEGRAL_RECORD_CUSTOM -> {
                val itemBinding = LibUserDialogIntegralLuckyDrawRecordItemEntityBinding.inflate(
                    LayoutInflater.from(parent.context), parent, false
                )
                return EntityViewHolder(itemBinding)
            }

            else -> {
                val itemBinding = LibUserDialogIntegralLuckyDrawRecordItemOtherBinding.inflate(
                    LayoutInflater.from(parent.context), parent, false
                )
                return EmptyViewHolder(itemBinding)
            }
        }
    }

    @SuppressLint("Range")
    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val bean = mDatas[position]
        when (holder) {
            is OtherViewHolder -> {
                //积分、优惠券、礼品卡
                if (bean.prizeType?.value == "ELECTRONIC_CARD") {
                    holder.binding.libUserDialogIntegralLuckyDrawRecordItemIntegralLayout.visibility =
                        View.VISIBLE
                    // 兑换码

                    holder.binding.libUserDialogIntegralLuckyDrawRecordItemIntegralCodeNumber.text =
                        bean.redeemCode?.let { dealCodeNumberDesensitization(it) }
                    holder.binding.libUserDialogIntegralLuckyDrawRecordItemIntegralBtn.text = "去兑换"
                } else {
                    holder.binding.libUserDialogIntegralLuckyDrawRecordItemIntegralLayout.visibility =
                        View.GONE
                    holder.binding.libUserDialogIntegralLuckyDrawRecordItemIntegralBtn.text = "去查看"
                }
                holder.binding.libUserDialogIntegralLuckyDrawRecordItemIntegralTitle.text =
                    bean.prizeName
                holder.binding.libUserDialogIntegralLuckyDrawRecordItemIntegralTime.text =
                    bean.createTime?.let { dateConvert(it) }

                //点击事件处理
                holder.binding.libUserDialogIntegralLuckyDrawRecordItemIntegralLayout.setRepeatClickListener {
                    //复制兑换码
                    bean.redeemCode?.let { copyClipboar(it) }
                }
                holder.binding.libUserDialogIntegralLuckyDrawRecordItemIntegralBtn.setRepeatClickListener {
                    when (bean.prizeType?.value) {
                        "INTEGRAL" -> {
                            //积分
                            block?.invoke("INTEGRAL", bean)
                        }

                        "ELECTRONIC_CARD" -> {
                            //礼品卡
                            block?.invoke("ELECTRONIC_CARD", bean)
                        }

                        "COUPON" -> {
                            //优惠券
                            block?.invoke("COUPON", bean)
                        }
                    }
                }

            }

            is EntityViewHolder -> {
                //实体、自定义
                holder.binding.libUserDialogIntegralLuckyDrawRecordItemEntityTitle.text =
                    bean.prizeName
                holder.binding.libUserDialogIntegralLuckyDrawRecordItemEntityTime.text =
                    bean.createTime?.let { dateConvert(it) }

                //处理地址
                holder.binding.libUserDialogIntegralLuckyDrawRecordItemEntityAddressContent.visibility =
                    View.GONE
                holder.binding.libUserDialogIntegralLuckyDrawRecordItemEntityEditorAddress.visibility =
                    View.GONE
                holder.binding.libUserDialogIntegralLuckyDrawRecordItemEntityEditorInvalid.visibility =
                    View.GONE

                if (bean.consigneeName.isNullOrEmpty() && bean.consigneeTel.isNullOrEmpty() && bean.consigneeAddress.isNullOrEmpty()) {
                    if (mActivityStatus == "OVER") {
                        //活动结束，提示：活动已结束，由于您未填写收货地址，根据活动规则，您已被视为放弃获奖资格
                        holder.binding.libUserDialogIntegralLuckyDrawRecordItemEntityEditorInvalid.visibility =
                            View.VISIBLE
                    } else {
                        // 未填写
                        holder.binding.libUserDialogIntegralLuckyDrawRecordItemEntityEditorAddress.visibility =
                            View.VISIBLE
                    }
                } else {
                    //正常收货地址展示
                    holder.binding.libUserDialogIntegralLuckyDrawRecordItemEntityAddressContent.visibility =
                        View.VISIBLE
                    holder.binding.libUserDialogIntegralLuckyDrawRecordItemEntityAddressAddressee.text =
                        Html.fromHtml("<b>收件人</b>")
                    holder.binding.libUserDialogIntegralLuckyDrawRecordItemEntityAddressAddresseeName.text =
                        bean.consigneeName

                    //联系电话
                    holder.binding.libUserDialogIntegralLuckyDrawRecordItemEntityAddressPhone.visibility = View.GONE
                    holder.binding.libUserDialogIntegralLuckyDrawRecordItemEntityAddressPhoneNumber.visibility = View.GONE
                    holder.binding.libUserDialogIntegralLuckyDrawRecordItemEntityAddressPhone1.visibility = View.GONE
                    holder.binding.libUserDialogIntegralLuckyDrawRecordItemEntityAddressPhoneNumber1.visibility = View.GONE
                    holder.binding.libUserDialogIntegralLuckyDrawRecordItemEntityAddressPhone.text =
                        Html.fromHtml("<b>联系电话</b>")
                    holder.binding.libUserDialogIntegralLuckyDrawRecordItemEntityAddressPhoneNumber.text =
                        bean.consigneeTel?.let { dealPhoneDesensitization(it) }

                    holder.binding.libUserDialogIntegralLuckyDrawRecordItemEntityAddressPhone1.text =
                        Html.fromHtml("<b>联系电话</b>")
                    holder.binding.libUserDialogIntegralLuckyDrawRecordItemEntityAddressPhoneNumber1.text =
                        bean.consigneeTel?.let { dealPhoneDesensitization(it) }
                    if ((bean.consigneeName?.length ?: 0) > 4) {
                        holder.binding.libUserDialogIntegralLuckyDrawRecordItemEntityAddressPhone1.visibility = View.VISIBLE
                        holder.binding.libUserDialogIntegralLuckyDrawRecordItemEntityAddressPhoneNumber1.visibility = View.VISIBLE
                    } else {
                        holder.binding.libUserDialogIntegralLuckyDrawRecordItemEntityAddressPhone.visibility = View.VISIBLE
                        holder.binding.libUserDialogIntegralLuckyDrawRecordItemEntityAddressPhoneNumber.visibility = View.VISIBLE
                    }

                    //详细地址信息
                    holder.binding.libUserDialogIntegralLuckyDrawRecordItemEntityAddress.text =
                        Html.fromHtml("<b>收货地址</b>&nbsp;&nbsp;${bean.consigneeAddress}")
                }

                //点击事件处理
                holder.binding.libUserDialogIntegralLuckyDrawRecordItemEntityEditorAddressBtn.setRepeatClickListener {
                    // 地址管理页面
                    block?.invoke("ADDRESS_MANAGER", bean)
                }
                holder.binding.libUserDialogIntegralLuckyDrawRecordItemEntityCustomerBtn.setRepeatClickListener {
                    //在线客服
                    block?.invoke("CUSTOMER", bean)
                }
            }

            is EmptyViewHolder -> {
            }
        }
    }

    override fun getItemCount(): Int {
        return mDatas.size
    }

    override fun getItemViewType(position: Int): Int {
        val beanType = if (mDatas.size > position) {
            mDatas[position].prizeType?.value
        } else {
            "EMPTY"
        }

        val type = when (beanType) {
            "INTEGRAL" -> {
                TYPE_INTEGRAL_RECORD_INTEGRAL
            }

            "ELECTRONIC_CARD" -> {
                TYPE_INTEGRAL_RECORD_CARD
            }

            "COUPON" -> {
                TYPE_INTEGRAL_RECORD_COUPON
            }

            "REAL" -> {
                TYPE_INTEGRAL_RECORD_ENTITY
            }

            "CUSTOM" -> {
                TYPE_INTEGRAL_RECORD_CUSTOM
            }

            else -> {
                TYPE_INTEGRAL_RECORD_EMPTY
            }
        }
        return type
    }

    fun update(recordBeans: MutableList<LuckyDrawRecordResponse.DataBean>, activityStatus: String) {
        this.mActivityStatus = activityStatus
        mDatas.clear()
        mDatas.addAll(recordBeans)
        notifyDataSetChanged()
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
    private fun copyClipboar(codeNumber: String) {
        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val mClipData = ClipData.newPlainText(
            "Label",
            codeNumber
        )
        cm.setPrimaryClip(mClipData)
        context.toast("复制成功")
    }

    inner class OtherViewHolder(var binding: LibUserDialogIntegralLuckyDrawRecordItemOtherBinding) :
        RecyclerView.ViewHolder(binding.root)

    inner class EntityViewHolder(var binding: LibUserDialogIntegralLuckyDrawRecordItemEntityBinding) :
        RecyclerView.ViewHolder(binding.root)


    inner class EmptyViewHolder(var binding: LibUserDialogIntegralLuckyDrawRecordItemOtherBinding) :
        RecyclerView.ViewHolder(binding.root)

}