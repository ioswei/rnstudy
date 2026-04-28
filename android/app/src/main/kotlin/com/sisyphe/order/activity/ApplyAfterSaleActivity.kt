package com.sisyphe.order.activity

import android.Manifest
import android.annotation.SuppressLint
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.text.Editable
import android.text.Html
import android.text.InputFilter
import android.text.Spanned
import android.text.TextUtils
import android.text.TextWatcher
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.widget.addTextChangedListener
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.alibaba.android.arouter.facade.annotation.Autowired
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.gaea.viewModel.AfterSaleViewModel
import com.luck.picture.lib.entity.LocalMedia
import com.sisyphe.framework.BaseDialog

import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.dialog.PermissionDescriptionDialog
import com.sisyphe.framework.dialog.PermissionDescriptionDialogHelper
import com.sisyphe.framework.dismissLoading
import com.sisyphe.framework.setStatusBarColor
import com.sisyphe.framework.showLoading
import com.sisyphe.framework.statusBarLightMode
import com.sisyphe.framework.view.adapter.PicGridViewAdapter
import com.sisyphe.framework.view.dialog.SelectMediaBottomSheetDialog
import com.sisyphe.framework.view.showNormalDialog
import com.sisyphe.framework.workmanager.viewModel.FileOperatorViewModel
import com.sisyphe.gaea.entity.OrderProductEntity
import com.sisyphe.gaea.entity.OrderType
import com.sisyphe.gaea.entity.PicEntity
import com.sisyphe.gaea.exec.entity.ErrorType
import com.sisyphe.gaea.pojo.order.request.ApplyAfterSaleOrderRefundRequest
import com.sisyphe.gaea.pojo.order.request.ApplyAfterSaleReversedRequest
import com.sisyphe.gaea.pojo.order.response.ApplyAfterSaleReversedCalculateProductResponse
import com.sisyphe.gaea.pojo.response.RefundReasonListResponseX
import com.sisyphe.im.utils.camera
import com.sisyphe.im.utils.gallery
import com.sisyphe.login.event.LoginResultEvent
import com.sisyphe.order.activity.adapter.ApplyAfterSaleGoodsAdapter
import com.sisyphe.order.activity.view.OrderDetailGoodsView
import com.sisyphe.order.bean.AfterSaleRefundBean
import com.sisyphe.mobile.databinding.LibOrderActivityApplyAfterSaleBinding
import com.sisyphe.order.dialog.ReceivingStatusDialog
import com.sisyphe.order.dialog.RefundReasonDialog
import com.sisyphe.order.event.ClassCloseForAfterSale
import com.sisyphe.toolkit.BigDecimalUtils
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.convert
import com.sisyphe.toolkit.isEmail
import com.sisyphe.toolkit.toast
import dagger.hilt.android.AndroidEntryPoint
import org.greenrobot.eventbus.EventBus
import org.greenrobot.eventbus.Subscribe
import org.greenrobot.eventbus.ThreadMode
import java.io.File
import java.util.regex.Pattern
import javax.inject.Inject


@Route(path = Router.ActivityScope.applyAfterSale, name = "售后申请页")
@AndroidEntryPoint
class ApplyAfterSaleActivity : AppCompatActivity() {

    private val afterSaleViewModel: AfterSaleViewModel by viewModels()

    @Inject
    lateinit var fileOperationViewModel: FileOperatorViewModel

