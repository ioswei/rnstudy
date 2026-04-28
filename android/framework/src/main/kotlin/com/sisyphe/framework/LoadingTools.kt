@file:JvmName("LoadingTools")
@file:JvmMultifileClass

package com.sisyphe.framework

import android.content.Context
import android.util.Log
import androidx.fragment.app.FragmentManager

var mBaseProgressDialog: LoadingProgressSecondDialog? = null
var mThirdProgressDialog: LoadingProgressThirdDialog? = null
var mFourthProgressDialog: LoadingProgressFourthDialog? = null

private fun showLoad(context: Context) {
    try {
        if (mBaseProgressDialog == null) {
            mBaseProgressDialog = LoadingProgressSecondDialog.show(context, "2", false, null)
        } else if (mBaseProgressDialog?.isShowing == false) {
            mBaseProgressDialog?.cancel()
            mBaseProgressDialog?.show()
        }
    } catch (e: Exception) {
        e.printStackTrace()
    }
}

private fun showLoadTwo(context: Context, content: String = "") {
    try {
        if (mThirdProgressDialog == null) {
            mThirdProgressDialog = LoadingProgressThirdDialog.show(context, content, false, null)
        } else if (mThirdProgressDialog?.isShowing == false) {
            mThirdProgressDialog?.cancel()
            mThirdProgressDialog?.show()
        }
    } catch (e: Exception) {
        e.printStackTrace()
    }
}

private fun showLoadFour(fragmentManager: FragmentManager) {
    try {
        if (mFourthProgressDialog == null) {
            mFourthProgressDialog = LoadingProgressFourthDialog()
            mFourthProgressDialog?.show(fragmentManager)
        } else if (mFourthProgressDialog?.isVisible != true) {
            mFourthProgressDialog?.show(fragmentManager)
        }
    } catch (e: Exception) {
        e.printStackTrace()
    }
}

private fun dismissLoad() {
    try {
        if (mBaseProgressDialog?.isShowing == true) {
            mBaseProgressDialog?.dismiss()
            mBaseProgressDialog = null
        }
        if (mThirdProgressDialog?.isShowing == true) {
            mThirdProgressDialog?.dismiss()
            mThirdProgressDialog = null
        }

        if (mFourthProgressDialog?.dialog != null) {
            mFourthProgressDialog?.dismiss()
            mFourthProgressDialog = null
        }
    } catch (e: java.lang.Exception) {
        e.printStackTrace()
    }
}

fun Context.showLoading() {
    showLoad(this)
}

fun FragmentManager.showLoading() {
    showLoadFour(this)
}

fun FragmentManager.dismissLoading() {
    dismissLoad()
}

fun Context.showLoadingTwo(content: String) {
    showLoadTwo(this, content)
}

fun Context.dismissLoading() {
    dismissLoad()
}