package com.sisyphe.market.fragment.view

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.constraintlayout.widget.ConstraintLayout
import com.alibaba.android.arouter.launcher.ARouter
import com.gaea.ext.exec.entity.CacheWrapResponse
import com.gaea.mixin.ViewModelAccessor
import com.gaea.mixin.ViewModelInjector
import com.pocket.doraemon.screenWidth
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.image.loadSrcImage
import com.sisyphe.framework.trackLambda
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibMarketHomeNewPeopleBinding
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.ui.util.getNewUserZone
import dagger.hilt.android.AndroidEntryPoint

/**
 * 商城首页-新人专区控件
 */
@AndroidEntryPoint
class MarketHomeNewPeopleView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs), ViewModelAccessor by ViewModelInjector(context) {

    private var binding =
        LibMarketHomeNewPeopleBinding.inflate(LayoutInflater.from(context), this, true)

    init {
        layoutParams = ViewGroup.LayoutParams(screenWidth, ViewGroup.LayoutParams.WRAP_CONTENT)
        initView()

        //getData()
    }

    /**
     * 显示规则：
     * 1、未登录态
     * 2、已登录+用户带有“线上未购用户”标签
     */
    private fun initView() {

        binding.root.setRepeatClickListener {
            //埋点处理
            trackLambda("OnlineStorePageNewUserExclusiveAreaClick")
            jumpPage()
        }
    }

    /**
     * 更新数据
     */
    fun upData(block: (() -> Unit)? = null) {
        getData(block)
    }

    /**
     * 请求新人专区数据
     */
    private fun getData(block: (() -> Unit)? = null) {
        marketHomeViewmodel.marketHomeNewPeople().observe(activity) { response ->
            when (response) {
                is CacheWrapResponse.Cache -> {
                    val url = response.cacheResponse?.data?.imgUrl
                    if (url?.isNotEmpty() == true) {
                        visibility = VISIBLE
                        binding.libMarketHomeNewPeopleImageView.loadSrcImage(
                            url = url,
                            placeResource = R.drawable.lib_market_index_banner_pld,
                            errorResource = R.drawable.lib_market_index_banner_pld
                        )
                    } else {
                        visibility = GONE
                    }
                    block?.invoke()
                }

                is CacheWrapResponse.Error -> {
                    block?.invoke()
                }
            }
        }
    }

    private fun jumpPage() {
        ARouter.getInstance().build(Router.ActivityScope.activityWebActivity)
            .withSerializable(CommonConstant.BundleKey.COME_FROM_INFO, CommonConstant.Scene.ACTIVITY_LINK)
            .withString(CommonConstant.BundleKey.HYBRID_URL, getNewUserZone()).navigation()
    }


}