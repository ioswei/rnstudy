package com.sisyphe.order.widget.dialog

import android.annotation.SuppressLint
import android.app.Dialog
import android.content.Context
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.text.Editable
import android.text.TextWatcher
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.WindowManager
import android.widget.EditText
import android.widget.TextView
import androidx.fragment.app.FragmentManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.sisyphe.gaea.pojo.response.CancelOrderModel
import com.sisyphe.gaea.pojo.response.OrderRetainInfoResponse
import com.sisyphe.gaea.pojo.response.RefundReasonListResponseX
import com.sisyphe.mobile.R
import com.sisyphe.order.activity.shopping.adapter.CancelOrderReasonAdapter
import com.sisyphe.order.activity.shopping.adapter.CancelOrderReasonAdapter.ItemOnClickListener
import com.sisyphe.mobile.databinding.LibOrderDialogCancelOrderBinding
import com.sisyphe.order.widget.interfaces.IDialogResultListener
import com.sisyphe.toolkit.toast
import com.vdurmont.emoji.EmojiManager
import java.util.Locale
import java.util.Objects

/**
 * @author Kevin.He
 * @description
 * @date 2020/7/9
 */
object OrderDialogFragmentHelper {

    private val TAG_HEAD = OrderDialogFragmentHelper::class.java.simpleName
    private val SUBMIT_SUCCESS_DIALOG = TAG_HEAD + "SUBMIT_SUCCESS_DIALOG"
    var dialog: Dialog? = null

    @SuppressLint("StaticFieldLeak")
    private var sisypheSheetDialog: SisypheSheetDialog? = null

    fun showNoteDialog(context: Context, note: String?, fragmentManager: FragmentManager, iDialogResultListener: IDialogResultListener<String>?) {
        sisypheSheetDialog = buildNoteInfo(context, note, iDialogResultListener)
        sisypheSheetDialog?.show(fragmentManager, SUBMIT_SUCCESS_DIALOG)
    }

    private var lastStr = ""

    /**
     * 备注弹窗
     *
     * @param context
     * @param note
     * @param iDialogResultListener
     * @return
     */
    fun buildNoteInfo(context: Context, note: String?, iDialogResultListener: IDialogResultListener<String>?): SisypheSheetDialog {
        lastStr = ""
        val view = LayoutInflater.from(context).inflate(R.layout.lib_order_dialog_note_info, null)
        val mSisypheSheetDialog = SisypheSheetDialog(view, R.style.lib_framework_custom_dialog_new)
        val tvSure = view.findViewById<TextView>(R.id.lib_order_dialog_note_sure)
        val edit = view.findViewById<EditText>(R.id.lib_order_dialog_note_edit)
        val tvBrief = view.findViewById<TextView>(R.id.lib_order_dialog_note_edit_brief)
        view.findViewById<View>(R.id.lib_order_dialog_note_close).setOnClickListener { mSisypheSheetDialog.dismiss() }
        tvSure.setOnClickListener {
            mSisypheSheetDialog.dismiss()
            iDialogResultListener?.onDataResult(edit.text.toString())
        }
        edit.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence, start: Int, before: Int, count: Int) {
                if (!EmojiManager.containsEmoji(edit.text.toString())) {
                    lastStr = s.toString()
                } else {
                    edit.setText(lastStr)
                }
            }

