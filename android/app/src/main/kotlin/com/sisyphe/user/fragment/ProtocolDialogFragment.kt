package com.sisyphe.user.fragment

import android.os.Bundle
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.webkit.JavascriptInterface
import androidx.fragment.app.FragmentManager
import androidx.lifecycle.lifecycleScope
import com.pocket.doraemon.screenHeight
import com.pocket.doraemon.screenWidth
import com.sisyphe.framework.view.hybrid.JsBridge
import com.sisyphe.framework.view.hybrid.SisypheWebView
import com.sisyphe.framework.widget.BaseDialogFragment
import com.sisyphe.toolkit.getProtocolDialog
import com.sisyphe.toolkit.roundPx
import com.sisyphe.toolkit.urlDecode
import com.sisyphe.toolkit.webToLink
import com.sisyphe.mobile.R
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject

/**
 * 用户协议弹窗
 */
class ProtocolDialogFragment : BaseDialogFragment() {

    private var onDialogListener: OnDialogListener? = null

    companion object {
        fun instance(): ProtocolDialogFragment {
            return ProtocolDialogFragment()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setStyle(STYLE_NO_TITLE, R.style.Theme_AppCompat_DayNight_Dialog)
        isCancelable = false
    }

    override fun getCancelable(): Boolean {
        return false
    }

    override fun getWidth(): Int {
        return screenWidth - 76f.roundPx()
    }

    override fun getHeight(): Int {
        return (screenHeight * 0.559f).toInt()
    }

    override fun getAnimationRes(): Int {
        return R.style.lib_user_dialog_scale_anim
    }

    override fun getGravity(): Int {
        return Gravity.CENTER
    }

    override fun getCanceledOnTouchOutside(): Boolean {
        return false
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.lib_user_fragment_dialog_protocol_new, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val webView = view.findViewById<SisypheWebView>(R.id.lib_user_fragment_dialog_protocol_web)
        webView.loadUrl(getProtocolDialog())
        webView.setJsInterface(object : JsBridge {
            @JavascriptInterface
            fun toLink(content: String?) {
                if (true == content?.isNotEmpty()) {
                    viewLifecycleOwner.lifecycleScope.launch {
                        withContext(Dispatchers.IO) {
                            val jsonObject = JSONObject(content.urlDecode())
                            withContext(Dispatchers.Main) {
                                webToLink(jsonObject)
                            }
                        }
                    }
                }
            }
        })
        view.findViewById<View>(R.id.lib_user_fragment_dialog_protocol_cancel_button).setOnClickListener { v: View? ->
            onDialogListener?.onCancel()
        }
        view.findViewById<View>(R.id.lib_user_fragment_dialog_protocol_sure_button).setOnClickListener {
            onDialogListener?.onSure()
            dismiss()
        }
    }

    fun show(fragmentManager: FragmentManager, onDialogListener: OnDialogListener?) {
        this.onDialogListener = onDialogListener
        fragmentManager.beginTransaction().add(this, tag).commitAllowingStateLoss()
    }

    interface OnDialogListener {
        fun onCancel()
        fun onSure()
        fun onUserAgreement()
        fun onPrivacyAgreement()
    }


}