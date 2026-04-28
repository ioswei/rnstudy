package com.sisyphe.user.widget;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.fragment.app.FragmentManager;

import com.sisyphe.mobile.R;


public class DialogFragmentSex {
    private static final String SUBMIT_TAG = DialogFragmentSex.class.getSimpleName() + "SUBMIT_SUCCESS_DIALOG";
    //    private static DialogFragmentHelper dialogFragment;
    private static SisypheSheetDialog dialogFragment;

    /**
     * 选择性别
     */
    public static void showSelectSexDialog(Context context, FragmentManager manager, final IDialogSexResultListener iDialogCancelListener, String sex) {
        dialogFragment = buildSelectSex(context, iDialogCancelListener, sex);
        dialogFragment.show(manager, SUBMIT_TAG);
    }

    /**
     * 选择性别
     */
    public static SisypheSheetDialog buildSelectSex(Context context, final IDialogSexResultListener iDialogResultListener, String sex) {
        View view = LayoutInflater.from(context).inflate(R.layout.lib_user_dialog_select_sex, null);
        RelativeLayout imgX = view.findViewById(R.id.rl_x);
        RelativeLayout rl_boy = view.findViewById(R.id.rl_boy);
        TextView tv_boy = view.findViewById(R.id.tv_boy);
        ImageView imgBoy = view.findViewById(R.id.img_boy);
        RelativeLayout rl_girl = view.findViewById(R.id.rl_girl);
        TextView tv_girl = view.findViewById(R.id.tv_girl);
        ImageView img_girl = view.findViewById(R.id.img_girl);

        if ("0".equals(sex)) {
            tv_boy.setTextColor(Color.parseColor("#E91331"));
            imgBoy.setVisibility(View.VISIBLE);
            tv_girl.setTextColor(Color.parseColor("#A6000000"));
            img_girl.setVisibility(View.GONE);
        } else if ("1".equals(sex)) {
            tv_boy.setTextColor(Color.parseColor("#A6000000"));
            imgBoy.setVisibility(View.GONE);
            tv_girl.setTextColor(Color.parseColor("#E91331"));
            img_girl.setVisibility(View.VISIBLE);
        } else {
            tv_boy.setTextColor(Color.parseColor("#A6000000"));
            imgBoy.setVisibility(View.GONE);
            tv_girl.setTextColor(Color.parseColor("#A6000000"));
            img_girl.setVisibility(View.GONE);
        }

        //AlertDialog.Builder builder = new AlertDialog.Builder(context, R.style.lib_user_normal_dialog);
        imgX.setOnClickListener(v -> {
            if (dialogFragment != null) {
                dialogFragment.dismiss();
            }
        });

        rl_boy.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                tv_boy.setTextColor(Color.parseColor("#E91331"));
                imgBoy.setVisibility(View.VISIBLE);
                tv_girl.setTextColor(Color.parseColor("#A6000000"));
                img_girl.setVisibility(View.GONE);
                if (iDialogResultListener != null) {
                    if (dialogFragment != null) {
                        dialogFragment.dismiss();
                    }
                    iDialogResultListener.onDataResult("0");
                }
            }
        });

        rl_girl.setOnClickListener(v -> {
            tv_boy.setTextColor(Color.parseColor("#A6000000"));
            imgBoy.setVisibility(View.GONE);
            tv_girl.setTextColor(Color.parseColor("#E91331"));
            img_girl.setVisibility(View.VISIBLE);
            if (iDialogResultListener != null) {
                if (dialogFragment != null) {
                    dialogFragment.dismiss();
                }
                iDialogResultListener.onDataResult("1");
            }
        });

        SisypheSheetDialog mSisypheSheetDialog = new SisypheSheetDialog(view, R.style.lib_framework_custom_dialog_new);
        return mSisypheSheetDialog;
    }

}

















