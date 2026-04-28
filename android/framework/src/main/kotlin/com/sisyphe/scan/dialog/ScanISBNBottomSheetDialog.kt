package com.sisyphe.scan.dialog

import android.graphics.Color
import android.os.Bundle
import android.util.TypedValue
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.Window
import androidx.fragment.app.Fragment
import com.alibaba.android.arouter.facade.annotation.Autowired
import com.alibaba.android.arouter.launcher.ARouter
import com.pocket.doraemon.screenHeight
import com.pocket.doraemon.statusBarHeight
import com.poseidon.Poseidon
import com.sisyphe.framework.R
import com.sisyphe.framework.databinding.LibFrameworkDialogScanBottomSheetBinding
import com.sisyphe.framework.manager.YearJudgmentManage
import com.sisyphe.framework.widget.BaseDialogFragment
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.roundPx
import dagger.hilt.android.AndroidEntryPoint

/**
 * 扫码找书 - dialog
 */
@AndroidEntryPoint
class ScanISBNBottomSheetDialog : BaseDialogFragment() {

    private var binding: LibFrameworkDialogScanBottomSheetBinding? = null

    /**
     * 当前 Tabs 标记 默认 -1； 扫码查书 0； 扫惜福阅历 1
     */
    private var currentFragment = -1

    private var stationCode = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        dialog?.window?.requestFeature(Window.FEATURE_NO_TITLE)
        super.onCreate(savedInstanceState)
        setStyle(STYLE_NORMAL, R.style.lib_framework_Theme_Dialog_NoActionBar_Light)
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        binding = LibFrameworkDialogScanBottomSheetBinding.inflate(inflater, container, false)
        return binding?.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        currentFragment = -1

        binding?.libFrameworkDialogScanBottomSheetCloseButton?.setOnClickListener { dismiss() }

        val isbnScannerFragment = ARouter.getInstance().build(Router.FragmentScope.isbnScannerFragment).withString(
            CommonConstant.BundleKey.SHOP_AROUND_HEAVY_FROM_STATION_CODE, stationCode
        ).navigation() as Fragment
        val calendarScannerFragment =
            ARouter.getInstance().build(Router.FragmentScope.calendarScannerFragment).navigation() as Fragment

        /* 切换按钮时将容器中旧Fragment移除添加新的Fragment */
        binding?.libFrameworkDialogScanBottomSheetScanIsbn?.setOnClickListener {
            if (0 != currentFragment) {
                currentFragment = 0

                binding?.libFrameworkDialogScanBottomSheetScanIsbn?.apply {
                    setTextSize(TypedValue.COMPLEX_UNIT_DIP, 20f)
                    setTextColor(Color.parseColor("#181818"))
                }
                binding?.libFrameworkDialogScanBottomSheetScanCalendar?.apply {
                    setTextSize(TypedValue.COMPLEX_UNIT_DIP, 14f)
                    setTextColor(Color.parseColor("#7A7A7A"))
                }

                val fragmentStack = childFragmentManager.fragments
                childFragmentManager.beginTransaction().apply {
                    if (fragmentStack.isEmpty()) {
                        add(
                            R.id.lib_framework_dialog_scan_bottom_sheet_container,
                            isbnScannerFragment,
                            Router.FragmentScope.isbnScannerFragment
                        )
                    } else {
                        if (fragmentStack.any { it.tag == Router.FragmentScope.isbnScannerFragment }) {
                            fragmentStack.filter { it.tag != Router.FragmentScope.isbnScannerFragment }.forEach {
                                this.remove(it)
                            }
                        } else {
                            fragmentStack.filter { it.tag != Router.FragmentScope.isbnScannerFragment }.forEach {
                                this.remove(it)
                            }
                            this.add(
                                R.id.lib_framework_dialog_scan_bottom_sheet_container,
                                isbnScannerFragment,
                                Router.FragmentScope.isbnScannerFragment
                            )
                        }
                    }
                }.commit()
            }
        }

        binding?.libFrameworkDialogScanBottomSheetScanCalendar?.setOnClickListener {
            if (1 != currentFragment) {
                currentFragment = 1

                binding?.libFrameworkDialogScanBottomSheetScanIsbn?.apply {
                    setTextSize(TypedValue.COMPLEX_UNIT_DIP, 14f)
                    setTextColor(Color.parseColor("#7A7A7A"))
                }
                binding?.libFrameworkDialogScanBottomSheetScanCalendar?.apply {
                    setTextSize(TypedValue.COMPLEX_UNIT_DIP, 20f)
                    setTextColor(Color.parseColor("#181818"))
                }

                val fragmentStack = childFragmentManager.fragments
                childFragmentManager.beginTransaction().apply {
                    if (fragmentStack.isEmpty()) {
                        add(
                            R.id.lib_framework_dialog_scan_bottom_sheet_container,
                            calendarScannerFragment,
                            Router.FragmentScope.calendarScannerFragment
                        )
                    } else {
                        if (fragmentStack.any { it.tag == Router.FragmentScope.calendarScannerFragment }) {
                            fragmentStack.filter { it.tag != Router.FragmentScope.calendarScannerFragment }.forEach {
                                this.remove(it)
                            }
                        } else {
                            fragmentStack.filter { it.tag != Router.FragmentScope.calendarScannerFragment }.forEach {
                                this.remove(it)
                            }
                            this.add(
                                R.id.lib_framework_dialog_scan_bottom_sheet_container,
                                calendarScannerFragment,
                                Router.FragmentScope.calendarScannerFragment
                            )
                        }
                    }
                }.commit()
            }
        }

        binding?.libFrameworkDialogScanBottomSheetScanIsbn?.performClick()

        binding?.libFrameworkDialogScanBottomSheetScanCalendar?.visibility =
            if (YearJudgmentManage.isNewYear) View.GONE else View.VISIBLE
    }

    override fun getHeight(): Int {
        return statusBarHeight() + screenHeight - 103.roundPx()
    }

    override fun getCanceledOnTouchOutside(): Boolean {
        return true
    }

    override fun getGravity(): Int {
        return Gravity.BOTTOM
    }

    override fun onDestroy() {
        binding = null
        super.onDestroy()
    }

    /**
     * 仅逛店模式需要传
     */
    fun setStationCode(stationCode: String) {
        this.stationCode = stationCode
    }

}