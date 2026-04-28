package com.sisyphe.framework.view

import android.os.Build
import android.os.Bundle
import android.util.DisplayMetrics
import android.view.*
import androidx.fragment.app.DialogFragment
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.pocket.doraemon.statusBarHeight
import com.sisyphe.framework.R
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.databinding.LibFrameworkActivityProductCategoryScreenBinding
import com.sisyphe.framework.view.adapter.CategoryScreenAdapter

class CategoryScreenDialog<T>(var categoryTitle: String, var mCategoryScreenAdapter: CategoryScreenAdapter<T>?) : DialogFragment() {

    private var binding: LibFrameworkActivityProductCategoryScreenBinding? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setStyle(STYLE_NORMAL, R.style.lib_framework_theme_dialog_right_left_light)
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        binding = LibFrameworkActivityProductCategoryScreenBinding.inflate(inflater, container, false)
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
        binding?.libFrameworkActivityProductCategoryScreenTitle?.setPadding(
            binding?.libFrameworkActivityProductCategoryScreenTitle?.paddingLeft ?: 0,
            statusBarHeight() + (binding?.libFrameworkActivityProductCategoryScreenTitle?.paddingTop ?: 0),
            binding?.libFrameworkActivityProductCategoryScreenTitle?.paddingRight ?: 0,
            binding?.libFrameworkActivityProductCategoryScreenTitle?.paddingBottom ?: 0
        )

        initView()
    }

    //华为、Vivo等手机覆盖状态栏适配方案
    private fun specialAdaptHuaWeiStatusBar(window: Window?) {
        window?.decorView?.systemUiVisibility = View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN or View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR
        window?.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS)
        //设置页面全屏显示
        val lp = window?.attributes
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            lp?.layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
            //设置页面延伸到刘海区显示
            window?.attributes = lp
        }
    }

    override fun onResume() {
        super.onResume()
        mCategoryScreenAdapter?.notifyDataSetChanged()
    }

    private fun initView() {
        binding?.libFrameworkActivityProductCategoryScreenRecyclerView?.apply {
            layoutManager = GridLayoutManager(context, 3, RecyclerView.VERTICAL, false)
            adapter = mCategoryScreenAdapter
        }
        binding?.libFrameworkActivityProductCategoryScreenTitle?.apply {
            text = categoryTitle
        }
        binding?.libFrameworkActivityProductCategoryScreenShadow?.setRepeatClickListener {
            dismiss()
        }
    }
}