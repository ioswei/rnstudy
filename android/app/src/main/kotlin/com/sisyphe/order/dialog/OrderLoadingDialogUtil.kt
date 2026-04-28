package com.sisyphe.order.dialog

import androidx.fragment.app.FragmentActivity

/**
 * 单例模式
 */
object OrderLoadingDialogUtil {

    private var orderLoadingDialog: OrderLoadingDialog? = null

//    companion object {
//        @Volatile
//        var instance: OrderLoadingDialogUtil? = null
//            get() {
//                if (field == null) {
//                    synchronized(OrderLoadingDialogUtil::class.java) {
//                        if (field == null) {
//                            field = OrderLoadingDialogUtil()
//                        }
//                    }
//                }
//                return field
//            }
//            private set
//    }

    /**
     * 带文案加载框 (重复调用可更新文案信息)
     *
     * @param note 加载文案
     */
    fun showLoadingDialog(mContext: FragmentActivity, status: OrderLoadingDialog.LoadingStatus, note: String?): OrderLoadingDialogUtil {
//        if (orderLoadingDialog == null || false == orderLoadingDialog?.isShowing) {
//            orderLoadingDialog = OrderLoadingDialog().build(mContext)
//            orderLoadingDialog?.setLoadingStatus(status, note)
//            orderLoadingDialog?.show()
//        } else {
//            try {
//                orderLoadingDialog?.setLoadingStatus(status, note)
//            } catch (e: Exception) {
//                e.printStackTrace()
//            }
//        }
        if (orderLoadingDialog == null || false == orderLoadingDialog?.isShowing) {
            orderLoadingDialog = OrderLoadingDialog().build(mContext)
            orderLoadingDialog?.setLoadingStatus(status, note)
            orderLoadingDialog?.show()
        }
        orderLoadingDialog?.setLoadingStatus(status, note)
        return this
    }

    /**
     * 关闭加载的弹窗
     */
    fun dismissLoadingDialog() {
        orderLoadingDialog?.dismiss()
        orderLoadingDialog = null
    }
}