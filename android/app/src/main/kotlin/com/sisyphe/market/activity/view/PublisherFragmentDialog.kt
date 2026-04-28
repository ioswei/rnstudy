package com.sisyphe.market.activity.view

import android.annotation.SuppressLint
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.Window
import android.view.WindowManager
import android.webkit.JavascriptInterface
import androidx.coordinatorlayout.widget.CoordinatorLayout
import androidx.fragment.app.DialogFragment
import androidx.lifecycle.lifecycleScope
import com.alibaba.android.arouter.launcher.ARouter
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetBehavior.BottomSheetCallback
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.sisyphe.framework.view.hybrid.JsBridge
import com.sisyphe.gaea.entity.PressEntity
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibMarketDialogPublisherInfoBottomSheetBinding

import com.sisyphe.framework.networkAvailable
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.urlDecode
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject


/**
 * 出版社 Dialog
 */
class PublisherFragmentDialog(private val publisherUrl: String, private val spuCode: String = "", private val pressEntity: PressEntity?) : BottomSheetDialogFragment() {

    private var mBottomSheetBehavior: BottomSheetBehavior<View>? = null

    private var binding: LibMarketDialogPublisherInfoBottomSheetBinding? = null

    private val mBottomSheetBehaviorCallback: BottomSheetCallback = object : BottomSheetCallback() {
        override fun onStateChanged(bottomSheet: View, newState: Int) {
            if (newState == BottomSheetBehavior.STATE_DRAGGING) {
                if (binding?.libMarketDialogPublisherInfoBottomSheetWebView?.scrollY != 0) {
                    mBottomSheetBehavior?.state = BottomSheetBehavior.STATE_EXPANDED
                }
            }
        }

        override fun onSlide(bottomSheet: View, slideOffset: Float) {
            if (slideOffset == -1f) {
                dialog?.dismiss()
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        //设置背景透明，才能显示出layout中诸如圆角的布局，否则会有白色底（框）
        setStyle(DialogFragment.STYLE_NORMAL, com.sisyphe.framework.R.style.lib_framework_theme_dialog)
        dialog?.window?.requestFeature(Window.FEATURE_NO_TITLE)
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        binding = LibMarketDialogPublisherInfoBottomSheetBinding.inflate(layoutInflater, container, false)
        return binding?.root
    }

    override fun onStart() {
        super.onStart()
        val bottomSheet: View? = dialog?.findViewById(R.id.design_bottom_sheet)
        bottomSheet?.post {
            val parent = view?.parent as View
            val params = parent.layoutParams as CoordinatorLayout.LayoutParams
            mBottomSheetBehavior = params.behavior as BottomSheetBehavior<View>?
            mBottomSheetBehavior?.setBottomSheetCallback(mBottomSheetBehaviorCallback)
        }
    }

    @SuppressLint("ClickableViewAccessibility")
    override fun onActivityCreated(savedInstanceState: Bundle?) {
        super.onActivityCreated(savedInstanceState)
        dialog?.setCanceledOnTouchOutside(true)
        dialog?.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        dialog?.window?.setLayout(WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.MATCH_PARENT)
        dialog?.window?.setWindowAnimations(com.sisyphe.framework.R.style.lib_framework_theme_dialog_up_animation)

        binding?.libMarketDialogPublisherInfoBottomSheetRootView?.setOnClickListener { dismiss() }

        if (!context.networkAvailable()) {
            binding?.layoutNetFailed?.root?.visibility = View.VISIBLE
        }

        binding?.libMarketDialogPublisherInfoBottomSheetWebView?.apply {
            loadUrl(publisherUrl.urlDecode())
            setJsInterface(JsIntegration())
        }
    }

    inner class JsIntegration : JsBridge {

        @JavascriptInterface
        fun authorDetails(content: String?) {
            sendMessage(0, content)
        }

        @JavascriptInterface
        fun pressGoodsList(content: String?) {
            sendMessage(1, content)
        }

        private fun sendMessage(want: Int, content: String?) {
            lifecycleScope.launch(Dispatchers.IO) {
                when (want) {
                    0 -> {
                        val jsonObject = JSONObject(content.urlDecode())
                        val authorCode = jsonObject.optString("authorCode")
                        withContext(Dispatchers.Main) {
                            ARouter.getInstance()
                                .build(Router.ActivityScope.authorDetail)
                                .withString(CommonConstant.BundleKey.AUTHOR_CODE, authorCode)
                                .navigation()
                            dismiss()
                        }
                    }

                    1 -> {
                        val jsonObject = JSONObject(content.urlDecode())
                        val pressName = jsonObject.optString("pressName")
                        withContext(Dispatchers.Main) {
                            if (pressName.isNotEmpty()) {
                                // 跳转出版社列表
                                ARouter.getInstance().build(Router.ActivityScope.pressProductActivity)
                                    .withString(CommonConstant.BundleKey.SEARCH_PRESS_NAME, pressName)
                                    .withString(CommonConstant.BundleKey.SEARCH_PRESS_SEARCH_NAME, pressName)
                                    .withString(CommonConstant.BundleKey.SEARCH_PRESS_SEARCH_TYPE, "出版社")
                                    .navigation()
                                dismiss()
                            }
                        }
                    }
                }
            }
        }
    }

    override fun onDestroy() {
        binding = null
        super.onDestroy()
    }

}