package com.sisyphe.framework.view

import android.os.Bundle
import android.util.DisplayMetrics
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.Window
import android.view.WindowManager
import androidx.fragment.app.DialogFragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.pocket.doraemon.statusBarHeight
import com.sisyphe.framework.R
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.databinding.LibFrameworkDialogCategoryScreenBinding

import com.sisyphe.framework.networkAvailable
import com.sisyphe.toolkit.toast

class CategoryScreenXDialog(var mCategoryScreenAdapter: RecyclerView.Adapter<RecyclerView.ViewHolder>?) : DialogFragment() {

    private var binding: LibFrameworkDialogCategoryScreenBinding? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setStyle(STYLE_NORMAL, R.style.lib_framework_theme_dialog_right_left_light)
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        binding = LibFrameworkDialogCategoryScreenBinding.inflate(inflater, container, false)
        return binding?.root
    }

    override fun onActivityCreated(savedInstanceState: Bundle?) {
        super.onActivityCreated(savedInstanceState)
        val dm = DisplayMetrics()
        activity?.windowManager?.defaultDisplay?.getMetrics(dm)
        dialog?.window?.setLayout(dm.widthPixels, dm.heightPixels + statusBarHeight())
        dialog?.window?.setGravity(Gravity.CENTER)
        dialog?.setCanceledOnTouchOutside(true)

        specialAdaptHuaWeiStatusBar(dialog?.window)
        binding?.libFrameworkDialogCategoryScreenRecyclerView?.setPadding(
            binding?.libFrameworkDialogCategoryScreenRecyclerView?.paddingLeft ?: 0,
            statusBarHeight() + (binding?.libFrameworkDialogCategoryScreenRecyclerView?.paddingTop ?: 0),
            binding?.libFrameworkDialogCategoryScreenRecyclerView?.paddingRight ?: 0,
            binding?.libFrameworkDialogCategoryScreenRecyclerView?.paddingBottom ?: 0
        )

        initView()
    }

    //华为、Vivo等手机覆盖状态栏适配方案
    private fun specialAdaptHuaWeiStatusBar(window: Window?) {
        window?.decorView?.systemUiVisibility = View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN or View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR
        window?.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS)
        //设置页面全屏显示
        val lp = window?.attributes
        lp?.layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
        //设置页面延伸到刘海区显示
        window?.attributes = lp
    }

    override fun onResume() {
        super.onResume()
        mCategoryScreenAdapter?.notifyDataSetChanged()
        onFailed()
    }

    private fun initView() {
        binding?.libFrameworkDialogCategoryScreenRecyclerView?.apply {
            layoutManager = LinearLayoutManager(context, RecyclerView.VERTICAL, false)
            adapter = mCategoryScreenAdapter
        }
        binding?.libFrameworkDialogCategoryScreenShadow?.setRepeatClickListener {
            dismiss()
        }
    }

    private fun onFailed() {
        if (requireActivity().networkAvailable()) {
            if (mCategoryScreenAdapter?.itemCount == 0) {
                binding?.libFrameworkDialogCategoryScreenFailed?.setFailedType(FailedView.V2_NO_DATA)
            } else {
                binding?.libFrameworkDialogCategoryScreenFailed?.setFailedType(FailedView.FAILED_NORMAL)
            }
        } else {
            if (mCategoryScreenAdapter?.itemCount == 0) {
                binding?.libFrameworkDialogCategoryScreenFailed?.setFailedType(FailedView.V2_NET_FAIL)
            }
            context?.toast("网络不可用，请稍后再试")
        }
    }
}