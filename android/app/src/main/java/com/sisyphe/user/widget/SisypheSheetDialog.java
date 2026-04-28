package com.sisyphe.user.widget;

import android.app.Dialog;
import android.os.Bundle;
import android.view.View;

import androidx.annotation.NonNull;

import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.sisyphe.framework.widget.BaseDialogFragment;

/**
 * @author Kevin.He
 * @description
 * @date 2020/10/26
 */
public class SisypheSheetDialog extends BaseDialogFragment {//BottomSheetDialogFragment
    View layout;
    int theme;

    public SisypheSheetDialog(View layout, int theme) {
        this.layout = layout;
        this.theme = theme;
    }

    public View getLayout() {
        return layout;
    }

    @NonNull
    @Override
    public Dialog onCreateDialog(Bundle savedInstanceState) {
        if (getActivity() == null) {
            return super.onCreateDialog(savedInstanceState);
        }

        BottomSheetDialog dialog = new BottomSheetDialog(getActivity(), theme);
        dialog.setContentView(layout);
        return dialog;

    }
}

