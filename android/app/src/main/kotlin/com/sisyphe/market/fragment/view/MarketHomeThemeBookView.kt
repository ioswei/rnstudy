package com.sisyphe.market.fragment.view

import android.content.Context
import android.graphics.Color
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.constraintlayout.widget.ConstraintLayout
import com.airbnb.lottie.LottieProperty
import com.airbnb.lottie.model.KeyPath
import com.alibaba.android.arouter.launcher.ARouter
import com.pocket.doraemon.screenWidth
import com.poseidon.Poseidon
import com.sisyphe.framework.Cache
import com.sisyphe.framework.click.click
import com.sisyphe.framework.image.loadSrcImage
import com.sisyphe.framework.trackLambda
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibMarketHomeThemeBookBinding
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import dagger.hilt.android.AndroidEntryPoint


/**
 * 商城首页-主题找书控件
 * 如果登录的时候，需要替换掉用户头像到主题选书入口lottie动画中心处
 * 如果退出登录，需要及时的取消掉用户的头像，替换成默认用户头像
 * 头像的替换采用覆盖的方式
 */
@AndroidEntryPoint
class MarketHomeThemeBookView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs) {

    var binding: LibMarketHomeThemeBookBinding? = null

    init {
        layoutParams = ViewGroup.LayoutParams(screenWidth, ViewGroup.LayoutParams.WRAP_CONTENT)
        binding = LibMarketHomeThemeBookBinding.inflate(
            LayoutInflater.from(context),
            this,
            true
        )
        binding?.libMarketHomeThemeBookLottie?.click {
            //埋点处理
            trackLambda("OnlineStorePageFindByThemeAreaClick")
            ARouter.getInstance().build(Router.ActivityScope.themeBookSearchAnimActivity).navigation()
        }

        binding?.libMarketHomeThemeBookDescTitle?.click {
            ARouter.getInstance().build(Router.ActivityScope.themeBookSearchAnimActivity).navigation()
        }

        binding?.libMarketHomeThemeBookDescIcon?.click {
            ARouter.getInstance().build(Router.ActivityScope.themeBookSearchAnimActivity).navigation()
        }

        val colorProperty = KeyPath("形状图层 1", "矩形 1", "填充 1")
        binding?.libMarketHomeThemeBookLottie?.addValueCallback(
            colorProperty, LottieProperty.COLOR
        ) { Color.parseColor("#FFFBEC") }

        loadingAvatar()
    }


    /**
     * 设置登录的头像
     */
    private fun loadingAvatar() {
        val token = Poseidon.getString(CommonConstant.SpKey.AUTHORIZATION)
        // 判断是否登录
        if (token.isNotEmpty()) {
            if (Cache.userInfo != null) {
                binding?.libMarketHomeThemeBookAvatar?.loadSrcImage(
                    url = Cache.userInfo?.avatarUrl ?: "",
                    placeResource = R.drawable.lib_framework_man,
                    errorResource = R.drawable.lib_framework_man,
                    isCircleCrop = true
                )
            }
        } else {
            binding?.libMarketHomeThemeBookAvatar?.setImageResource(R.drawable.lib_framework_man)
        }
    }


}