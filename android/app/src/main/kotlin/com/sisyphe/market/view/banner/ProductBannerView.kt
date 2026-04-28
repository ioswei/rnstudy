package com.sisyphe.market.view.banner

import android.animation.Animator
import android.animation.Animator.AnimatorListener
import android.animation.AnimatorSet
import android.animation.ObjectAnimator
import android.app.Activity
import android.content.Context
import android.content.pm.ActivityInfo
import android.content.res.Configuration
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.util.AttributeSet
import android.view.KeyEvent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.view.animation.LinearInterpolator
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import androidx.viewpager.widget.ViewPager
import com.alibaba.android.arouter.launcher.ARouter
import com.pocket.doraemon.screenHeight
import com.pocket.doraemon.screenWidth
import com.sisyphe.gaea.entity.BannerMediaEntity
import com.sisyphe.gaea.entity.GoodsEntity
import com.sisyphe.login.util.setRepeatClickListener
import com.sisyphe.market.activity.adapter.ProductDetailBannerAdapter
import com.sisyphe.mobile.databinding.LibMarketViewProductBannerBinding
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.roundPx

class ProductBannerView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs) {

    private val binding = LibMarketViewProductBannerBinding.inflate(LayoutInflater.from(context), null, false)

    private var fragmentBannerList = arrayListOf<Fragment>()

    private var bannerList = arrayListOf<BannerMediaEntity>()

    private var vpAdapter: ProductDetailBannerAdapter? = null

    private var mFragmentManager: FragmentManager? = null

    private var mGoodsEntity: GoodsEntity? = null

    private var mActivity: Activity? = null

    private var mClickBlock: ((Int, BannerMediaEntity) -> Unit)? = null

    private var mIsFullScreen = false //是否处于全屏状态

    private var bannerView = binding.root

    private var mediaEntity: BannerMediaEntity? = null

    private var mediaIndex: Int = -1

    /**
     * banner控件是否全屏展示
     */
    private var isBigView: Boolean = false

    /**
     * 是否仅送不卖
     */
    private var isOpenSearch: Boolean = false

    /**
     * Banner放大样式回调
     */
    private val mShowBigBlock: ((Int, BannerMediaEntity?) -> Unit) = { position, entity ->
        isBigView = true
        startFullScreen()
        initBigView()
        fragmentBannerList.forEach { fragment ->
            (fragment as ProductBannerBaseFragment).showBigStyle(position, entity)
        }
        if (entity?.mediaUrl == bannerList.getOrNull(position)?.mediaUrl) {
            entity?.let { mClickBlock?.invoke(position, it) }
        }
    }

    /**
     * Banner默认样式回调
     */
    private val mShowNormalBlock: ((Int, BannerMediaEntity?) -> Unit) = { position, entity ->
        isBigView = false
        stopFullScreen()
        initNormalView()
        fragmentBannerList.forEach { fragment ->
            (fragment as ProductBannerBaseFragment).showNormalStyle(position, entity)
        }
        if (entity?.mediaUrl == bannerList.getOrNull(position)?.mediaUrl) {
            entity?.let { it1 -> mClickBlock?.invoke(position, it1) }
        }
    }

    /**
     * 指示器显示回调
     */
    private val mShowIndicatorBlock: ((Boolean) -> Unit) = { isShow ->
        binding.libMarketViewProductBannerIndicator.visibility = if (isShow) VISIBLE else GONE
    }

    init {
        val params = LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.MATCH_PARENT
        )
        addView(bannerView, params)

