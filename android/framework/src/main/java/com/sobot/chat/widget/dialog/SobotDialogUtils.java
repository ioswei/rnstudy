package com.sobot.chat.widget.dialog;

import android.app.Activity;
import android.content.Context;

import com.sobot.chat.utils.ResourceUtils;

/**
 * Created by jinxl on 2017/4/10.
 */

public class SobotDialogUtils {

    public static SobotLoadingDialog progressDialog;

    public static void startProgressDialog(Context context) {
        if (context == null) {
            return;
        }
        if (progressDialog == null) {
            progressDialog = new SobotLoadingDialog(context, ResourceUtils.getResString(context, "sobot_loading"));
        } else {
            progressDialog.setmMessage(ResourceUtils.getResString(context, "sobot_loading"));
        }

        try {
            progressDialog.show();
        } catch (Exception e) {
        }
    }

    public static void startProgressDialog(Context context, String str) {
        if (context == null) {
            return;
        }
        if (progressDialog == null) {
            progressDialog = new SobotLoadingDialog(context, str);
        } else {
            progressDialog.setmMessage(str);
        }
        try {
            progressDialog.show();
        } catch (Exception e) {
        }
    }

    public static void stopProgressDialog(Context context) {
        if (progressDialog != null && context != null && progressDialog.isShowing()) {
            Activity act = (Activity) context;
            try {
                if (!act.isFinishing()) {
                    progressDialog.dismiss();
                }
            } catch (Exception e) {
            }
        }
        progressDialog = null;
    }
}
