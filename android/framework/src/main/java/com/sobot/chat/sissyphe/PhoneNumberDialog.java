package com.sobot.chat.sissyphe;

import android.app.Dialog;
import android.content.Context;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.TextView;

import androidx.annotation.NonNull;

import com.sisyphe.framework.R;
import com.sobot.chat.utils.CommonUtils;

/**
 * Created by chm
 * on 2020/11/11
 */
public class PhoneNumberDialog extends Dialog implements View.OnClickListener {

    private TextView cancelBtn, sureBtn, phoneNumTv;
    private final String phoneNum = "023-63256028";

    public PhoneNumberDialog(@NonNull Context context) {
        super(context, R.style.custom_dialog);
        Window window = getWindow();
        if (window != null) {
            WindowManager.LayoutParams layoutParams = window.getAttributes();
            layoutParams.gravity = Gravity.CENTER;
//            setParams(context, layoutParams);
            window.setAttributes(layoutParams);
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.lib_sobotsdk_phone_number_dialog_layout);
        initView();
        initListener();
    }

    private void initView() {
        phoneNumTv = findViewById(R.id.phone_number_tv);
        cancelBtn = findViewById(R.id.phone_dialog_cancel_btn);
        sureBtn = findViewById(R.id.phone_dialog_sure_btn);

        phoneNumTv.setText(phoneNum);
    }

    private void initListener() {
        cancelBtn.setOnClickListener(this);
        sureBtn.setOnClickListener(this);
    }

    @Override
    public void onClick(View view) {
        int id = view.getId();
        if (id == R.id.phone_dialog_cancel_btn) {
            this.dismiss();
        } else if (id == R.id.phone_dialog_sure_btn) {
            CommonUtils.callUp(phoneNum, getContext());
            this.dismiss();
        }
    }
}
