package com.sisyphe.market.fragment

import android.content.Context
import android.content.pm.ActivityInfo
import android.content.res.Configuration
import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.alibaba.android.arouter.facade.annotation.Autowired
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.image.loadSrcImage
import com.sisyphe.gaea.entity.BannerMediaEntity
import com.sisyphe.market.activity.ProductDetailBaseActivity
import com.sisyphe.market.event.PauseVideoEvent
import com.sisyphe.market.event.ShowPicEvent
import com.sisyphe.market.event.UpdateVideoStateEvent
import com.sisyphe.market.event.VideoControlBarStatusEvent
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibMarketFragmentProductDetailBannerVideoBinding
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.troy.Trojan
import com.warkiz.widget.IndicatorSeekBar
import com.warkiz.widget.OnSeekChangeListener
import com.warkiz.widget.SeekParams
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.greenrobot.eventbus.EventBus
import org.greenrobot.eventbus.Subscribe
import org.greenrobot.eventbus.ThreadMode
import xyz.doikki.videoplayer.ijk.IjkPlayerFactory
import xyz.doikki.videoplayer.player.BaseVideoView
import xyz.doikki.videoplayer.player.VideoView
import java.util.Timer
import kotlin.concurrent.timer

@Route(path = Router.FragmentScope.productDetailBannerVideoFragment, name = "商品详情Banner视频")
class ProductDetailBannerVideoFragment : Fragment() {

    private val trojan by lazy { Trojan.getFactory(this::class.java) }

    @Autowired(name = CommonConstant.BundleKey.MEDIA_URL)
    lateinit var mediaEntity: BannerMediaEntity

    @Autowired(name = CommonConstant.BundleKey.KEY_FRAME)
    @JvmField
    var keyFrame: String? = null

    @Autowired(name = CommonConstant.BundleKey.MEDIA_INDEX)
    @JvmField
    var mediaIndex: Int = -1


    @Autowired(name = CommonConstant.BundleKey.MEDID_ENABLE_CLICKE)
    @JvmField
    var clickEnable: Boolean = true

    private var timer: Timer? = null

    private var mVideoView: VideoView? = null

    private var binding: LibMarketFragmentProductDetailBannerVideoBinding? = null

