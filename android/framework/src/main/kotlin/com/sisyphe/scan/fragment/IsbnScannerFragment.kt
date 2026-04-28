package com.sisyphe.scan.fragment

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.Animation
import android.view.animation.TranslateAnimation
import android.view.inputmethod.InputMethodManager
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.app.ActivityCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.alibaba.android.arouter.facade.annotation.Autowired
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.gaea.viewModel.SearchViewModel
import com.pocket.doraemon.screenWidth
import com.sisyphe.framework.jumpGoodsDetails
import com.sisyphe.framework.jumpShopAroundGoodsDetails
import com.sisyphe.gaea.pojo.request.SearchISBNRequest
import com.sisyphe.gaea.pojo.request.SearchScanGoodRequest
import com.sisyphe.scan.enumcomm.ScanType
import com.sisyphe.scan.event.InputISBNClearEvent
import com.sisyphe.scan.view.InputISBNView
import com.sisyphe.scan.view.IsbnProductIndexView
import com.sisyphe.scan.view.ScanQRView
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import org.greenrobot.eventbus.EventBus
import org.greenrobot.eventbus.Subscribe
import org.greenrobot.eventbus.ThreadMode

@Route(path = Router.FragmentScope.isbnScannerFragment, name = "isbn扫描器")
class IsbnScannerFragment : Fragment() {

    private var scanQRView: ScanQRView? = null

    private var inputQRView: InputISBNView? = null

    private var resultView: IsbnProductIndexView? = null

    @Autowired(name = CommonConstant.BundleKey.SHOP_AROUND_HEAVY_FROM_STATION_CODE)
    @JvmField
    var stationCode = ""

    /**
     * 当前弹窗显示布局
     */
    private var scanType = ScanType.SWITCH_SCAN

