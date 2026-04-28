package com.sisyphe.read.activities.dialog

import android.os.Bundle
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.res.painterResource
import androidx.fragment.app.FragmentManager
import com.sisyphe.framework.widget.BaseDialogFragment
import com.sisyphe.mobile.R
import kotlinx.coroutines.delay

/**
 * 签到成功弹窗
 */
class LitUpDialog : BaseDialogFragment() {

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        return ComposeView(requireContext()).apply {
            setContent {
                var isShow by remember { mutableStateOf(true) }

                if (isShow) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .fillMaxSize()
                    ) {
                        Image(
                            painter = painterResource(R.mipmap.ic_lit_up_dialog),
                            contentDescription = null,
                        )
                    }
                }

                LaunchedEffect(Unit) {
                    delay(2000)
                    isShow = false
                }

                LaunchedEffect(isShow) {
                    if (!isShow) {
                        dismiss()
                    }
                }
            }
        }
    }

    override fun getGravity(): Int {
        return Gravity.CENTER
    }

    override fun getCancelable(): Boolean {
        return false
    }

    override fun getCanceledOnTouchOutside(): Boolean {
        return false
    }

    override fun getAnimationRes(): Int {
        return R.style.dialog_lit_up_animation
    }

    fun open(fm: FragmentManager) {
        show(fm, LitUpDialog::class.simpleName)
    }
}