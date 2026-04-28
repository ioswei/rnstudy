package com.sisyphe.mobile.commodity

import android.app.Application
import androidx.annotation.OptIn
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Label
import androidx.compose.material3.PlainTooltip
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlurEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.constraintlayout.compose.ConstraintLayout
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import androidx.palette.graphics.Palette
import com.lego.basic.LegoAutoFillImage
import com.lego.basic.LegoFillToBoundImage
import com.lego.basic.LegoImage
import com.lego.basic.LegoText
import com.lego.design.Lego
import com.lego.design.lego_design_color_background_gray_4
import com.lego.design.lego_design_color_background_white
import com.lego.design.lego_design_color_text_icon_white_1
import com.lego.design.lego_design_label_03_400
import com.lego.design.lego_design_label_06_400
import com.lego.design.lego_design_spacing_m
import com.lego.design.lego_design_spacing_xl
import com.lego.design.lego_design_spacing_xs
import com.lego.design.lego_design_spacing_xxs
import com.lego.design.lego_design_spacing_xxxs
import com.lego.modifier.clickableNoInteraction
import com.sisyphe.framework.actualWidth
import com.sisyphe.gaea.pojo.response.CommodityBannerEntity
import com.sisyphe.mobile.R
import com.sisyphe.mobile.repository.PaletteColorTable
import com.sisyphe.mobile.repository.paletteColorDao
import com.sisyphe.toolkit.convertToBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Date

/**
 * 商详页顶部Banner组件
 */
