package com.sisyphe.market.fragment

import android.content.Context
import android.content.pm.ActivityInfo
import android.content.res.Configuration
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
import com.sisyphe.market.event.UpdateVideoStateEvent
import com.sisyphe.market.event.VideoControlBarStatusEvent
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibMarketFragmentShowPicVideoTwoBinding
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.warkiz.widget.IndicatorSeekBar
import com.warkiz.widget.OnSeekChangeListener
import com.warkiz.widget.SeekParams
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.greenrobot.eventbus.EventBus
import xyz.doikki.videoplayer.ijk.IjkPlayerFactory
import xyz.doikki.videoplayer.player.BaseVideoView
import xyz.doikki.videoplayer.player.VideoView
import java.util.Timer
import kotlin.concurrent.timer

@Route(path = Router.FragmentScope.showPicVideoTwoFragment, name = "展示图片-视频")
@AndroidEntryPoint
class ShowPicVideoTwoFragment : Fragment() {

    @Autowired(name = CommonConstant.BundleKey.MEDIA_URL)
    @JvmField
    var mediaEntity: BannerMediaEntity? = null

    @Autowired(name = CommonConstant.BundleKey.KEY_FRAME)
    @JvmField
    var keyFrame: String? = null

    private var timer: Timer? = null

    private var mVideoView: VideoView? = null

