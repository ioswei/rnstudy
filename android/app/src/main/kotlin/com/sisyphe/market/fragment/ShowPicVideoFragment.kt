package com.sisyphe.market.fragment

import android.content.Context
import android.content.pm.ActivityInfo
import android.content.res.Configuration
import android.graphics.drawable.BitmapDrawable
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.alibaba.android.arouter.facade.annotation.Autowired
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.image.loadSrcImage
import com.sisyphe.gaea.entity.BannerMediaEntity
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibMarketFragmentShowPicVideoBinding
import com.sisyphe.market.event.UpdateVideoStateEvent
import com.sisyphe.market.event.VideoControlBarStatusEvent
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.warkiz.widget.IndicatorSeekBar
import com.warkiz.widget.OnSeekChangeListener
import com.warkiz.widget.SeekParams
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.greenrobot.eventbus.EventBus
import java.util.Timer
import kotlin.concurrent.timer

@Route(path = Router.FragmentScope.showPicVideoFragment, name = "展示图片-视频")
class ShowPicVideoFragment : Fragment() {

    @Autowired(name = CommonConstant.BundleKey.MEDIA_URL)
    lateinit var mediaEntity: BannerMediaEntity

    @Autowired(name = CommonConstant.BundleKey.KEY_FRAME)
    @JvmField
    var keyFrame: String? = null

    private var timer: Timer? = null

