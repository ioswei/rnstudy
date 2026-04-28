package com.sisyphe.order.dialog

import android.graphics.Rect
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.view.marginBottom
import androidx.core.widget.addTextChangedListener
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.pocket.doraemon.screenHeight
import com.gaea.viewModel.OrderViewModel
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.view.showNormalDialog
import com.sisyphe.framework.widget.BaseDialogFragment
import com.sisyphe.gaea.entity.InvoiceEntity
import com.sisyphe.gaea.pojo.order.request.AddInvoiceBuyerInfoRequest
import com.sisyphe.gaea.pojo.request.InvoiceReplaceRequest
import com.sisyphe.mobile.R
import com.sisyphe.order.activity.event.InvoiceEvent
import com.sisyphe.mobile.databinding.LibOrderDialogWriteInvoiceBinding
import com.sisyphe.order.dialog.adapter.WriteInvoiceAssociationAdapter
import com.sisyphe.toolkit.isEmail
import com.sisyphe.toolkit.toast
import dagger.hilt.android.AndroidEntryPoint
import org.greenrobot.eventbus.EventBus


/**
 * 开发票
 * @param orderCode 订单编号
 * @param isModify 是否是修改发票
 * @param isCommit 是否需要提交
 * @param invoiceEntity 发票信息
 * @param isExchange 是否换开发票
 */
