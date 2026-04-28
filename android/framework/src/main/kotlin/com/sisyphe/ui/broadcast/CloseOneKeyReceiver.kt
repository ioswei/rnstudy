package com.sisyphe.ui.broadcast

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.geetest.onelogin.OneLoginHelper

class CloseOneKeyReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context?, intent: Intent?) {
        if ("com.sisyphe.ui.Intent_ACTION_CLOSE_ONE_KEY" == intent?.action) {
            OneLoginHelper.with().dismissAuthActivity()
        }
    }

}