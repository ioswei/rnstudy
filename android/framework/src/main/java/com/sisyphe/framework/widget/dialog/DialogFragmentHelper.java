package com.sisyphe.framework.widget.dialog;

import android.app.AlertDialog;
import android.app.Dialog;
import android.content.Context;
import android.graphics.Color;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.fragment.app.FragmentManager;

import com.sisyphe.framework.R;
import com.sisyphe.toolkit.CodeUtils;


/**
 * Deprecated use {@link com.sisyphe.framework.view.SisypheFragmentDialog} instead
 */
@Deprecated
public class DialogFragmentHelper {

    private static final String TAG_HEAD = DialogFragmentHelper.class.getSimpleName();
    private static final String SUBMIT_SUCCESS_DIALOG = TAG_HEAD + "SUBMIT_SUCCESS_DIALOG";
    private static CommonDialogFragment dialogFragment;

    /**
     * 优惠券说明
     */
    @Deprecated
    public static void showCouponInfo(FragmentManager manager, String couponCode, String use_info, final boolean cancelable) {
        dialogFragment = CommonDialogFragment.newInstance(context -> buildCouponInfo(context, couponCode, use_info), cancelable, () -> dialogFragment.dismiss());
        dialogFragment.show(manager, SUBMIT_SUCCESS_DIALOG);
    }

    /**
     * 优惠券说明
     */
    private static Dialog buildCouponInfo(Context context, String couponCode, String couponDesc) {
        View view = LayoutInflater.from(context).inflate(R.layout.lib_framework_dailog_coupon_code, null);
        RelativeLayout closeBtn = view.findViewById(R.id.lib_user_coupon_title_bar_close);
        TextView couponDescTv = view.findViewById(R.id.lib_user_coupon_desc);
        ImageView barCode = view.findViewById(R.id.lib_user_coupon_bar_code);
        LinearLayout couponCodeNumberLayout = view.findViewById(R.id.lib_user_coupon_code_number);
        TextView couponCommit = view.findViewById(R.id.lib_user_coupon_commit);
        couponDescTv.setText(couponDesc);
        couponCommit.setText("我知道了");
        couponCommit.setBackgroundResource(R.drawable.lib_framework_shape_green_normal_button_bg);
        barCode.setImageBitmap(CodeUtils.createBarcode(couponCode));
        closeBtn.setOnClickListener(v -> dismissSubmitSuccessDialog());

        couponCommit.setOnClickListener(v -> dismissSubmitSuccessDialog());
        if (couponCode != null) {
            couponCodeNumberLayout.removeAllViews();
            for (int j = 0; j < couponCode.length(); j++) {
                String num = couponCode.substring(j, j + 1);
                TextView couponCodeTextView = new TextView(context);
                couponCodeTextView.setTextColor(Color.parseColor("#FF333333"));
                couponCodeTextView.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 14.0f);
                couponCodeTextView.setGravity(Gravity.CENTER);
                couponCodeTextView.setText(String.format("%s", num));

                LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
                couponCodeNumberLayout.addView(couponCodeTextView, params);
            }
        }

        AlertDialog.Builder builder = new AlertDialog.Builder(context, R.style.lib_framework_Base_AlertDialog);
        return builder
                .setView(view)
                .create();
    }

    private static void dismissSubmitSuccessDialog() {
        if (dialogFragment != null) {
            dialogFragment.dismiss();
        }
    }
}