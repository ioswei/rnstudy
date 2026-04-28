package com.sisyphe.user.fragment

import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.webkit.JavascriptInterface
import androidx.fragment.app.DialogFragment
import androidx.fragment.app.FragmentManager
import androidx.lifecycle.lifecycleScope
import com.pocket.doraemon.screenHeight
import com.pocket.doraemon.screenWidth
import com.sisyphe.framework.view.hybrid.JsBridge
import com.sisyphe.framework.view.hybrid.SisypheWebView
import com.sisyphe.toolkit.getValueCard
import com.sisyphe.toolkit.roundPx
import com.sisyphe.toolkit.urlDecode
import com.sisyphe.toolkit.webToLink
import com.sisyphe.mobile.R
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject

class ValueCardFirstDialogFragment : DialogFragment() {
    private var onDialogListener: OnDialogListener? = null

    companion object {
        fun instance(): ValueCardFirstDialogFragment {
            return ValueCardFirstDialogFragment()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setStyle(STYLE_NO_TITLE, R.style.Theme_AppCompat_Dialog)
        isCancelable = false
    }

    override fun onStart() {
        val dialog = dialog
        if (null != dialog) {
            val window = dialog.window
            if (null != window) {
                window.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
                val layoutParams = window.attributes
                layoutParams.width = screenWidth - 76f.roundPx()
                layoutParams.height = (screenHeight * 0.559f).toInt()
                layoutParams.gravity = Gravity.CENTER
                window.setWindowAnimations(R.style.lib_user_dialog_scale_anim)
                window.attributes = layoutParams
            }
        }
        super.onStart()
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.lib_user_fragment_dialog_value_card_first, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val webView: SisypheWebView = view.findViewById(R.id.lib_user_fragment_dialog_value_card_web)
        webView.loadUrl(getValueCard())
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
        view.findViewById<View>(R.id.lib_user_fragment_dialog_value_card_cancel_button).setOnClickListener { v: View? ->
            onDialogListener?.onCancel()
            dismiss()
        }
        view.findViewById<View>(R.id.lib_user_fragment_dialog_value_card_sure_button).setOnClickListener { v: View? ->
            onDialogListener?.onSure()
            dismiss()
        }
    }

    fun show(fragmentManager: FragmentManager, onDialogListener: OnDialogListener?) {
        this.onDialogListener = onDialogListener
        fragmentManager.beginTransaction().add(this, tag).commitAllowingStateLoss()
    }

    interface OnDialogListener {
        fun onSure()
        fun onCancel()
    }

}