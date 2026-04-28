package com.sisyphe.order.dialog

import android.os.Bundle
import android.util.DisplayMetrics
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.sisyphe.framework.BaseAdapter
import com.sisyphe.framework.BaseDialog
import com.sisyphe.gaea.pojo.response.RefundReasonListResponseX.DataBean
import com.sisyphe.order.activity.adapter.RefundReasonAdapter
import com.sisyphe.mobile.databinding.LibOrderDialogRefundReasonBinding
import com.sisyphe.toolkit.toast

/**
 * 申请退款中退款原因
 */
class RefundReasonDialog : BaseDialog() {

    private val reasonItems = arrayListOf<DataBean>()
    private val mAdapter by lazy { activity?.let { RefundReasonAdapter(reasonItems, it) } }
    private var reasonItemSel: DataBean? = null

    private var binding: LibOrderDialogRefundReasonBinding? = null

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        binding = LibOrderDialogRefundReasonBinding.inflate(inflater, container, false)
        return binding?.root
    }

    override fun onActivityCreated(savedInstanceState: Bundle?) {
        super.onActivityCreated(savedInstanceState)
        val dm = DisplayMetrics()
        activity?.windowManager?.defaultDisplay?.getMetrics(dm)
        val windowSelf = dialog?.window
        if (windowSelf != null) {
            windowSelf.setLayout(dm.widthPixels, windowSelf.attributes.height)
            windowSelf.setGravity(Gravity.BOTTOM)
        }
        dialog?.setCanceledOnTouchOutside(true)
        initViewData()
    }

    override fun onDestroy() {
        binding = null
        super.onDestroy()
    }

    /**
     * 初始化界面数据
     */
    private fun initViewData() {
        binding?.libOrderTvConfirm?.isSelected = true
        reasonItems += arguments?.getSerializable("list") as ArrayList<DataBean>
        reasonItems.forEach {
            if (it.isSelect) {
                reasonItemSel = it
            }
        }
        with(mAdapter) {
            this?.mViewClickListener = object : BaseAdapter.OnViewClickListener<DataBean> {
                override fun onClick(position: Int, item: DataBean, view: View?) {
                    reasonItems.forEach { it.isSelect = false }
                    reasonItems[position].isSelect = true
                    reasonItemSel = reasonItems[position]
                    mAdapter?.notifyDataSetChanged()
                }
            }
        }

        binding?.libOrderRvContent?.apply {
            adapter = mAdapter
            layoutManager = LinearLayoutManager(activity, RecyclerView.VERTICAL, false)
        }
        binding?.libOrderTvConfirm?.setOnClickListener {
            if (reasonItemSel != null) {
                val data = Bundle()
                data.putParcelable("reason", reasonItemSel)
                backOff?.callback(data)
                this@RefundReasonDialog.dismiss()
            } else {
                val mContext = context
                if (null != mContext) {
                    context?.toast("请选择申请原因")
                }
            }
        }

        binding?.libOrderTvCancel?.setOnClickListener { this.dismiss() }
        if (reasonItems.size <= 0) {
            binding?.libOrderClEmptyView?.visibility = View.VISIBLE
        } else {
            binding?.libOrderClEmptyView?.visibility = View.GONE
        }
    }
}