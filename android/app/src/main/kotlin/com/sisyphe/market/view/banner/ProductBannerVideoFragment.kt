package com.sisyphe.market.view.banner

import android.content.Context
import android.content.pm.ActivityInfo
import android.content.res.Configuration
import android.graphics.Color
import android.net.ConnectivityManager
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.KeyEvent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.widget.ImageView
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.constraintlayout.widget.ConstraintLayout.LayoutParams
import androidx.lifecycle.lifecycleScope
import com.alibaba.android.arouter.facade.annotation.Autowired
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.poseidon.Poseidon
import com.sisyphe.framework.bean.AutoVideoConfig
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.image.loadSrcImage
import com.sisyphe.gaea.entity.BannerMediaEntity
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibMarketFragmentProductBannerVideoBinding
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.warkiz.widget.IndicatorSeekBar
import com.warkiz.widget.OnSeekChangeListener
import com.warkiz.widget.SeekParams
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import xyz.doikki.videoplayer.ijk.IjkPlayerFactory
import xyz.doikki.videoplayer.player.BaseVideoView
import xyz.doikki.videoplayer.player.VideoView
import java.util.Timer
import kotlin.concurrent.timer


@Route(path = Router.FragmentScope.productBannerVideoFragment, name = "商品详情Banner视频")
class ProductBannerVideoFragment : ProductBannerBaseFragment() {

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

    @Autowired(name = CommonConstant.BundleKey.PRODUCT_BANNER_VIEW_ID)
    @JvmField
    var productBannerViewId: Int = -1

    private var timer: Timer? = null

    private val mVideoView by lazy { activity?.let { VideoView(it) } }

    private var binding: LibMarketFragmentProductBannerVideoBinding? = null

    private var videoCl: ConstraintLayout? = null

    // 是否可以横屏滚动
    private var isLandscapeOrientationScroll = false

    /**
     * banner控件是否全屏展示
     */
    private var isBigView: Boolean = false

    /**
     * 视频播放用户相关设置
     */
    private var mVideoConfigInfo: AutoVideoConfig? = null

    init {
        mVideoConfigInfo = Poseidon.getObject(CommonConstant.GeneralConfig.CONFIG_VIDEO, AutoVideoConfig::class.java)
    }


    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        binding = LibMarketFragmentProductBannerVideoBinding.inflate(inflater, container, false)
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
        initNormalView()

        /* 使用第一张图片作为视频第一帧 */
        binding?.libMarketFragmentProductDetailBannerVideoFirstFrame?.let {
            it.loadSrcImage(
                url = keyFrame ?: "",
                errorResource = if (clickEnable) R.mipmap.lib_framework_pld_banner_square else R.drawable.lib_market_product_video_default_bg,
                placeResource = if (clickEnable) R.mipmap.lib_framework_pld_banner_square else R.drawable.lib_market_product_video_default_bg,
            )
        }

        binding?.libMarketFragmentProductDetailBannerVideoPlayButton?.setOnClickListener {
            // banner是否显示指示器
            setVideoStateButton(1)
            setIsShowIndicator()
        }

        binding?.libMarketFragmentProductDetailBannerVideoControlButton?.apply {
            setOnClickListener {
                if (mVideoView?.isPlaying == true) {
                    setVideoStateButton(2)
                } else {
                    setVideoStateButton(1)
                }
                setIsShowIndicator()
            }
        }

