package com.sisyphe.framework.view

import android.content.Context
import android.graphics.Color
import android.graphics.drawable.Drawable
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.View
import android.widget.Toast
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.content.res.ResourcesCompat
import com.sisyphe.framework.R
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.databinding.IncludeLibFrameworkFailedBinding


/**
 * 无数据空页面或者网络失败页面
 * */
class FailedView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0
) : ConstraintLayout(context, attrs, defStyleAttr) {

    private var onRefreshClickListener: OnRefreshClickListener? = null
    private var currentType: Int = 0

    private var drawableV2NoData: Drawable? = ResourcesCompat.getDrawable(resources, R.mipmap.lib_framework_v2_no_data, null)
    private var drawableV2NetFail: Drawable? = ResourcesCompat.getDrawable(resources, R.mipmap.lib_framework_v2_net_failed, null)
    private var drawableV2BuyCar: Drawable? = ResourcesCompat.getDrawable(resources, R.mipmap.lib_framework_v2_buy_car, null)
    private var drawableV2CreateStore: Drawable? = ResourcesCompat.getDrawable(resources, R.mipmap.lib_framework_v2_create_store, null)
    private var drawableV2NoAddress: Drawable? = ResourcesCompat.getDrawable(resources, R.mipmap.lib_framework_v2_no_address, null)
    private var drawableV2NoCoupons: Drawable? = ResourcesCompat.getDrawable(resources, R.mipmap.lib_framework_v2_no_coupons, null)
    private var drawableV2NoIntegral: Drawable? = ResourcesCompat.getDrawable(resources, R.mipmap.lib_framework_v2_no_integral, null)
    private var drawableV2Delete: Drawable? = ResourcesCompat.getDrawable(resources, R.mipmap.lib_framework_v2_delete, null)
    private var drawableV2NoLocation: Drawable? = ResourcesCompat.getDrawable(resources, R.mipmap.lib_framework_v2_no_location, null)

    private var tipsNet = "网络连接不顺畅，请检查网络"
    private var tipsFail = "加载失败，请稍后再试"
    private var tipsData = "暂无内容，先看看别的吧"

    private var showRefreshButton = false
    private var showRefreshButtonStr = "刷新"
    private var showRefreshButtonNoData = false
    private var showRefreshButtonNoDataStr = "刷新"

    // 主题颜色 0：白色，-1：黑色
    private var themeId = -1

    // 当前状态
    var nowFailedType = V2_DEFAULT_LOADING

    private var binding = IncludeLibFrameworkFailedBinding.inflate(LayoutInflater.from(context), this, true)

    init {
        with(binding.libFrameworkFailedRefreshButton) {
            visibility = View.GONE
            setRepeatClickListener {
                if (onRefreshClickListener == null) {
                    Toast.makeText(context.applicationContext, "未设置刷新", Toast.LENGTH_SHORT).show()
                } else {
                    onRefreshClickListener?.onRefresh()
                }
            }
        }
    }

    /**
     * 设置失败类型
     * @param type：（FAILED_NET:网络无法正常连接，FAILED_DATA:没有数据可供加载）
     * */
    fun setFailedType(type: Int) {
        nowFailedType = type
        binding.libFrameworkFailedDefaultLoading.visibility = View.GONE
        when (type) {
            PRODUCT_GROUP_TIPS -> {
                binding.libFrameworkFailedTips.text = "页面找不到了，商品列表已失效"
            }
            FAILED_NORMAL -> {
                //正常情况，应该隐藏失败布局
                this.visibility = GONE
            }
            FAILED_NET, V2_NET_FAIL -> {
                currentType = FAILED_NET
                //失败情况，网络原因
                when (type) {
                    FAILED_NET -> {
                        binding.libFrameworkFailedIcon.setImageDrawable(drawableV2NetFail)
                    }
                    V2_NET_FAIL -> {
                        binding.libFrameworkFailedIcon.setImageDrawable(drawableV2NetFail)
                    }
                }
                binding.libFrameworkFailedTips.text = tipsNet
                if (showRefreshButton) {
                    binding.libFrameworkFailedRefreshButton.text = showRefreshButtonStr
                    binding.libFrameworkFailedRefreshButton.visibility = View.VISIBLE
                } else {
                    binding.libFrameworkFailedRefreshButton.visibility = View.GONE
                }
                this.visibility = VISIBLE
            }
            FAILED_DATA, V2_NO_DATA, V2_BUY_CAR, V2_CREATE_STORE, V2_NO_ADDRESS, V2_NO_INTEGRAL, V2_NO_COUPONS, V2_DELETE, V2_NO_LOCATION -> {
                currentType = FAILED_DATA
                //失败情况，数据原因
                when (type) {
                    FAILED_DATA -> {
                        binding.libFrameworkFailedIcon.setImageDrawable(drawableV2NoData)
                    }
                    V2_NO_DATA -> {
                        if (showRefreshButtonNoData) {
                            binding.libFrameworkFailedRefreshButton.text = showRefreshButtonNoDataStr
                            binding.libFrameworkFailedRefreshButton.visibility = View.VISIBLE
                        } else {
                            binding.libFrameworkFailedRefreshButton.visibility = View.GONE
                        }
                        binding.libFrameworkFailedIcon.setImageDrawable(drawableV2NoData)
                    }
                    V2_BUY_CAR -> {
                        binding.libFrameworkFailedIcon.setImageDrawable(drawableV2BuyCar)
                    }
                    V2_CREATE_STORE -> {
                        binding.libFrameworkFailedIcon.setImageDrawable(drawableV2CreateStore)
                    }
                    V2_NO_ADDRESS -> {
                        binding.libFrameworkFailedIcon.setImageDrawable(drawableV2NoAddress)
                    }
                    V2_NO_INTEGRAL -> {
                        binding.libFrameworkFailedIcon.setImageDrawable(drawableV2NoIntegral)
                    }
                    V2_NO_COUPONS -> {
                        binding.libFrameworkFailedIcon.setImageDrawable(drawableV2NoCoupons)
                    }
                    V2_DELETE -> {
                        binding.libFrameworkFailedIcon.setImageDrawable(drawableV2Delete)
                    }
                    V2_NO_LOCATION -> {
                        binding.libFrameworkFailedIcon.setImageDrawable(drawableV2NoLocation)
                    }
                }
                binding.libFrameworkFailedTips.text = tipsData
                if (!showRefreshButtonNoData) {
                    binding.libFrameworkFailedRefreshButton.visibility = View.GONE
                }
                this.visibility = VISIBLE
            }
            FAILED_FAIL, V2_FAILED_FAIL, V2_PRIVATE_DATA -> {
                currentType = FAILED_FAIL
                //失败情况，数据原因
                when (type) {
                    FAILED_FAIL -> {
                        binding.libFrameworkFailedIcon.setImageDrawable(drawableV2NetFail)
                    }
                    V2_FAILED_FAIL -> {
                        binding.libFrameworkFailedIcon.setImageDrawable(drawableV2NetFail)
                    }
                    V2_PRIVATE_DATA -> {
                        binding.libFrameworkFailedIcon.setImageDrawable(drawableV2NoData)
                        tipsFail = "由于该用户隐私设置，暂无法查看内容"
                    }
                }
                binding.libFrameworkFailedTips.text = tipsFail
                if (showRefreshButton) {
                    binding.libFrameworkFailedRefreshButton.text = showRefreshButtonStr
                    binding.libFrameworkFailedRefreshButton.visibility = View.VISIBLE
                } else {
                    binding.libFrameworkFailedRefreshButton.visibility = View.GONE
                }
                this.visibility = VISIBLE
            }
            V2_DEFAULT_LOADING -> {
                binding.libFrameworkFailedDefaultLoading.visibility = View.VISIBLE
            }
        }
    }

    /**
     * 设置网络失败的图标
     * @param failedIco：图标
     * */
    fun setFailedNetIco(failedIco: Drawable?) {
        //失败情况，网络原因
        if (failedIco != null) {
            drawableV2NetFail = failedIco
        }
    }


    /**
     * 设置无数据的图标
     * @param failedIco：图标
     * */
    fun setFailedDataIco(failedIco: Drawable?) {
        //失败情况，数据原因
        if (failedIco != null) {
            drawableV2NoData = failedIco
        }
    }

    /**
     * 设置加载失败的图标
     * @param failedIco：图标
     * */
//    fun setFailedFailIco(failedIco: Drawable?) {
    //失败情况，网络原因
//        if (failedIco != null) {
//            drawableFail = failedIco
//        }
//    }

    /**
     * 设置失败的提示信息，放于图标下
     * @param failedMsg：失败信息文案
     * */
    fun setFailedNetTips(failedMsg: String?) {
        //失败情况，网络原因
        if (failedMsg != null) {
            tipsNet = failedMsg
        }
    }

    /**
     * 设置失败的提示信息，放于图标下
     * @param failedMsg：失败信息文案
     * */
    fun setFailedDataTips(failedMsg: String?) {
        //失败情况，数据原因
        if (failedMsg != null) {
            tipsData = failedMsg
        }
    }

    /**
     * 设置失败的提示信息，放于图标下
     * @param failedMsg：失败信息文案
     * */
    fun setFailedFailTips(failedMsg: String?) {
        //失败情况，数据原因
        if (failedMsg != null) {
            tipsFail = failedMsg
        }
    }

    /**
     * 设置失败类型
     * @param isShow：（true:显示刷新按钮，false:隐藏刷新按钮）
     * */
    fun setRefreshShow(isShow: Boolean) {
        showRefreshButton = isShow
        if (isShow) {
            //显示刷新按钮
            binding.libFrameworkFailedRefreshButton.visibility = View.VISIBLE
        } else {
            //隐藏刷新按钮
            binding.libFrameworkFailedRefreshButton.visibility = View.GONE
        }
    }

    /**
     * 设置无数据刷新按钮类型
     * @param isShow：（true:显示刷新按钮，false:隐藏刷新按钮）
     * */
    fun setRefreshShowNoData(isShow: Boolean, refreshStr: String? = "刷新") {
        showRefreshButtonNoData = isShow
        showRefreshButtonNoDataStr = refreshStr ?: "刷新"
        if (isShow) {
            //显示刷新按钮
            binding.libFrameworkFailedRefreshButton.visibility = View.VISIBLE
        } else {
            //隐藏刷新按钮
            binding.libFrameworkFailedRefreshButton.visibility = View.GONE
        }
    }

    fun setOnRefreshClickListener(listener: OnRefreshClickListener?) {
        onRefreshClickListener = listener
    }

    companion object {
        const val FAILED_DEFAULT = -1
        const val FAILED_NORMAL = 0
        const val FAILED_DATA = 1
        const val FAILED_NET = 2
        const val FAILED_FAIL = 3

        /**
         * 新版无数据
         */
        const val V2_NO_DATA = 4

        /**
         * 新版无网络
         */
        const val V2_NET_FAIL = 5

        /**
         * 新版购物车无数据
         */
        const val V2_BUY_CAR = 6

        /**
         * 新版门店无数据
         */
        const val V2_CREATE_STORE = 7

        /**
         * 新版收获地址列表无数据
         */
        const val V2_NO_ADDRESS = 8

        /**
         * 新版请求失败
         */
        const val V2_FAILED_FAIL = 9

        /**
         * 新版用户设置隐私
         */
        const val V2_PRIVATE_DATA = 10

        /**
         * 新版数据已删除
         */
        const val V2_DELETE = 11

        /**
         * 新版优惠券无数据
         */
        const val V2_NO_COUPONS = 12

        /**
         * 新版积分无数据
         */
        const val V2_NO_INTEGRAL = 13

        /**
         * 其他自定义
         */
        const val V2_OTHER = 14

        /**
         * 默认加载
         */
        const val V2_DEFAULT_LOADING = 15

        /**
         * 商品分组失效文案类型
         */
        const val PRODUCT_GROUP_TIPS = 16

        /**
         * 新版没有定位
         */
        const val V2_NO_LOCATION = 17
    }

    /**
     * 返回监听
     */
    interface OnRefreshClickListener {
        fun onRefresh()
    }

    override fun onTouchEvent(event: MotionEvent?): Boolean {
        return true
    }

    /**
     * 设置背景色
     */
    fun setViewBackGround(colorId: Int) {
//        lib_framework_failed_layout
        binding.libFrameworkFailedLayout.setBackgroundColor(colorId)
    }

    /**
     * 设置内容文字颜色
     */
    fun setContentTextColor(colorId: Int) {
        binding.libFrameworkFailedTips.setTextColor(colorId)
    }

    /**
     * 设置主题颜色
     *
     * @param themeId 0：白色，-1：黑色
     */
    fun setThemeColor(themeId: Int) {
        this.themeId = themeId
        when (themeId) {
            0 -> {
                binding.libFrameworkFailedTips.setTextColor(Color.parseColor("#FFFFFFFF"))
                binding.libFrameworkFailedRefreshButton.apply {
                    setTextColor(Color.parseColor("#FFFFFFFF"))
                    setBackgroundResource(R.drawable.lib_framework_shape_radius_line_white_4)
                }
                drawableV2NoData = ResourcesCompat.getDrawable(resources, R.mipmap.lib_framework_v2_no_data_white, null)
            }
            -1 -> {
                binding.libFrameworkFailedTips.setTextColor(Color.parseColor("#FF000000"))
                binding.libFrameworkFailedRefreshButton.apply {
                    setTextColor(Color.parseColor("#FF000000"))
                    setBackgroundResource(R.drawable.lib_framework_shape_radius_line_black_4)
                }
                drawableV2NoData = ResourcesCompat.getDrawable(resources, R.mipmap.lib_framework_v2_no_data, null)
            }
        }
        setFailedType(nowFailedType)
    }

}