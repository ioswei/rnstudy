package com.sisyphe.order.dialog

import androidx.fragment.app.FragmentManager
import com.pocket.doraemon.screenHeight
import com.sisyphe.gaea.entity.InvoiceEntity

object OrderDialogHelper {

    private var writeInvoiceDialog: WriteInvoiceDialog? = null

    /**
     * 选择发票
     *
     * @param fragmentManager
     * @param backBlock
     */
    fun showSelectInvoice(
        fragmentManager: FragmentManager?,
        orderCode: String = "",
        invoiceCode: String? = "",
        isModify: Boolean? = false,
        isExchange: Boolean? = false,
        isCommit: Boolean? = true,
        invoiceEntity: InvoiceEntity? = null,
        windowHeight: Int? = null,
        backBlock: ((MutableMap<String, Any>?) -> Unit)? = null,
    ) {
        writeInvoiceDialog = WriteInvoiceDialog(
            orderCode = orderCode,
            invoiceCode = invoiceCode,
            isModify = isModify,
            isCommit = isCommit,
            isExchange = isExchange,
            invoiceEntity = invoiceEntity,
            windowHeight = if ((windowHeight ?: 0) <= 0) {
                screenHeight
            } else {
                windowHeight ?: screenHeight
            },
            backBlock = backBlock
        )
        fragmentManager?.let { writeInvoiceDialog?.show(it, "WriteInvoiceDialog") }
    }

}