        /**
         * 横竖屏切换
         */
        binding?.libMarketFragmentProductDetailBannerVideoFullScreenButton?.setOnClickListener {
            if (isLandscapeOrientationScroll) {
                if (isBigView) {
                    if (activity?.requestedOrientation == ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE) { // 横屏
                        activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
                    } else {
                        activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
                    }
                } else {
                    if (mIsFullScreen) {
                        stopFullScreen()
                    } else {
                        startFullScreen()
                    }
                }
            } else {
                if (mIsFullScreen) {
                    stopFullScreen()
                } else {
                    startFullScreen()
                }
            }
        }
    }

    private fun initNormalView() {
        binding?.libMarketFragmentProductDetailBannerVideoRootView?.setRepeatClickListener {
            if (!isBigView) {
                setRootClick {
                    mShowBigBlock?.invoke(mediaIndex, mediaEntity)
                }
            }
        }
        // banner处于放大状态，当缩小动画执行后，修改界面展示样式
        Handler(Looper.getMainLooper()).postDelayed({
            binding?.root?.setBackgroundColor(Color.parseColor("#00FFFFFF"))
            binding?.libMarketFragmentProductDetailBannerVideoFirstFrame?.setBackgroundColor(Color.parseColor("#00FFFFFF"))
            binding?.libMarketFragmentProductDetailBannerVideoFirstFrame?.scaleType = ImageView.ScaleType.CENTER_CROP
            countVideoViewSize()
        }, ProductBannerView.ANIMAL_DURATION)
    }

    private fun initBigView() {
        binding?.libMarketTvBack?.setRepeatClickListener {
            setRootClick {
                mShowNormalBlock?.invoke(mediaIndex, mediaEntity)
            }
        }
        countVideoViewSize()
        binding?.root?.setBackgroundColor(Color.parseColor("#000000"))
        binding?.libMarketFragmentProductDetailBannerVideoFirstFrame?.setBackgroundColor(Color.parseColor("#000000"))
        binding?.libMarketFragmentProductDetailBannerVideoFirstFrame?.scaleType = ImageView.ScaleType.FIT_CENTER
    }

    private fun setRootClick(block: (() -> Unit)) {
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
            block.invoke()
        }
    }

    /**
     * 设置视频播放控件
     */
    private fun setVideoView() {
        mVideoView?.apply {
            setPlayerFactory(IjkPlayerFactory.create())
            setScreenScaleType(VideoView.SCREEN_SCALE_DEFAULT)
        }
        // 初始化视频控件
        mVideoView?.run {
            if (layoutParams == null) {
                layoutParams = LayoutParams(
                    LayoutParams.WRAP_CONTENT,
                    LayoutParams.MATCH_PARENT
                )
            } else {
                layoutParams.width = LayoutParams.WRAP_CONTENT
                layoutParams.height = LayoutParams.MATCH_PARENT
            }
            if (layoutParams is LayoutParams) {
                (layoutParams as LayoutParams).topToTop = R.id.lib_market_fragment_product_detail_banner_video_video_canvas
                (layoutParams as LayoutParams).bottomToBottom = R.id.lib_market_fragment_product_detail_banner_video_video_canvas
                (layoutParams as LayoutParams).rightToRight = R.id.lib_market_fragment_product_detail_banner_video_video_canvas
                (layoutParams as LayoutParams).leftToLeft = R.id.lib_market_fragment_product_detail_banner_video_video_canvas
            }

        }

        mVideoView?.parent?.let { viewParent ->
            if (viewParent is ViewGroup) {
                viewParent.removeAllViews()
            }
        }
        binding?.libMarketFragmentProductDetailBannerVideoVideoCanvas?.apply {
            addView(mVideoView)
        }

        setVideoStateButton(0)
        setIsShowIndicator()

        initVideoView()
    }

    /**
     * 计算视频控件尺寸
     */
    private fun countVideoViewSize() {
        Handler(Looper.getMainLooper()).postDelayed({
            mVideoView?.let { videoView ->
                // 视频宽度
                val videoWidth = (videoView.videoSize.getOrNull(0) ?: 0)
                // 视频高度
                val videoHeight = (videoView.videoSize.getOrNull(1) ?: 0)
                // 父布局宽度
                val parentViewWidth = binding?.libMarketFragmentProductDetailBannerVideoCl?.width ?: 0
                // 父布局高度
                val parentViewHeight = binding?.libMarketFragmentProductDetailBannerVideoCl?.height ?: 0

                val mLayoutParams = videoView.layoutParams as LayoutParams
                if ((videoWidth.toFloat() / videoHeight.toFloat()) > (parentViewWidth.toFloat() / parentViewHeight.toFloat())) {
                    mLayoutParams.width = parentViewWidth
                    mLayoutParams.height = (parentViewWidth / (videoWidth.toFloat() / videoHeight.toFloat())).toInt()
                } else {
                    mLayoutParams.width = (parentViewHeight * (videoWidth.toFloat() / videoHeight.toFloat())).toInt()
                    mLayoutParams.height = parentViewHeight
                }
                videoView.layoutParams = mLayoutParams
            }
        }, 10)
    }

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
            countVideoViewSize()
            // 底部进度栏
            binding?.libMarketFragmentProductDetailBannerVideoControlBar?.visibility = View.GONE
        } else if (newConfig.orientation == Configuration.ORIENTATION_PORTRAIT) {
            /*竖屏*/
            countVideoViewSize()
            // 底部进度栏
            binding?.libMarketFragmentProductDetailBannerVideoControlBar?.visibility = View.VISIBLE
        }
    }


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
                            setIsShowIndicator()
                        }
                    }
                }

                override fun onPlayerStateChanged(playerState: Int) {
                }

            })
        }

        autoVideoSetting()
    }


    /**
     * 自动播放视频设置
     * 第一次启动时mVideoConfigInfo 为null
     * 视频为自动播放，声音为静音
     */
    private fun autoVideoSetting() {
        if (mVideoConfigInfo != null) {
            mVideoConfigInfo?.apply {
                //表示目前进入的时候均需要播放视频
                if (this.videoAutoPlayType == "ALL") {
                    setVideoStateButton(1)
                    setIsShowIndicator()
                } else if (this.videoAutoPlayType == "WIFI") {
                    //仅wifi的时候播放视
                    if (isWifiConnected(context)) {
                        setVideoStateButton(1)
                        setIsShowIndicator()
                    }
                }
            }
        } else {
            setVideoStateButton(1)
            setIsShowIndicator()
        }

        binding?.libMarketProgressbarVideoMute?.setOnClickListener {
            mVideoView?.isMute?.apply {
                mVideoView?.isMute = !this
                isMuteChange(mVideoView?.isMute!!)
            }
        }
    }


    private fun isMuteChange(isMute: Boolean) {
        if (isMute) {
            binding?.libMarketProgressbarVideoMute?.setImageResource(R.mipmap.lib_framework_ic_mute_close)
        } else {
            binding?.libMarketProgressbarVideoMute?.setImageResource(R.mipmap.lib_framework_ic_mute_open)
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
                        setIsShowIndicator()
                    }

                    override fun onStopTrackingTouch(seekBar: IndicatorSeekBar?) {
                        mVideoView?.seekTo(seekBar?.progress?.toLong() ?: 0)
                        setVideoStateButton(1)
                        setIsShowIndicator()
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

    override fun showBigStyle(position: Int, entity: BannerMediaEntity?) {
        isBigView = true
        initBigView()
    }

    override fun showNormalStyle(position: Int, entity: BannerMediaEntity?) {
        isBigView = false
        initNormalView()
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
                mediaEntity.mediaVideoState = 0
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
                soundSettings()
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


    /**
     * 声音设置，和配置强相关
     */
    private fun soundSettings() {
        if (mVideoConfigInfo != null) {
            mVideoConfigInfo?.apply {
                mVideoView?.isMute = isMute
                isMuteChange(isMute)
            }
        } else {
            mVideoView?.isMute = true
            isMuteChange(true)
        }
    }

    private fun setIsShowIndicator() {
        when (mediaEntity.mediaVideoState) {
            0 -> { // 0未开始
                mShowIndicatorBlock?.invoke(true)
            }

            1 -> { // 1播放
                mShowIndicatorBlock?.invoke(false)
            }

            2 -> { // 2暂停
                if (mediaEntity.mediaVideoSeek != 0) {
                    mShowIndicatorBlock?.invoke(false)
                } else {
                    mShowIndicatorBlock?.invoke(true)
                }
            }

            3 -> { // 3播放完成
                mShowIndicatorBlock?.invoke(true)
            }
        }
    }

    private var mIsFullScreen = false //视频控件是否处于全屏且横屏状态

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
        getFocus()
    }

    private fun hideSysBar(decorView: ViewGroup) {
        val uiOptions = decorView.systemUiVisibility
        decorView.systemUiVisibility = uiOptions
        activity?.window?.setFlags(
            WindowManager.LayoutParams.FLAG_FULLSCREEN,
            WindowManager.LayoutParams.FLAG_FULLSCREEN
        )
    }

    private fun getFocus() {
        videoCl?.isFocusableInTouchMode = true
        videoCl?.requestFocus()
        videoCl?.setOnKeyListener { v, keyCode, event ->
            if (event.action == KeyEvent.ACTION_UP && keyCode == KeyEvent.KEYCODE_BACK) {
                // 监听到返回按钮点击事件
                if (mIsFullScreen) {
                    stopFullScreen()
                }
                true
            } else false
        }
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


    override fun onVisibleChange(isVisible: Boolean) {
        if (isVisible) {
            setIsShowIndicator()
        } else {
            setVideoStateButton(2)
        }
    }

    override fun onDestroy() {
        mVideoView?.isMute = true
        /* 退出前停掉视频，停掉定时器 */
        mVideoView?.pause()
        timer?.purge()
        timer?.cancel()
        mVideoView?.release()
        super.onDestroy()
    }


    /**
     * 判断wifi网络是否可用
     */
    private fun isWifiConnected(context: Context?): Boolean {
        if (context != null) {
            val mConnectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
            val mNetworkInfo = mConnectivityManager.getNetworkInfo(ConnectivityManager.TYPE_WIFI)
            if (mNetworkInfo != null) {
                return mNetworkInfo.isAvailable
            }
        }
        return false
    }

}