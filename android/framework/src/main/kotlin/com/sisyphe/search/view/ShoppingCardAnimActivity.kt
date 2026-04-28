package com.sisyphe.search.view

import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.animation.AnimatorSet
import android.animation.ObjectAnimator
import android.animation.ValueAnimator
import android.graphics.Color
import android.graphics.Path
import android.graphics.PathMeasure
import android.os.Bundle
import android.view.animation.AccelerateInterpolator
import androidx.appcompat.app.AppCompatActivity
import androidx.core.animation.doOnEnd
import com.alibaba.android.arouter.facade.annotation.Autowired
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.pocket.doraemon.SystemBarIconAppearance
import com.pocket.doraemon.systemBarAppearance
import com.sisyphe.framework.R
import com.sisyphe.framework.databinding.LibFrameworkSearchShoppingAnimActivityBinding
import com.sisyphe.framework.image.loadSrcImage
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import dagger.hilt.android.AndroidEntryPoint


/**
 * 我购物车动画
 */
@AndroidEntryPoint
@Route(path = Router.ActivityScope.shoppingCardAnimActivity)
class ShoppingCardAnimActivity : AppCompatActivity() {

    @Autowired(name = CommonConstant.BundleKey.SHOPPING_CARD_POSITION_X)
    @JvmField
    var startX: Int = 0

    @Autowired(name = CommonConstant.BundleKey.SHOPPING_CARD_POSITION_Y)
    @JvmField
    var startY: Int = 0


    @Autowired(name = CommonConstant.BundleKey.SHOPPING_CARD_TARGET_POSITION_X)
    @JvmField
    var endX: Int = 0


    @Autowired(name = CommonConstant.BundleKey.SHOPPING_CARD_TARGET_POSITION_Y)
    @JvmField
    var endY: Int = 0


    @Autowired(name = CommonConstant.BundleKey.SHOPPING_CARD_TARGET_IAMGE_URL)
    @JvmField
    var imageUrl: String = ""

    lateinit var mBinding: LibFrameworkSearchShoppingAnimActivityBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        ARouter.getInstance().inject(this)

        systemBarAppearance {
            systemWindowFits(true)
            statusBarColor(Color.TRANSPARENT)
            navigationBarColor(Color.TRANSPARENT)
            statusBarIconAppearance(SystemBarIconAppearance.BLACK)
        }

        mBinding = LibFrameworkSearchShoppingAnimActivityBinding.inflate(layoutInflater)
        setContentView(mBinding.root)
        mBinding.libFrameworkSearchShoppingAnimActivityImage.loadSrcImage(
            url = imageUrl,
            placeResource = R.mipmap.lib_framework_pld_banner_square,
            errorResource = R.mipmap.lib_framework_pld_banner_square,
            isCircleCrop = true,
        )
        startAnim()
    }

    private fun startAnim() {
        mBinding.libFrameworkSearchShoppingAnimActivityImage.x = startX.toFloat()
        mBinding.libFrameworkSearchShoppingAnimActivityImage.y = startY.toFloat()
        anim1()
    }

    fun anim1() {
        val scaleUpX = ObjectAnimator.ofFloat(mBinding.libFrameworkSearchShoppingAnimActivityImage, "scaleX", 0f, 1f)
        val scaleUpY = ObjectAnimator.ofFloat(mBinding.libFrameworkSearchShoppingAnimActivityImage, "scaleY", 0f, 1f)
        val translateUp = ObjectAnimator.ofFloat(mBinding.libFrameworkSearchShoppingAnimActivityImage, "translationY", startY.toFloat(), startY - 50f) // 向上移动
        val animatorSet = AnimatorSet()
        animatorSet.addListener(object : AnimatorListenerAdapter() {
            override fun onAnimationEnd(animation: Animator) {
                anim2()
                super.onAnimationEnd(animation)
            }
        })
        animatorSet.playTogether(scaleUpX, scaleUpY, translateUp)
        animatorSet.setDuration(100)
        animatorSet.start()
    }

    fun anim2() {
        // 定义贝塞尔曲线的路径
        val path = Path()
        path.moveTo(startX.toFloat(), startY.toFloat()) // 起始点
        path.quadTo(endX / 2f, startY.toFloat(), endX.toFloat(), endY.toFloat()) // 控制点和结束点

        // 使用 PathMeasure 来获取路径
        val pathMeasure = PathMeasure(path, false)

        // 创建一个 ValueAnimator，控制在路径上的移动
        val valueAnimator = ValueAnimator.ofFloat(0f, pathMeasure.length)
        valueAnimator.interpolator = AccelerateInterpolator()

        // 动画更新时的监听器
        valueAnimator.addUpdateListener { animator ->
            val currentValue = animator.animatedValue as Float
            val pos = FloatArray(2)
            pathMeasure.getPosTan(currentValue, pos, null)

            // 更新 View 的位置
            mBinding.libFrameworkSearchShoppingAnimActivityImage.x = pos[0]
            mBinding.libFrameworkSearchShoppingAnimActivityImage.y = pos[1] - 50f // 向上移动
        }

        // 创建缩小动画
        val scaleDownX = ObjectAnimator.ofFloat(mBinding.libFrameworkSearchShoppingAnimActivityImage, "scaleX", 1f, 0.22f)
        val scaleDownY = ObjectAnimator.ofFloat(mBinding.libFrameworkSearchShoppingAnimActivityImage, "scaleY", 1f, 0.22f)

        // 创建 AnimatorSet 来同时播放两个动画
        val animatorSet = AnimatorSet()
        animatorSet.playTogether(valueAnimator, scaleDownX, scaleDownY)
        animatorSet.setDuration(600)
        // 动画结束时的监听器
        valueAnimator.doOnEnd {
            finish()
        }

        // 启动动画
        animatorSet.start()
    }

}