    private var videoCl: ConstraintLayout? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        EventBus.getDefault().register(this)
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        binding = LibMarketFragmentProductDetailBannerVideoBinding.inflate(inflater, container, false)
        videoCl = binding?.libMarketFragmentProductDetailBannerVideoCl
        return binding?.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        ARouter.getInstance().inject(this)
    }

    override fun onActivityCreated(savedInstanceState: Bundle?) {
        super.onActivityCreated(savedInstanceState)
        setVideoView()
        binding?.libMarketFragmentProductDetailBannerVideoRootView?.setRepeatClickListener {
            if (this.resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE) {// 横屏
                if (binding?.libMarketFragmentProductDetailBannerVideoControlBar?.visibility == View.VISIBLE) {
                    binding?.libMarketFragmentProductDetailBannerVideoControlBar?.visibility = View.GONE
                } else {
                    binding?.libMarketFragmentProductDetailBannerVideoControlBar?.visibility = View.VISIBLE
                }
            } else { // 竖屏
                if (mediaEntity.mediaVideoState == 2) {
                    mediaEntity.mediaVideoState = 1
                }
                binding?.libMarketFragmentProductDetailBannerVideoVideoCanvas?.removeAllViews()
                EventBus.getDefault().post(ShowPicEvent(mediaIndex, mediaEntity))
            }
        }

        /* 使用第一张图片作为视频第一帧 */
        binding?.libMarketFragmentProductDetailBannerVideoFirstFrame?.loadSrcImage(
            url = keyFrame ?: "",
            errorResource = (if (clickEnable) R.mipmap.lib_framework_pld_banner_square else R.drawable.lib_market_product_video_default_bg),
            placeResource = (if (clickEnable) R.mipmap.lib_framework_pld_banner_square else R.drawable.lib_market_product_video_default_bg)
        )

        binding?.libMarketFragmentProductDetailBannerVideoPlayButton?.setOnClickListener {
            // banner是否显示指示器
            EventBus.getDefault().post(VideoControlBarStatusEvent(true))
            setVideoStateButton(1)
        }

        binding?.libMarketFragmentProductDetailBannerVideoControlButton?.apply {
            setOnClickListener {
                if (mVideoView?.isPlaying == true) {
                    setVideoStateButton(2)
                } else {
                    setVideoStateButton(1)

                    // banner是否显示指示器
                    EventBus.getDefault().post(VideoControlBarStatusEvent(true))
                }
            }
        }

        /**
         * 横竖屏切换
         */
        binding?.libMarketFragmentProductDetailBannerVideoFullScreenButton?.setOnClickListener {
            if (mIsFullScreen) {
                stopFullScreen()
            } else {
                startFullScreen()
            }
        }
    }

    /**
     * 设置视频播放控件
     */
    private fun setVideoView() {
        // 将activity中的视频控件获取到
        activity?.let {
            when (it) {
                is ProductDetailBaseActivity -> mVideoView = it.mVideoView
            }
        }
        mVideoView?.apply {
            setPlayerFactory(IjkPlayerFactory.create())
        }
        // 初始化视频控件
        mVideoView?.run {
            if (layoutParams == null) {
                layoutParams = ConstraintLayout.LayoutParams(ConstraintLayout.LayoutParams.MATCH_PARENT, ConstraintLayout.LayoutParams.WRAP_CONTENT)
            } else {
                layoutParams.width = ConstraintLayout.LayoutParams.MATCH_PARENT
                layoutParams.height = ConstraintLayout.LayoutParams.WRAP_CONTENT
            }
            if (layoutParams is ConstraintLayout.LayoutParams) {
                (layoutParams as ConstraintLayout.LayoutParams).topToTop = R.id.lib_market_fragment_product_detail_banner_video_video_canvas
                (layoutParams as ConstraintLayout.LayoutParams).bottomToBottom = R.id.lib_market_fragment_product_detail_banner_video_video_canvas
                (layoutParams as ConstraintLayout.LayoutParams).rightToRight = R.id.lib_market_fragment_product_detail_banner_video_video_canvas
                (layoutParams as ConstraintLayout.LayoutParams).leftToLeft = R.id.lib_market_fragment_product_detail_banner_video_video_canvas
            }
        }
        // 将视频控件设置进布局当中
        removeVideoView()
        if (mVideoView?.parent != null) {
            (mVideoView?.parent as ViewGroup).removeAllViews()
        }

        if (null != mVideoView) {
            binding?.libMarketFragmentProductDetailBannerVideoVideoCanvas?.addView(mVideoView)
        }

        setVideoStateButton(0)

        initVideoView()
    }

    /**
     * 将视频播放控件从布局中移除
     */
    open fun removeVideoView() {
        binding?.libMarketFragmentProductDetailBannerVideoVideoCanvas?.removeAllViews()
    }

    /**
     * 初始化视频播放
     */
    private fun initVideoView() {
        mVideoView?.apply {
            setUrl(mediaEntity.mediaUrl)
        }

        mVideoView?.apply {
            if (currentPlayState > 2) {
                initTimer()
                initProgress()
            }
            addOnStateChangeListener(object : BaseVideoView.OnStateChangeListener {

                override fun onPlayStateChanged(playState: Int) {
                    trojan.debug("onPlayStateChanged: $playState")
                    when (playState) {
                        1 -> {
                            /*加载中*/
                            binding?.libMarketProgressbarVideoLoading?.visibility = View.VISIBLE
                        }

                        2 -> {
                            /*视频准备播放状态*/
                            binding?.libMarketProgressbarVideoLoading?.visibility = View.GONE
                            initTimer()
                            initProgress()
                        }

                        5 -> {
                            /*视频准备播放完成*/
                            setVideoStateButton(3)
                            // banner是否显示指示器
                            EventBus.getDefault().post(VideoControlBarStatusEvent(false))
                        }
                    }
                }

                override fun onPlayerStateChanged(playerState: Int) {
                }

            })
        }
    }

    /**
     * 初始化计时器
     */
    private fun initTimer() {
        mVideoView?.let {
            timer = timer(period = 1000L) {
                lifecycleScope.launch(Dispatchers.IO) {
                    withContext(Dispatchers.Main) {
                        /* 视频播放完成停掉定时器 */
                        try {
                            if (it.currentPosition >= it.duration) {
                                cancel()
                            }
                            binding?.libMarketFragmentProductDetailBannerVideoProgressBar?.setProgress(it.currentPosition.toFloat())
                            if (it.isPlaying) {
                                mediaEntity.mediaVideoSeek = it.currentPosition.toInt()
                            }
                        } catch (ex: Exception) {
                            trojan.exception(ex)
                        }
                    }
                }
            }
        }
    }

    /**
     * 初始化播放进度
     */
    private fun initProgress() {
        mVideoView?.let {
            /* 设置视频当前播放时间 */
            binding?.libMarketFragmentProductDetailBannerVideoStartTime?.text = String.format("%s", 0.formatDate())
            /* 设置视频总时长 */
            binding?.libMarketFragmentProductDetailBannerVideoEndTime?.text = String.format("%s", it.duration.toInt().formatDate())
        }

        mVideoView?.let {
            binding?.libMarketFragmentProductDetailBannerVideoProgressBar?.apply {
                max = it.duration.toFloat()
                onSeekChangeListener = object : OnSeekChangeListener {

                    private var seek: Int = 0

                    override fun onSeeking(seekParams: SeekParams?) {
                        binding?.libMarketFragmentProductDetailBannerVideoStartTime?.text = String.format("%s", seekParams?.progress?.formatDate())

                        if (true == seekParams?.fromUser) {
                            seek = seekParams.progress
                        }
                    }

                    override fun onStartTrackingTouch(seekBar: IndicatorSeekBar?) {
                        setVideoStateButton(2)
                    }

                    override fun onStopTrackingTouch(seekBar: IndicatorSeekBar?) {
                        mVideoView?.seekTo(seekBar?.progress?.toLong() ?: 0)
                        setVideoStateButton(1)
                    }

                }
            }
        }
    }

    /**
     * 毫秒格式化为时间，最大支持 59分59秒
     */
    private fun Int.formatDate(): String {
        when (this) {
            in 0..60000 -> {
                val second = this / 1000
                return String.format("00:%s", second.let { if (it < 10) "0$it" else "$it" })
            }

            in 60000..3600000 -> {
                val minute = this / 1000 / 60
                val second = (this - (minute * 1000 * 60)) / 1000
                return String.format("%s:%s", minute.let { if (it < 10) "0$it" else "$it" }, second.let { if (it < 10) "0$it" else "$it" })
            }
        }
        return ""
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    fun onEvent(pauseVideoEvent: PauseVideoEvent) {
        setPause()
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    fun onEvent(event: UpdateVideoStateEvent) {
        setVideoView()
        if (mediaEntity.mediaUrl == event.mediaEntity.mediaUrl) {
            mediaEntity.mediaVideoSeek = event.mediaEntity.mediaVideoSeek
            mediaEntity.mediaVideoState = event.mediaEntity.mediaVideoState
            setVideoViewState()
        }
    }

    /**
     * 设置视频播放状态
     */
    private fun setVideoViewState() {
        // 设置视频播放状态及进度
        setVideoStateButton(mediaEntity.mediaVideoState)
        /* 设置视频当前播放时间 */
        binding?.libMarketFragmentProductDetailBannerVideoStartTime?.text = String.format("%s", mediaEntity.mediaVideoSeek.formatDate())
    }

    /**
     * 设置视频不同状态按钮的样式
     * @param state 0未开始 1播放 2暂停 3播放完成
     */
    private fun setVideoStateButton(state: Int) {
        when (state) {
            0 -> { // 0未开始
                binding?.libMarketFragmentProductDetailBannerVideoFirstFrame?.visibility = View.VISIBLE // 封面
                binding?.libMarketFragmentProductDetailBannerVideoPlayButton?.visibility = View.VISIBLE // 中间播放按钮
                binding?.libMarketFragmentProductDetailBannerVideoControlBar?.visibility = View.GONE // 底部进度栏
                binding?.libMarketFragmentProductDetailBannerVideoVideoCanvas?.visibility = View.GONE // 视频控件父布局
            }

            1 -> { // 1播放
                binding?.libMarketFragmentProductDetailBannerVideoFirstFrame?.visibility = View.GONE // 封面
                binding?.libMarketFragmentProductDetailBannerVideoPlayButton?.visibility = View.GONE
                binding?.libMarketFragmentProductDetailBannerVideoControlBar?.visibility = View.VISIBLE
                binding?.libMarketFragmentProductDetailBannerVideoVideoCanvas?.visibility = View.VISIBLE
                binding?.libMarketFragmentProductDetailBannerVideoControlButton?.setImageResource(R.drawable.lib_market_ic_pause_small) // 底部进度栏播放按钮
                mVideoView?.let {
                    if (mediaEntity.mediaVideoState == 3) {
                        it.replay(true)
                    } else {
                        it.start()
                    }
                }
                mediaEntity.mediaVideoState = 1
            }

            2 -> { // 2暂停
                binding?.libMarketFragmentProductDetailBannerVideoFirstFrame?.visibility = if (mediaEntity.mediaVideoSeek != 0) {
                    View.GONE // 封面
                } else {
                    View.VISIBLE
                }
                binding?.libMarketFragmentProductDetailBannerVideoPlayButton?.visibility = View.VISIBLE
                binding?.libMarketFragmentProductDetailBannerVideoControlBar?.visibility = View.VISIBLE
                binding?.libMarketFragmentProductDetailBannerVideoVideoCanvas?.visibility = View.VISIBLE
                binding?.libMarketFragmentProductDetailBannerVideoControlButton?.setImageResource(R.drawable.lib_market_ic_play_small)
                mVideoView?.pause()
                mediaEntity.mediaVideoState = 2
            }

            3 -> { // 3播放完成
                binding?.libMarketFragmentProductDetailBannerVideoFirstFrame?.visibility = View.VISIBLE // 封面
                binding?.libMarketFragmentProductDetailBannerVideoPlayButton?.visibility = View.VISIBLE // 中间播放按钮
                binding?.libMarketFragmentProductDetailBannerVideoControlBar?.visibility = View.GONE // 底部进度栏
                binding?.libMarketFragmentProductDetailBannerVideoControlButton?.setImageResource(R.drawable.lib_market_ic_play_small) // 底部进度栏播放按钮
                binding?.libMarketFragmentProductDetailBannerVideoStartTime?.text = String.format("%s", "00:00")  // 播放时间
                binding?.libMarketFragmentProductDetailBannerVideoProgressBar?.setProgress(0f) // 播放进度
                mediaEntity.mediaVideoSeek = 0
                mediaEntity.mediaVideoState = 3
            }
        }
    }

    private var videoViewHeight = 0 // 竖屏时视频控件高度

    /**
     * 横竖屏切换修改视频控件宽高
     */
    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        if (mVideoView == null) {
            return
        }
        if (newConfig.orientation == Configuration.ORIENTATION_LANDSCAPE) {
            /*横屏*/
            if (activity is ProductDetailBaseActivity) {
                (activity as ProductDetailBaseActivity).setShowPicViewPageNoScroll(true)
            }
            videoViewHeight = mVideoView?.height ?: 0
            activity?.window?.setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN)
            activity?.window?.decorView?.invalidate()
            val height: Float = activity?.let { getWidthInPx(it) } ?: 0f
            val width: Float = activity?.let { getHeightInPx(it) } ?: 0f
            mVideoView?.layoutParams?.height = width.toInt()
            mVideoView?.layoutParams?.width = height.toInt()
            // 底部进度栏
            binding?.libMarketFragmentProductDetailBannerVideoControlBar?.visibility = View.GONE
        } else if (newConfig.orientation == Configuration.ORIENTATION_PORTRAIT) {
            /*竖屏*/
            if (activity is ProductDetailBaseActivity) {
                (activity as ProductDetailBaseActivity).setShowPicViewPageNoScroll(false)
            }
            val attrs: WindowManager.LayoutParams? = activity?.window?.attributes
            attrs?.flags = ((attrs?.flags) ?: 0) and WindowManager.LayoutParams.FLAG_FULLSCREEN.inv()
            activity?.window?.attributes = attrs
            activity?.window?.clearFlags(WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS)
            val width: Float = activity?.let { getWidthInPx(it) } ?: 0f
            val height: Float = videoViewHeight.toFloat()
            mVideoView?.layoutParams?.height = height.toInt()
            mVideoView?.layoutParams?.width = width.toInt()
            // 底部进度栏
            binding?.libMarketFragmentProductDetailBannerVideoControlBar?.visibility = View.VISIBLE
        }
    }

    private var mIsFullScreen = false //是否处于全屏状态

    /**
     * 进入全屏
     */
    private fun startFullScreen() {
        if (mIsFullScreen) return
        val decorView: ViewGroup = getDecorView() ?: return
        mIsFullScreen = true

        //隐藏NavigationBar和StatusBar
        hideSysBar(decorView)

        //从当前FrameLayout中移除播放器视图
        binding?.root?.removeView(videoCl)
        //将播放器视图添加到DecorView中即实现了全屏
        decorView.addView(videoCl)
        // 横屏
        activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
    }

    private fun hideSysBar(decorView: ViewGroup) {
        var uiOptions = decorView.systemUiVisibility
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN) {
            uiOptions = uiOptions or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT) {
            uiOptions = uiOptions or View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
        }
        decorView.systemUiVisibility = uiOptions
        activity?.window?.setFlags(
            WindowManager.LayoutParams.FLAG_FULLSCREEN,
            WindowManager.LayoutParams.FLAG_FULLSCREEN
        )
    }

    /**
     * 退出全屏
     */
    private fun stopFullScreen() {
        if (!mIsFullScreen) return
        val decorView = getDecorView() ?: return
        mIsFullScreen = false

        //显示NavigationBar和StatusBar
        showSysBar(decorView)

        //把播放器视图从DecorView中移除并添加到当前FrameLayout中即退出了全屏
        decorView.removeView(videoCl)
        binding?.root?.addView(videoCl)
        // 竖屏
        activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
    }

    private fun showSysBar(decorView: ViewGroup) {
        var uiOptions = decorView.systemUiVisibility
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN) {
            uiOptions = uiOptions and View.SYSTEM_UI_FLAG_HIDE_NAVIGATION.inv()
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT) {
            uiOptions = uiOptions and View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY.inv()
        }
        decorView.systemUiVisibility = uiOptions
        activity?.window?.clearFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN)
    }

    /**
     * 获取DecorView
     */
    private fun getDecorView(): ViewGroup? {
        val activity = activity ?: return null
        return activity.window.decorView as ViewGroup
    }

    private fun getHeightInPx(context: Context): Float {
        return context.resources.displayMetrics.heightPixels.toFloat()
    }

    private fun getWidthInPx(context: Context): Float {
        return context.resources.displayMetrics.widthPixels.toFloat()
    }

    open fun onBackPressed() {
        stopFullScreen()
    }

    override fun onResume() {
        super.onResume()
        setVideoViewState()
    }

    /**
     * 设置暂停
     */
    private fun setPause() {
        if (mVideoView?.isPlaying == true) {
            setVideoStateButton(2)
        }
    }

    override fun onDestroy() {
        /* 退出前停掉视频，停掉定时器 */
        mVideoView?.pause()
        timer?.purge()
        timer?.cancel()

        EventBus.getDefault().unregister(this)
        super.onDestroy()
    }

}