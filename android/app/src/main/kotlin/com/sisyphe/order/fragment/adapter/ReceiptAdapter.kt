package com.sisyphe.order.fragment.adapter

import android.annotation.SuppressLint
import android.content.Context
import android.text.TextUtils
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.sisyphe.framework.R
import com.sisyphe.framework.appendAuthorName
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.gaea.entity.InvoiceEntity
import com.sisyphe.gaea.pojo.response.ReceiptListResponseX
import com.sisyphe.mobile.databinding.LibOrderItemReceiptItemBinding
import com.sisyphe.toolkit.BigDecimalUtils
import com.sisyphe.toolkit.TimeUtil
import dagger.hilt.android.qualifiers.ActivityContext
import javax.inject.Inject

/**
 *Created by chm
 *on 2020/11/30
 */
class ReceiptAdapter @Inject constructor(@ActivityContext private val context: Context) : RecyclerView.Adapter<ReceiptAdapter.ViewHolder>() {

    companion object {
        const val UNINVOICED = 1
        const val INVOICING = 2
        const val INVOICED = 3
    }

    private var datas = mutableListOf<ReceiptListResponseX.ReceiptBean>()

    private var type: Int = INVOICED

    var mItemClickListener: OnItemClickCallBack? = null

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return ViewHolder(LibOrderItemReceiptItemBinding.inflate(LayoutInflater.from(parent.context), parent, false))
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val bean = datas[position]
        if (position == datas.size - 1) {
            holder.binding.libOrderIncludeReceiptGrayLine.visibility = View.GONE
        }
        if (bean.invoiceCompatibleHandleResultDTO?.isOldOrder == true) {
            /*老订单*/
            if (bean.invoiceCompatibleHandleResultDTO?.isMakeInvoice == true) {
                /*老订单已开票*/
                holder.binding.libOrderIncludeReceiptStatusTv.apply {
                    text = "已开票"
//                    setTextColor(Color.parseColor("#FF046626"))
                }
                holder.binding.libOrderIncludeReceiptBottomLayout.visibility = View.GONE
            } else {
                holder.binding.libOrderIncludeReceiptStatusTv.apply {
                    text = "未开票"
//                    setTextColor(Color.parseColor("#FFC50000"))
                }
                holder.binding.libOrderIncludeReceiptBottomLayout.visibility = View.VISIBLE
                holder.binding.libOrderIncludeReceiptChangeBtn.text = "申请开票"
            }
        } else {
            /*新订单*/
            when (bean.orderInvoiceDetailV2DTO?.appInvoiceStatusEnum) {
                InvoiceEntity.InvoiceStatus.ZERO_AMOUNT_NO_OPEN_INVOICE.name,
                InvoiceEntity.InvoiceStatus.NOT_INVOICE.name -> {
                    holder.binding.libOrderIncludeReceiptStatusTv.apply {
                        text = "未开票"
//                        setTextColor(Color.parseColor("#FFC50000"))
                    }
                    holder.binding.libOrderIncludeReceiptBottomLayout.visibility = View.VISIBLE
                    holder.binding.libOrderIncludeReceiptChangeBtn.text = "申请开票"
                }
                InvoiceEntity.InvoiceStatus.APPLY_INVOICE.name -> {
                    holder.binding.libOrderIncludeReceiptStatusTv.apply {
                        text = "已申请开票"
//                        setTextColor(Color.parseColor("#FFD7A462"))
                    }
                    holder.binding.libOrderIncludeReceiptBottomLayout.visibility = View.VISIBLE
                    holder.binding.libOrderIncludeReceiptChangeBtn.text = "修改发票"
                }
                InvoiceEntity.InvoiceStatus.PROCESSING_INVOICE.name -> {
                    holder.binding.libOrderIncludeReceiptStatusTv.apply {
                        text = "开票中"
//                        setTextColor(Color.parseColor("#FFD7A462"))
                    }
                    holder.binding.libOrderIncludeReceiptBottomLayout.visibility = View.GONE
                }
                InvoiceEntity.InvoiceStatus.PROCESSED_INVOICE.name -> {
                    holder.binding.libOrderIncludeReceiptStatusTv.apply {
                        text = "已开票"
//                        setTextColor(Color.parseColor("#FF046626"))
                    }
                    holder.binding.libOrderIncludeReceiptBottomLayout.visibility = View.VISIBLE
                    holder.binding.libOrderIncludeReceiptChangeBtn.text = "发票详情"
                }
                InvoiceEntity.InvoiceStatus.NO_OPEN_INVOICE.name -> {
                    holder.binding.libOrderIncludeReceiptStatusTv.apply {
                        text = "不可开票"
//                        setTextColor(Color.parseColor("#FF7A7A7A"))
                    }
                    holder.binding.libOrderIncludeReceiptBottomLayout.visibility = View.GONE
                }
                InvoiceEntity.InvoiceStatus.CANCEL_INVOICE.name -> {
                    holder.binding.libOrderIncludeReceiptStatusTv.apply {
                        text = "取消开票"
//                        setTextColor(Color.parseColor("#FF7A7A7A"))
                    }
                    holder.binding.libOrderIncludeReceiptBottomLayout.visibility = View.GONE
                }
            }
            // 发票已红冲
            if (bean.orderInvoiceDetailV2DTO?.invoiceStatus == "RED_INVOICE") {
                holder.binding.libOrderIncludeReceiptStatusTv.apply {
                    text = "未开票"
                }
                holder.binding.libOrderIncludeReceiptBottomLayout.visibility = View.VISIBLE
                holder.binding.libOrderIncludeReceiptChangeBtn.text = "申请开票"
            }
        }
        if (!bean.orderMainInfoDTO?.createTime.isNullOrEmpty()) {
            holder.binding.libOrderIncludeReceiptOrderTimeText.text = bean.orderMainInfoDTO?.createTime?.let { TimeUtil.getDateFromDate2(it, TimeUtil.MYYYYM_MDDHHMM_FORMAT) }
        }
        holder.binding.libOrderIncludeReceiptTotalPriceTv.text = String.format("%s", "¥ ${BigDecimalUtils.formatPrice(bean.orderMainInfoDTO?.tradeAmount ?: "0")}")
        var totalNumber = 0
        if (bean.orderListInfoV2DTO.size > 0) {
            for (index in 0 until bean.orderListInfoV2DTO.size) {
                totalNumber += bean.orderListInfoV2DTO[index].amount
            }
        }
        holder.binding.libOrderIncludeReceiptGoodsNumTv.text = String.format("%s", "共${totalNumber}件")
        holder.binding.libOrderIncludeReceiptOrderCodeText.text = String.format("%s", "订单号：${bean.orderMainInfoDTO?.orderCode}")
        if (bean.orderListInfoV2DTO.isNotEmpty()) {
            holder.binding.libOrderIncludeReceiptItemFirstImg.setImageUrl(bean.orderListInfoV2DTO[0].skuImageUrl, R.mipmap.lib_im_pld_book, 1)

            if (bean.orderListInfoV2DTO.size > 1) {
                //显示多本书图片
                holder.binding.libOrderIncludeReceiptItemSecondImg.visibility = View.VISIBLE
                holder.binding.libOrderIncludeReceiptItemSecondImg.setImageUrl(bean.orderListInfoV2DTO[1].skuImageUrl, R.mipmap.lib_im_pld_book, 1)

                if (bean.orderListInfoV2DTO.size > 2) {
                    holder.binding.libOrderIncludeReceiptItemThirdImg.visibility = View.VISIBLE
                    holder.binding.libOrderIncludeReceiptItemThirdImg.setImageUrl(bean.orderListInfoV2DTO[2].skuImageUrl, R.mipmap.lib_im_pld_book, 1)
                }

                holder.binding.libOrderIncludeReceiptTitleTv.visibility = View.GONE
                holder.binding.libOrderIncludeReceiptAuthorTv.visibility = View.GONE
                holder.binding.libOrderIncludeReceiptPressTv.visibility = View.GONE
                holder.binding.libOrderIncludeReceiptShoppingAttributeTv.visibility = View.GONE
            } else {
                holder.binding.libOrderIncludeReceiptItemSecondImg.visibility = View.GONE
                holder.binding.libOrderIncludeReceiptItemThirdImg.visibility = View.GONE
                var name = bean.orderListInfoV2DTO[0].appShowName
                if (TextUtils.isEmpty(name)) {
                    name = bean.orderListInfoV2DTO[0].skuName
                }
                if (TextUtils.isEmpty(name)) {
                    name = bean.orderListInfoV2DTO[0].spuName
                }
                holder.binding.libOrderIncludeReceiptTitleTv.text = name
                holder.binding.libOrderIncludeReceiptTitleTv.visibility = View.VISIBLE
                if (bean.orderListInfoV2DTO[0].skuType == 1 || bean.orderListInfoV2DTO[0].skuType == 4) {//1图书 3文创 ,
                    holder.binding.libOrderIncludeReceiptAuthorTv.text = bean.orderListInfoV2DTO[0].authorAdapter.appendAuthorName()
                    holder.binding.libOrderIncludeReceiptAuthorTv.visibility = View.VISIBLE
                    holder.binding.libOrderIncludeReceiptPressTv.text = bean.orderListInfoV2DTO[0].publisher
                    holder.binding.libOrderIncludeReceiptPressTv.visibility = View.VISIBLE
                    holder.binding.libOrderIncludeReceiptShoppingAttributeTv.visibility = View.GONE
                } else if (bean.orderListInfoV2DTO[0].skuType == 3) {
                    holder.binding.libOrderIncludeReceiptAuthorTv.visibility = View.GONE
                    holder.binding.libOrderIncludeReceiptPressTv.visibility = View.GONE
                    val skuAttributeS = bean.orderListInfoV2DTO[0].skuAttribute.replace("|", "  ")
                    if (skuAttributeS.isNotEmpty()) {
                        holder.binding.libOrderIncludeReceiptShoppingAttributeTv.visibility = View.VISIBLE
                        holder.binding.libOrderIncludeReceiptShoppingAttributeTv.text = skuAttributeS.trimEnd()
                    }
                }
            }
        }

        holder.binding.libOrderIncludeReceiptChangeBtn.setRepeatClickListener {
            mItemClickListener?.onReceiptClick(bean)
        }
    }

    override fun getItemCount(): Int {
        return datas.size
    }

    override fun getItemViewType(position: Int): Int {
        return position
    }

    fun setType(type: Int) {
        when (type) {
            1 -> this.type = UNINVOICED
            2 -> this.type = INVOICING
            3 -> this.type = INVOICED
        }
    }

    @SuppressLint("NotifyDataSetChanged")
    fun addData(list: List<ReceiptListResponseX.ReceiptBean>?) {
        datas.clear()
        list?.let { datas.addAll(it) }
        notifyDataSetChanged()
    }

    class ViewHolder(val binding: LibOrderItemReceiptItemBinding) : RecyclerView.ViewHolder(binding.root)

    interface OnItemClickCallBack {
        fun onReceiptClick(data: ReceiptListResponseX.ReceiptBean)
    }
}