    private val picGridViewAdapter by lazy {
        PicGridViewAdapter(this) {
            SelectMediaBottomSheetDialog(
                takePhotoBlock = {
                    if (Build.VERSION_CODES.TIRAMISU <= Build.VERSION.SDK_INT) {
                        camera(this) {
                            uploadFile(it)
                        }
                    } else {
                        if (PackageManager.PERMISSION_GRANTED == ActivityCompat.checkSelfPermission(
                                this,
                                Manifest.permission.CAMERA
                            )
                        ) {
                            camera(this) {
                                uploadFile(it)
                            }
                        } else {
                            PermissionDescriptionDialogHelper.showPermissionDescription(
                                fragmentManager = supportFragmentManager,
                                permissionType = PermissionDescriptionDialog.CAMERA_TYPE,
                            ) { type ->
                                if (type == 1) {
                                    camera(this) {
                                        uploadFile(it)
                                    }
                                }
                            }
                        }
                    }
                },
                choosePhotoBlock = {
                    if (Build.VERSION_CODES.TIRAMISU <= Build.VERSION.SDK_INT) {
                        if (PackageManager.PERMISSION_GRANTED == ContextCompat.checkSelfPermission(this, Manifest.permission.READ_MEDIA_IMAGES)) {
                            gallery(activity = this, maxSelectNum = 1u) {
                                uploadFile(it)
                            }
                        } else {
                            PermissionDescriptionDialogHelper.showPermissionDescription(fragmentManager = supportFragmentManager, permissionType = PermissionDescriptionDialog.PHOTO_TYPE) { type ->
                                if (type == 1) {
                                    requestPermissions(arrayOf(Manifest.permission.READ_MEDIA_IMAGES), 1000)
//                                    gallery(activity = this, maxSelectNum = 1u) {
//                                        uploadFile(it)
//                                    }
                                }
                            }
                        }
                    } else {
                        if (PackageManager.PERMISSION_GRANTED == ContextCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE)) {
                            gallery(activity = this, maxSelectNum = 1u) {
                                uploadFile(it)
                            }
                        } else {
                            PermissionDescriptionDialogHelper.showPermissionDescription(fragmentManager = supportFragmentManager, permissionType = PermissionDescriptionDialog.PHOTO_TYPE) { type ->
                                if (type == 1) {
                                    requestPermissions(arrayOf(Manifest.permission.READ_EXTERNAL_STORAGE), 2000)
//                                    gallery(activity = this, maxSelectNum = 1u) {
//                                        uploadFile(it)
//                                    }
                                }
                            }
                        }
                    }
                }
            ).showNow(supportFragmentManager, "SelectMediaBottomSheetDialog")
        }
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        when (requestCode) {
            1000 -> {
                gallery(activity = this, maxSelectNum = 1u) {
                    uploadFile(it)
                }
            }

            2000 -> {
                gallery(activity = this, maxSelectNum = 1u) {
                    uploadFile(it)
                }
            }
        }
    }

    // 申请售后原因
    private var mRefundReason: RefundReasonListResponseX.DataBean? = null

    /**
     * 0 退款退货， 1 仅退款，-1 换货
     */
    private var sourceFrom: Int = 1

    //仅单个退货
    @Autowired(name = CommonConstant.BundleKey.PARCELABLE_OBJECT)
    @JvmField
    var applyAfterSaleProductEntity: OrderProductEntity? = null

    //批量退货
    @Autowired(name = CommonConstant.BundleKey.PARCELABLE_OBJECT_1)
    @JvmField
    var afterSaleProductEntity: AfterSaleRefundBean? = null

    @Autowired(name = CommonConstant.BundleKey.ORDERNO)
    @JvmField
    var orderNo: String? = null

    @Autowired(name = CommonConstant.BundleKey.NUM)
    @JvmField
    var singleCountNumber: Int = 1


    @Autowired(name = CommonConstant.BundleKey.PRE_PAY_ORDER_TYPE)
    @JvmField
    var orderType: String? = ""

    private var afterInfo: ApplyAfterSaleReversedCalculateProductResponse.Data? = null


    private val commitProducts: MutableList<OrderProductEntity> = mutableListOf()

    lateinit var binding: LibOrderActivityApplyAfterSaleBinding

    private var receivingStatusDialog: ReceivingStatusDialog? = null

    /**
     * 收货状态 1已收到货 2未收到货 3包裹丢失
     */
    private var receivingStatus: Int? = null

    /**
     * 是否单商品
     */
    private var isSimple = true

    private var goodsAdapter: ApplyAfterSaleGoodsAdapter? = null

    /**
     * 编辑申请退款金额开关. true：可编辑，false：不可编辑
     */
    private var editApplyRefundAmountSwitch: Boolean = false

    /**
     * 是否显示申请退款
     */
    private var isShowRefund: Boolean? = true

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = LibOrderActivityApplyAfterSaleBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setStatusBarColor(android.R.color.white)
        statusBarLightMode()

        EventBus.getDefault().register(this)
        ARouter.getInstance().inject(this)

        binding.libOrderActivityApplyAfterSaleInformationNavBack.setOnClickListener { onBackPressed() }
        binding.libOrderActivityApplyAfterSaleInformationSubmit.setRepeatClickListener {
            val picList = picGridViewAdapter.arrayList.filter { picEntity -> picEntity.picUrl.isNotEmpty() }
            if (sourceFrom == -1 && picList.isEmpty()) {
                // 校验上传图片
                toast("请上传图片")
                return@setRepeatClickListener
            }
            if (sourceFrom == 1 && receivingStatus == null) {
                toast("请选择货物状态")
                return@setRepeatClickListener
            }

            if (editApplyRefundAmountSwitch &&
                sourceFrom != -1 &&
                binding.libOrderActivityApplyAfterSaleInformationRefundMoneyNumberEdit.text.toString().trim().isEmpty()
            ) {
                val checkReasonNotify = "请填写退款金额"
                toast(checkReasonNotify)
                return@setRepeatClickListener
            }

            if (mRefundReason == null) {
                val checkReasonNotify = if (sourceFrom == -1) {
                    "请选择换货原因"
                } else {
                    "请选择售后原因"
                }
                toast(checkReasonNotify)
                return@setRepeatClickListener
            }

            if (mRefundReason?.editStatus == "1" && binding.libOrderActivityApplyAfterSaleInformationRefundReason.text.toString()
                    .trim()
                    .isEmail()
            ) {
                toast("请填写详细描述")
                return@setRepeatClickListener
            }

            commitApplyAfterSaleRefund()
        }
        with(binding.libOrderActivityApplyAfterSaleInformationRecyclerView) {
            layoutManager = GridLayoutManager(this@ApplyAfterSaleActivity, 3)
            adapter = picGridViewAdapter
        }
        binding.libOrderActivityApplyAfterSaleInformationRefundReason.addTextChangedListener(object :
            TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                val count = s?.length ?: 0
                binding.libOrderActivityApplyAfterSaleInformationRefundReasonCounter.text =
                    String.format("%d/100", count)
            }

            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {
            }

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
            }
        })
        binding.libOrderRefundReason.setOnClickListener {
            if (sourceFrom == 1 && receivingStatus == null) {
                toast("请选择货物状态")
            } else {
                afterSaleViewModel.getRefundReasonList(
                    if (sourceFrom == -1) {
                        //换货
                        "7"
                    } else if (sourceFrom == 0) {
                        /*退货退款*/
                        "2"
                    } else if (sourceFrom == 1 && receivingStatus == 1) {
                        /*仅退款-已收到货*/
                        "1"
                    } else {
                        if (receivingStatus == 3) {
                            /*仅退款-包裹丢失*/
                            "8"
                        } else {
                            /*仅退款-未收到货*/
                            "6"
                        }
                    }
                ).observe(this) {
                    val response = it.response
                    if (null != response) {
                        val dataList = response.data
                        if (null != dataList) {
                            showRefundReasonDialog(dataList)
                        }
                    }
                }
            }
        }
        binding.libOrderActivityApplyAfterSaleState.setRepeatClickListener {
            receivingStatusDialog = ReceivingStatusDialog(receivingStatus) {
                if (receivingStatus != it) {
                    mRefundReason = null
                    binding.libOrderRefundReasonContent.text = ""
                }
                receivingStatus = it
                when (receivingStatus) {
                    1 -> {
                        binding.libOrderActivityApplyAfterSaleStateCase.text = "已收到货"
                    }

                    2 -> {
                        binding.libOrderActivityApplyAfterSaleStateCase.text = "未收到货"
                    }

                    3 -> {
                        binding.libOrderActivityApplyAfterSaleStateCase.text = "包裹丢失"
                    }
                }
                receivingStatusDialog?.dismiss()
                setRefundShow()
            }
            receivingStatusDialog?.show(supportFragmentManager, "receivingStatusDialog")
        }

        /**
         * 当订单是补差价订单是需要隐藏退货退款
         */
        if (orderType != null && orderType == OrderType.PAY_DIFFERENCE.name) {
            binding.libOrderApplyAfterSaleRefundAll.visibility = View.GONE
        }
        /* 商品列表 */
        goodsAdapter = ApplyAfterSaleGoodsAdapter()
        goodsAdapter?.setClickBlock {
            binding.libOrderActivityApplyAfterSaleProductContainerMultiple.performClick()
        }
        binding.libOrderActivityApplyAfterSaleGoodsList.apply {
            layoutManager = LinearLayoutManager(this@ApplyAfterSaleActivity, RecyclerView.HORIZONTAL, false)
            adapter = goodsAdapter
        }

        // 售后金额
        binding.libOrderActivityApplyAfterSaleInformationRefundMoneyNumberEdit.apply {
            addTextChangedListener { content ->
                if (!content.isNullOrEmpty()) {
                    if ((content.toString()).toDouble() < 0 ||
                        ((content.toString()).toDouble() > 0 && (content.toString()).toDouble() < 0.01)
                    ) {
                        setText("0.00")
                        setSelection("0.00".length)
                    } else if ((content.toString()).toDouble() > (afterInfo?.predictRefundAmount ?: "0").toDouble()) {
                        showNormalDialog(
                            contentStr = "申请退款金额大于最高可退金额，请修改",
                            mFragmentManager = supportFragmentManager
                        ) {
                            val priceStr = afterInfo?.predictRefundAmount?.let { price ->
                                BigDecimalUtils.formatPrice(price)
                            }
                            setText(priceStr)
                            priceStr?.length?.let { it1 -> setSelection(it1) }
                        }
                    }
                }
            }
            filters = arrayOf<InputFilter>(
//                object : InputFilter {
//                    override fun filter(source: CharSequence?, start: Int, end: Int, dest: Spanned?, dstart: Int, dend: Int): CharSequence? {
//                        if (dest?.length == 0 && source?.equals(".") == true) {
//                            return "0."
//                        }
//                        val dValue = dest?.toString()
//                        val splitArray = dValue?.split(".")
//                        if ((splitArray?.size ?: 0) > 1) {
//                            val dotValue = splitArray?.get(1)
//                            if (dotValue?.length == 2) { // 输入小数的位数
//                                return ""
//                            }
//                        }
//                        return source
//                    }
//                }
                object : InputFilter {
                    override fun filter(source: CharSequence?, start: Int, end: Int, dest: Spanned?, dstart: Int, dend: Int): CharSequence? {
                        val digitsBeforeZero = 10
                        val digitsAfterZero = 2
                        val pattern = "^\\-?(\\d{0,$digitsBeforeZero}|\\d{0,$digitsBeforeZero}\\.\\d{0,$digitsAfterZero})$"
                        val mPattern = Pattern.compile(pattern)

                        if (end > start) {
                            val destinationString: String = dest.toString()
                            val resultingTxt = (destinationString.substring(0, dstart)
                                    + source!!.subSequence(start, end)
                                    ) + destinationString.substring(dend)
                            return if (resultingTxt.matches(mPattern.toString().toRegex())) null else ""
                        }
                        return null
                    }
                }
            )
        }

        loadData()
    }

    private fun loadData() {
        binding.libOrderActivityApplyAfterSaleProductContainerMultiple.visibility = View.GONE
        binding.libOrderActivityApplyAfterSaleProductContainerSingle.visibility = View.GONE
        if (applyAfterSaleProductEntity != null) {
            //单个退款
            applyAfterSaleProductEntity?.let {
                singleRefundLogic(it)
            }
        } else if (afterSaleProductEntity != null) {
            //批量退款
            batchRefundLogic()
        }
        //ver:1.10.0-换货获取主订单信息
        requestOrderMainInfo(orderCode = orderNo ?: "")
    }

    /**
     * 获取主订单信息（需要使用订单状态处理显示隐藏换货按钮）
     */
    private fun requestOrderMainInfo(orderCode: String) {
        val orderDetailV2DTOList =
            afterSaleProductEntity?.orderDetailV2DTOList ?: mutableListOf()

        isSimple =
            (applyAfterSaleProductEntity != null) || (afterSaleProductEntity != null && orderDetailV2DTOList.size == 1)
        afterSaleViewModel.getQueryOrderMainInfo(orderCode).observe(this) {
            val orderEntity = it.response?.data
            //订单状态1:待付款、2:待发货、3:已部分发货、4:待收货、5:交易成功、6:交易取消、7:退款中
            val orderStatus = orderEntity?.orderStatus ?: 0

            if (isSimple && (orderStatus == 4 || orderStatus == 5 || orderStatus == 3)) {
                // 单商品售后:待收货、已完成、部分发货（仅针对选择已发货商品）【不属于可申请状态时，隐藏此按钮】
                if ("PAY_DIFFERENCE" != orderType) {
                    /* 补差价订单不显示换货按钮 */
                    binding.libOrderApplyAfterSaleExchange.visibility = View.VISIBLE
                } else {
                    binding.libOrderApplyAfterSaleExchange.visibility = View.GONE
                }
            } else if (!isSimple && (orderStatus == 4 || orderStatus == 5)) {
                // 批量售后:待收货、已完成 才新增“换货”（与单商品有差异，请注意）
                if ("PAY_DIFFERENCE" != orderType) {
                    /* 补差价订单不显示换货按钮 */
                    binding.libOrderApplyAfterSaleExchange.visibility = View.VISIBLE
                } else {
                    binding.libOrderApplyAfterSaleExchange.visibility = View.GONE
                }
            } else {
                binding.libOrderApplyAfterSaleExchange.visibility = View.GONE
            }
        }
    }

    /**
     * 单个退款逻辑
     */
    private fun singleRefundLogic(productEntity: OrderProductEntity) {
        val afterSaleProducts = singleRefundUI(productEntity)
        communalUI(afterSaleProducts)
        binding.libOrderActivityApplyAfterSaleProductContainerSingle.visibility = View.VISIBLE
    }

    /**
     * 批量退款逻辑
     */
    private fun batchRefundLogic() {
        val orderDetailV2DTOList =
            afterSaleProductEntity?.orderDetailV2DTOList ?: mutableListOf()
        if (orderDetailV2DTOList.size == 1) {
            singleRefundLogic(orderDetailV2DTOList[0])
        } else {
            val afterSaleProducts = afterSaleProductEntity?.let {
                multipleBatchUI(it)
            }
            afterSaleProducts?.let { communalUI(it) }
            binding.libOrderActivityApplyAfterSaleProductContainerMultiple.visibility = View.VISIBLE
        }
    }

    /**
     * 单个退款商品UI构建
     */
    private fun singleRefundUI(afterSaleBean: OrderProductEntity): MutableList<OrderProductEntity> {
        afterSaleBean.let { productEntity ->
            val showProductEntity = productEntity.copy()
            // 该处要显示定价，因为是统一控件，所以将定价赋值该售价
            showProductEntity.price = productEntity.originalPrice.toDouble()
            binding.libOrderActivityApplyAfterSaleProductGoods.setGoodsData(
                showProductEntity,
                0,
                OrderDetailGoodsView.OrderType.AFTER_SALE_GOODS
            )
            val totalAmount = productEntity.amount
            val leftAmount = productEntity.deliverAvailableAfterSaleAmount
            val obsoleteAmount = productEntity.afterSaleAmount
            binding.libOrderActivityApplyAfterSaleProductAmount.text =
                Html.fromHtml("<html>购买数量：<font color=\"#7A7A7A\">${totalAmount}</font></html>", 0)
            // ver:1.10.0-已售后数量
            binding.libOrderActivityApplyAfterSaleProductApplied.text =
                Html.fromHtml(
                    "<html>已售后数量：<font color=\"#7A7A7A\">${obsoleteAmount}</font></html>",
                    0
                )
            // ver:1.10.0-可申请数量
            if (leftAmount < 0) {
                binding.libOrderActivityApplyAfterSaleProductAvailableRefund.text =
                    Html.fromHtml("<html>可申请数量：<font color=\"#7A7A7A\">0</font></html>", 0)
            } else {
                binding.libOrderActivityApplyAfterSaleProductAvailableRefund.text =
                    Html.fromHtml(
                        "<html>可申请数量：<font color=\"#7A7A7A\">${leftAmount}</font></html>",
                        0
                    )
            }
            binding.libOrderActivityApplyAfterSaleProductCounter.apply {
                setMax(leftAmount)
                setOnCounterListener(
                    onSub = {
                        singleCountNumber = it
                        productEntity.quantity = singleCountNumber
                        val afterSaleProducts = mutableListOf<OrderProductEntity>()
                        afterSaleProducts.add(productEntity)
                        calculateAllPrice(afterSaleProducts)
                    },
                    onAdd = {
                        singleCountNumber = it
                        productEntity.quantity = singleCountNumber
                        val afterSaleProducts = mutableListOf<OrderProductEntity>()
                        afterSaleProducts.add(productEntity)
                        calculateAllPrice(afterSaleProducts)
                    },
                    onEdit = {
                        singleCountNumber = it
                        productEntity.quantity = singleCountNumber
                        val afterSaleProducts = mutableListOf<OrderProductEntity>()
                        afterSaleProducts.add(productEntity)
                        calculateAllPrice(afterSaleProducts)
                    },
                )
                text(afterSaleBean.quantity)
                setNotify(true)
            }
            singleCountNumber = binding.libOrderActivityApplyAfterSaleProductCounter.getViewVal()

            afterSaleBean.quantity = singleCountNumber
        }

        val afterSaleProducts = mutableListOf<OrderProductEntity>()
        afterSaleProducts.add(afterSaleBean)
        return afterSaleProducts
    }

    /**
     * 多个退款商品UI构建
     */
    @SuppressLint("SetTextI18n")
    private fun multipleBatchUI(afterSaleRefundBean: AfterSaleRefundBean): MutableList<OrderProductEntity> {
        val afterSaleProducts = afterSaleRefundBean.orderDetailV2DTOList ?: mutableListOf()
        var totalCount = 0

        goodsAdapter?.setData(afterSaleProducts)

        //展示列表
        afterSaleProducts.forEach { orderProductEntity ->
            totalCount += orderProductEntity.quantity
        }

        binding.libOrderActivityApplyAfterSaleProductContainerMultipleCount.text = "共${totalCount}件"
        binding.libOrderActivityApplyAfterSaleProductContainerMultiple.setRepeatClickListener {
            // 跳转批量退款商品列表预览页
            ARouter.getInstance()
                .build(Router.ActivityScope.afterSaleProductPreviewAct)
                .withInt(CommonConstant.BundleKey.CONFIRM_FROM, 1)
                .withParcelable(
                    CommonConstant.BundleKey.PARCELABLE_OBJECT_1,
                    afterSaleRefundBean
                )
                .navigation()
        }
        return afterSaleProducts
    }

    /**
     * 公共UI构建
     */
    private fun communalUI(afterSaleProducts: MutableList<OrderProductEntity>) {
        calculateAllPrice(afterSaleProducts)
        binding.libOrderApplyAfterSaleRefund.setRepeatClickListener {
            binding.libOrderApplyAfterSaleRefund.isSelected = true
            binding.libOrderApplyAfterSaleRefundAll.isSelected = false
            binding.libOrderApplyAfterSaleExchange.isSelected = false
            //隐藏图片必填*
            binding.libOrderActivityApplyAfterSaleInformationRefundPicLabelStar.visibility = View.GONE

            setRefundShow()
            if (orderType != null && orderType == OrderType.PAY_DIFFERENCE.name) {
                binding.libOrderActivityApplyAfterSaleState.visibility = View.GONE
            } else {
                binding.libOrderActivityApplyAfterSaleState.visibility = View.VISIBLE
            }
            if (sourceFrom == 0 || sourceFrom == -1) {
                mRefundReason = null
                binding.libOrderRefundReasonContent.text = ""
                binding.libOrderActivityApplyAfterSaleCase.visibility = View.VISIBLE
            }
            sourceFrom = 1
            requestReversedCalculate(
                orderCode = orderNo ?: "",
                afterSaleProducts = afterSaleProducts
            )
        }
        binding.libOrderApplyAfterSaleRefundAll.setRepeatClickListener {
            binding.libOrderApplyAfterSaleRefundAll.isSelected = true
            binding.libOrderApplyAfterSaleRefund.isSelected = false
            binding.libOrderApplyAfterSaleExchange.isSelected = false
            binding.libOrderActivityApplyAfterSaleState.visibility = View.GONE
            //隐藏图片必填*
            binding.libOrderActivityApplyAfterSaleInformationRefundPicLabelStar.visibility = View.GONE

            setRefundShow(true)
            if (sourceFrom == 1 || sourceFrom == -1) {
                mRefundReason = null
                binding.libOrderRefundReasonContent.text = ""
                binding.libOrderActivityApplyAfterSaleCase.visibility = View.VISIBLE
            }
            sourceFrom = 0
            requestReversedCalculate(
                orderCode = orderNo ?: "",
                afterSaleProducts = afterSaleProducts
            )
        }
        binding.libOrderApplyAfterSaleExchange.setRepeatClickListener {
            // ver:1.10.0-换货
            binding.libOrderApplyAfterSaleExchange.isSelected = true
            binding.libOrderApplyAfterSaleRefundAll.isSelected = false
            binding.libOrderApplyAfterSaleRefund.isSelected = false

            if (sourceFrom == 0 || sourceFrom == 1) {
                mRefundReason = null
                binding.libOrderRefundReasonContent.text = ""
                binding.libOrderActivityApplyAfterSaleCase.visibility = View.VISIBLE
            }
            sourceFrom = -1

            //不显示货物状态
            binding.libOrderActivityApplyAfterSaleState.visibility = View.GONE
            //不显示预计退款金额
            setRefundShow(false)
            //不显示赠品
            binding.libOrderActivityApplyAfterSaleActivityGoods.setGiftData(null, sourceFrom == 0)
            //显示图片必填*
            binding.libOrderActivityApplyAfterSaleInformationRefundPicLabelStar.visibility = View.VISIBLE
        }
        binding.libOrderApplyAfterSaleRefund.isSelected = true
        if (orderType != null && orderType == OrderType.PAY_DIFFERENCE.name) {
            binding.libOrderActivityApplyAfterSaleState.visibility = View.GONE
            receivingStatus = 1
        } else {
            binding.libOrderActivityApplyAfterSaleState.visibility = View.VISIBLE
        }

        picGridViewAdapter.insertData(PicEntity(""))
    }

    private fun showRefundReasonDialog(refundReasonList: MutableList<RefundReasonListResponseX.DataBean>) {
        if (mRefundReason != null) {
            refundReasonList.forEach {
                it.isSelect = TextUtils.equals(it.id, mRefundReason?.id)
            }
        }
        val mDialog = RefundReasonDialog()
        val data = Bundle()
        data.putParcelableArrayList("list", refundReasonList.convert())
        mDialog.backOff = object : BaseDialog.BackOff {
            override fun callback(data: Bundle?) {
                if (data != null) {
                    mRefundReason = data["reason"] as RefundReasonListResponseX.DataBean?
                    val reason = mRefundReason?.content
                    binding.libOrderRefundReasonContent.text = reason

                    if (reason?.isNotEmpty() == true) {
                        binding.libOrderActivityApplyAfterSaleCase.visibility = View.GONE
                    }
                }
            }
        }
        mDialog.arguments = data
        mDialog.show(supportFragmentManager, "RefundReasonDialog")
    }

    private fun calculateAllPrice(afterSaleProducts: MutableList<OrderProductEntity>) {
        requestReversedCalculate(
            orderCode = orderNo ?: "",
            afterSaleProducts = afterSaleProducts
        )
    }


    /**
     * 反计价（退货退款/仅退款）
     */
    @SuppressLint("SetTextI18n")
    private fun requestReversedCalculate(
        orderCode: String,
        afterSaleProducts: MutableList<OrderProductEntity>
    ) {
        showLoading()
        afterSaleViewModel.doApplyAfterSaleReversedCalculate(ApplyAfterSaleReversedRequest().apply {
            val details = mutableListOf<ApplyAfterSaleReversedRequest.AfterSaleProductBean>()
            afterSaleProducts.forEach { orderProductEntity ->
                val orderDetailId = orderProductEntity.id
                val quantity =
                    if (orderProductEntity.quantity < 1) 1 else orderProductEntity.quantity
                val detail =
                    ApplyAfterSaleReversedRequest.AfterSaleProductBean(quantity, orderDetailId)
                details.add(detail)
            }
            this.afterSaleDetailList = details
            this.orderCode = orderCode
        }).observe(this) {
            val response = it.response
            val errorResponse = it.errorResponse
            commitProducts.clear()
            commitProducts.addAll(afterSaleProducts)
            response?.let { res ->
                afterInfo = res.data
                editApplyRefundAmountSwitch = afterInfo?.editApplyRefundAmountSwitch == true
                val products = mutableListOf<OrderProductEntity>()
                val detailList = res.data?.detailList ?: mutableListOf()
                setRefundShow()
                binding.libOrderActivityApplyAfterSaleInformationRefundMoneyNumber.apply {
                    text = res.data?.predictRefundAmount?.let { price ->
                        BigDecimalUtils.formatPrice(price)
                    }
                }
                binding.libOrderActivityApplyAfterSaleInformationRefundMoneyNumberEdit.apply {
                    setText(
                        res.data?.predictRefundAmount?.let { price ->
                            BigDecimalUtils.formatPrice(price)
                        }
                    )
                    setSelection(text.toString().length)
                }
                binding.libOrderActivityApplyAfterSaleAllMoney.apply {
                    text = "请填写与客服协商一致的金额（本次最高可退${
                        res.data?.predictRefundAmount?.let { price ->
                            BigDecimalUtils.formatPrice(price)
                        }
                    }元）"
                }

                detailList.filter { dataDTO ->
                    (dataDTO.productType == "EACH_REACH_GIFT" ||
                            dataDTO.productType == "REACH_GIFT"
                            || dataDTO.productType == "COUPON")
                            && dataDTO.currentReturnAmount > 0
                            && dataDTO.returnableAmount > 0
                }.forEach { dto ->
                    val product = dto.orderDetailV2DTO
                    if (dto.productType == "COUPON") {
                        product.giftTypeEnum = "COUPON"
                    } else {
                        commitProducts.add(product)
                    }
                    product.currentReturnAmount = dto.currentReturnAmount
                    product.isNormal = false
                    products.add(product)
                }
                binding.libOrderActivityApplyAfterSaleActivityGoods.setGiftData(
                    if (sourceFrom == -1) null else products,
                    sourceFrom == 0
                )
            } ?: errorResponse?.let { error ->
                binding.libOrderActivityApplyAfterSaleActivityGoods.setGiftData(
                    null,
                    sourceFrom == 0
                )
                val message = error.errorMessage
                if ("网络不可用，请稍后再试" != message) {
                    Toast.makeText(baseContext, error.errorMessage, Toast.LENGTH_SHORT).show()
                }
            }
            dismissLoading()
        }
    }

    /**
     * 设置退款金额显示样式
     */
    private fun setRefundShow(isVisible: Boolean? = isShowRefund) {
        isShowRefund = isVisible
        if (isVisible == true) {
            if (editApplyRefundAmountSwitch) {
                /* 打开开关 */
                binding.libOrderActivityApplyAfterSaleInformationRefund.visibility = View.GONE
                binding.libOrderActivityApplyAfterSaleInformationRefundEdit.visibility = View.GONE
                if (sourceFrom != -1) {
                    if (sourceFrom == 1 && receivingStatus == 2) {
                        binding.libOrderActivityApplyAfterSaleInformationRefund.visibility = View.VISIBLE
                    } else {
                        binding.libOrderActivityApplyAfterSaleInformationRefundEdit.visibility = View.VISIBLE
                    }
                }
            } else {
                if (sourceFrom != -1) {
                    binding.libOrderActivityApplyAfterSaleInformationRefund.visibility = View.VISIBLE
                } else {
                    binding.libOrderActivityApplyAfterSaleInformationRefund.visibility = View.GONE
                }
                binding.libOrderActivityApplyAfterSaleInformationRefundEdit.visibility = View.GONE
            }
//            if (binding.libOrderActivityApplyAfterSaleInformationRefundEdit.visibility == View.VISIBLE) {
//                binding.libOrderActivityApplyAfterSaleRefundType.apply {
//                    val mLayoutParams = layoutParams as ConstraintLayout.LayoutParams
//                    mLayoutParams.setMargins(0, 0, 0, 0)
//                    layoutParams = mLayoutParams
//                }
//            } else {
//                binding.libOrderActivityApplyAfterSaleRefundType.apply {
//                    val mLayoutParams = layoutParams as ConstraintLayout.LayoutParams
//                    mLayoutParams.setMargins(0, 8f.roundPx(), 0, 0)
//                    layoutParams = mLayoutParams
//                }
//            }
        } else {
            binding.libOrderActivityApplyAfterSaleInformationRefund.visibility = View.GONE
            binding.libOrderActivityApplyAfterSaleInformationRefundEdit.visibility = View.GONE
//            binding.libOrderActivityApplyAfterSaleRefundType.apply {
//                val mLayoutParams = layoutParams as ConstraintLayout.LayoutParams
//                mLayoutParams.setMargins(0, 8f.roundPx(), 0, 0)
//                layoutParams = mLayoutParams
//            }
        }
    }

    /**
     * 提交退货退款（或者仅退款）以及换货
     */
    private fun commitApplyAfterSaleRefund() {
        val picList = picGridViewAdapter.arrayList
        val picArr = mutableListOf<String>()
        picList.filter { !it.isNotice }.forEach { picArr.add(it.picUrl) }

        val request = ApplyAfterSaleOrderRefundRequest().apply {
            this.description = binding.libOrderActivityApplyAfterSaleInformationRefundReason.text.toString().trim()
            this.evidenceImageUrls = picArr
            this.orderCode = orderNo ?: ""
            this.reason = mRefundReason?.content ?: ""
            this.reasonCode = mRefundReason?.id ?: ""
            this.receiveStatus = receivingStatus.toString()

            val mDetails = mutableListOf<ApplyAfterSaleOrderRefundRequest.AfterSaleDetail>()
            if (sourceFrom == -1) {
                //换货
                commitProducts.filter { product -> product.skuActivityType == "NORMAL_GOODS" || product.skuActivityType == "REDEMPTION_GOODS" }
                    .forEach { productEntity ->
                        val quantityVal = if (productEntity.gifts == 0) {
                            // 注意该处数量是否需要累计（测试阶段由测试验证）
                            productEntity.quantity
                        } else {
                            productEntity.currentReturnAmount
                        }
                        val detail = ApplyAfterSaleOrderRefundRequest.AfterSaleDetail(
                            activityInfoCode = productEntity.activityId,
                            deliverStatus = "COMPLETE_DELIVER",
                            orderDetailId = productEntity.id,
                            quantity = quantityVal,
                            refundAmount = productEntity.price,
                            skuCode = productEntity.skuCode
                        )
                        mDetails.add(detail)
                    }
            } else {
                commitProducts.forEach { productEntity ->
                    val quantityVal = if (productEntity.gifts == 0) {
                        // 注意该处数量是否需要累计（测试阶段由测试验证）
                        productEntity.quantity
                    } else {
                        productEntity.currentReturnAmount
                    }
                    val detail = ApplyAfterSaleOrderRefundRequest.AfterSaleDetail(
                        activityInfoCode = productEntity.activityId,
                        deliverStatus = "COMPLETE_DELIVER",
                        orderDetailId = productEntity.id,
                        quantity = quantityVal,//productEntity.deliverAmount
                        refundAmount = productEntity.price,//productEntity.price * countNumber
                        skuCode = productEntity.skuCode
                    )
                    mDetails.add(detail)
                }

                val amount = if (binding.libOrderActivityApplyAfterSaleInformationRefundEdit.visibility == View.VISIBLE) {
                    /* 编辑售后金额控件 可见 */
                    binding.libOrderActivityApplyAfterSaleInformationRefundMoneyNumberEdit.text.toString().trim()
                } else {
                    afterInfo?.predictRefundAmount
                }
                applyReturnAmount = if (amount.isNullOrEmpty()) 0.0 else amount.toDouble()
            }

            details = mDetails
        }

        when (sourceFrom) {
            -1 -> {
                ////ver:1.10.0-换货
                afterSaleViewModel.doApplyAfterSaleExchange(request).observe(this) {
                    val response = it.response
                    if (null != response) {
                        doApplyAfterSaleRefundSuccess()
                    } else {
                        toast(it.errorResponse?.errorMessage ?: ErrorType.OTHER.errorMessage)
                    }
                }
            }

            0 -> {
                //退货退款
                afterSaleViewModel.doApplyAfterSaleRefundProduct(request).observe(this) {
                    val response = it.response
                    if (null != response) {
                        doApplyAfterSaleRefundSuccess()
                    } else {
                        toast(it.errorResponse?.errorMessage ?: ErrorType.OTHER.errorMessage)
                    }
                }
            }

            else -> {
                //仅退款
                afterSaleViewModel.doApplyAfterSaleRefundMoney(request).observe(this) {
                    val response = it.response
                    if (null != response) {
                        doApplyAfterSaleRefundSuccess()
                    } else {
                        toast(it.errorResponse?.errorMessage ?: ErrorType.OTHER.errorMessage)
                    }
                }
            }
        }
    }

    private fun doApplyAfterSaleRefundSuccess() {
        ARouter.getInstance()
            .build(Router.ActivityScope.applyAfterSaleConfirm)
            .withInt(CommonConstant.BundleKey.SOURCE_FROM, 1)
            .navigation()
        onBackPressed()
    }

    private fun uploadFile(selectList: ArrayList<LocalMedia>) {
        val picturePath = selectList[0].realPath

        fileOperationViewModel.uploadFile(File(picturePath)).observe(this) {
            val url = it.response?.data?.url
            if (true == url?.isNotEmpty()) {
                picGridViewAdapter.insertData(PicEntity(url, false))
            } else {
                toast(it.errorResponse?.errorMessage)
            }
        }
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    fun onEvent(event: Any) {
        if (event is ClassCloseForAfterSale) {
            onBackPressed()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        if (EventBus.getDefault().isRegistered(this)) {
            EventBus.getDefault().unregister(this)
        }
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    fun onEvent(event: LoginResultEvent) {
        //是否登录成功，登录成功者取用户信息保存，并通知更新用户信息
        val resultCode = event.resultCode
        if (resultCode == 0) {
            loadData()
        }
    }
}