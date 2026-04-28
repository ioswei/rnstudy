package com.sisyphe.order.activity.adapter

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.text.SpannableString
import android.text.Spanned
import android.text.TextPaint
import android.text.TextUtils
import android.text.method.LinkMovementMethod
import android.text.style.ClickableSpan
import android.text.style.ForegroundColorSpan
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import androidx.constraintlayout.widget.ConstraintLayout
import com.chad.library.adapter.base.BaseQuickAdapter
import com.chad.library.adapter.base.BaseViewHolder
import com.sisyphe.gaea.entity.DeliveryDetailsRunningWaterEntity
import com.sisyphe.mobile.R
import com.sisyphe.toolkit.roundPx
import com.sisyphe.toolkit.toast
import java.util.regex.Matcher
import java.util.regex.Pattern

class OrderLogisticsDetailAdapter(datas: MutableList<DeliveryDetailsRunningWaterEntity>?, var onBlock: ((String) -> Unit)? = null) :
    BaseQuickAdapter<DeliveryDetailsRunningWaterEntity, BaseViewHolder>(R.layout.lib_order_adapter_logistics_detail, datas) {

    override fun convert(helper: BaseViewHolder, item: DeliveryDetailsRunningWaterEntity) {
        val container = helper.getView<ConstraintLayout>(R.id.lib_order_adapter_logistics_container)
        val layoutParams: ConstraintLayout.LayoutParams = container.layoutParams as ConstraintLayout.LayoutParams
        val dotImageView = helper.getView<ImageView>(R.id.lib_order_adapter_logistics_dot)
        val statusTitle = helper.getView<TextView>(R.id.lib_order_adapter_logistics_status)
        val contentText = helper.getView<TextView>(R.id.lib_order_adapter_logistics_text)
        statusTitle.typeface = Typeface.DEFAULT
        statusTitle.setTextColor(Color.parseColor("#999999"))
        contentText.typeface = Typeface.DEFAULT
        contentText.setTextColor(Color.parseColor("#999999"))
        when (helper.layoutPosition - headerLayoutCount) {
            0 -> {
                // 顶部
                helper.setGone(R.id.lib_order_logistics_dash_top, false)
                helper.setGone(R.id.lib_order_logistics_dash_bottom, mData.size > 1)
                layoutParams.topMargin = 0
                dotImageView.setImageResource(R.drawable.lib_order_ic_logistics_green_point)
                if (item.stateStr.isNotEmpty()) {
                    if (item.stateStr.contains("异常"))
                        statusTitle.setTextColor(Color.parseColor("#E91331"))
                    else
                        statusTitle.setTextColor(Color.parseColor("#000000"))
                    statusTitle.typeface = Typeface.DEFAULT_BOLD
                } else {
                    contentText.typeface = Typeface.DEFAULT_BOLD
                    contentText.setTextColor(Color.parseColor("#000000"))
                }
            }

            (mData.size - 1) -> {
                // 底部
                helper.setGone(R.id.lib_order_logistics_dash_top, true)
                helper.setGone(R.id.lib_order_logistics_dash_bottom, false)
                layoutParams.topMargin = 16f.roundPx()
                dotImageView.setImageResource(R.drawable.lib_order_ic_wuliu_point)
            }

            else -> {
                // 中间
                helper.setGone(R.id.lib_order_logistics_dash_top, true)
                helper.setGone(R.id.lib_order_logistics_dash_bottom, true)
                layoutParams.topMargin = 16f.roundPx()
                dotImageView.setImageResource(R.drawable.lib_order_ic_wuliu_point)
            }
        }
        val timeFormat = getDateStringSelf(item.time)
        helper.setGone(R.id.lib_order_adapter_logistics_status, item.deliveryTypeDesc.isNotEmpty())
        helper.setText(R.id.lib_order_adapter_logistics_status, item.deliveryTypeDesc)
        helper.setText(R.id.lib_order_adapter_logistics_text, item.content)
        helper.setText(R.id.lib_order_adapter_logistics_time, timeFormat)
        val content = helper.getView<TextView>(R.id.lib_order_adapter_logistics_text)
        content.text = formatStr(item.content)
        content.setOnLongClickListener {
            val cm = mContext.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            val mClipData = ClipData.newPlainText("Label", item.content)
            cm.setPrimaryClip(mClipData)
            mContext.toast("复制成功")
            false
        }
        content.movementMethod = LinkMovementMethod.getInstance()
    }

    private fun formatStr(messageStr: String): SpannableString {
        val returnStr = SpannableString(messageStr)
        val p: Pattern = Pattern.compile("\\d{3,4}[- ]?\\d{7,8}")
        val m: Matcher = p.matcher(messageStr)
        while (m.find()) {
            val phoneStr = m.group()
            if (!TextUtils.isEmpty(phoneStr)) {
                val startIndex = messageStr.indexOf(phoneStr)
                returnStr.setSpan(ClickableSpans(phoneStr), startIndex, startIndex + phoneStr.length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
                returnStr.setSpan(ForegroundColorSpan(Color.parseColor("#D7A462")), startIndex, startIndex + phoneStr.length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
            }
        }
        return returnStr
    }

    private fun getDateStringSelf(time: String): String {
        val returnStr = StringBuilder()
        if (time.length >= 11) {
            returnStr.append(time.subSequence(0, 4))
            returnStr.append("年")
            returnStr.append(time.subSequence(5, 7))
            returnStr.append("月")
            returnStr.append(time.subSequence(8, 10))
            returnStr.append("日")
            returnStr.append(" ${time.substring(11)}")
        }
        return returnStr.toString()
    }

    open inner class ClickableSpans(private val phoneStr: String) : ClickableSpan() {
        override fun onClick(widget: View) {
            onBlock?.invoke(phoneStr)
        }

        override fun updateDrawState(ds: TextPaint) {
            super.updateDrawState(ds)
            ds.isUnderlineText = false
        }
    }
}