    private var binding: LibMarketFragmentShowPicVideoBinding? = null

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        binding = LibMarketFragmentShowPicVideoBinding.inflate(inflater, container, false)
        return binding?.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        ARouter.getInstance().inject(this)
    }

    override fun onActivityCreated(savedInstanceState: Bundle?) {
        super.onActivityCreated(savedInstanceState)
        setVideoStateButton(0)

        binding?.libMarketVideoRootView?.setRepeatClickListener {
            if (this.resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE) {
                // 横屏
                if (binding?.libMarketVideoControlBar?.visibility == View.VISIBLE) {
                    binding?.libMarketVideoControlBar?.visibility = View.GONE
                } else {
                    binding?.libMarketVideoControlBar?.visibility = View.VISIBLE
                }
            }
        }

        /* 使用第一张图片作为视频第一帧 */
        binding?.libMarketVideoFirstFrame?.loadSrcImage(
            url = keyFrame ?: "",
            placeResource = R.mipmap.lib_framework_pld_banner_square,
            errorResource = R.mipmap.lib_framework_pld_banner_square,
        )

        initVideoView()

        binding?.libMarketVideoPlayButton?.setOnClickListener {
            setVideoStateButton(1)
        }

        binding?.libMarketVideoControlButton?.apply {
            setOnClickListener {
                if (true == binding?.libMarketVideoVideoView?.isPlaying) {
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
            if (activity?.requestedOrientation == ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE) {
                activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
            } else {
                activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
            }
        }

        if (mediaEntity.mediaVideoSeek > 0) {
            binding?.libMarketVideoVideoView?.seekTo(mediaEntity.mediaVideoSeek)
            if (mediaEntity.mediaVideoState == 1) {
                binding?.libMarketVideoVideoView?.start()
            } else {
                binding?.libMarketVideoVideoView?.pause()
            }
        }
    }

    /**
     * 初始化视频播放控件
     */
    private fun initVideoView() {
        binding?.libMarketVideoVideoView?.apply {
            setZOrderOnTop(true) // 解决进入播放透明问题
            setVideoURI(Uri.parse(mediaEntity.mediaUrl))
        }

        binding?.libMarketVideoVideoView?.loadSrcImage(
            url = keyFrame ?: "",
            onResourceReady = { view, bitmap ->
                view.background = BitmapDrawable(bitmap)
            },
        )

        binding?.libMarketVideoVideoView?.setOnPreparedListener { mp ->

            binding?.libMarketVideoVideoView?.background = null

            timer = timer(period = 1000L) {
                lifecycleScope.launch(Dispatchers.IO) {
                    withContext(Dispatchers.Main) {
                        /* 视频播放完成停掉定时器 */
                        try {
                            if (mp.currentPosition >= mp.duration) {
                                cancel()
                            }
                            binding?.libMarketVideoProgressBar?.setProgress(mp.currentPosition.toFloat())
                            if (true == binding?.libMarketVideoVideoView?.isPlaying) {
                                mediaEntity.mediaVideoSeek = mp.currentPosition
                            }
                        } catch (ex: Exception) {
                        }
                    }
                }
            }

            /* 设置视频当前播放时间 */
            binding?.libMarketVideoStartTime?.text = String.format("%s", 0.formatDate())
            /* 设置视频总时长 */
            binding?.libMarketVideoEndTime?.text = String.format("%s", mp.duration.formatDate())

            binding?.libMarketVideoProgressBar?.apply {
                max = mp.duration.toFloat()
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
                        binding?.libMarketVideoVideoView?.seekTo(seek)
                        setVideoStateButton(1)
                    }

                }
            }
        }
        binding?.libMarketVideoVideoView?.setOnCompletionListener { // 视频播放完成后的回调
            setVideoStateButton(3)
            EventBus.getDefault().post(VideoControlBarStatusEvent(false))
        }
        binding?.libMarketVideoVideoView?.setOnErrorListener { mediaPlayer, i, i2 -> // 异常回调
            false
        }
        binding?.libMarketVideoVideoView?.setOnInfoListener { mediaPlayer, i, i2 -> // 信息回调
            false
        }
    }

    /**
     * 设置视频播放状态
     */
    private fun setVideoViewState() {
        // 设置视频播放状态及进度
//        if (mediaEntity.mediaVideoSeek > 0) {
        binding?.libMarketVideoVideoView?.seekTo(mediaEntity.mediaVideoSeek)
        if (mediaEntity.mediaVideoState == 2) {
            binding?.libMarketVideoVideoView?.start()
            setVideoStateButton(2)
        } else {
            setVideoStateButton(1)
        }
        /* 设置视频当前播放时间 */
        binding?.libMarketVideoStartTime?.text = String.format("%s", mediaEntity.mediaVideoSeek.formatDate())
//        }
    }

    override fun onResume() {
        super.onResume()
        setVideoViewState()
    }

    override fun setUserVisibleHint(isVisibleToUser: Boolean) {
        super.setUserVisibleHint(isVisibleToUser)
        if (binding?.libMarketVideoVideoView != null) {
            if (isVisibleToUser) { // 相当于Fragment的onResume
            } else { // 相当于Fragment的onPause
                if (this.resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE) {// 横屏
                    if (activity?.requestedOrientation == ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE) {
                        activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
                    } else {
                        activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
                    }
                }
                setVideoStateButton(2)
                EventBus.getDefault().post(UpdateVideoStateEvent(mediaEntity))
            }
        }
    }

    override fun onDestroy() {
        binding = null
        super.onDestroy()
        EventBus.getDefault().post(UpdateVideoStateEvent(mediaEntity))
        /* 退出前停掉视频，停掉定时器 */
        binding?.libMarketVideoVideoView?.pause()
        binding?.libMarketVideoVideoView?.stopPlayback()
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
//                lib_market_video_video_canvas

                binding?.libMarketVideoVideoCanvas?.visibility = View.GONE // 视频控件父布局
            }

            1 -> { // 1播放
                binding?.libMarketVideoFirstFrame?.visibility = View.GONE // 封面
                binding?.libMarketVideoPlayButton?.visibility = View.GONE
                binding?.libMarketVideoVideoCanvas?.visibility = View.VISIBLE
                binding?.libMarketVideoControlBar?.visibility = View.VISIBLE
                binding?.libMarketVideoControlButton?.setImageResource(R.drawable.lib_market_ic_pause_small) // 底部进度栏播放按钮
                binding?.libMarketVideoVideoView?.start()
                binding?.libMarketVideoVideoView?.requestFocus()
                mediaEntity.mediaVideoState = 1
            }

            2 -> { // 2暂停
                binding?.libMarketVideoFirstFrame?.visibility = if (mediaEntity.mediaVideoSeek != 0) {
                    View.GONE // 封面
                } else {
                    View.VISIBLE
                }
                binding?.libMarketVideoPlayButton?.visibility = View.VISIBLE
                binding?.libMarketVideoVideoCanvas?.visibility = View.VISIBLE
                binding?.libMarketVideoControlBar?.visibility = View.VISIBLE
                binding?.libMarketVideoControlButton?.setImageResource(R.drawable.lib_market_ic_play_small)
                binding?.libMarketVideoVideoView?.pause()
                binding?.libMarketVideoVideoView?.requestFocus()
                mediaEntity.mediaVideoState = 2
            }

            3 -> { // 3播放完成
                binding?.libMarketVideoFirstFrame?.visibility = View.VISIBLE // 封面
                binding?.libMarketVideoPlayButton?.visibility = View.VISIBLE // 中间播放按钮
                binding?.libMarketVideoControlBar?.visibility = View.GONE // 底部进度栏
                binding?.libMarketVideoControlButton?.setImageResource(R.drawable.lib_market_ic_play_small) // 底部进度栏播放按钮
                binding?.libMarketVideoStartTime?.text = "00:00"  // 播放时间
                binding?.libMarketVideoProgressBar?.setProgress(0f) // 播放进度
                mediaEntity.mediaVideoSeek = 0
                mediaEntity.mediaVideoState = 2
            }
        }
    }

    private var videoViewHeight = 0 // 竖屏时视频控件高度

    /**
     * 横竖屏切换修改视频控件宽高
     */
    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        if (newConfig.orientation == Configuration.ORIENTATION_LANDSCAPE) {// 横屏
            videoViewHeight = binding?.libMarketVideoVideoView?.height ?: 0
            activity?.window?.setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN)
            activity?.window?.decorView?.invalidate()
            val height: Float = activity?.let { getWidthInPx(it) } ?: 0f
            val width: Float = activity?.let { getHeightInPx(it) } ?: 0f
            binding?.libMarketVideoVideoView?.layoutParams?.height = width.toInt()
            binding?.libMarketVideoVideoView?.layoutParams?.width = height.toInt()
            binding?.libMarketVideoControlBar?.visibility = View.GONE // 底部进度栏
        } else if (newConfig.orientation == Configuration.ORIENTATION_PORTRAIT) {// 竖屏
            val attrs: WindowManager.LayoutParams? = activity?.window?.attributes
            attrs?.flags = ((attrs?.flags)
                ?: 0) and WindowManager.LayoutParams.FLAG_FULLSCREEN.inv()
            activity?.window?.attributes = attrs
            activity?.window?.clearFlags(WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS)
            val width: Float = activity?.let { getWidthInPx(it) } ?: 0f
            val height: Float = videoViewHeight.toFloat()
            binding?.libMarketVideoVideoView?.layoutParams?.height = height.toInt()
            binding?.libMarketVideoVideoView?.layoutParams?.width = width.toInt()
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