            override fun afterTextChanged(s: Editable) {
                if (100 >= edit.text.length) {
                    tvBrief.text = edit.text.length.toString() + "/100"
                } else {
                    context.toast("最多输入100字")
                }
            }
        })
        edit.setText(note)
        return mSisypheSheetDialog
    }

    /**
     * 提示语弹框弹框
     * OrderDialogFragmentHelper.showQuitDialog(getActivity(), getActivity().getResources().getString(R.string.text_confirm_order_tips), result -> presenter.doConfirmOrder(orderIndexResponseLists.get(position).getNo()));
     */
    fun showQuitDialog(context: Context, msgTips: String?, iDialogResultListener: IDialogResultListener<String>?) {
        @SuppressLint("InflateParams") val view = LayoutInflater.from(context).inflate(R.layout.lib_order_dialog_show_tips, null)
        val dialog = Dialog(context, R.style.lib_order_custom_dialog)
        val tvTitle = view.findViewById<TextView>(R.id.tv_dialog_title)
        val tvSure = view.findViewById<TextView>(R.id.tv_sure)
        val tvCancel = view.findViewById<TextView>(R.id.tv_cancel)
        tvTitle.text = msgTips
        tvSure.setOnClickListener {
            if (iDialogResultListener != null) {
                iDialogResultListener.onDataResult(msgTips)
                dialog.dismiss()
            }
        }
        tvCancel.setOnClickListener { dialog.dismiss() }
        dialog.setContentView(view)
        val window = dialog.window
        window?.let {
            Objects.requireNonNull(window).setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
            val windowParams = Objects.requireNonNull(window).attributes
            windowParams?.gravity = Gravity.CENTER
            windowParams?.width = WindowManager.LayoutParams.MATCH_PARENT
            windowParams?.height = WindowManager.LayoutParams.WRAP_CONTENT
            window.attributes = windowParams
            // 设置显示位置
            dialog.onWindowAttributesChanged(windowParams)
        }
        // 设置点击外围解散
        dialog.setCanceledOnTouchOutside(false)
        dialog.show()
    }

    /**
     * 取消订单弹框
     *
     * @param fragmentManager
     * @param iDialogResultListener
     */
    fun showCancelOrder2OnlineOrderDetailDialog(
        context: Context,
        retainInfo: OrderRetainInfoResponse.DataBean?,
        arrayList: MutableList<RefundReasonListResponseX.DataBean>,
        fragmentManager: FragmentManager,
        helperType: HelperType? = null,
        iDialogResultListener: IDialogResultListener<CancelOrderModel>
    ) {
        sisypheSheetDialog = buildCancelOrder(context, true, retainInfo, arrayList, iDialogResultListener, helperType)
        sisypheSheetDialog?.show(fragmentManager, SUBMIT_SUCCESS_DIALOG)
    }

    /**
     * 取消订单弹框
     *
     * @param fragmentManager
     * @param iDialogResultListener
     */
    fun showCancelOrderDialog(
        context: Context,
        fragmentManager: FragmentManager,
        helperType: HelperType? = null,
        arrayList: MutableList<RefundReasonListResponseX.DataBean>? = null,
        iDialogResultListener: IDialogResultListener<CancelOrderModel>?
    ) {
        sisypheSheetDialog = buildCancelOrder(
            context,
            false,
            null,
            arrayList,
            iDialogResultListener,
            helperType
        )
        sisypheSheetDialog?.show(fragmentManager, SUBMIT_SUCCESS_DIALOG)
    }

    /**
     * 取消订单弹框
     *
     * @param context
     * @param iDialogResultListener
     * @return
     */
    fun buildCancelOrder(
        context: Context,
        isOnlineOrderDetail: Boolean,
        retainInfo: OrderRetainInfoResponse.DataBean?,
        arrayList: MutableList<RefundReasonListResponseX.DataBean>?,
        iDialogResultListener: IDialogResultListener<CancelOrderModel>?,
        helperType: HelperType?
    ): SisypheSheetDialog {
        val binding = LibOrderDialogCancelOrderBinding.inflate(LayoutInflater.from(context), null, false)
        if (isOnlineOrderDetail) {
            binding.llNotify.visibility = View.VISIBLE
            binding.rlResumeCart.visibility = View.VISIBLE
            binding.etOtherReason.isEnabled = false
        } else {
            binding.llNotify.visibility = View.GONE
            binding.rlResumeCart.visibility = View.GONE
        }
        if (arrayList.isNullOrEmpty()) {
            binding.rvReason.visibility = View.GONE
            binding.rvReasonOther.visibility = View.VISIBLE
        } else {
            arrayList.forEachIndexed { index, dataBean ->
                //本次修改要求最后一条为编辑状态，其余为选择，由三端（后端、ios、android）开发统一决定
                dataBean.editStatus = "0"
                if (arrayList.size - 1 == index) {
                    dataBean.editStatus = "1"
                }
            }
            binding.rvReason.visibility = View.VISIBLE
            binding.rvReasonOther.visibility = View.GONE
        }
        if (retainInfo != null && retainInfo.showRestoreCart) {
            binding.rlResumeCart.visibility = View.VISIBLE
        } else {
            binding.rlResumeCart.visibility = View.GONE
        }
        val cancelOrderModel = CancelOrderModel()
        if (!arrayList.isNullOrEmpty()) {
            binding.rvReason.layoutManager = LinearLayoutManager(context, RecyclerView.VERTICAL, false)
            binding.rvReason.adapter = arrayList?.let {
                CancelOrderReasonAdapter(
                    it,
                    object : ItemOnClickListener {
                        override fun itemOnClick(bean: RefundReasonListResponseX.DataBean, position: Int) {
                            if (bean.editStatus == null || bean.editStatus == "0") {
                                //不可编辑
                                binding.etOtherReason.setText("")
                                binding.etOtherReason.clearFocus()
                                cancelOrderModel.content = bean.content
                                binding.etOtherReason.isEnabled = false
                            } else {
                                binding.etOtherReason.isEnabled = true
                            }
                        }
                    }
                )
            }
            if (retainInfo == null || "" == retainInfo.quickTips) {
                binding.tvNotify.text = "限时优惠活动、预售、秒杀等资格可能失效订单一旦取消，无法恢复"
            } else {
                binding.tvNotify.text = retainInfo.quickTips
            }
        }
        cancelOrderModel.type = ""
        binding.rlX.setOnClickListener { v: View? -> dismissSubmitSuccessDialog() }
        binding.rlNotWant.setOnClickListener { v: View? ->
            binding.imgNotWant.setBackgroundResource(R.drawable.lib_order_ic_selected_s)
            binding.imgError.setBackgroundResource(R.drawable.lib_order_ic_selected_n)
            binding.imgOther.setBackgroundResource(R.drawable.lib_order_ic_selected_n)
            binding.etOtherReason.setText("")
            binding.etOtherReason.clearFocus()
            cancelOrderModel.type = "1"
            cancelOrderModel.content = context.resources.getString(R.string.lib_order_text_cancel_order_tips_2)
        }
        binding.rlError.setOnClickListener { v: View? ->
            binding.imgNotWant.setBackgroundResource(R.drawable.lib_order_ic_selected_n)
            binding.imgError.setBackgroundResource(R.drawable.lib_order_ic_selected_s)
            binding.imgOther.setBackgroundResource(R.drawable.lib_order_ic_selected_n)
            binding.etOtherReason.setText("")
            binding.etOtherReason.clearFocus()
            cancelOrderModel.type = "2"
            cancelOrderModel.content = context.resources.getString(R.string.lib_order_text_cancel_order_tips_3)
        }
        binding.rlOther.setOnClickListener { v: View? ->
            binding.imgNotWant.setBackgroundResource(R.drawable.lib_order_ic_selected_n)
            binding.imgError.setBackgroundResource(R.drawable.lib_order_ic_selected_n)
            binding.imgOther.setBackgroundResource(R.drawable.lib_order_ic_selected_s)
            cancelOrderModel.type = "3"
        }
        binding.etOtherReason.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable) {
                if (!s.toString().isEmpty()) {
                    binding.imgNotWant.setBackgroundResource(R.drawable.lib_order_ic_selected_n)
                    binding.imgError.setBackgroundResource(R.drawable.lib_order_ic_selected_n)
                    binding.imgOther.setBackgroundResource(R.drawable.lib_order_ic_selected_s)
                    cancelOrderModel.type = "3"
                }
                if (200 >= binding.etOtherReason.text.length) {
                    binding.tvNum.text = String.format(Locale.CHINA, "(%d/200)", binding.etOtherReason.text.length)
                } else {
                    context.toast(context.resources.getString(R.string.lib_order_max_length_tips))
                }
            }
        })
        binding.tvGo.setOnClickListener { v: View? ->
            if (!arrayList.isNullOrEmpty()) {
                if (isOnlineOrderDetail) {
                    // 取消订单恢复购物车处理
                    val isResumeCart = (binding.libOrderCheckboxResumeCart.isChecked && binding.rlResumeCart.visibility == View.VISIBLE)
                    cancelOrderModel.isRestore = isResumeCart
                }
                var isEditor = false
                val adapter = binding.rvReason.adapter as CancelOrderReasonAdapter?
                for ((_, _, _, _, editStatus, isSelect) in Objects.requireNonNull<CancelOrderReasonAdapter?>(adapter).arrayList) {
                    //1可编辑 0不可编辑
                    if (editStatus == "1") {
                        isEditor = isSelect
                    }
                }
                if (isEditor) {
                    if (binding.etOtherReason.text.toString().isEmpty()) {
                        context.toast(context.resources.getString(R.string.lib_order_text_cancel_order_tips_6))
                        return@setOnClickListener
                    } else {
                        cancelOrderModel.content = binding.etOtherReason.text.toString()
                    }
                }
            } else {
                if (cancelOrderModel.type.isEmpty()) {
                    context.toast(context.resources.getString(R.string.lib_order_text_cancel_order_tips_5))
                    return@setOnClickListener
                }
                if ("3" == cancelOrderModel.type) {
                    if (binding.etOtherReason.text.toString().isEmpty()) {
                        context.toast(context.resources.getString(R.string.lib_order_text_cancel_order_tips_6))
                        return@setOnClickListener
                    } else {
                        cancelOrderModel.content = binding.etOtherReason.text.toString()
                    }
                }
            }
            if (cancelOrderModel.content == null || "" == cancelOrderModel.content) {
                context.toast(context.resources.getString(R.string.lib_order_text_cancel_order_tips_5))
                return@setOnClickListener
            }
            if (iDialogResultListener != null) {
                iDialogResultListener.onDataResult(cancelOrderModel)
                dismissSubmitSuccessDialog()
            }
        }
        binding.tvCancel.setOnClickListener { v: View? -> dismissSubmitSuccessDialog() }

        if (helperType == HelperType.CANCEL_DELIVERY) {
            binding.libOrderDialogCancelOrderTitle.text = "取消发货"
            binding.llNotify.visibility = View.GONE
            binding.rlResumeCart.visibility = View.GONE
        } else {
            binding.libOrderDialogCancelOrderTitle.text = "取消订单"
        }

        return SisypheSheetDialog(binding.root, R.style.lib_framework_custom_dialog_new)
    }

    private fun dismissSubmitSuccessDialog() {
        if (sisypheSheetDialog != null) {
            sisypheSheetDialog?.dismiss()
        }
    }

    enum class HelperType(val value: Int, val describe: String) {
        CANCEL_ORDER(1, "取消订单"),
        CANCEL_DELIVERY(2, "取消发货"),
    }
}