package com.sisyphe.order.widget.dialog;

import android.app.AlertDialog;
import android.app.Dialog;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;

import androidx.fragment.app.FragmentManager;

import com.sisyphe.framework.widget.dialog.CommonDialogFragment;
import com.sisyphe.mobile.R;
import com.sisyphe.order.widget.interfaces.IDialogResultListener;

/**
 * 积分
 */
public class IntegralDialogFragmentHelper {

    private static final String TAG_HEAD = OrderDialogFragmentHelper.class.getSimpleName();
    private static final String SUBMIT_SUCCESS_DIALOG = TAG_HEAD + "SUBMIT_SUCCESS_DIALOG";

    private static CommonDialogFragment dialogFragment;

    public static void showSelectIntegral(FragmentManager fragmentManager, IDialogResultListener iDialogResultListener) {
        dialogFragment = CommonDialogFragment.newInstance(context -> buildIntegral(context, iDialogResultListener), true, () -> {

        });
        dialogFragment.show(fragmentManager, SUBMIT_SUCCESS_DIALOG);
    }

    private static Dialog buildIntegral(Context context, IDialogResultListener iDialogResultListener) {
        View view = LayoutInflater.from(context).inflate(R.layout.lib_order_dialog_integral, null);

        view.findViewById(R.id.rl_x).setOnClickListener(v -> dimissSubmitSuccessDialog());
        view.findViewById(R.id.tv_register).setOnClickListener(v -> dimissSubmitSuccessDialog());


        AlertDialog.Builder builder = new AlertDialog.Builder(context, R.style.lib_order_Base_AlertDialog);
        return builder
                .setView(view)
                .create();
    }

    private static void dimissSubmitSuccessDialog() {
        if (dialogFragment != null) {
            dialogFragment.dismiss();
        }
    }
}