@AndroidEntryPoint
class WriteInvoiceDialog(
    private val orderCode: String,
    private val invoiceCode:String? = "",
    private val isModify: Boolean? = false,
    private val isExchange: Boolean? = false,
    private val isCommit: Boolean? = true,
    private val invoiceEntity: InvoiceEntity? = null,
    private val windowHeight: Int = screenHeight,
    private val backBlock: ((MutableMap<String, Any>?) -> Unit)? = null
) : BaseDialogFragment() {

    private val orderViewModel: OrderViewModel by viewModels()

    private var binding: LibOrderDialogWriteInvoiceBinding? = null

    // 个人发票信息
    private var personalEntity = InvoiceEntity(buyerProperty = "1")

    // 企业发票信息
    private var companyEntity = InvoiceEntity(buyerProperty = "0")

    // 当前发票类型 0：普票 1：专票
    private var invoiceType: Int = 0

    // 当前抬头类型 0：个人或非盈利机构 1：企业
    private var headUpType: Int = 0

    private val dialogHeight = (windowHeight * 0.9).toInt()

    private var commitOrderInvoiceOk = false

    private var commitUserInvoiceOk = false

    // 联想词
    private var associationAdapter = WriteInvoiceAssociationAdapter()

    private val commitInvoiceEntity: InvoiceEntity
        get() {
            return if (headUpType == 0) {
                personalEntity
            } else {
                companyEntity
            }
        }

    private var appInvoiceTypeList: MutableList<InvoiceEntity.InvoiceTypeEntity> = mutableListOf()

    override fun onStart() {
        super.onStart()
        dialog?.window?.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_HIDDEN)
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        binding = LibOrderDialogWriteInvoiceBinding.inflate(inflater, container, false)
        return binding?.root
    }

    override fun onViewStateRestored(savedInstanceState: Bundle?) {
        super.onViewStateRestored(savedInstanceState)
        initView()
        initData()
    }

    private fun initView() {
        if (isModify == true) {
            binding?.libOrderDialogWriteInvoiceCancel?.visibility = View.GONE
            binding?.libOrderDialogWriteInvoiceRegister?.text = "保存"
        }
        binding?.libOrderDialogWriteInvoiceBg?.apply {
            layoutParams?.height = dialogHeight
            viewTreeObserver.addOnGlobalLayoutListener {
                val r = Rect()
                //获取当前界面可视部分
                dialog?.window?.decorView?.getWindowVisibleDisplayFrame(r)
                //此处就是用来获取键盘的高度的， 在键盘没有弹出的时候 此高度为0 键盘弹出的时候为一个正数
                val heightDifference: Int = windowHeight - r.bottom
                when {
                    (heightDifference > 0 && (binding?.libOrderDialogWriteInvoiceBottom?.marginBottom ?: 0) == 0) -> {
                        binding?.libOrderDialogWriteInvoiceBottom?.apply {
                            (layoutParams as ConstraintLayout.LayoutParams).setMargins(
                                0, 0, 0,
                                (-(binding?.libOrderDialogWriteInvoiceBottom?.height ?: 0))
                            )
                            requestLayout()
                        }
                        binding?.libOrderDialogWriteInvoiceExplain?.apply {
                            setPadding(paddingLeft, paddingTop, paddingRight, paddingBottom + (binding?.libOrderDialogWriteInvoiceBottom?.height ?: 0))
                        }
                    }
                    (heightDifference <= 0 && (binding?.libOrderDialogWriteInvoiceBottom?.marginBottom ?: 0) < 0) -> {
                        binding?.libOrderDialogWriteInvoiceBottom?.apply {
                            (layoutParams as ConstraintLayout.LayoutParams).setMargins(0, 0, 0, 0)
                            requestLayout()
                        }
                        binding?.libOrderDialogWriteInvoiceExplain?.apply {
                            setPadding(paddingLeft, paddingTop, paddingRight, paddingBottom - (binding?.libOrderDialogWriteInvoiceBottom?.height ?: 0))
                        }
                    }
                }
            }
        }
        binding?.libOrderDialogWriteInvoiceFold?.setRepeatClickListener {
            if (companyEntity.isFold == true) {
                binding?.libOrderDialogWriteInvoiceFold?.apply {
                    text = "收起选填项"
                    isSelected = true
                }
                companyEntity.isFold = false
                binding?.libOrderDialogWriteInvoiceGroupOne?.visibility = View.VISIBLE
            } else {
                binding?.libOrderDialogWriteInvoiceFold?.apply {
                    text = "更多选填项"
                    isSelected = false
                }
                companyEntity.isFold = true
                binding?.libOrderDialogWriteInvoiceGroupOne?.visibility = View.GONE
            }
        }
        binding?.libOrderDialogWriteInvoiceTypeNormal?.setRepeatClickListener {
            setInvoiceTypeSelect(true)
        }
        binding?.libOrderDialogWriteInvoiceTypeSpecialized?.setRepeatClickListener {
            setInvoiceTypeSelect(false)
        }
        binding?.libOrderDialogWriteInvoiceHeadTypePersonal?.setRepeatClickListener {
            savaData()
            setViewData()
        }
        binding?.libOrderDialogWriteInvoiceHeadTypeCompany?.setRepeatClickListener {
            savaData()
            setViewData(false)
        }
        binding?.libOrderDialogWriteInvoiceIdentifierQuestion?.setRepeatClickListener {
            showNormalDialog(
                "纳税人识别号说明",
                "1.纳税人识别号仅可输入大写字母和数字\n2.税号长度仅可以为15、17、18、20位数",
                confirmStr = "我知道了",
                mFragmentManager = childFragmentManager
            )
        }
        binding?.libOrderDialogWriteInvoiceHeadContentClear?.setRepeatClickListener {
            binding?.libOrderDialogWriteInvoiceHeadContent?.setText("")
        }
        binding?.libOrderDialogWriteInvoiceHeadContent?.apply {
            setOnFocusChangeListener { _, _ ->
                setHeadClearVisible()
            }
            addTextChangedListener {
                binding?.libOrderDialogWriteInvoiceRegister?.isSelected = isWriteOk()
                setHeadClearVisible()
            }
        }
        binding?.libOrderDialogWriteInvoiceIdentifierContent?.addTextChangedListener {
            binding?.libOrderDialogWriteInvoiceRegister?.isSelected = isWriteOk()
        }
        binding?.libOrderDialogWriteInvoiceEmailContent?.addTextChangedListener {
            binding?.libOrderDialogWriteInvoiceRegister?.isSelected = isWriteOk()
        }
        binding?.libOrderDialogWriteInvoiceRegister?.setRepeatClickListener {
            if (isWriteOk(true)) {
                savaData()
                if (binding?.libOrderDialogWriteInvoiceRegister?.isSelected == true) {
                    if (isCommit == true) {
                        if (isExchange == true) {
                            requestExchangeData()
                        } else {
                            requestData()
                        }
                    } else {
                        backBlock?.invoke(
                            mutableMapOf(
                                "entity" to if (headUpType == 0) {
                                    personalEntity
                                } else {
                                    companyEntity
                                }
                            )
                        )
                        this.dismiss()
                    }
                }
            }
        }
        binding?.libOrderDialogWriteInvoiceCancel?.setRepeatClickListener {
            backBlock?.invoke(null)
            this.dismiss()
        }
        associationAdapter.setClickBlock {
            binding?.libOrderDialogWriteInvoiceHeadContent?.apply {
                clearFocus()
                setText(it.buyerName)
            }
            binding?.libOrderDialogWriteInvoiceIdentifierContent?.setText(it.buyerTaxpayerId)
            binding?.libOrderDialogWriteInvoiceBankContent?.setText(it.buyerBank)
            binding?.libOrderDialogWriteInvoiceAccountContent?.setText(it.buyerAccount)
            binding?.libOrderDialogWriteInvoiceAddressContent?.setText(it.buyerAddress)
            binding?.libOrderDialogWriteInvoicePhoneContent?.setText(it.buyerTel)
        }
        binding?.libOrderDialogWriteInvoiceHeadAssociation?.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = associationAdapter
        }
        setViewData()
    }

    private fun initData() {
        if (invoiceEntity != null) {
            getInvoiceInfoSuccess(invoiceEntity)
        } else {
            if (isModify == true || isExchange == true) {
                getOrderInvoiceInfo()
            } else {
                getUserInvoiceInfo()
            }
        }
    }

    /**
     * 获取用户虽有一次提交的发票信息
     */
    private fun getUserInvoiceInfo() {
        orderViewModel.getCurrentUserInvoiceInfo(orderCode).observeForever {
            it.response?.let { response ->
                getInvoiceInfoSuccess(response.data)
            } ?: it.errorResponse?.let { response ->
                context?.toast(response.errorMessage)
            }
        }
    }

    /**
     * 获取订单提交的发票信息
     */
    private fun getOrderInvoiceInfo() {
        orderViewModel.getCurrentOrderInvoiceInfo(orderCode).observeForever {
            it.response?.let { response ->
                getInvoiceInfoSuccess(response.data)
            } ?: it.errorResponse?.let { response ->
                context?.toast(response.errorMessage)
            }
        }
    }

    /**
     * 设置抬头内容的情况按钮是否显示
     */
    private fun setHeadClearVisible() {
        binding?.libOrderDialogWriteInvoiceHeadContent?.apply {
            if (hasFocus() && text.toString().trim().isNotEmpty()) {
                binding?.libOrderDialogWriteInvoiceHeadContentClear?.visibility = View.VISIBLE
            } else {
                binding?.libOrderDialogWriteInvoiceHeadContentClear?.visibility = View.GONE
            }
            // 单位 && 有焦点 && 输入内容大于等于2
            if (headUpType == 1 && hasFocus() && text.toString().trim().length >= 2) {
                getHeadAssociation(text.toString().trim())
            } else {
                binding?.libOrderDialogWriteInvoiceHeadAssociationShadow?.visibility = View.GONE
                associationAdapter.setData("", mutableListOf())
            }
        }
    }

    /**
     * 获取抬头联想词
     */
    private fun getHeadAssociation(content: String) {
        orderViewModel.invoiceListCompany(content).observeForever {
            it.response?.let { response ->
                if (response.data.size > 0) {
                    binding?.libOrderDialogWriteInvoiceHeadAssociationShadow?.visibility = View.VISIBLE
                } else {
                    binding?.libOrderDialogWriteInvoiceHeadAssociationShadow?.visibility = View.GONE
                }
                associationAdapter.setData(content, response.data)
            } ?: it.errorResponse?.let { errorResponse ->
                context?.toast(errorResponse.errorMessage)
            }
        }

    }

    private fun getInvoiceInfoSuccess(entity: InvoiceEntity) {
        appInvoiceTypeList.apply {
            clear()
            addAll(entity.appInvoiceTypeList)
        }
        appInvoiceTypeList.filter { it.code == entity.appInvoiceType?.code }
        invoiceType = entity.appInvoiceType?.let {
            // 如果列表包含之前选中的类型就展示，否则展示列表第一个
            if (appInvoiceTypeList.any { it.code == entity.appInvoiceType?.code }) {
                if (entity.appInvoiceType?.code == "A") 0 else 1
            } else {
                if (appInvoiceTypeList.first().code == "A") 0 else 1
            }
        } ?: entity.appInvoiceTypeCode?.let {
            if (entity.appInvoiceTypeCode == "A") 0 else 1
        } ?: run {
            if (appInvoiceTypeList.firstOrNull()?.code == "B") 1 else 0
        }
        setInvoiceTypeSelect(invoiceType == 0)
        personalEntity = entity.copy().apply { buyerProperty = "1" }
        companyEntity = entity.copy().apply { buyerProperty = "0" }
        personalEntity.appInvoiceTypeList = appInvoiceTypeList
        companyEntity.appInvoiceTypeList = appInvoiceTypeList
        setViewData(entity.buyerProperty == "1")
        binding?.libOrderDialogWriteInvoiceRegister?.isSelected = isWriteOk()
    }

    /**
     * 设置选中发票类型
     */
    private fun setInvoiceTypeSelect(isNormal: Boolean) {
        if (isNormal) { // 普票
            invoiceType = 0
            binding?.libOrderDialogWriteInvoiceTypeNormal?.isSelected = true
            binding?.libOrderDialogWriteInvoiceTypeSpecialized?.isSelected = false
            binding?.libOrderDialogWriteInvoiceIdentifierLabel?.setText(R.string.lib_order_dialog_write_invoice_identifier_label_str_two)
            binding?.libOrderDialogWriteInvoiceHeadTypePersonal?.apply {
                visibility = View.VISIBLE
            }
        } else { // 专票
            invoiceType = 1
            binding?.libOrderDialogWriteInvoiceTypeNormal?.isSelected = false
            binding?.libOrderDialogWriteInvoiceTypeSpecialized?.isSelected = true
            binding?.libOrderDialogWriteInvoiceIdentifierLabel?.setText(R.string.lib_order_dialog_write_invoice_identifier_label_str)
            binding?.libOrderDialogWriteInvoiceHeadTypePersonal?.apply {
                visibility = View.GONE
                isSelected = false
            }
            binding?.libOrderDialogWriteInvoiceHeadTypeCompany?.performClick()
        }
    }

    private fun setViewData(isPersonal: Boolean = true) {
        headUpType = if (isPersonal) 0 else 1
        binding?.libOrderDialogWriteInvoiceTypeNormal?.visibility = View.INVISIBLE
        binding?.libOrderDialogWriteInvoiceTypeSpecialized?.visibility = View.INVISIBLE
        appInvoiceTypeList.forEach {
            if (it.code == "A") {
                binding?.libOrderDialogWriteInvoiceTypeNormal?.apply {
                    visibility = View.VISIBLE
                    text = it.name.ifEmpty { "电子普通发票" }
                    isSelected = invoiceType == 0
                }
            } else if (it.code == "B") {
                binding?.libOrderDialogWriteInvoiceTypeSpecialized?.apply {
                    visibility = View.VISIBLE
                    text = it.name.ifEmpty { "电子专用发票" }
                    isSelected = invoiceType == 1
                }
            }
        }
        if (isPersonal) {
            binding?.libOrderDialogWriteInvoiceGroupTwo?.visibility = View.GONE
            binding?.libOrderDialogWriteInvoiceHeadContent?.setText(personalEntity.buyerName)
            binding?.libOrderDialogWriteInvoiceEmailContent?.setText(personalEntity.buyerRecipientMail)
            binding?.libOrderDialogWriteInvoiceHeadTypePersonal?.isSelected = true
            binding?.libOrderDialogWriteInvoiceHeadTypeCompany?.isSelected = false
            binding?.libOrderDialogWriteInvoiceTypeNormal
        } else {
            binding?.libOrderDialogWriteInvoiceGroupTwo?.visibility = View.VISIBLE
            //发票类型
            if (companyEntity.isFold == true) {
                binding?.libOrderDialogWriteInvoiceFold?.apply {
                    text = "更多选填项"
                    isSelected = false
                }
                binding?.libOrderDialogWriteInvoiceGroupOne?.visibility = View.GONE
            } else {
                binding?.libOrderDialogWriteInvoiceFold?.apply {
                    text = "收起选填项"
                    isSelected = true
                }
                binding?.libOrderDialogWriteInvoiceGroupOne?.visibility = View.VISIBLE
            }
            binding?.libOrderDialogWriteInvoiceHeadContent?.setText(companyEntity.buyerName)
            binding?.libOrderDialogWriteInvoiceIdentifierContent?.setText(companyEntity.buyerTaxpayerId)
            binding?.libOrderDialogWriteInvoiceBankContent?.setText(companyEntity.buyerBank)
            binding?.libOrderDialogWriteInvoiceAccountContent?.setText(companyEntity.buyerAccount)
            binding?.libOrderDialogWriteInvoiceAddressContent?.setText(companyEntity.buyerAddress)
            binding?.libOrderDialogWriteInvoicePhoneContent?.setText(companyEntity.buyerTel)
            binding?.libOrderDialogWriteInvoiceEmailContent?.setText(companyEntity.buyerRecipientMail)
            binding?.libOrderDialogWriteInvoiceHeadTypePersonal?.isSelected = (companyEntity.buyerProperty == "1")
            binding?.libOrderDialogWriteInvoiceHeadTypeCompany?.isSelected = (companyEntity.buyerProperty == "0")
        }
    }

    /**
     * 保存数据（保存到对象内）
     */
    private fun savaData() {
        val typeCode = if (binding?.libOrderDialogWriteInvoiceTypeNormal?.isSelected == true) {
            "A"
        } else if (binding?.libOrderDialogWriteInvoiceTypeSpecialized?.isSelected == true) {
            "B"
        } else {
            ""
        }
        if (headUpType == 0) {
            personalEntity.appInvoiceTypeCode = typeCode
            personalEntity.buyerName = binding?.libOrderDialogWriteInvoiceHeadContent?.text?.toString()?.trim() ?: ""
            personalEntity.buyerRecipientMail = binding?.libOrderDialogWriteInvoiceEmailContent?.text?.toString()?.trim() ?: ""
        } else {
            companyEntity.appInvoiceTypeCode = typeCode
            companyEntity.buyerName = binding?.libOrderDialogWriteInvoiceHeadContent?.text?.toString()?.trim() ?: ""
            companyEntity.buyerTaxpayerId = binding?.libOrderDialogWriteInvoiceIdentifierContent?.text?.toString()?.trim() ?: ""
            companyEntity.buyerBank = binding?.libOrderDialogWriteInvoiceBankContent?.text?.toString()?.trim() ?: ""
            companyEntity.buyerAccount = binding?.libOrderDialogWriteInvoiceAccountContent?.text?.toString()?.trim() ?: ""
            companyEntity.buyerAddress = binding?.libOrderDialogWriteInvoiceAddressContent?.text?.toString()?.trim() ?: ""
            companyEntity.buyerTel = binding?.libOrderDialogWriteInvoicePhoneContent?.text?.toString()?.trim() ?: ""
            companyEntity.buyerRecipientMail = binding?.libOrderDialogWriteInvoiceEmailContent?.text?.toString()?.trim() ?: ""
            companyEntity.isFold = !(binding?.libOrderDialogWriteInvoiceFold?.isSelected ?: false)
        }
    }

    /**
     *
     */
    private fun isWriteOk(isFormat: Boolean? = false): Boolean {
        if (headUpType == 0) {
            if (binding?.libOrderDialogWriteInvoiceHeadContent?.text?.toString()?.trim().isNullOrEmpty()) {
                return false
            }
            if (binding?.libOrderDialogWriteInvoiceEmailContent?.text?.toString()?.trim().isNullOrEmpty()) {
                return false
            }
            if (isFormat == true) {
                if (binding?.libOrderDialogWriteInvoiceEmailContent?.text?.toString()?.isEmail() != true) {
                    context?.toast("邮箱格式不正确")
                    return false
                }
            }
        } else {
            if (binding?.libOrderDialogWriteInvoiceHeadContent?.text?.toString()?.trim().isNullOrEmpty()) {
                return false
            }
            if (invoiceType == 1 && binding?.libOrderDialogWriteInvoiceIdentifierContent?.text?.toString()?.trim().isNullOrEmpty()) {
                return false
            }
            val identifierSize = binding?.libOrderDialogWriteInvoiceIdentifierContent?.text?.length ?: 0
            if (isFormat == true && identifierSize > 0) {
                if (identifierSize != 15 && identifierSize != 17 && identifierSize != 18 && identifierSize != 20) {
                    context?.toast("纳税人识别号填写不符合规范，请准确填写")
                    return false
                }
            }
            if (binding?.libOrderDialogWriteInvoiceEmailContent?.text?.toString()?.trim().isNullOrEmpty()) {
                return false
            }
            if (isFormat == true) {
                if (binding?.libOrderDialogWriteInvoiceEmailContent?.text?.toString()?.isEmail() != true) {
                    context?.toast("邮箱格式不正确")
                    return false
                }
            }
        }
        return true
    }

    /**
     * 提交数据
     */
    private fun requestData() {
        val request = getInvoiceBuyerInfoRequest()
        orderViewModel.addInvoiceBuyerInfo(getInvoiceBuyerInfoRequest()).observeForever {
            it.response?.let {
                context?.toast("${if (isModify == true) "修改" else "申请"}成功")
            } ?: it.errorResponse?.let { response ->
                context?.toast(response.errorMessage)
            }
            commitOrderInvoiceOk = true
            commitDataOk()
        }
        orderViewModel.saveOrUpdateUserInvoiceInfo(request).observeForever {
            commitUserInvoiceOk = true
            commitDataOk()
        }
    }

    /**
     * 更换数据
     */
    private fun requestExchangeData() {
        val request = InvoiceReplaceRequest(
            buyerName = commitInvoiceEntity.buyerName,
            buyerProperty = commitInvoiceEntity.buyerProperty,
            buyerRecipientMail = commitInvoiceEntity.buyerRecipientMail,
            buyerRecipientPhone = commitInvoiceEntity.buyerRecipientPhone,
            buyerAccount = if (commitInvoiceEntity.buyerProperty == "0") commitInvoiceEntity.buyerAccount else "",
            buyerAddress = if (commitInvoiceEntity.buyerProperty == "0") commitInvoiceEntity.buyerAddress else "",
            buyerBank = if (commitInvoiceEntity.buyerProperty == "0") commitInvoiceEntity.buyerBank else "",
            buyerTaxpayerId = if (commitInvoiceEntity.buyerProperty == "0") commitInvoiceEntity.buyerTaxpayerId else "",
            buyerTel = if (commitInvoiceEntity.buyerProperty == "0") commitInvoiceEntity.buyerTel else "",
            orderCode = orderCode,
            code = invoiceCode,
            appInvoiceTypeCode = commitInvoiceEntity.appInvoiceTypeCode
        )
        orderViewModel.invoiceReplace(request).observeForever {
            it.response?.let {
                context?.toast("换开成功")
                EventBus.getDefault().post(InvoiceEvent(orderCode))
            } ?: it.errorResponse?.let { response ->
                context?.toast(response.errorMessage)
            }
            commitOrderInvoiceOk = true
            commitDataOk()
        }
        orderViewModel.saveOrUpdateUserInvoiceInfo(getInvoiceBuyerInfoRequest()).observeForever {
            commitUserInvoiceOk = true
            commitDataOk()
        }
    }

    private fun getInvoiceBuyerInfoRequest(): AddInvoiceBuyerInfoRequest {
        return AddInvoiceBuyerInfoRequest(
            buyerName = commitInvoiceEntity.buyerName,
            buyerProperty = commitInvoiceEntity.buyerProperty,
            buyerRecipientMail = commitInvoiceEntity.buyerRecipientMail,
            buyerRecipientPhone = commitInvoiceEntity.buyerRecipientPhone,
            buyerAccount = if (commitInvoiceEntity.buyerProperty == "0") commitInvoiceEntity.buyerAccount else "",
            buyerAddress = if (commitInvoiceEntity.buyerProperty == "0") commitInvoiceEntity.buyerAddress else "",
            buyerBank = if (commitInvoiceEntity.buyerProperty == "0") commitInvoiceEntity.buyerBank else "",
            buyerTaxpayerId = if (commitInvoiceEntity.buyerProperty == "0") commitInvoiceEntity.buyerTaxpayerId else "",
            buyerTel = if (commitInvoiceEntity.buyerProperty == "0") commitInvoiceEntity.buyerTel else "",
            orderCode = orderCode,
            appInvoiceTypeCode = commitInvoiceEntity.appInvoiceTypeCode,
        )
    }

    /**
     * 提交数据成功
     */
    private fun commitDataOk() {
        if (commitOrderInvoiceOk && commitUserInvoiceOk) {
            backBlock?.invoke(null)
            this.dismiss()
        }
    }
}