    private var binding: LibMarketFragmentShowPicVideoTwoBinding? = null

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        binding = LibMarketFragmentShowPicVideoTwoBinding.inflate(inflater, container, false)
        return binding?.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        ARouter.getInstance().inject(this)
    }

    override fun onActivityCreated(savedInstanceState: Bundle?) {
        super.onActivityCreated(savedInstanceState)
        binding?.libMarketTvBack?.setRepeatClickListener { activity?.onBackPressed() }

        setVideoView()

        binding?.libMarketVideoRootView?.setRepeatClickListener {
            if (this.resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE) {
                // 横屏
                if (binding?.libMarketVideoControlBar?.visibility == View.VISIBLE) {
                    binding?.libMarketVideoControlBar?.visibility = View.GONE
                } else {
                    binding?.libMarketVideoControlBar?.visibility = View.VISIBLE
                }
            } else {
                // 竖屏
                activity?.onBackPressed()
            }
        }

        binding?.libMarketVideoPlayButton?.setOnClickListener {
            setVideoStateButton(1)
        }

        binding?.libMarketVideoControlButton?.apply {
            setOnClickListener {
                if (mVideoView?.isPlaying == true) {
                    setVideoStateButton(2)
                } else {
                    setVideoStateButton(1)
                }
            }
        }

        /**
         * 横竖屏切换
         */
        binding?.libMarketVideoFullScreenButton?.setOnClickListener {
            if (activity?.requestedOrientation == ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE) { // 横屏
                activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
            } else {
                activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
            }
        }

    }

    /**
     * 设置视频控件
     */
    fun setVideoView() {
        // 将activity中的视频控件获取到
        activity?.let {
            if (it is ProductDetailBaseActivity) {
                mVideoView = it.mVideoView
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
                (layoutParams as ConstraintLayout.LayoutParams).topToTop = R.id.lib_market_video_video_canvas
                (layoutParams as ConstraintLayout.LayoutParams).bottomToBottom = R.id.lib_market_video_video_canvas
                (layoutParams as ConstraintLayout.LayoutParams).rightToRight = R.id.lib_market_video_video_canvas
                (layoutParams as ConstraintLayout.LayoutParams).leftToLeft = R.id.lib_market_video_video_canvas
            }
        }
        // 将视频控件设置进布局当中
        binding?.libMarketVideoVideoCanvas?.removeAllViews()
        if (mVideoView?.parent != null) {
            (mVideoView?.parent as ViewGroup).removeAllViews()
        }
        binding?.libMarketVideoVideoCanvas?.addView(mVideoView)

        mediaEntity?.let {
            // 如果视频暂停且播放进度为0
            if (it.mediaVideoState == 2 && it.mediaVideoSeek == 0) {
                setVideoStateButton(0)
            }
        }
        initVideoView()
    }

    /**
     * 初始化视频播放控件
     */
    private fun initVideoView() {
        /* 使用第一张图片作为视频第一帧 */
        binding?.libMarketVideoFirstFrame?.loadSrcImage(
            url = keyFrame ?: "",
            placeResource = R.mipmap.lib_framework_pld_banner_square,
            errorResource = R.mipmap.lib_framework_pld_banner_square,
        )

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
                            binding?.libMarketProgressbarVideoLoadingTwo?.visibility = View.VISIBLE
                        }

                        2 -> {
                            /*视频准备播放状态*/
                            binding?.libMarketProgressbarVideoLoadingTwo?.visibility = View.GONE
                            initTimer()
                            initProgress()
                        }

                        5 -> {
                            /*视频准备播放完成*/
                            setVideoStateButton(3)
                            // banner是否显示指示器
                            EventBus.getDefault().post(VideoControlBarStatusEvent(false))

                            if (activity?.requestedOrientation == ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE) { // 横屏
                                activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
                            }
                        }
                    }
                }

                override fun onPlayerStateChanged(playerState: Int) {
                }

            })

        }

        setVideoViewState()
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
                            binding?.libMarketVideoProgressBar?.setProgress(it.currentPosition.toFloat())
                            if (it.isPlaying) {
                                mediaEntity?.mediaVideoSeek = it.currentPosition.toInt()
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
            binding?.libMarketVideoStartTime?.text = String.format("%s", 0.formatDate())
            /* 设置视频总时长 */
            binding?.libMarketVideoEndTime?.text = String.format("%s", it.duration.toInt().formatDate())
        }

        mVideoView?.let {
            binding?.libMarketVideoProgressBar?.apply {
                max = it.duration.toFloat()
                onSeekChangeListener = object : OnSeekChangeListener {

                    private var seek: Int = 0

                    override fun onSeeking(seekParams: SeekParams?) {
                        binding?.libMarketVideoStartTime?.text = String.format("%s", seekParams?.progress?.formatDate())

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
     * 设置视频播放状态
     */
    private fun setVideoViewState() {
        // 设置视频播放状态及进度
//        if (mediaEntity.mediaVideoSeek > 0) {
        mediaEntity?.let {
            when (it.mediaVideoState) {
                2 -> {
                    setVideoStateButton(2)
                }

                1, 3 -> {
                    setVideoStateButton(1)
                }
            }
            /* 设置视频当前播放时间 */
            binding?.libMarketVideoStartTime?.text = String.format("%s", it.mediaVideoSeek.formatDate())
        }
//        }
    }

    private var viewIsResume = false

    override fun setUserVisibleHint(isVisibleToUser: Boolean) {
        super.setUserVisibleHint(isVisibleToUser)
        if (mVideoView != null) {
            if (isVisibleToUser) { // 相当于Fragment的onResume
                viewIsResume = true
            } else if (viewIsResume && !isVisibleToUser) { // 相当于Fragment的onPause
                if (this.resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE) {// 横屏
                    if (activity?.requestedOrientation == ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE) {
                        activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
                    } else {
                        activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
                    }
                }
                setVideoStateButton(2)
                mediaEntity?.let { EventBus.getDefault().post(UpdateVideoStateEvent(it)) }
            }
        }
    }

    /**
     * 结束fragment
     */
    open fun finishFragment() {
//        activity?.onBackPressed()
        if (this.resources.configuration.orientation == Configuration.ORIENTATION_PORTRAIT) { // 竖屏
            /* 退出前停掉视频，停掉定时器 */
            mVideoView?.pause()
//            mVideoView?.stopPlayback()
            timer?.purge()
            timer?.cancel()
            removeVideoView()
            mediaEntity?.let { EventBus.getDefault().post(UpdateVideoStateEvent(it)) }
            fragmentManager?.popBackStack()
        }
    }

    /**
     * 将视频播放控件从布局中移除
     */
    open fun removeVideoView() {
        binding?.libMarketVideoVideoCanvas?.removeAllViews()
    }

    override fun onDestroy() {
        super.onDestroy()
        /* 退出前停掉视频，停掉定时器 */
        mVideoView?.pause()
//        mVideoView?.stopPlayback()
        timer?.purge()
        timer?.cancel()
    }

    /**
     * 设置视频不同状态按钮的样式
     * @param state 0未开始 1播放 2暂停 3播放完成
     */
    private fun setVideoStateButton(state: Int) {
        when (state) {
            0 -> { // 0未开始
                binding?.libMarketVideoFirstFrame?.visibility = View.VISIBLE // 封面
                binding?.libMarketVideoPlayButton?.visibility = View.VISIBLE // 中间播放按钮
                binding?.libMarketVideoControlBar?.visibility = View.GONE // 底部进度栏
                binding?.libMarketVideoVideoCanvas?.visibility = View.GONE // 视频控件父布局
            }

            1 -> { // 1播放
                binding?.libMarketVideoFirstFrame?.visibility = View.GONE // 封面
                binding?.libMarketVideoPlayButton?.visibility = View.GONE
                binding?.libMarketVideoVideoCanvas?.visibility = View.VISIBLE
                binding?.libMarketVideoControlBar?.visibility = View.VISIBLE
                binding?.libMarketVideoControlButton?.setImageResource(R.drawable.lib_market_ic_pause_small) // 底部进度栏播放按钮
                mVideoView?.let {
                    if (mediaEntity?.mediaVideoState == 3) {
                        it.replay(true)
                    } else {
                        it.start()
                    }
                }
                mVideoView?.requestFocus()
                mediaEntity?.mediaVideoState = 1
            }

            2 -> { // 2暂停
                binding?.libMarketVideoFirstFrame?.visibility = if (mediaEntity?.mediaVideoSeek != 0) {
                    View.GONE // 封面
                } else {
                    View.VISIBLE
                }
                binding?.libMarketVideoPlayButton?.visibility = View.VISIBLE
                binding?.libMarketVideoVideoCanvas?.visibility = View.VISIBLE
                binding?.libMarketVideoControlBar?.visibility = View.VISIBLE
                binding?.libMarketVideoControlButton?.setImageResource(R.drawable.lib_market_ic_play_small)
                mVideoView?.pause()
                mVideoView?.requestFocus()
                mediaEntity?.mediaVideoState = 2
            }

            3 -> { // 3播放完成
                binding?.libMarketVideoFirstFrame?.visibility = View.VISIBLE // 封面
                binding?.libMarketVideoPlayButton?.visibility = View.VISIBLE // 中间播放按钮
                binding?.libMarketVideoControlBar?.visibility = View.GONE // 底部进度栏
                binding?.libMarketVideoControlButton?.setImageResource(R.drawable.lib_market_ic_play_small) // 底部进度栏播放按钮
                binding?.libMarketVideoStartTime?.text = "00:00"  // 播放时间
                binding?.libMarketVideoProgressBar?.setProgress(0f) // 播放进度
                mediaEntity?.mediaVideoSeek = 0
                mediaEntity?.mediaVideoState = 3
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
        if (newConfig.orientation == Configuration.ORIENTATION_LANDSCAPE) {// 横屏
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
            binding?.libMarketVideoControlBar?.visibility = View.GONE // 底部进度栏
        } else if (newConfig.orientation == Configuration.ORIENTATION_PORTRAIT) {// 竖屏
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
            binding?.libMarketVideoControlBar?.visibility = View.VISIBLE // 底部进度栏
        }
    }

    private fun getHeightInPx(context: Context): Float {
        return context.resources.displayMetrics.heightPixels.toFloat()
    }

    private fun getWidthInPx(context: Context): Float {
        return context.resources.displayMetrics.widthPixels.toFloat()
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

}