    private val searchResultViewModel: SearchViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        EventBus.getDefault().register(this)
        scanType = ScanType.SWITCH_SCAN
        ARouter.getInstance().inject(this)
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return ConstraintLayout(requireContext())
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        if (view is ConstraintLayout) {
            //切换添加容器View内容
            initView(view)
            scanQRView?.setClickListener()

            //请求相关权限（相机权限）
            scanQRView?.requestPermission()

        }
    }

    private fun initView(parent: ConstraintLayout) {
        scanQRView = ScanQRView(
            context = requireContext(),
            fragment = this,
            block = { type, result ->
                when (type) {
                    ScanType.SCAN -> {
                        requestSearchISBN(result)
                    }

                    ScanType.SWITCH_INPUT -> {
                        switchView(type)
                    }

                    else -> {}
                }
            },
            searchGoodBlock = { skuCode, stateCode, _, stationName ->
                getGoodsInfo(skuCode, stateCode, stationName)
            }
        )
        inputQRView = InputISBNView(
            context = requireContext(),
            fragment = this,
            block = { type, result ->
                when (type) {
                    ScanType.SWITCH_SCAN -> switchView(type)

                    ScanType.SEARCH -> requestSearchISBN(result)

                    else -> {}
                }
            })


        resultView = IsbnProductIndexView(requireContext()) { type, _ ->
            switchView(type)
        }

        parent.addView(
            scanQRView,
            ConstraintLayout.LayoutParams(ConstraintLayout.LayoutParams.MATCH_PARENT, ConstraintLayout.LayoutParams.WRAP_CONTENT)
        )
        parent.addView(
            inputQRView,
            ConstraintLayout.LayoutParams(ConstraintLayout.LayoutParams.MATCH_PARENT, ConstraintLayout.LayoutParams.WRAP_CONTENT)
        )
        parent.addView(
            resultView,
            ConstraintLayout.LayoutParams(ConstraintLayout.LayoutParams.MATCH_PARENT, 0).apply {
                topToTop = ConstraintLayout.LayoutParams.PARENT_ID
                leftToLeft = ConstraintLayout.LayoutParams.PARENT_ID
                bottomToBottom = ConstraintLayout.LayoutParams.PARENT_ID
                rightToRight = ConstraintLayout.LayoutParams.PARENT_ID
            }
        )
        inputQRView?.visibility = View.GONE
        resultView?.visibility = View.GONE
    }

    override fun onResume() {
        super.onResume()
        //权限满足直接初始化QR扫描器
        if (scanQRView?.isRequestPermission == true
            && PackageManager.PERMISSION_GRANTED == context?.let {
                ActivityCompat.checkSelfPermission(
                    it,
                    Manifest.permission.CAMERA
                )
            }
        ) {
            scanQRView?.initQRConfig()
        }
    }

    override fun onDestroy() {
        if (EventBus.getDefault().isRegistered(this)) {
            EventBus.getDefault().unregister(this)
        }
        //释放相机
        scanQRView?.mCameraScan?.release()
        super.onDestroy()
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    fun onEvent(event: Any?) {
        when (event) {
            is InputISBNClearEvent -> inputQRView?.apply {
                addBookSuccessEvent()
            }
        }
    }

    /**
     * 扫码或者输入结果请求返回
     */
    private fun requestSearchISBN(isbnVal: String) {
        searchResultViewModel.searchISBN(SearchISBNRequest(isbn = isbnVal, scanType = 1, stationCode = stationCode))
            .observe(viewLifecycleOwner) {
                if (it.response != null) {
                    if ((it.response?.data?.size ?: 0) > 0) {
                        // 处理单条商品或者展示商品列表
                        val goodsEntityList = it.response?.data
                        if (goodsEntityList?.size == 1) {
                            if (stationCode.isNotBlank()) {
                                jumpShopAroundGoodsDetails(stationCode = stationCode, spuCode = goodsEntityList[0].spuCode, from = "扫码解书", sourceComponent = "")
                            } else {
                                // 跳转商品详情
                                jumpGoodsDetails(spuCode = goodsEntityList[0].spuCode)
                            }
                        } else {
                            goodsEntityList?.let { goodsBeans ->
                                resultView?.let { view ->
                                    if (scanType != ScanType.SWITCH_RESULT) {
                                        view.setData(goodsBeans, scanType, stationCode = stationCode)
                                        switchView(ScanType.SWITCH_RESULT)
                                    }
                                }
                            }
                        }
                    } else {
                        if (scanType == ScanType.SWITCH_SCAN) {
                            // 提示暂未收录（可点击屏幕重新扫描），提交反馈
                            scanQRView?.showUNResultFeedBack(
                                isbnVal
                            )
                        } else {
                            inputQRView?.showNotifyAddBar()
                        }
                    }
                } else {
                    if (scanType == ScanType.SWITCH_SCAN) {
                        // 提示暂未收录（可点击屏幕重新扫描）
                        scanQRView?.showUNResult()
                    } else {
                        inputQRView?.showNotifyAddBar()
                    }
                }
            }
    }

    /**
     * 通过二维码的信息 获取商品信息
     */
    private fun getGoodsInfo(skuCode: String?, stateCode: String?, stationName: String?) {
        searchResultViewModel.findGoodsDetail(SearchScanGoodRequest(skuCode = skuCode ?: "", stationCode = stateCode ?: ""))
            .observe(viewLifecycleOwner) {
                if (it?.response != null) {
                    if (true == stateCode?.isNotEmpty()) {
                        ARouter.getInstance()
                            .build(Router.ActivityScope.indoorMapShowActivity)
                            .withString(CommonConstant.BundleKey.STATION_CODE, stateCode)
                            .withString(CommonConstant.BundleKey.STATION_NAME, stationName)
                            .withString(CommonConstant.BundleKey.SPU_CODE, it.response?.data?.spuCode)
                            .navigation()
                    }
                } else {
                    // 提示暂未收录（可点击屏幕重新扫描）
                    scanQRView?.showNewUNResult()
                }
            }
    }

    private fun switchView(type: ScanType) {
        if (scanType != type) {
            when (type) {
                ScanType.SWITCH_SCAN -> showScanModel()  //展示扫描
                ScanType.SWITCH_INPUT -> showInputModel()  //展示输入
                ScanType.SWITCH_RESULT -> showResultModel() //展示搜索结果商品列表
                else -> {}
            }
            scanType = type
        }
    }

    /**
     * 展示搜索结果商品列表
     */
    private fun showResultModel() {
        val oldScanType = scanType
        resultView?.apply {
            if (!isShown) {
                visibility = View.VISIBLE
                val fromXDelta = screenWidth.toFloat()
                startAnimation(TranslateAnimation(fromXDelta, 0f, 0f, 0f).apply {
                    duration = 260L
                    setAnimationListener(object : Animation.AnimationListener {
                        override fun onAnimationStart(animation: Animation?) {
                            visibility = View.VISIBLE
                        }

                        override fun onAnimationEnd(animation: Animation?) {
                            if (oldScanType == ScanType.SWITCH_INPUT) {
                                inputQRView?.visibility = View.INVISIBLE
                                hideKeyboard()
                            } else {
                                scanQRView?.visibility = View.INVISIBLE
                            }
                        }

                        override fun onAnimationRepeat(animation: Animation?) {
                        }
                    })
                })
            }
        }
    }

    /**
     * 显示手动输入模式
     */
    private fun showInputModel() {
        if (scanType == ScanType.SWITCH_SCAN) {
            scanQRView?.visibility = View.INVISIBLE
            inputQRView?.visibility = View.VISIBLE
            showKeyboard()
        } else {
            resultToCurView(2)
        }
    }

    /**
     * 从结果页切换到扫描或者输入
     * @param type 1 切换到扫描  2 切换到输入
     */
    private fun resultToCurView(type: Int) {
        resultView?.apply {
            if (isShown) {
                visibility = View.INVISIBLE
                val fromXDelta = screenWidth.toFloat()
                startAnimation(TranslateAnimation(0f, fromXDelta, 0f, 0f).apply {
                    duration = 260L
                    setAnimationListener(object : Animation.AnimationListener {
                        override fun onAnimationStart(animation: Animation?) {
                            visibility = View.INVISIBLE
                        }

                        override fun onAnimationEnd(animation: Animation?) {
                            if (type == 1) {
                                scanQRView?.visibility = View.VISIBLE
                                scanQRView?.mCameraScan?.startCamera()
                            } else {
                                inputQRView?.visibility = View.VISIBLE
                                showKeyboard()
                            }
                        }

                        override fun onAnimationRepeat(animation: Animation?) {
                        }
                    })
                })
            }
        }
    }

    /**
     * 显示扫描
     */
    private fun showScanModel() {
        if (scanType == ScanType.SWITCH_RESULT) {
            resultToCurView(1)
        } else {
            inputQRView?.visibility = View.INVISIBLE
            scanQRView?.visibility = View.VISIBLE
            scanQRView?.mCameraScan?.startCamera()
            hideKeyboard()
        }
    }

    /**
     * 显示键盘
     */
    private fun showKeyboard() {
        inputQRView?.getBinding()?.libFrameworkDialogIsbnInputEditor?.post {
            inputQRView?.getBinding()?.libFrameworkDialogIsbnInputEditor?.apply {
                isFocusable = true
                isFocusableInTouchMode = true
                requestFocus()
                val imeManager = context.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
                imeManager.showSoftInput(
                    inputQRView?.getBinding()?.libFrameworkDialogIsbnInputEditor,
                    InputMethodManager.SHOW_IMPLICIT
                )
            }
        }
    }

    /**
     * 隐藏键盘
     */
    private fun hideKeyboard() {
        inputQRView?.getBinding()?.libFrameworkDialogIsbnInputEditor?.apply {
            clearFocus()
            val imeManager = context.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
            imeManager.hideSoftInputFromWindow(
                this.windowToken,
                0
            )
        }
    }
}