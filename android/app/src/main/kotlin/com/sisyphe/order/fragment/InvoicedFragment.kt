package com.sisyphe.order.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.alibaba.android.arouter.facade.annotation.Autowired
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.sisyphe.framework.R
import com.sisyphe.framework.view.FailedView
import com.sisyphe.framework.view.showNormalDialog
import com.sisyphe.gaea.entity.InvoiceEntity
import com.sisyphe.gaea.pojo.response.ReceiptListResponseX

import com.sisyphe.framework.networkAvailable
import com.sisyphe.mobile.databinding.LibOrderFragmentInvoicedLayoutBinding
import com.sisyphe.order.dialog.OrderDialogHelper
import com.sisyphe.order.event.ReceiptEvent
import com.sisyphe.order.fragment.adapter.ReceiptAdapter
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.toast
import dagger.hilt.android.AndroidEntryPoint
import org.greenrobot.eventbus.EventBus
import javax.inject.Inject

/**
 *Created by chm
 *on 2020/11/26
 */
@Route(path = Router.FragmentScope.invoicedFragment, name = "发票服务 Fragment")
@AndroidEntryPoint
class InvoicedFragment : Fragment() {

    @Autowired(name = CommonConstant.BundleKey.NUM)
    @JvmField
    var invoicedType: Int = 0

    @Autowired(name = CommonConstant.BundleKey.WINDOW_HEIGHT)
    @JvmField
    var windowHeight: Int = 0

    companion object {
        /**
         * 未开票
         */
        const val UN_INVOICED = 1

        /**
         * 待开票
         */
        const val INVOICING = 2

        /**
         * 已开票
         */
        const val INVOICED = 3
    }

    @Inject
    lateinit var receiptAdapter: ReceiptAdapter

    private var binding: LibOrderFragmentInvoicedLayoutBinding? = null

    private val dataList = mutableListOf<ReceiptListResponseX.ReceiptBean>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        ARouter.getInstance().inject(this)
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        binding = LibOrderFragmentInvoicedLayoutBinding.inflate(inflater, container, false)
        return binding?.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initSmartRefresh()
        initRecyclerView()
        initFailureView()

        setAdapterData()
    }

    override fun onDestroy() {
        binding = null
        super.onDestroy()
    }

    private fun initFailureView() {
        binding?.libImIncludeNetFailed?.setFailedDataTips(getString(R.string.lib_im_not_order_list))
    }

    private fun initRecyclerView() {
        binding?.libOrderInvoicedLayoutList?.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = receiptAdapter.apply { setType(invoicedType) }
            setBackgroundResource(R.color.lib_im_gray_space_color)
        }

        with(receiptAdapter) {
            this.mItemClickListener = object : ReceiptAdapter.OnItemClickCallBack {
                override fun onReceiptClick(data: ReceiptListResponseX.ReceiptBean) {
                    /*发票*/
                    if (data.invoiceCompatibleHandleResultDTO?.isOldOrder == true) {
                        /*老订单*/
                        if (data.invoiceCompatibleHandleResultDTO?.isMakeInvoice != true) {
                            showNormalDialog(
                                contentStr = "当前订单暂无法自主开票，若需开具发票请联系客服，请谅解",
                                mFragmentManager = childFragmentManager,
                                confirmStr = "确定"
                            )
                        }
                    } else {
                        /*新订单*/
                        when (data.orderInvoiceDetailV2DTO?.appInvoiceStatusEnum) {
                            InvoiceEntity.InvoiceStatus.NOT_INVOICE.name -> {
                                /*申请开票*/
                                data.orderMainInfoDTO?.orderCode?.let {
                                    OrderDialogHelper.showSelectInvoice(childFragmentManager, it, windowHeight = windowHeight) {
                                        EventBus.getDefault().post(ReceiptEvent())
                                    }
                                }
                            }

                            InvoiceEntity.InvoiceStatus.ZERO_AMOUNT_NO_OPEN_INVOICE.name -> {
                                /*可开票金额为0，不可开具发票*/
                                context?.toast("可开票金额为0，均不可开具发票")
                            }

                            InvoiceEntity.InvoiceStatus.APPLY_INVOICE.name -> {
                                /*修改发票*/
                                data.orderMainInfoDTO?.orderCode?.let { OrderDialogHelper.showSelectInvoice(childFragmentManager, it, isModify = true, windowHeight = windowHeight) }
                            }

                            InvoiceEntity.InvoiceStatus.PROCESSED_INVOICE.name -> {
                                /*发票详情*/
                                ARouter.getInstance().build(Router.ActivityScope.invoiceList)
                                    .withString(CommonConstant.BundleKey.ORDERNO, data.orderMainInfoDTO?.orderCode)
                                    .navigation()
                            }
                        }
                    }
                }
            }
        }
    }

    private fun initSmartRefresh() {
        binding?.libOrderInvoicedLayoutSmartRefresh?.apply {
            setEnableLoadMore(false)
            setEnableRefresh(false)
        }
    }

    /**
     * 设置订单列表数据
     */
    fun setOrderList(list: List<ReceiptListResponseX.ReceiptBean>) {
        dataList.clear()
        dataList.addAll(list)
        setAdapterData()
    }

    /**
     * 设置迭代器数据
     */
    private fun setAdapterData() {
        if (this::receiptAdapter.isInitialized) {
            receiptAdapter.addData(dataList)
            onFailed()
        }
    }

    private fun onFailed() {
        if (isAdded) {
            if (requireActivity().networkAvailable()) {
                if (receiptAdapter.itemCount == 0) {
                    binding?.libImIncludeNetFailed?.setFailedType(FailedView.V2_BUY_CAR)
                } else {
                    binding?.libImIncludeNetFailed?.setFailedType(FailedView.FAILED_NORMAL)
                }
            } else {
                if (receiptAdapter.itemCount == 0) {
                    binding?.libImIncludeNetFailed?.setFailedType(FailedView.V2_NET_FAIL)
                }
                context?.toast("网络不可用，请稍后再试")
            }
        }
    }

}