@OptIn(UnstableApi::class)
@Composable
fun CommodityMaterialBannerComponent(
    modifier: Modifier = Modifier,
    commodityBannerEntity: CommodityBannerEntity,
    commodityMaterialViewModel: CommodityMaterialViewModel
) {
    val mediaEntityList = remember { commodityMaterialViewModel.mediaEntityList }

    if (mediaEntityList.isNotEmpty()) {
        /* 显示多媒体 */
        ConstraintLayout(
            modifier = modifier,
        ) {
            val (viewPager, controlView) = createRefs()

            val middleIndex = Int.MAX_VALUE / 2
            val offset = middleIndex % mediaEntityList.size
            val startIndex = middleIndex - offset
            val bannerIndex by remember { commodityMaterialViewModel.bannerIndex }
            val pagerState = rememberPagerState(initialPage = startIndex) { Int.MAX_VALUE }
            val exoPlayer = remember(pagerState.currentPage % mediaEntityList.size) { commodityMaterialViewModel.exoPlayer }
            val configuration = LocalConfiguration.current
            val isPPTModel by remember { commodityMaterialViewModel.isPPTModel }
            var scale by remember { mutableFloatStateOf(1f) }
            var offsetX by remember { mutableStateOf(Offset.Zero) }

            HorizontalPager(
                state = pagerState,
                beyondViewportPageCount = 0,
                userScrollEnabled = 1 < mediaEntityList.size,
                modifier = if (isPPTModel) {
                    Modifier
                        .fillMaxWidth()
                        .constrainAs(viewPager) {
                            start.linkTo(parent.start)
                            top.linkTo(parent.top)
                            end.linkTo(parent.end)
                            bottom.linkTo(parent.bottom)
                        }
                        .clickableNoInteraction {
                            commodityMaterialViewModel.togglePPTModel()
                        }
                        .pointerInput(Unit) {
                            detectTransformGestures { _, pan, zoom, _ ->
                                scale *= zoom
                                offsetX = if (1f < scale) {
                                    Offset(offsetX.x + pan.x * zoom, offsetX.y + pan.y * zoom)
                                } else {
                                    Offset.Zero
                                }
                            }
                        }
                        .graphicsLayer {
                            scaleX = maxOf(1f, minOf(scale, 3f))
                            scaleY = maxOf(1f, minOf(scale, 3f))
                            translationX = offsetX.x
                            translationY = offsetX.y
                        }
                } else {
                    Modifier
                        .fillMaxWidth()
                        .aspectRatio(1f)
                        .constrainAs(viewPager) {
                            start.linkTo(parent.start)
                            top.linkTo(parent.top)
                            end.linkTo(parent.end)
                            bottom.linkTo(parent.bottom)
                        }
                        .clickableNoInteraction {
                            commodityMaterialViewModel.togglePPTModel()
                        }
                }
            ) { pager ->
                val index = pager % mediaEntityList.size
                val mediaEntity = mediaEntityList[index]

                Box(
                    modifier = Modifier
                        .width(configuration.screenWidthDp.dp)
                        .aspectRatio(1f)
                ) {
                    when (mediaEntity.mediaTypeEnum) {
                        MediaEntity.MediaTypeEnum.IMAGE -> {
                            LegoFillToBoundImage(
                                model = mediaEntity.mediaUrl,
                                placeholder = painterResource(R.drawable.lib_market_index_banner_pld),
                                error = painterResource(R.drawable.lib_market_index_banner_pld),
                                modifier = Modifier
                                    .fillMaxSize()
                            )

                            LaunchedEffect(Unit) {
                                launch {
                                    exoPlayer.pause()
                                }
                            }
                        }

                        MediaEntity.MediaTypeEnum.VIDEO -> {
                            if (pagerState.currentPage % mediaEntityList.size == index) {
                                if (mediaEntityList.any { mediaEntity -> MediaEntity.MediaTypeEnum.IMAGE == mediaEntity.mediaTypeEnum }) {
                                    val coverUrl = mediaEntityList.first { mediaEntity -> MediaEntity.MediaTypeEnum.IMAGE == mediaEntity.mediaTypeEnum }.mediaUrl
                                    ExoPlayerComponent(
                                        commodityMaterialViewModel = commodityMaterialViewModel,
                                        placeholderCover = coverUrl,
                                        exoPlayer = exoPlayer.apply {
                                            setMediaItem(MediaItem.fromUri(mediaEntity.mediaUrl))
                                            prepare()
                                        }
                                    )
                                } else {
                                    ExoPlayerComponent(
                                        commodityMaterialViewModel = commodityMaterialViewModel,
                                        exoPlayer = exoPlayer.apply {
                                            setMediaItem(MediaItem.fromUri(mediaEntity.mediaUrl))
                                            prepare()
                                        }
                                    )
                                }

                                val isAutoPlay by remember { commodityMaterialViewModel.isAutoPlay }
                                LaunchedEffect(Unit) {
                                    launch {
                                        delay(500L)
                                        if (isAutoPlay) {
                                            exoPlayer.play()
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            LaunchedEffect(bannerIndex) {
                launch {
                    pagerState.scrollToPage(startIndex + bannerIndex)
                }
            }

            var isMuteIconVisible by remember { mutableStateOf(false) }
            ConstraintLayout(
                modifier = Modifier
                    .constrainAs(controlView) {
                        end.linkTo(viewPager.end)
                        bottom.linkTo(viewPager.bottom)
                    }
            ) {
                val (muteIcon, indicator) = createRefs()

                val isMute by remember { commodityMaterialViewModel.isMute }

                AnimatedVisibility(
                    visible = isMuteIconVisible,
                    enter = fadeIn(),
                    exit = fadeOut(),
                    modifier = Modifier
                        .padding(bottom = lego_design_spacing_m)
                        .constrainAs(muteIcon) {
                            start.linkTo(indicator.start)
                            end.linkTo(indicator.end)
                            bottom.linkTo(indicator.top)
                        }
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(20.dp)
                            .background(color = Color.Black.copy(alpha = .3f), shape = CircleShape)
                            .clickable {
                                commodityMaterialViewModel.toggleMuteState()
                            }
                    ) {
                        Icon(
                            imageVector = if (isMute) Lego.Default.Mute() else Lego.Default.Voice(),
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(2.dp)
                        )
                    }
                }

                LaunchedEffect(isMute) {
                    if (isMute) {
                        exoPlayer.volume = 0f
                    } else {
                        exoPlayer.volume = 0.5f
                    }
                }

                /* 指示器 */
                AnimatedVisibility(
                    visible = 1 < mediaEntityList.size,
                    enter = fadeIn(),
                    exit = fadeOut(),
                    modifier = Modifier
                        .constrainAs(indicator) {
                            end.linkTo(parent.end)
                            bottom.linkTo(parent.bottom)
                        }
                ) {
                    Box(
                        modifier = Modifier
                            .padding(end = lego_design_spacing_xs, bottom = lego_design_spacing_xl)
                            .background(color = Color(0x4D000000), shape = CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        LegoText(
                            text = "${pagerState.currentPage % mediaEntityList.size + 1}/${mediaEntityList.size}",
                            attribute = lego_design_label_03_400,
                            color = lego_design_color_text_icon_white_1,
                            modifier = Modifier
                                .padding(horizontal = lego_design_spacing_xs, vertical = lego_design_spacing_xxxs)
                        )
                    }
                }
            }

            LaunchedEffect(pagerState.currentPage) {
                snapshotFlow { pagerState.currentPage }
                    .distinctUntilChanged()
                    .map { it % mediaEntityList.size }
                    .collect {
                        val mediaEntity = mediaEntityList[it]
                        when (mediaEntity.mediaTypeEnum) {
                            MediaEntity.MediaTypeEnum.IMAGE -> {
                                exoPlayer.pause()
                                isMuteIconVisible = false
                            }

                            MediaEntity.MediaTypeEnum.VIDEO -> {
                                isMuteIconVisible = true
                            }
                        }

                        commodityMaterialViewModel.updateBannerIndex(it)
                    }
            }

            LaunchedEffect(exoPlayer) {
                exoPlayer.addListener(
                    object : Player.Listener {
                        override fun onPlaybackStateChanged(playbackState: Int) {
                            super.onPlaybackStateChanged(playbackState)
                            commodityMaterialViewModel.updatePlayerState(playbackState)
                        }

                        override fun onIsPlayingChanged(isPlaying: Boolean) {
                            super.onIsPlayingChanged(isPlaying)
                            if (!isPlaying) {
                                commodityMaterialViewModel.updatePlaybackState(PlayStatus.STOP)
                            } else {
                                commodityMaterialViewModel.updatePlaybackState(PlayStatus.PLAYING)
                            }
                        }
                    }
                )
            }
        }
    } else {
        /* 如果没有多媒体时则检测视频播放器状态 */
        commodityMaterialViewModel.stopVideo()

        /* 显示单张封面图 */
        val appImageUrl = commodityBannerEntity.appImageUrl
        if (appImageUrl.isNotEmpty()) {
            TextureShaderComponent(
                mediaEntity = MediaEntity(
                    mediaTypeEnum = MediaEntity.MediaTypeEnum.IMAGE,
                    mediaUrl = appImageUrl,
                ),
                modifier = modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .clickable {
                        commodityMaterialViewModel.showOnLargeImageDialog()
                    }
            )
        } else {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .background(color = Color.White)
            ) {
                Image(
                    imageVector = ImageVector.vectorResource(id = R.drawable.ic_commodity_material_banner_default),
                    contentDescription = null,
                    modifier = Modifier.align(Alignment.Center)
                )
            }
        }
    }

    LaunchedEffect(commodityBannerEntity) {
        commodityMaterialViewModel.syncMediaList(commodityBannerEntity.videos, commodityBannerEntity.detailImageList)
    }
}

/**
 * 视频播放组件
 */
@OptIn(UnstableApi::class)
@Composable
private fun BoxScope.ExoPlayerComponent(
    exoPlayer: ExoPlayer,
    placeholderCover: String = "",
    commodityMaterialViewModel: CommodityMaterialViewModel
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .align(Alignment.Center)
            .background(color = Color.Black)
    ) {
        AndroidView(
            factory = { context ->
                PlayerView(context).apply {
                    useController = false
                    controllerAutoShow = false
                    setResizeMode(AspectRatioFrameLayout.RESIZE_MODE_FIT)
                }
            },
            modifier = Modifier.align(Alignment.Center)
        ) { playerView ->
            playerView.player = exoPlayer
        }

        val playbackState by remember { commodityMaterialViewModel.playbackState }
        val playerState by remember { commodityMaterialViewModel.playerState }
        when (playerState) {
            Player.STATE_IDLE -> {
                if (placeholderCover.isNotEmpty()) {
                    LegoImage(
                        model = placeholderCover,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.FillBounds
                    )
                }
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .align(Alignment.Center)
                        .background(color = Color.Black.copy(alpha = .5f), shape = CircleShape)
                        .clickable {
                            exoPlayer.seekTo(0L)
                            exoPlayer.prepare()
                            exoPlayer.play()
                        }
                ) {
                    Icon(
                        imageVector = Lego.Default.Play(),
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier
                            .size(48.dp)
                            .align(Alignment.Center)
                    )
                }
            }

            Player.STATE_READY -> {
                when (playbackState) {
                    PlayStatus.STOP -> {
                        if (placeholderCover.isNotEmpty()) {
                            LegoImage(
                                model = placeholderCover,
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.FillBounds
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(52.dp)
                                .align(Alignment.Center)
                                .background(color = Color.Black.copy(alpha = .5f), shape = CircleShape)
                                .clickable {
                                    exoPlayer.play()
                                }
                        ) {
                            Icon(
                                imageVector = Lego.Default.Play(),
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier
                                    .size(48.dp)
                                    .align(Alignment.Center)
                            )
                        }
                    }

                    PlayStatus.PLAYING -> {
                        PlayerControllerComponent(
                            commodityMaterialViewModel = commodityMaterialViewModel,
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(bottom = 24.dp)
                        )
                    }
                }
            }

            Player.STATE_BUFFERING -> {
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .align(Alignment.Center)
                        .background(color = Color.Black.copy(alpha = .5f), shape = CircleShape)
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier
                            .size(24.dp)
                            .align(Alignment.Center),
                        color = Color.White,
                        strokeWidth = 2.dp
                    )
                }
            }

            Player.STATE_ENDED -> {
                when (playbackState) {
                    PlayStatus.STOP -> {
                        if (placeholderCover.isNotEmpty()) {
                            LegoImage(
                                model = placeholderCover,
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.FillBounds
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(52.dp)
                                .align(Alignment.Center)
                                .background(color = Color.Black.copy(alpha = .5f), shape = CircleShape)
                                .clickable {
                                    exoPlayer.seekTo(0L)
                                    exoPlayer.prepare()
                                    exoPlayer.play()
                                }
                        ) {
                            Icon(
                                imageVector = Lego.Default.Play(),
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier
                                    .size(48.dp)
                                    .align(Alignment.Center)
                            )
                        }
                    }

                    PlayStatus.PLAYING -> {}
                }
            }
        }
    }
}

@kotlin.OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PlayerControllerComponent(
    modifier: Modifier = Modifier,
    commodityMaterialViewModel: CommodityMaterialViewModel
) {
    val exoPlayer = remember { commodityMaterialViewModel.exoPlayer }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = lego_design_spacing_m, end = 56.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(lego_design_spacing_xxs)
    ) {
        var inDragging by remember { mutableStateOf(false) }
        var currentSeek by remember { mutableLongStateOf(0L) }
        var totalSeek by remember { mutableLongStateOf(0L) }

        IconButton(
            onClick = {
                if (exoPlayer.isPlaying) {
                    exoPlayer.pause()
                } else {
                    exoPlayer.play()
                }
            },
            modifier = Modifier.size(24.dp)
        ) {
            Icon(
                imageVector = if (exoPlayer.isPlaying) Lego.Default.Pause() else Lego.Default.Play(),
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(24.dp)
            )
        }

        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(lego_design_spacing_xs)
        ) {
            var formatedTime by remember { mutableStateOf("") }

            /* 当前时间 */
            LegoText(
                text = formatedTime,
                attribute = lego_design_label_06_400,
                color = lego_design_color_text_icon_white_1
            )

            LaunchedEffect(currentSeek) {
                formatedTime = if (0L == currentSeek) {
                    "00:00"
                } else {
                    currentSeek.formatDate()
                }
            }

            val interactionSource = remember { MutableInteractionSource() }

            Slider(
                value = currentSeek.toFloat(),
                valueRange = 0f..totalSeek.toFloat(),
                onValueChange = {
                    inDragging = true
                    currentSeek = it.toLong()
                },
                onValueChangeFinished = {
                    inDragging = false
                    exoPlayer.seekTo(currentSeek)
                },
                thumb = {
                    Label(
                        label = {
                            PlainTooltip(
                                modifier = Modifier
                                    .sizeIn(45.dp, 25.dp)
                                    .wrapContentWidth()
                            ) {
                                Text("%s".format(currentSeek.formatDate()))
                            }
                        },
                        interactionSource = interactionSource
                    ) {
                        Box(
                            modifier = Modifier
                                .size(14.dp)
                                .background(color = lego_design_color_background_white, shape = CircleShape)
                        )
                    }
                },
                track = {
                    SliderDefaults.Track(
                        colors = SliderDefaults.colors(
                            activeTrackColor = lego_design_color_background_white,
                            inactiveTrackColor = lego_design_color_background_gray_4.copy(alpha = .5f)
                        ),
                        sliderState = it,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(4.dp)
                    )
                },
                interactionSource = interactionSource,
                modifier = Modifier
                    .weight(1f)
                    .height(4.dp),
            )

            /* 总时间 */
            LegoText(
                text = if (0L == totalSeek) "00:00" else totalSeek.formatDate(),
                attribute = lego_design_label_06_400,
                color = lego_design_color_text_icon_white_1
            )

            val playbackState by remember { commodityMaterialViewModel.playbackState }

            LaunchedEffect(playbackState) {
                while (PlayStatus.PLAYING == playbackState) {
                    if (!inDragging) {
                        currentSeek = exoPlayer.currentPosition
                    }
                    totalSeek = exoPlayer.duration

                    delay(1000L)
                }
            }
        }
    }
}

/**
 * 将秒转化为 "00:00:00" 格式的时间
 */
fun Long.formatDate(): String {
    return when (this) {
        in 0L..60000L -> {
            val second = this / 1000
            String.format("00:%s", second.let { if (it < 10) "0$it" else "$it" })
        }

        in 60000L..3600000L -> {
            val minute = this / 1000 / 60
            val second = (this - (minute * 1000 * 60)) / 1000
            String.format("%s:%s", minute.let { if (it < 10) "0$it" else "$it" }, second.let { if (it < 10) "0$it" else "$it" })
        }

        else -> {
            ""
        }
    }
}

/**
 * 高斯模糊背景大图组件
 */
@Composable
private fun GaussianBlurMaskComponent(
    modifier: Modifier = Modifier,
    mediaEntity: MediaEntity,
) {
    Box(
        modifier = modifier
            .fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        /* 高斯模糊效果 */
        Box(
            Modifier
                .fillMaxSize()
                .background(color = Color.White)
                .graphicsLayer {
                    renderEffect = BlurEffect(
                        radiusX = 250f,
                        radiusY = 250f,
                        edgeTreatment = TileMode.Decal
                    )
                }
        ) {
            LegoImage(
                model = mediaEntity.mediaUrl,
                modifier = Modifier
                    .padding(bottom = 24.dp)
                    .fillMaxSize()
                    .align(Alignment.Center)
                    .graphicsLayer {
                        alpha = .4f
                    },
                contentScale = ContentScale.Fit,
            )
        }

        /* 前景图 */
        LegoAutoFillImage(
            model = mediaEntity.mediaUrl,
            modifier = Modifier
                .width(160.dp.actualWidth())
                .aspectRatio(160f / 240f)
                .align(Alignment.Center)
                .background(color = Color.White),
        )
    }
}

/**
 * 纹理背景组件
 */
@Composable
private fun TextureShaderComponent(
    modifier: Modifier = Modifier,
    mediaEntity: MediaEntity,
    textureShaderViewModel: TextureShaderViewModel = viewModel(),
    commodityMaterialViewModel: CommodityMaterialViewModel = viewModel(),
) {
    Box(
        modifier = modifier
            .fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        LaunchedEffect(Unit) {
            textureShaderViewModel.calculateThemeColor(mediaEntity.mediaUrl)
        }

        val themeColor by remember { textureShaderViewModel.themeColor }

        /* 背景纹理 */
        Box(
            Modifier
                .fillMaxSize()
                .background(color = themeColor)
        ) {
            LegoImage(
                model = "https://fts.sisyphe.cn/resources/image/goods_detail_book_bg.png",
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .matchParentSize()
                    .align(Alignment.Center),
            )
        }

        val spuType by remember { commodityMaterialViewModel.spuType }

        /* 前景图 */
        LegoAutoFillImage(
            model = mediaEntity.mediaUrl,
            placeholder = painterResource(R.mipmap.lib_framework_pld_product),
            error = painterResource(R.mipmap.lib_framework_pld_product),
            modifier = Modifier
                .width(width = if (3 == spuType) 240.dp.actualWidth() else 160.dp.actualWidth())
                .aspectRatio(ratio = if (3 == spuType) 1f else 160f / 240f)
                .align(Alignment.Center)
                .background(color = Color.White, shape = RoundedCornerShape(size = if (3 == spuType) 12.dp else 0.dp))
                .clip(shape = RoundedCornerShape(size = if (3 == spuType) 12.dp else 0.dp)),
        )
    }
}

class TextureShaderViewModel(application: Application) : AndroidViewModel(application) {

    private val paletteColorDao by lazy { paletteColorDao(application) }
    
    val themeColor = mutableStateOf(paletteColorTemplateList[PaletteColorTable.PaletteColorEnum.DEFAULT]!!)

    /**
     * 计算主题色
     */
    fun calculateThemeColor(imageUrl: String) {
        viewModelScope.launch(Dispatchers.IO) {
            if (0 == paletteColorDao.count(imageUrl)) {
                val paletteColor = imageUrl.getThemeColorTemplate()
                themeColor.value = paletteColor.second
                paletteColorDao.insert(
                    PaletteColorTable(
                        remoteUrl = imageUrl,
                        paletteColorEnum = paletteColor.first
                    )
                )
            } else {
                /* 如果缓存中有则直接取出来使用，不再启动图片下载，节省流量和加快时间，以空间换时间 */
                val paletteColorTable = paletteColorDao.query(imageUrl)
                themeColor.value = paletteColorTemplateList[paletteColorTable?.paletteColorEnum ?: PaletteColorTable.PaletteColorEnum.DEFAULT]!!

                /* 更新数据库使用时间和使用次数，用于后续Lru清除 */
                if (null != paletteColorTable) {
                    paletteColorDao.update(
                        paletteColorTable.copy(
                            lastUseTime = Date(),
                            useCount = paletteColorTable.useCount + 1
                        )
                    )
                }
            }
        }
    }
}

/**
 * 根据远程图片链接提取图片的主题色然后映射到本地的对应色
 */
private suspend fun String.getThemeColorTemplate(): Pair<PaletteColorTable.PaletteColorEnum, Color> {
    val paletteColor: Pair<PaletteColorTable.PaletteColorEnum, Color>
    if ((this.startsWith("http://") || this.startsWith("https://"))) {
        withContext(Dispatchers.Default) {
            val bitmap = this@getThemeColorTemplate.convertToBitmap()
            if (null != bitmap) {
                val palette = Palette.from(bitmap).generate()
                val hslColor = palette.dominantSwatch?.hsl
                if (null != hslColor && 3 == hslColor.size) {
                    val hue = hslColor[0]
                    val saturation = hslColor[1]
                    val lightness = hslColor[2]

                    val condition = saturation >= 0.05f && lightness >= 0.08f
                    when {
                        (hue in 0f..18f || hue in 339f..360f) && condition -> {
                            withContext(Dispatchers.Main) {
                                paletteColor = PaletteColorTable.PaletteColorEnum.A to paletteColorTemplateList[PaletteColorTable.PaletteColorEnum.A]!!
                            }
                        }

                        (hue in 19f..36f) && condition -> {
                            withContext(Dispatchers.Main) {
                                paletteColor = PaletteColorTable.PaletteColorEnum.B to paletteColorTemplateList[PaletteColorTable.PaletteColorEnum.B]!!
                            }
                        }

                        (hue in 37f..58f) && condition -> {
                            withContext(Dispatchers.Main) {
                                paletteColor = PaletteColorTable.PaletteColorEnum.C to paletteColorTemplateList[PaletteColorTable.PaletteColorEnum.C]!!
                            }
                        }

                        (hue in 59f..85f) && condition -> {
                            withContext(Dispatchers.Main) {
                                paletteColor = PaletteColorTable.PaletteColorEnum.D to paletteColorTemplateList[PaletteColorTable.PaletteColorEnum.D]!!
                            }
                        }

                        (hue in 86f..129f) && condition -> {
                            withContext(Dispatchers.Main) {
                                paletteColor = PaletteColorTable.PaletteColorEnum.E to paletteColorTemplateList[PaletteColorTable.PaletteColorEnum.E]!!
                            }
                        }

                        (hue in 130f..165f) && condition -> {
                            withContext(Dispatchers.Main) {
                                paletteColor = PaletteColorTable.PaletteColorEnum.F to paletteColorTemplateList[PaletteColorTable.PaletteColorEnum.F]!!
                            }
                        }

                        (hue in 166f..190f) && condition -> {
                            withContext(Dispatchers.Main) {
                                paletteColor = PaletteColorTable.PaletteColorEnum.G to paletteColorTemplateList[PaletteColorTable.PaletteColorEnum.G]!!
                            }
                        }

                        (hue in 191f..215f) && condition -> {
                            withContext(Dispatchers.Main) {
                                paletteColor = PaletteColorTable.PaletteColorEnum.H to paletteColorTemplateList[PaletteColorTable.PaletteColorEnum.H]!!
                            }
                        }

                        (hue in 216f..248f) && condition -> {
                            withContext(Dispatchers.Main) {
                                paletteColor = PaletteColorTable.PaletteColorEnum.I to paletteColorTemplateList[PaletteColorTable.PaletteColorEnum.I]!!
                            }
                        }

                        (hue in 249f..338f) && condition -> {
                            withContext(Dispatchers.Main) {
                                paletteColor = PaletteColorTable.PaletteColorEnum.J to paletteColorTemplateList[PaletteColorTable.PaletteColorEnum.J]!!
                            }
                        }

                        else -> {
                            withContext(Dispatchers.Main) {
                                paletteColor = PaletteColorTable.PaletteColorEnum.DEFAULT to paletteColorTemplateList[PaletteColorTable.PaletteColorEnum.DEFAULT]!!
                            }
                        }
                    }
                } else {
                    withContext(Dispatchers.Main) {
                        paletteColor = PaletteColorTable.PaletteColorEnum.DEFAULT to paletteColorTemplateList[PaletteColorTable.PaletteColorEnum.DEFAULT]!!
                    }
                }
            } else {
                withContext(Dispatchers.Main) {
                    paletteColor = PaletteColorTable.PaletteColorEnum.DEFAULT to paletteColorTemplateList[PaletteColorTable.PaletteColorEnum.DEFAULT]!!
                }
            }
        }
    } else {
        withContext(Dispatchers.Main) {
            paletteColor = PaletteColorTable.PaletteColorEnum.DEFAULT to paletteColorTemplateList[PaletteColorTable.PaletteColorEnum.DEFAULT]!!
        }
    }
    return paletteColor
}

private val paletteColorTemplateList by lazy {
    mapOf(
        PaletteColorTable.PaletteColorEnum.A to Color(0xFFFFF1F0),
        PaletteColorTable.PaletteColorEnum.B to Color(0xFFFFF2E8),
        PaletteColorTable.PaletteColorEnum.C to Color(0xFFFFF7E6),
        PaletteColorTable.PaletteColorEnum.D to Color(0xFFFEFFE6),
        PaletteColorTable.PaletteColorEnum.E to Color(0xFFF6FFED),
        PaletteColorTable.PaletteColorEnum.F to Color(0xFFE8FFEF),
        PaletteColorTable.PaletteColorEnum.G to Color(0xFFE6FFFB),
        PaletteColorTable.PaletteColorEnum.H to Color(0xFFE6F7FF),
        PaletteColorTable.PaletteColorEnum.I to Color(0xFFF0F5FF),
        PaletteColorTable.PaletteColorEnum.J to Color(0xFFFFF0F7),
        PaletteColorTable.PaletteColorEnum.DEFAULT to Color(0xFFFAFAFA),
    )
}