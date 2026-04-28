package com.sisyphe.order.widget.dialog;

import android.app.AlertDialog;
import android.app.Dialog;
import android.content.Context;
import android.graphics.drawable.Drawable;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.TextView;

import androidx.core.content.res.ResourcesCompat;
import androidx.fragment.app.FragmentManager;

import com.alibaba.android.arouter.launcher.ARouter;
import com.sisyphe.framework.widget.dialog.CommonDialogFragment;
import com.sisyphe.mobile.R;
import com.sisyphe.order.widget.pay.event.PayEvent;
import com.sisyphe.toolkit.CommonConstant;
import com.sisyphe.toolkit.Router;

import org.greenrobot.eventbus.EventBus;

/**
 * 支付
 */
public class PayDialogFragmentHelper {

    private static final String TAG_HEAD = PayDialogFragmentHelper.class.getSimpleName();
    private static final String SUBMIT_SUCCESS_DIALOG = TAG_HEAD + "SUBMIT_SUCCESS_DIALOG";
    private static CommonDialogFragment dialogFragment;
    private static TextView tvWXPay;
    private static TextView tvAliPay;
    private static TextView tvPrice;

    public static void showPay(FragmentManager fragmentManager, String orderCode, String price, String integral, Long prePayTime, Long systemCancelDuration, boolean isActivity, ResultListener listener) {
        dialogFragment = CommonDialogFragment.newInstance(context ->
                        buildIntegral(context, orderCode, price, integral, prePayTime, systemCancelDuration, isActivity, listener), false, () -> {
                }
        );
        dialogFragment.show(fragmentManager, SUBMIT_SUCCESS_DIALOG);
    }

    private static Dialog buildIntegral(Context context, String orderCode, String price, String integral, Long prePayTime, Long systemCancelDuration, boolean isActivity, ResultListener listener) {
        View view = LayoutInflater.from(context).inflate(R.layout.lib_order_dialog_pay, null);
        tvPrice = view.findViewById(R.id.lib_order_dialog_price);
        tvWXPay = view.findViewById(R.id.lib_order_dialog_pay_wx);
        tvAliPay = view.findViewById(R.id.lib_order_dialog_pay_alipay);

        tvPrice.setText(price);

        view.findViewById(R.id.lib_order_dialog_wx_layout).setOnClickListener(v -> switchTypePay(context, true));
        view.findViewById(R.id.lib_order_dialog_alipay_layout).setOnClickListener(v -> switchTypePay(context, false));
        view.findViewById(R.id.lib_order_dialog_pay).setOnClickListener(v -> {
            if (isActivity) {
                ARouter.getInstance().build(Router.ActivityScope.orderPayResultAct)
                        .withString(CommonConstant.BundleKey.PRE_PAY_CODE, orderCode)
                        .withLong(CommonConstant.BundleKey.PRE_PAY_TIME, prePayTime)
                        .withLong(CommonConstant.BundleKey.SYSTEM_CANCEL_DURATION, systemCancelDuration)
                        .withString(CommonConstant.BundleKey.PRE_PAY_INTEGRAL, integral)
                        .withString(CommonConstant.BundleKey.PRE_PAY_TYPE, "1".equals(tvWXPay.getTag()) ? CommonConstant.Args.PAY_TYPE_WECHAT : CommonConstant.Args.PAY_TYPE_ALIPAY)
                        .withString(CommonConstant.BundleKey.PRE_PAY_MONEY, tvPrice.getText().toString())
                        .navigation();
            } else {
                EventBus.getDefault().post(new PayEvent("1".equals(tvWXPay.getTag()) ? CommonConstant.Args.PAY_TYPE_WECHAT : CommonConstant.Args.PAY_TYPE_ALIPAY, orderCode));
            }
            if (listener != null) {
                listener.onDataResult(orderCode, "1".equals(tvWXPay.getTag()) ? CommonConstant.Args.PAY_TYPE_WECHAT : CommonConstant.Args.PAY_TYPE_ALIPAY, tvPrice.getText().toString());
            }
            dismissSubmitSuccessDialog();
        });

        view.findViewById(R.id.lib_order_dialog_close).setOnClickListener(v -> dismissSubmitSuccessDialog());

        AlertDialog.Builder builder = new AlertDialog.Builder(context, R.style.lib_order_Base_AlertDialog);
        return builder
                .setView(view)
                .create();
    }

    private static void switchTypePay(Context context, Boolean isWx) {
        //TAG = 1：选中，0：未选中
        String WXPayTag = (String) tvWXPay.getTag();
        String aliPayTag = (String) tvAliPay.getTag();
        if (isWx && "1".equals(WXPayTag)) {
            return;
        } else if (!isWx && "1".equals(aliPayTag)) {
            return;
        }

        if ("1".equals(WXPayTag) && "0".equals(aliPayTag)) {
            tvWXPay.setTag("0");
            tvAliPay.setTag("1");
            Drawable normalDrawableRight = ResourcesCompat.getDrawable(context.getResources(), R.drawable.lib_order_shopping_cart_ic_selected_normal, null);
            Drawable selectDrawableRight = ResourcesCompat.getDrawable(context.getResources(), R.drawable.lib_order_ic_selected, null);
            normalDrawableRight.setBounds(0, 0, normalDrawableRight.getMinimumWidth(), normalDrawableRight.getMinimumHeight());
            selectDrawableRight.setBounds(0, 0, selectDrawableRight.getMinimumWidth(), selectDrawableRight.getMinimumHeight());
            tvWXPay.setCompoundDrawables(null, null, normalDrawableRight, null);
            tvAliPay.setCompoundDrawables(null, null, selectDrawableRight, null);
        } else {
            tvWXPay.setTag("1");
            tvAliPay.setTag("0");
            Drawable normalDrawableRight = ResourcesCompat.getDrawable(context.getResources(), R.drawable.lib_order_shopping_cart_ic_selected_normal, null);
            Drawable selectDrawableRight = ResourcesCompat.getDrawable(context.getResources(), R.drawable.lib_order_ic_selected, null);
            normalDrawableRight.setBounds(0, 0, normalDrawableRight.getMinimumWidth(), normalDrawableRight.getMinimumHeight());
            selectDrawableRight.setBounds(0, 0, selectDrawableRight.getMinimumWidth(), selectDrawableRight.getMinimumHeight());
            tvWXPay.setCompoundDrawables(null, null, selectDrawableRight, null);
            tvAliPay.setCompoundDrawables(null, null, normalDrawableRight, null);
        }
    }

    private static void dismissSubmitSuccessDialog() {
        if (dialogFragment != null) {
            dialogFragment.dismiss();
        }
    }

    public interface ResultListener {
        void onDataResult(String orderCode, String payType, String price);
    }
}

