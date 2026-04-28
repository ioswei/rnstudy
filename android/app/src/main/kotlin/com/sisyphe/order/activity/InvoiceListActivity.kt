package com.sisyphe.order.activity

import android.os.Bundle
import android.view.View
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.alibaba.android.arouter.facade.annotation.Autowired
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.gaea.viewModel.OrderViewModel

import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.dismissLoading
import com.sisyphe.framework.setStatusBarColor
import com.sisyphe.framework.showLoading
import com.sisyphe.framework.statusBarLightMode
import com.sisyphe.framework.view.showNormalDialog
import com.sisyphe.gaea.entity.InvoiceEntity
import com.sisyphe.gaea.pojo.order.request.InvoiceCancelRequest
import com.sisyphe.order.activity.adapter.InvoiceListAdapter
import com.sisyphe.order.activity.event.InvoiceEvent
import com.sisyphe.mobile.databinding.LibOrderActivityInvoiceListBinding
import com.sisyphe.order.dialog.OrderDialogHelper
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.toast
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.greenrobot.eventbus.EventBus
import org.greenrobot.eventbus.Subscribe
import org.greenrobot.eventbus.ThreadMode

@Route(path = Router.ActivityScope.invoiceList, name = "发票列表")
@AndroidEntryPoint
class InvoiceListActivity : AppCompatActivity() {

    private lateinit var binding: LibOrderActivityInvoiceListBinding

    @Autowired(name = CommonConstant.BundleKey.ORDERNO)
    lateinit var orderNo: String

    private var mInvoiceEntity: InvoiceEntity? = null

    private val orderViewModel: OrderViewModel by viewModels()

    private val invoiceListAdapter by lazy {
        InvoiceListAdapter(this, block = {
            //无操作
        })
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = LibOrderActivityInvoiceListBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setStatusBarColor(android.R.color.white)
        statusBarLightMode()

        ARouter.getInstance().inject(this)
        if (!EventBus.getDefault().isRegistered(this)) {
            EventBus.getDefault().register(this)
        }

        binding.libOrderActivityInvoiceListNavBack.setOnClickListener { onBackPressed() }

        binding.libOrderActivityInvoiceListAgainInvoice.setRepeatClickListener {
            // 弹出换开发票弹窗
            OrderDialogHelper.showSelectInvoice(
                fragmentManager = supportFragmentManager,
                orderCode = orderNo,
                invoiceCode = mInvoiceEntity?.code,
                isExchange = true,
                windowHeight = binding.root.measuredHeight
            )
        }
        binding.libOrderActivityInvoiceListCancelInvoice.setRepeatClickListener {
            //取消开票
            requestInvoiceCancel()
        }

        with(binding.libOrderActivityInvoiceListRefreshView) {
            setEnableLoadMore(false)
            setOnRefreshListener {
                requestInvoiceList()
            }
        }

        with(binding.libOrderActivityInvoiceListRecyclerView) {
            layoutManager = LinearLayoutManager(this@InvoiceListActivity)
            adapter = invoiceListAdapter
        }
    }

    override fun onPostCreate(savedInstanceState: Bundle?) {
        super.onPostCreate(savedInstanceState)
        requestInvoiceList()
    }

    override fun onStart() {
        super.onStart()
        //提示栏处理
        if (binding.libOrderActivityInvoiceListTips.visibility == View.VISIBLE) {
            startPlayMarquee()
        }
    }

    override fun onDestroy() {
        if (EventBus.getDefault().isRegistered(this)) {
            EventBus.getDefault().unregister(this)
        }
        super.onDestroy()
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    fun onEvent(event: Any?) {
        when (event) {
            is InvoiceEvent -> {
                showLoading()
                requestInvoiceList()
            }
        }
    }

    private fun dealInvoiceEvent(invoiceEntity: InvoiceEntity) {
        binding.libOrderActivityInvoiceListAgainInvoice.visibility = if (invoiceEntity.hasReplaceInvoice) {
            //换开发票
            View.VISIBLE
        } else {
            View.GONE
        }
        binding.libOrderActivityInvoiceListCancelInvoice.visibility = if (invoiceEntity.hasCancelInvoice) {
            //  已申请、开票失败(显示取消开票按钮)
            View.VISIBLE
        } else {
            View.GONE
        }
        //處理跑马灯提示(该订单存在处理中的负数发票申请单（可能发生了售后或申请了换开），请稍后查看结果。)
        if (invoiceEntity.hasReadInvoiceIngShowText != "") {
            binding.libOrderActivityInvoiceListTips.visibility = View.VISIBLE
            binding.libOrderActivityInvoiceListTipsContent.text = invoiceEntity.hasReadInvoiceIngShowText
            startPlayMarquee()
        } else {
            binding.libOrderActivityInvoiceListTips.visibility = View.GONE
        }
    }

    /**
     * 跑马灯提示
     */
    private fun startPlayMarquee() {
        lifecycleScope.launch(Dispatchers.IO) {
            delay(1500)
            withContext(Dispatchers.Main) {
                binding.libOrderActivityInvoiceListTips.requestFocus()
                binding.libOrderActivityInvoiceListTipsContent.requestFocus()
            }
        }
    }

    private fun requestInvoiceList() {
        orderViewModel.getInvoiceList(var0 = orderNo).observe(this) {
            val response = it.response
            if (null != response) {
                //response.data.infoDTOList
                mInvoiceEntity = response.data
                invoiceListAdapter.appendData(arrayList = dealCovertInvoice(response.data), invoiceEntity = response.data)
                //1、换开发票（按钮显示）；2、跑马灯提示（已申请换开发票后）
                dealInvoiceEvent(response.data)
            } else {
                toast(it.errorResponse?.errorMessage)
            }

            binding.libOrderActivityInvoiceListRefreshView.finishRefresh()

            dismissLoading()
        }
    }

    private fun dealCovertInvoice(entity: InvoiceEntity): MutableList<InvoiceEntity.InfoDTOEntity> {
        return if (entity.appInvoiceStatusEnum == InvoiceEntity.InvoiceStatus.PROCESSING_INVOICE.name) {
            mutableListOf(InvoiceEntity.InfoDTOEntity())
        } else {
            entity.infoDTOList
        }
    }

    /**
     * 取消开票
     */
    private fun requestInvoiceCancel() {
        showNormalDialog(
            contentStr = "是否取消开票申请？",
            cancelStr = "不取消",
            confirmStr = "取消开票",
            mFragmentManager = supportFragmentManager
        ) { isConfirm ->
            if (isConfirm) {
                showLoading()
                orderViewModel.cancelInvoice(InvoiceCancelRequest(orderNo)).observe(this) {
                    if (it.response != null) {
                        toast("已取消开票申请")
                        this.finish()
                    } else {
                        val message = if (it.errorResponse?.errorMessage?.isNotEmpty() == true) {
                            it.errorResponse?.errorMessage
                        } else {
                            "撤销开票申请失败"
                        }
                        toast(message)
                        requestInvoiceList()
                    }
                    dismissLoading()
                }
            }
        }

    }

}