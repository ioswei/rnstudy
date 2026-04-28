package com.sisyphe.user.widget;

import android.app.AlertDialog;
import android.app.Dialog;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.fragment.app.FragmentManager;

import com.sisyphe.mobile.R;


public class DialogFragmentPhoto {
    public static final String TYPE_PHOTO = "1";
    public static final String TYPE_ALBUM = "2";
    public static final String TYPE_ONLINE = "3";
    private static final String SUBMIT_TAG = DialogFragmentPhoto.class.getSimpleName() + "SUBMIT_SUCCESS_DIALOG";
    private static DialogFragmentHelper dialogFragment;

    /**
     * 选择头像
     */
    public static void showSelectPhotoDialog(
            FragmentManager manager,
            String firstItem,
            String secondItem,
            final IDialogPhotoResultListener iDialogCancelListener,
            final boolean cancelable, final boolean isSecondItemVisible
    ) {
        dialogFragment = DialogFragmentHelper.newInstance(
                context -> buildSelectPicture(context, firstItem, secondItem, iDialogCancelListener, isSecondItemVisible),
                cancelable,
                () -> {
                });
        dialogFragment.show(manager, SUBMIT_TAG);
    }

    /**
     * 选择头像
     */
    public static Dialog buildSelectPicture(Context context, String firstItem, String secondItem, final IDialogPhotoResultListener iDialogResultListener, boolean isSecondItemVisible) {
        return buildSelectPicture(context, firstItem, secondItem, "", iDialogResultListener, isSecondItemVisible);
    }

    /**
     * 选择头像
     */
    public static Dialog buildSelectPicture(Context context, String firstItem, String secondItem, String thirdItem, final IDialogPhotoResultListener iDialogResultListener, boolean isSecondItemVisible) {
        View view = LayoutInflater.from(context).inflate(R.layout.lib_user_dialog_select_pic_method, null);
        RelativeLayout rl_picture = view.findViewById(R.id.rl_picture);
        RelativeLayout rl_album = view.findViewById(R.id.rl_album);
        RelativeLayout rl_online = view.findViewById(R.id.rl_online);
        RelativeLayout rl_cancel = view.findViewById(R.id.rl_cancel);
        TextView tvItemFirst = view.findViewById(R.id.tv_item_first);
        TextView tvItemSecond = view.findViewById(R.id.tv_item_second);
        if (isSecondItemVisible) {
            rl_album.setVisibility(View.VISIBLE);
        } else {
            rl_album.setVisibility(View.GONE);
        }
        if (thirdItem == null || thirdItem.isEmpty()) {
            rl_online.setVisibility(View.GONE);
        } else {
            rl_online.setVisibility(View.VISIBLE);
        }

        tvItemFirst.setText(firstItem);
        tvItemSecond.setText(secondItem);
        AlertDialog.Builder builder = new AlertDialog.Builder(context, R.style.lib_user_normal_dialog);

        rl_picture.setOnClickListener(v -> {
            if (iDialogResultListener != null) {
                if (dialogFragment != null) {
                    dialogFragment.dismiss();
                }
                iDialogResultListener.onDataResult(TYPE_PHOTO);
            }
        });

        rl_album.setOnClickListener(v -> {
            if (iDialogResultListener != null) {
                if (dialogFragment != null) {
                    dialogFragment.dismiss();
                }
                iDialogResultListener.onDataResult(TYPE_ALBUM);
            }
        });

        rl_online.setOnClickListener(v -> {
            if (iDialogResultListener != null) {
                if (dialogFragment != null) {
                    dialogFragment.dismiss();
                }
                iDialogResultListener.onDataResult(TYPE_ONLINE);
            }
        });

        rl_cancel.setOnClickListener(v -> {
            if (dialogFragment != null) {
                dialogFragment.dismiss();
            }
        });

        return builder
                .setView(view)
                .create();
    }

}

