        binding.libMarketViewProductBannerBack.setRepeatClickListener {
            backClick()
        }
    }

    /**
     * 设置数据，请在Activity的onBackPressed()方法中调用 {@link ProductBannerView#onBackPressed()}
     */
    fun bindData(goodsEntity: GoodsEntity, fragmentManager: FragmentManager, activity: Activity) {
        mFragmentManager = fragmentManager
        mGoodsEntity = goodsEntity
        mActivity = activity
        initBannerList()
        initViewData()
        initNormalView()
    }

    /**
     * 设置回调
     */
    fun setClickBlock(clickBlock: ((Int, BannerMediaEntity) -> Unit)) {
        mClickBlock = clickBlock
    }

    /**
     * 设置是否仅送不卖
     */
    fun setIsOpenSearch(openSearch: Boolean) {
        isOpenSearch = openSearch
    }

    private fun backClick(): Boolean {
        if (resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE) {
            /*横屏*/
            mActivity?.requestedOrientation = if (mActivity?.requestedOrientation == ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE) {
                ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
            } else {
                ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
            }
        } else {
            /*竖屏*/
            if (isBigView) {
                mShowNormalBlock.invoke(mediaIndex, mediaEntity)
            } else {
                return false
            }
        }
        return true
    }

    private fun initNormalView() {
        Handler(Looper.getMainLooper()).postDelayed({
            binding.libMarketViewProductBannerBack.visibility = View.GONE
            binding.libMarketViewProductBannerIndicator.apply {
                val mLayoutParams = layoutParams as LayoutParams
                mLayoutParams.setMargins(0, 0, 16f.roundPx(), 16f.roundPx())
                layoutParams = mLayoutParams
            }
        }, ANIMAL_DURATION)
    }

    private fun initBigView() {
        binding.libMarketViewProductBannerBack.visibility = View.VISIBLE
        binding.libMarketViewProductBannerIndicator.apply {
            val mLayoutParams = layoutParams as LayoutParams
            mLayoutParams.setMargins(0, 0, 16f.roundPx(), (screenHeight - screenWidth) / 2 - 32f.roundPx())
            layoutParams = mLayoutParams
        }
    }

    private fun initViewData() {
        binding.libMarketViewProductBannerIndicator.text = String.format("%d / %d", 1, fragmentBannerList.size)
        binding.libMarketViewProductBannerPager.apply {
            removeAllViews()
            if (vpAdapter != null) {
                vpAdapter?.clear(this)
                adapter = null
            }
            vpAdapter = mFragmentManager?.let { ProductDetailBannerAdapter(it, fragmentBannerList) }
            adapter = vpAdapter
            addOnPageChangeListener(
                object : ViewPager.OnPageChangeListener {
                    override fun onPageScrollStateChanged(state: Int) {}

                    override fun onPageScrolled(position: Int, positionOffset: Float, positionOffsetPixels: Int) {}

                    override fun onPageSelected(position: Int) {
                        binding.libMarketViewProductBannerIndicator.text = String.format("%d / %d", position + 1, fragmentBannerList.size)
                        mediaEntity = bannerList[position]
                        mediaIndex = position
                        fragmentBannerList.forEachIndexed { index, mFragment ->
                            when (mFragment) {
                                is ProductBannerBaseFragment -> {
                                    mFragment.onVisibleChange(position == index)
                                }
                                else -> {}
                            }
                        }
                    }
                })
            offscreenPageLimit = fragmentBannerList.size
        }
    }

    private fun initBannerList() {
        fragmentBannerList.clear()
        bannerList.clear()

        mGoodsEntity?.videos?.forEach {
            bannerList.add(BannerMediaEntity(it.mediaUrl, 1))
        }
//        mGoodsEntity?.bannerImage?.forEach {
        mGoodsEntity?.detailImages?.forEach {
            bannerList.add(BannerMediaEntity(it.mediaUrl, 2))
        }
        //1.15.0仅送不卖需求，视频和banner无数据的情况下取封面
        if (isOpenSearch) {
            if (mGoodsEntity?.spuType != 3 && bannerList.size == 0) {
                bannerList.add(BannerMediaEntity(mGoodsEntity?.appImgUrl, 2))
            }
        }

        val picEntity = bannerList.firstOrNull { 2 == it.mediaType }

        //当没有设置banner的时候，设置默认图片
        if (bannerList.size <= 0) {
            bannerList.add(BannerMediaEntity("", 2))
            binding.libMarketViewProductBannerIndicator.visibility = View.GONE
        }

        bannerList.forEach {
            if (1 == it.mediaType) {
                fragmentBannerList.add(
                    (ARouter.getInstance()
                        .build(Router.FragmentScope.productBannerVideoFragment)
                        .withSerializable(CommonConstant.BundleKey.MEDIA_URL, it)
                        .withString(CommonConstant.BundleKey.KEY_FRAME, picEntity?.mediaUrl)
                        .withInt(CommonConstant.BundleKey.PRODUCT_BANNER_VIEW_ID, this@ProductBannerView.id)
                        .withInt(CommonConstant.BundleKey.MEDIA_INDEX, bannerList.indexOf(it))
                        .navigation() as ProductBannerBaseFragment).apply {
                        setShowBigBlock(mShowBigBlock)
                        setShowNormalBlock(mShowBigBlock)
                        setShowIndicatorBlock(mShowIndicatorBlock)
                    }
                )
            } else if (2 == it.mediaType) {
                fragmentBannerList.add(
                    (ARouter.getInstance()
                        .build(Router.FragmentScope.productBannerImageFragment)
                        .withSerializable(CommonConstant.BundleKey.MEDIA_URL, it)
                        .withString(CommonConstant.BundleKey.KEY_FRAME, it.mediaUrl)
                        .withInt(CommonConstant.BundleKey.PRODUCT_BANNER_VIEW_ID, this@ProductBannerView.id)
                        .withInt(CommonConstant.BundleKey.MEDIA_INDEX, bannerList.indexOf(it))
                        .navigation() as ProductBannerBaseFragment).apply {
                        setShowBigBlock(mShowBigBlock)
                        setShowNormalBlock(mShowBigBlock)
                        setShowIndicatorBlock(mShowIndicatorBlock)
                    }
                )
            }
        }
        vpAdapter = mFragmentManager?.let { fm -> ProductDetailBannerAdapter(fm = fm, mFragments = fragmentBannerList) }
    }

    /**
     * 进入全屏
     */
    private fun startFullScreen() {
        if (mIsFullScreen) return
        val decorView: ViewGroup = getDecorView() ?: return
        mIsFullScreen = true

        //从当前FrameLayout中移除播放器视图
        removeView(bannerView)
        //将播放器视图添加到DecorView中即实现了全屏
        decorView.addView(bannerView)
        binding.libMarketViewProductBannerBack.visibility = VISIBLE
        showHiddenBigPic(View.VISIBLE)
        getFocus()
    }

    private fun getFocus() {
        bannerView.isFocusableInTouchMode = true
        bannerView.requestFocus()
        bannerView.setOnKeyListener { v, keyCode, event ->
            if (event.action == KeyEvent.ACTION_UP && keyCode == KeyEvent.KEYCODE_BACK) {
                // 监听到返回按钮点击事件
                backClick()
            } else false
        }
    }

    /**
     * 退出全屏
     */
    private fun stopFullScreen() {
        if (!mIsFullScreen) return
        val decorView = getDecorView() ?: return
        showHiddenBigPic(View.GONE) {
            mIsFullScreen = false

            //把播放器视图从DecorView中移除并添加到当前FrameLayout中即退出了全屏
            decorView.removeView(bannerView)
            addView(bannerView)
            binding.libMarketViewProductBannerBack.visibility = GONE

            AnimatorSet().apply {
                play(ObjectAnimator.ofFloat(bannerView, "translationX", bannerView.width.toFloat(), 0f))
            }.setDuration(0L).apply {
                interpolator = LinearInterpolator()
            }.start()
        }
    }

    /**
     * 获取DecorView
     */
    private fun getDecorView(): ViewGroup? {
        val activity = mActivity ?: return null
        return activity.window.decorView as ViewGroup
    }


    /**
     * 显示和隐藏大图
     */
    private fun showHiddenBigPic(visibility: Int, block: (() -> Unit)? = null) {
        when (visibility) {
            View.VISIBLE -> {
                AnimatorSet().apply {
                    play(ObjectAnimator.ofFloat(bannerView, "translationX", bannerView.width.toFloat(), 0f))
                }.setDuration(ANIMAL_DURATION).apply {
                    interpolator = LinearInterpolator()
                }.start()
            }

            else -> {
                AnimatorSet().apply {
                    play(ObjectAnimator.ofFloat(bannerView, "translationX", 0f, bannerView.width.toFloat()))
                }.setDuration(ANIMAL_DURATION).apply {
                    interpolator = LinearInterpolator()
                    addListener(object : AnimatorListener {
                        override fun onAnimationStart(animation: Animator) {}

                        override fun onAnimationEnd(animation: Animator) {
                            block?.invoke()
                        }

                        override fun onAnimationCancel(animation: Animator) {}

                        override fun onAnimationRepeat(animation: Animator) {}

                    })
                }.start()
            }
        }
    }

    override fun onDetachedFromWindow() {
        super.onDetachedFromWindow()
    }

    companion object {
        const val ANIMAL_DURATION = 300L
    }
}