package com.sisyphe.order.activity.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView
import com.alibaba.android.arouter.launcher.ARouter
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.gaea.entity.InvoiceEntity
import com.sisyphe.mobile.databinding.LibOrderAdapterInvoiceListBinding
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.mContext
import com.sisyphe.toolkit.toast
import javax.inject.Inject

class InvoiceListAdapter @Inject constructor(val context: Context, val block: (InvoiceEntity.InfoDTOEntity) -> Unit) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private val arrayList = mutableListOf<InvoiceEntity.InfoDTOEntity>()

    private var invoiceEntity: InvoiceEntity? = null

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return Holder(LibOrderAdapterInvoiceListBinding.inflate(LayoutInflater.from(parent.context), parent, false))
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val bean = arrayList[position]
        if (holder is Holder) {
            holder.binding.libOrderAdapterInvoiceListInvoiceType.text = invoiceEntity?.appInvoiceType?.name ?: "电子普通发票"

            val invoiceStatus = when (invoiceEntity?.appInvoiceStatusEnum) {
                InvoiceEntity.InvoiceStatus.NOT_INVOICE.name -> {
                    InvoiceEntity.InvoiceStatus.NOT_INVOICE.describe
                }

                InvoiceEntity.InvoiceStatus.APPLY_INVOICE.name -> {
                    InvoiceEntity.InvoiceStatus.APPLY_INVOICE.describe
                }

                InvoiceEntity.InvoiceStatus.PROCESSING_INVOICE.name -> {
                    InvoiceEntity.InvoiceStatus.PROCESSING_INVOICE.describe
                }

                InvoiceEntity.InvoiceStatus.PROCESSED_INVOICE.name -> {
                    InvoiceEntity.InvoiceStatus.PROCESSED_INVOICE.describe
                }

                InvoiceEntity.InvoiceStatus.NO_OPEN_INVOICE.name -> {
                    InvoiceEntity.InvoiceStatus.NO_OPEN_INVOICE.describe
                }

                InvoiceEntity.InvoiceStatus.CANCEL_INVOICE.name -> {
                    InvoiceEntity.InvoiceStatus.CANCEL_INVOICE.describe
                }

                else -> {
                    ""
                }
            }

            holder.binding.libOrderAdapterInvoiceListCheckButton.apply {
                visibility = if (invoiceEntity?.appInvoiceStatusEnum == InvoiceEntity.InvoiceStatus.PROCESSING_INVOICE.name) {
                    View.GONE
                } else {
                    View.VISIBLE
                }
            }
            /*
            holder.binding.libOrderAdapterInvoiceListCancelButton.visibility = View.GONE
            if(invoiceEntity?.hasCancelInvoice==true){
                //  已申请、开票失败(显示取消开票按钮)
                holder.binding.libOrderAdapterInvoiceListCancelButton.visibility = View.VISIBLE
                holder.binding.libOrderAdapterInvoiceListCheckButton.visibility = View.GONE
            }
             */

            holder.binding.libOrderAdapterInvoiceListInvoiceStatus.text = String.format("%s", invoiceStatus)
            holder.binding.libOrderAdapterInvoiceListInvoiceTitle.text = String.format("%s", this.invoiceEntity?.buyerName)
            if ("0" == invoiceEntity?.buyerProperty) {
                holder.binding.libOrderAdapterInvoiceListInvoiceTitleType.text = String.format("%s", "企业")
                holder.binding.libOrderAdapterInvoiceListInvoiceNumberTitle.visibility = View.VISIBLE
                holder.binding.libOrderAdapterInvoiceListInvoiceNumber.visibility = View.VISIBLE

                showEnterprise(holder = holder, isShow = true)
            } else if ("1" == invoiceEntity?.buyerProperty) {
                holder.binding.libOrderAdapterInvoiceListInvoiceTitleType.text = String.format("%s", "个人")
                holder.binding.libOrderAdapterInvoiceListInvoiceNumberTitle.visibility = View.GONE
                holder.binding.libOrderAdapterInvoiceListInvoiceNumber.visibility = View.GONE

                showEnterprise(holder = holder, isShow = false)
            }

            val taxId = if (this.invoiceEntity?.buyerTaxpayerId == null || this.invoiceEntity?.buyerTaxpayerId == "") {
                "-"
            } else {
                this.invoiceEntity?.buyerTaxpayerId
            }
            holder.binding.libOrderAdapterInvoiceListInvoiceNumber.text = String.format("%s", taxId)

            if (this.invoiceEntity?.includeTaxAmount == null || this.invoiceEntity?.includeTaxAmount == 0.00) {
                //这里可能存在无数据的情况，产品要求无数据或者null显示"-"
                holder.binding.libOrderAdapterInvoiceListInvoiceMoney.text = "-"
            } else {
                holder.binding.libOrderAdapterInvoiceListInvoiceMoney.text = String.format("¥%.2f", this.invoiceEntity?.includeTaxAmount)
            }
            holder.binding.libOrderAdapterInvoiceListInvoiceEmail.text = String.format("%s", this.invoiceEntity?.buyerRecipientMail)

            holder.binding.libOrderAdapterInvoiceListCheckButton.setRepeatClickListener {
                if (bean.invoiceFileUrl.isEmpty()) {
                    context.toast("发票预览文件暂未生成，请稍后查看")
                    return@setRepeatClickListener
                }
                this.invoiceEntity?.orderCode?.let {
                    ARouter.getInstance().build(Router.ActivityScope.invoicePreview)
                        .withString(CommonConstant.BundleKey.ORDERNO, it)
                        .withString(CommonConstant.BundleKey.MEDIA_URL, bean.invoiceFileUrl)
                        .navigation()
                }
            }
        }
    }

    override fun getItemCount(): Int {
        return arrayList.size
    }

    /**
     * 企业用户类型的显示和隐藏处理
     */
    private fun showEnterprise(holder: Holder, isShow: Boolean) {
        holder.binding.libOrderAdapterInvoiceListInvoiceBankDeposit.text = dealCovertEmptyString(invoiceEntity?.buyerBank ?: "")
        holder.binding.libOrderAdapterInvoiceListInvoiceBankAccount.text = dealCovertEmptyString(invoiceEntity?.buyerAccount ?: "")
        holder.binding.libOrderAdapterInvoiceListInvoiceEnterpriseAddress.text = dealCovertEmptyString(invoiceEntity?.buyerAddress ?: "")
        holder.binding.libOrderAdapterInvoiceListInvoiceEnterprisePhone.text = dealCovertEmptyString(invoiceEntity?.buyerTel ?: "")

        if (isShow) {
            holder.binding.libOrderAdapterInvoiceListInvoiceBankDepositTitle.visibility = View.VISIBLE
            holder.binding.libOrderAdapterInvoiceListInvoiceBankDeposit.visibility = View.VISIBLE

            holder.binding.libOrderAdapterInvoiceListInvoiceBankAccountTitle.visibility = View.VISIBLE
            holder.binding.libOrderAdapterInvoiceListInvoiceBankAccount.visibility = View.VISIBLE

            holder.binding.libOrderAdapterInvoiceListInvoiceEnterpriseAddressTitle.visibility = View.VISIBLE
            holder.binding.libOrderAdapterInvoiceListInvoiceEnterpriseAddress.visibility = View.VISIBLE

            holder.binding.libOrderAdapterInvoiceListInvoiceEnterprisePhoneTitle.visibility = View.VISIBLE
            holder.binding.libOrderAdapterInvoiceListInvoiceEnterprisePhone.visibility = View.VISIBLE
        } else {
            holder.binding.libOrderAdapterInvoiceListInvoiceBankDepositTitle.visibility = View.GONE
            holder.binding.libOrderAdapterInvoiceListInvoiceBankDeposit.visibility = View.GONE

            holder.binding.libOrderAdapterInvoiceListInvoiceBankAccountTitle.visibility = View.GONE
            holder.binding.libOrderAdapterInvoiceListInvoiceBankAccount.visibility = View.GONE

            holder.binding.libOrderAdapterInvoiceListInvoiceEnterpriseAddressTitle.visibility = View.GONE
            holder.binding.libOrderAdapterInvoiceListInvoiceEnterpriseAddress.visibility = View.GONE

            holder.binding.libOrderAdapterInvoiceListInvoiceEnterprisePhoneTitle.visibility = View.GONE
            holder.binding.libOrderAdapterInvoiceListInvoiceEnterprisePhone.visibility = View.GONE
        }
    }

    private fun dealCovertEmptyString(content: String): String {
        return content.ifEmpty {
            "-"
        }
    }

    inner class Holder(val binding: LibOrderAdapterInvoiceListBinding) : RecyclerView.ViewHolder(binding.root)

    fun appendData(arrayList: MutableList<InvoiceEntity.InfoDTOEntity>, invoiceEntity: InvoiceEntity) {
        this.invoiceEntity = invoiceEntity
        this.arrayList.apply {
            clear()
            addAll(arrayList)
        }

        notifyDataSetChanged()
    }

}