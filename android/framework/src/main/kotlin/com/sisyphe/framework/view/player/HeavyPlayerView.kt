package com.sisyphe.framework.view.player

import android.content.Context
import android.graphics.Bitmap
import android.media.MediaMetadataRetriever
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import android.view.ViewTreeObserver.OnGlobalLayoutListener
import androidx.constraintlayout.widget.ConstraintLayout
import com.pocket.doraemon.statusBarHeight
import com.poseidon.Poseidon
import com.sisyphe.framework.R
import com.sisyphe.framework.bean.AutoVideoConfig
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.databinding.LibFrameworkHeavyVideoViewBinding
import com.sisyphe.framework.image.cropBitmap
import com.sisyphe.framework.image.loadSrcImage
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.dp
import xyz.doikki.videoplayer.ijk.IjkPlayerFactory
import xyz.doikki.videoplayer.player.BaseVideoView
import xyz.doikki.videoplayer.player.VideoView
import java.io.Serializable
import java.util.Timer


class HeavyPlayerView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0,
) : ConstraintLayout(context, attrs, defStyleAttr) {

    private val binding = LibFrameworkHeavyVideoViewBinding.inflate(LayoutInflater.from(context), this, true)

    private var timer: Timer? = null

    private var mediaEntity: MediaEntity? = null

    private var firstFrameCoverUrl: String? = null

    private var isCurrentMute = false

    private var isShowPlayButton = true

    /***
     * 播放状态回调 0未开始 1播放 2暂停 3播放完成
     */
    var playStateBlock: ((state: Int) -> Unit)? = null

    init {
        setOnClickListener()

        val configInfo = Poseidon.getObject(CommonConstant.GeneralConfig.CONFIG_VIDEO, AutoVideoConfig::class.java) ?: AutoVideoConfig()
        if (configInfo.isMute) {
            binding.libFrameworkVideoMuteButton.setImageResource(R.mipmap.lib_framework_ic_mute_close)
        } else {
            binding.libFrameworkVideoMuteButton.setImageResource(R.mipmap.lib_framework_ic_mute_open)
        }
    }

    /**
     * 是否显示播放按钮（请在setVideoView之前调用）
     */
    fun setShowPlayButton(isShow: Boolean) {
        isShowPlayButton = isShow
    }

    fun setVideoScaleType() {
        binding.libFrameworkVideoView.setScreenScaleType(VideoView.SCREEN_SCALE_DEFAULT)
    }

    /**
     * 设置视频播放控件
     */
    fun <T : GVideoController> setVideoView(
        entity: MediaEntity,
        isTopMargin: Boolean? = true,
        isAutoPlay: Boolean? = false,
        isLoadFirstFrame: Boolean? = false,
        isMute: Boolean? = false,
        isAllowFullScreen2ClickVideo: Boolean? = true,
        isAlwaysHideController: Boolean? = false,
        customController: T? = null,
        block: (() -> Unit)? = null
    ) {
        this.isCurrentMute = isMute ?: false
        this.mediaEntity = entity
        if (isTopMargin == true) {
            val frameParams = binding.libFrameworkVideoFirstFrame.layoutParams as LayoutParams
            frameParams.topMargin = statusBarHeight()
            val videoParams = binding.libFrameworkVideoView.layoutParams as LayoutParams
            videoParams.topMargin = statusBarHeight()
        }

        firstFrameCoverUrl = mediaEntity?.coverImageUrl

        val vto = binding.libFrameworkVideoFirstFrame.viewTreeObserver
        vto?.addOnGlobalLayoutListener(object : OnGlobalLayoutListener {
            override fun onGlobalLayout() {
                binding.libFrameworkVideoFirstFrame.viewTreeObserver?.removeOnGlobalLayoutListener(this)

                if (isLoadFirstFrame == true) {
                    val bmp = mediaEntity?.mediaUrl?.let { videoUrl ->
                        loadFirstFrame(
                            videoUrl
                        )
                    }
                    binding.libFrameworkVideoFirstFrame.setImageBitmap(bmp)
                } else {
                    binding.libFrameworkVideoFirstFrame.loadSrcImage(
                        url = firstFrameCoverUrl ?: "",
                        onResourceReady = { view, bitmap ->
                            view.setImageBitmap(bitmap)
                        },
                        onLoadCleared = { view ->
                            view.setImageResource(R.mipmap.lib_framework_pld_banner_square)
                        },
                        transform = { bitmap ->
                            cropBitmap(bitmap, width / 100f, (height.toFloat() + 2f.dp()) / 100f)
                        }
                    )
                }
            }
        })

        binding.libFrameworkVideoView.setPlayerFactory(IjkPlayerFactory.create())
        setVideoStateButton(0)
        binding.libFrameworkVideoView.setUrl(mediaEntity?.mediaUrl)
        var controller: VideoController? = null
        //是否隐藏控制器
        if (isAlwaysHideController == true) {
            controller = VideoController(context, isAllowFullScreen2ClickVideo ?: true) {
                block?.invoke()
            }

            if (isAlwaysHideController) {
                controller.setDisableController()
            }
            controller.addDefaultControlComponent("", false)
            //设置控制器
            binding.libFrameworkVideoView.setVideoController(controller)
        } else {
            if (customController == null) {
                controller = VideoController(context, isAllowFullScreen2ClickVideo ?: true) {
                    block?.invoke()
                }

                controller.addDefaultControlComponent("", false)
                //设置控制器
                binding.libFrameworkVideoView.setVideoController(controller)
            } else {
                //设置控制器
                binding.libFrameworkVideoView.setVideoController(customController)
            }
        }
        binding.libFrameworkVideoView.apply {
            addOnStateChangeListener(object : BaseVideoView.OnStateChangeListener {
                override fun onPlayStateChanged(playState: Int) {
                    when (playState) {
                        VideoView.STATE_PREPARING -> {
                            /*加载中*/
                            binding.libFrameworkProgressbarVideoLoading.visibility = View.VISIBLE
                            binding.libFrameworkVideoPlayButton.visibility = View.GONE
                            binding.libFrameworkVideoFirstFrame.visibility = View.VISIBLE
                            binding.libFrameworkVideoMuteButton.visibility = View.GONE
                        }

                        VideoView.STATE_PREPARED -> {
                            /*视频准备播放状态*/
                            binding.libFrameworkProgressbarVideoLoading.visibility = View.GONE
                            binding.libFrameworkVideoPlayButton.visibility = View.GONE
                            binding.libFrameworkVideoFirstFrame.visibility = View.GONE
                            binding.libFrameworkVideoMuteButton.visibility = View.VISIBLE
                        }

                        VideoView.STATE_PLAYING -> {
                            /*视频开始播放*/
                            controller?.mLockButton?.isSelected = true
                            binding.libFrameworkVideoPlayButton.visibility = View.GONE
                            binding.libFrameworkVideoMuteButton.visibility = View.VISIBLE
                        }

                        VideoView.STATE_PAUSED -> {
                            /*视频暂停播放*/
                            binding.libFrameworkVideoPlayButton.visibility = View.VISIBLE
                            binding.libFrameworkVideoMuteButton.visibility = View.VISIBLE
                        }

                        VideoView.STATE_PLAYBACK_COMPLETED -> {
                            binding.libFrameworkVideoPlayButton.visibility = View.VISIBLE
                            binding.libFrameworkVideoFirstFrame.visibility = View.VISIBLE
                            binding.libFrameworkVideoMuteButton.visibility = View.GONE

                            /*视频准备播放完成*/
                            setVideoStateButton(3)
                        }

                        VideoView.STATE_ERROR -> {
                            /*视频加载失败*/
                            binding.libFrameworkVideoFailRefresh.visibility = View.VISIBLE
                            binding.libFrameworkVideoFirstFrame.visibility = View.VISIBLE
                            binding.libFrameworkVideoMuteButton.visibility = View.VISIBLE

                            setVideoStateButton(-1)
                        }
                    }
                    if (!isShowPlayButton) {
                        binding.libFrameworkVideoPlayButton.visibility = View.GONE
                    }
                }

                override fun onPlayerStateChanged(playerState: Int) {
                }

            })
        }

        if (isAutoPlay == true) {
            setVideoStateButton(1)
        }
        isMute?.let {
            setMute(it)
        }
    }

    /**
     * 设置视频不同状态按钮的样式
     * @param state 0未开始 1播放 2暂停 3播放完成
     */
    private fun setVideoStateButton(state: Int) {
        playStateBlock?.invoke(state)
        if (mediaEntity?.mediaUrl.isNullOrEmpty() && this.tag != null) {
            mediaEntity = this.tag as MediaEntity
        }
        if (mediaEntity?.mediaUrl.isNullOrEmpty()) {
            return
        }
        when (state) {
            0 -> { // 0未开始
//                binding.libFrameworkVideoFirstFrame.visibility = View.VISIBLE // 封面
                binding.libFrameworkVideoPlayButton.visibility = View.VISIBLE // 中间播放按钮
                binding.libFrameworkVideoView.visibility = View.GONE // 视频控件父布局
                binding.libFrameworkVideoFailRefresh.visibility = View.GONE
            }

            1 -> { // 1播放
//                binding.libFrameworkVideoFirstFrame.visibility = View.GONE // 封面
                binding.libFrameworkVideoPlayButton.visibility = View.GONE
                binding.libFrameworkVideoView.visibility = View.VISIBLE
                binding.libFrameworkVideoFailRefresh.visibility = View.GONE
                binding.libFrameworkVideoView.let {
                    if (mediaEntity?.mediaVideoState == 3) {
                        it.replay(true)
                    } else {
                        it.start()
                    }
                }
                mediaEntity?.mediaVideoState = 1

                setMute(isCurrentMute)
            }

            2 -> { // 2暂停
                /*
                binding?.libFrameworkVideoFirstFrame?.visibility = if (mediaEntity?.mediaVideoSeek != 0) {
                    View.GONE // 封面
                } else {
                    View.VISIBLE
                }
                 */
//                binding.libFrameworkVideoFirstFrame.visibility = View.GONE // 封面
                binding.libFrameworkVideoPlayButton.visibility = View.VISIBLE
                binding.libFrameworkVideoView.visibility = View.VISIBLE
                binding.libFrameworkVideoFailRefresh.visibility = View.GONE
                binding.libFrameworkVideoView.pause()
                mediaEntity?.mediaVideoState = 2
            }

            3 -> { // 3播放完成
//                binding.libFrameworkVideoFirstFrame.visibility = View.VISIBLE // 封面
                binding.libFrameworkVideoPlayButton.visibility = View.VISIBLE // 中间播放按钮
                binding.libFrameworkVideoFailRefresh.visibility = View.GONE
                mediaEntity?.mediaVideoSeek = 0
                mediaEntity?.mediaVideoState = 3
            }

            -1 -> {
                /**加载失败**/
//                binding.libFrameworkVideoFirstFrame.visibility = View.GONE // 封面
                binding.libFrameworkVideoPlayButton.visibility = View.GONE // 中间播放按钮
                binding.libFrameworkVideoFailRefresh.visibility = View.VISIBLE
                mediaEntity?.mediaVideoSeek = 0
                mediaEntity?.mediaVideoState = -1
            }
        }
        if (!isShowPlayButton) {
            binding.libFrameworkVideoPlayButton.visibility = View.GONE
        }
    }

    fun setOnClickListener() {
        binding.libFrameworkVideoPlayButton.setOnClickListener {
            setVideoStateButton(1)
        }
        binding.libFrameworkVideoFailRefresh.setRepeatClickListener {
            binding.libFrameworkVideoFailRefresh.visibility = View.GONE
            setVideoStateButton(1)
        }
        binding.libFrameworkVideoMuteButton.setRepeatClickListener {
            setMute(!isCurrentMute)
        }
    }

    fun setVideoCover(coverUrl: String) {
        firstFrameCoverUrl = coverUrl
        /* 使用第一张图片作为视频第一帧 */
        binding.libFrameworkVideoFirstFrame.loadSrcImage(
            url = firstFrameCoverUrl ?: "",
            placeResource = R.mipmap.lib_framework_pld_banner_square,
            errorResource = R.mipmap.lib_framework_pld_banner_square,
        )
    }

    fun setVideoCover(coverBitmap: Bitmap) {
        binding.libFrameworkVideoFirstFrame.setImageBitmap(coverBitmap)
    }

    /**
     * 播放
     */
    fun play() {
        if (!binding.libFrameworkVideoView.isPlaying) {
            setVideoStateButton(1)
        }
    }

    /**
     * 暂停
     */
    fun pause() {
        if (binding.libFrameworkVideoView.isPlaying) {
            setVideoStateButton(2)
        }
    }

    /**
     * 重新播放
     */
    fun replay() {
        val playState = binding.libFrameworkVideoView.currentPlayState
        if (playState == 0 || playState == 5) {
            //未初始化时处理
            play()
        } else {
            release()
            play()
        }
    }

    /**
     * 释放资源
     */
    fun release() {
        binding.libFrameworkVideoView.release()
        timer?.purge()
        timer?.cancel()
    }

    /**
     * 设置静音
     */
    private fun setMute(isMute: Boolean) {
        isCurrentMute = isMute
        if (isCurrentMute) {
            binding.libFrameworkVideoMuteButton.setImageResource(R.mipmap.lib_framework_ic_mute_close)
        } else {
            binding.libFrameworkVideoMuteButton.setImageResource(R.mipmap.lib_framework_ic_mute_open)
        }
        binding.libFrameworkVideoView.isMute = isMute
    }

    /**
     * 获取网络视频第一帧
     */
    fun loadFirstFrame(videoUrl: String): Bitmap? {
        var bitmap: Bitmap? = null
        val retriever = MediaMetadataRetriever()
        try {
            //根据url获取缩略图
            retriever.setDataSource(videoUrl, HashMap<String, String>())
            //获得第一帧图片
            bitmap = retriever.frameAtTime
        } catch (e: IllegalArgumentException) {
            e.printStackTrace()
        } finally {
            retriever.release()
        }
        return bitmap
    }

    fun setLockPlayer2Tag(mediaEntity: MediaEntity) {
        this.tag = mediaEntity
    }

    fun getCurrentPlayState(): Int {
        return binding.libFrameworkVideoView.currentPlayState
    }


    class MediaEntity(
        var mediaUrl: String?,
        /**
         * 1 video， 2 image
         */
        var mediaType: Int = 2,
        /**
         * 视频播放状态 1播放中 2暂停
         */
        var mediaVideoState: Int = 2,
        /**
         * 视频播放进度
         */
        var mediaVideoSeek: Int = 0,
        /**
         * 视频封面
         */
        var coverImageUrl: String = "",
    ) : Serializable
}