package com.sisyphe.mobile.view

import android.content.Context
import android.util.Log
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.LifecycleOwner
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import com.lego.basic.LegoImage
import com.sisyphe.gaea.pojo.response.HeavyDetailPageResponse
import com.sisyphe.mobile.R
import com.sisyphe.mobile.viewModel.HeavyAggregateModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun HeavyAggregateVideoNewComponent(
    state: PagerState,
    heavyProductEntity: HeavyDetailPageResponse.HeavyDetailPageEntity,
    index: Int,
    isMute: Boolean,
    isAutoPlay: Boolean,
    heavyAggregateModel: HeavyAggregateModel,
) {

    //倒计时3s后播放配置
    val countDownDuration = 3000L
    val context = LocalContext.current
    val videoUrl = heavyProductEntity.videoUrl
    val imageUrl = heavyProductEntity.imageUrl
    val isClickPlay = remember {
        mutableStateOf(false)
    }

    //点击日历等其他暂停播放视频
    val isShowCalendar by remember {
        heavyAggregateModel.isShowingCalendar
    }

    //是否显示图片
    val showImage = remember { mutableStateOf(true) }
    // 用于持有协程的引用
    var delayedPlay by remember { mutableStateOf<Job?>(null) }


    if (videoUrl.isNotEmpty()) {
        Log.d("HeavyDetailVideoNewComponent", "videoUrl.isNotEmpty()")
        val player = remember(videoUrl) {
            // 创建ExoPlayer实例
            createExoPlayer(videoUrl, context, isMute = isMute)
        }

        var mute by remember { mutableStateOf(0f == player.volume) }

        // 使用derivedStateOf确保只在页面可见时播放视频
        val isVisible = remember(state) {
            derivedStateOf { state.currentPage == index }
        }

        var isVideoStopped by remember { mutableStateOf(false) }

        Box {
            //3s后无操作则播放
            if (isVisible.value) {
                LaunchedEffect(Unit) {
                    if (isAutoPlay) {
                        delayedPlay = launch {
                            delay(countDownDuration)
                            if (isVisible.value && !player.isPlaying && !isShowCalendar) {
                                //当前依然可见
                                isClickPlay.value = true
                                showImage.value = false
                                isVideoStopped = false
                                // 重置并准备视频资源
                                player.stop()
                                player.seekTo(0)
                                player.prepare()
                                player.playWhenReady = true
                            }
                        }
                    }
                }

                ExoPlayerView(player, isClickPlay.value)
            } else {
                player.pause()
                player.seekTo(0)
            }

            LegoImage(
                model = if (mute) R.mipmap.lib_framework_ic_mute_close else R.mipmap.lib_framework_ic_mute_open,
                modifier = Modifier
                    .padding(top = 14.dp, end = 14.dp)
                    .size(20.dp)
                    .align(Alignment.TopEnd)
                    .clickable {
                        if (0f == player.volume) {
                            player.volume = 1f
                            mute = false

                        } else {
                            player.volume = 0f
                            mute = true
                        }
                    }
            )


            Box(modifier = Modifier.fillMaxSize()) {
                if (showImage.value) {
                    HeavyDetailImageComponent(imageUrl)
                    LegoImage(
                        model = R.drawable.layout_heavy_complete_view_ic_play,
                        modifier = Modifier
                            .size(64.dp)
                            .align(Alignment.Center)
                            .clickable {
                                delayedPlay?.cancel()
                                isClickPlay.value = true
                                showImage.value = false
                                isVideoStopped = false
                                // 重置并准备视频资源
                                player.stop()
                                player.seekTo(0)
                                player.prepare()
                                player.playWhenReady = true
                            }
                    )


                }

                /**
                 * 视频播放监听
                 */
                player.addListener(object : Player.Listener {
                    override fun onIsPlayingChanged(isPlaying: Boolean) {
                        super.onIsPlayingChanged(isPlaying)
                        if (!isPlaying && !isVideoStopped) {
                            Log.d("HeavyDetailVideoNewComponent", "视频播放完成")
                            isClickPlay.value = false
                            isVideoStopped = true
                            showImage.value = true
                        }

                        if (isPlaying) {
                            isVideoStopped = false
                            showImage.value = false
                            Log.d("HeavyDetailVideoNewComponent", "开始播放")
                        }
                    }
                })
            }
        }


        // 当页面不再可见时释放视频资源
        DisposableEffect(state, index) {
            onDispose {
                player.release()
            }
        }

        //视频播放在后台后暂停
        val lifecycleOwner: LifecycleOwner = LocalLifecycleOwner.current
        DisposableEffect(lifecycleOwner) {
            val observer = LifecycleEventObserver { _, event ->
                //只有app生命周期切换到后台的时候才会执行ON_PAUSE
                if (event == Lifecycle.Event.ON_PAUSE) {
                    if (player.isPlaying) {
                        player.stop()
                        player.seekTo(0)
                        player.prepare()
                        isClickPlay.value = false
                        isVideoStopped = true
                        showImage.value = true
                    }
                }
            }
            lifecycleOwner.lifecycle.addObserver(observer)
            onDispose {
                lifecycleOwner.lifecycle.removeObserver(observer)
            }
        }



        LaunchedEffect(isShowCalendar) {
            snapshotFlow { isShowCalendar }.distinctUntilChanged().collect {
                if (it) {
                    delayedPlay?.cancel()
                    if (player.isPlaying) {
                        player.stop()
                        player.seekTo(0)
                        player.prepare()
                        isClickPlay.value = false
                        isVideoStopped = true
                        showImage.value = true
                    }
                }
            }
        }
    } else {
        HeavyDetailImageComponent(imageUrl)
    }
}

fun createExoPlayer(videoUrl: String, context: Context, isMute: Boolean): ExoPlayer {
    // 创建ExoPlayer实例
    return ExoPlayer.Builder(context).build().apply {
        val mediaItem = MediaItem.fromUri(videoUrl)
        setMediaItem(mediaItem)
        volume = if (isMute) {
            0f
        } else {
            1f
        }
        playWhenReady = false
        prepare()
    }
}

@androidx.annotation.OptIn(UnstableApi::class)
@Composable
fun ExoPlayerView(
    player: ExoPlayer,
    isClickPlay: Boolean
) {
    // 使用AndroidView来嵌入ExoPlayer视图
    AndroidView(
        factory = { ctx ->
            // 创建一个PlayerView用于ExoPlayer
            PlayerView(ctx).apply {
                // 隐藏控制栏
                useController = false
                // 设置视频的缩放模式
                resizeMode = AspectRatioFrameLayout.RESIZE_MODE_FIT
                // 将ExoPlayer绑定到PlayerView
                setPlayer(player)
            }
        },
        update = { _ ->
            // 当可组合项重新组合时，更新ExoPlayer视图
            if (isClickPlay) {
                player.playWhenReady = true
            } else {
                player.playWhenReady = false
            }
        },
        modifier = Modifier
            .fillMaxSize()
            .background(shape = RoundedCornerShape(8.dp), color = Color.Black)
    )
}


/**
 * 图片封面
 */
@Composable
fun HeavyDetailImageComponent(coverUrl: String) {
    //封面
    LegoImage(
        modifier = Modifier
            .fillMaxSize()
            .clip(shape = RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp)),
        contentScale = ContentScale.Crop,
        model = coverUrl,
        error = painterResource(id = R.drawable.lib_framework_banner_pld_rectangle),
        placeholder = painterResource(id = R.drawable.lib_framework_banner_pld_rectangle),
    )
}