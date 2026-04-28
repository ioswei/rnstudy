package com.sisyphe.culture

import android.app.Application
import android.content.Context
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.MediatorLiveData
import androidx.lifecycle.viewmodel.compose.viewModel
import coil3.compose.rememberAsyncImagePainter
import com.alibaba.android.arouter.facade.annotation.Autowired
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.gaea.ext.exec.entity.RemoteWrapResponse
import com.lego.basic.LegoText
import com.lego.component.LegoActionBar
import com.lego.design.Lego
import com.lego.design.lego_design_title_serif_03_600
import com.sensorsdata.analytics.android.sdk.util.NetworkUtils
import com.sisyphe.culture.event.RefreshSessionEvent
import com.sisyphe.framework.setStatusBarColor
import com.sisyphe.framework.statusBarLightMode
import com.sisyphe.gaea.pojo.response.CultureDetailResponse
import com.sisyphe.gaea.pojo.response.CultureSessionResponse
import com.sisyphe.mobile.R
import com.sisyphe.share.ShareNaviBarDialog
import com.sisyphe.share.bean.ShareEnum
import com.sisyphe.share.bean.ShareObject
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.PaletteEnum
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.convert
import com.sisyphe.toolkit.getThemeColorTemplate
import com.sisyphe.toolkit.urlDecode
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import org.greenrobot.eventbus.EventBus

@AndroidEntryPoint
@Route(path = Router.ActivityScope.cultureSessionDetail, name = "文化活动场次列表页")
class CultureSessionListActivity : AppCompatActivity() {

    private val sessionListCultureViewModel: SessionListCultureViewModel by viewModels()

    @Autowired(name = CommonConstant.BundleKey.SESSION_ID)
    lateinit var sessionId: String

    @Autowired(name = CommonConstant.BundleKey.SOURCE_FROM)
    @JvmField
    var isFromDetail: Boolean = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setStatusBarColor(android.R.color.white)
        statusBarLightMode()

        ARouter.getInstance().inject(this)

        setContent {
            sessionListCultureViewModel.tag.observeAsState()
            MaterialTheme {
                val isDeleted by remember { sessionListCultureViewModel.isDeleted }

                Scaffold(
                    topBar = {
                        if (!isDeleted) {
                            LegoActionBar(
                                title = "所有场次信息",
                                backgroundColor = Color.White,
                                navigationImageVector = Lego.Default.ArrowLeft(),
                                navigationClick = { finish() },
                                actions = {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxHeight()
                                            .aspectRatio(1f, true)
                                            .clickable(indication = null, interactionSource = remember { MutableInteractionSource() }) {
                                                invokeShare()
                                            },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(imageVector = Lego.Default.Share(), contentDescription = null)
                                    }
                                }
                            )
                        } else {
                            LegoActionBar(
                                title = "所有场次信息",
                                backgroundColor = Color.White,
                                navigationImageVector = Lego.Default.ArrowLeft(),
                                navigationClick = { finish() }
                            )
                        }
                    }
                ) {
                    val networkAvailableState by remember { sessionListCultureViewModel.isNetworkAvailable }
                    if (networkAvailableState) {
                        if (!isDeleted) {
                            MainView(modifier = Modifier.padding(it)) { _, activityId ->
                                if (isFromDetail) {
                                    EventBus.getDefault().post(RefreshSessionEvent(activityId = activityId, isScrollToTop = true))
                                    finish()
                                } else {
                                    ARouter.getInstance().build(Router.ActivityScope.cultureDetail)
                                        .withString(CommonConstant.BundleKey.ACTIVITY_ID, activityId)
                                        .navigation()
                                }
                            }
                        } else {
                            DeletedView(modifier = Modifier.padding(it), title = "该活动已删除，先看看别的吧")
                        }
                    } else {
                        val context = LocalContext.current
                        NetWorkErrorView(
                            modifier = Modifier.padding(it)
                        ) {
                            sessionListCultureViewModel.checkNetworkAvailable(context)
                            sessionListCultureViewModel.sessionListForCompose(sessionId)
                        }
                    }
                }
            }
        }
    }

    override fun onPostCreate(savedInstanceState: Bundle?) {
        super.onPostCreate(savedInstanceState)
        sessionListCultureViewModel.sessionListForCompose(sessionId)
    }

    override fun onResume() {
        super.onResume()
        sessionListCultureViewModel.checkNetworkAvailable(this)
    }

    private fun invokeShare() {
        ShareNaviBarDialog(sessionListCultureViewModel.getCultureSessionListShareObject(sessionId = sessionId), true, this) { type ->

        }.apply {
            isPosterShow = false
            open()
        }
    }
}

@Composable
private fun MainView(
    modifier: Modifier = Modifier,
    sessionListCultureViewModel: SessionListCultureViewModel = viewModel(),
    onClick: (Int, String) -> Unit
) {
    val sessionInfoState by remember { sessionListCultureViewModel.tourActivity }
    val sessionColorState by remember { sessionListCultureViewModel.sessionColor }

    sessionInfoState?.let {
        Column(modifier = modifier.background(color = Color.White)) {
            HeaderView(sessionColorState, it)

            val lazyListState = rememberLazyListState()
            val coroutineScope = rememberCoroutineScope()

            LazyColumn(
                state = lazyListState,
                contentPadding = PaddingValues(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                val activityList = it.activityInfoList
                val renderingStyleEnum = it.renderingStyleEnum

                if (CultureDetailResponse.RenderingStyle.SAME_CITY == renderingStyleEnum) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 24.dp, start = 16.dp)
                        ) {
                            val firstActivityInfo = try {
                                activityList.first()
                            } catch (e: NoSuchElementException) {
                                null
                            }

                            val startDate = try {
                                firstActivityInfo?.activityStartTime?.convert("yyyy年MM月dd日（EE）") ?: ""
                            } catch (e: Exception) {
                                ""
                            }
                            Row(modifier = Modifier.fillMaxWidth()) {
                                Text(text = firstActivityInfo?.areaCity ?: "")
                                Text(
                                    text = "|", modifier = Modifier
                                        .wrapContentWidth()
                                        .fillMaxHeight()
                                        .padding(start = 8.dp, end = 8.dp)
                                )
                                Text(text = startDate)
                            }
                        }
                    }
                }

                if (activityList.isNotEmpty()) {
                    val firstInProgressIndex =
                        activityList.indexOfFirst { CultureDetailResponse.ActivityStatus.IN_PROGRESS == it.activityStatus || CultureDetailResponse.ActivityStatus.NOT_START == it.activityStatus }
                    val targetIndex = if (-1 == firstInProgressIndex) {
                        0
                    } else {
                        firstInProgressIndex
                    }
                    coroutineScope.launch {
                        lazyListState.animateScrollToItem(index = targetIndex)
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(16.dp))
                }

                itemsIndexed(activityList) { index, bean ->
                    SessionItem(
                        modifier = Modifier.padding(bottom = 12.dp),
                        activityInfo = bean,
                        renderingStyleEnum = renderingStyleEnum,
                        isLast = activityList.lastIndex == index
                    ) {
                        onClick(index, bean.activityId)
                    }
                }

                if (5 < activityList.size) {
                    item {
                        Box(
                            contentAlignment = Alignment.Center, modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 30.dp, bottom = 20.dp)
                        ) {
                            Text(text = "- 到底了 -", fontSize = 12.sp, color = Color(0xFF999999))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HeaderView(sessionColorState: Brush, sessionInfoState: CultureDetailResponse.CultureInfoBean.TourActivity) {
    Box(
        modifier = Modifier
            .background(brush = sessionColorState)
            .fillMaxWidth()
            .height(193.dp)
    ) {
        Image(
            painter = painterResource(id = R.mipmap.lib_culture_ic_session_list_header_bg),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(), contentScale = ContentScale.FillBounds
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(43.dp)
                .background(color = Color.White, shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
                .align(Alignment.BottomCenter)
        )

        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(start = 16.dp, top = 24.dp, end = 16.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(width = 114.dp, height = 170.dp)
                    .padding(bottom = 0.dp)
                    .border(width = 0.5.dp, color = Color.White)
            ) {
                Image(
                    painter = rememberAsyncImagePainter(model = sessionInfoState.imgUrl),
                    contentDescription = null,
                    contentScale = ContentScale.FillBounds,
                    modifier = Modifier.fillMaxSize()
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(start = 14.dp, bottom = 54.dp)
            ) {
                LegoText(
                    text = sessionInfoState.tourActivityName,
                    attribute = lego_design_title_serif_03_600,
                    color = Color.White,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    letterSpacing = .5.sp
                )
                Text(
                    text = sessionInfoState.description,
                    fontSize = 14.sp,
                    color = Color(0xFFE4E4E4),
                    modifier = Modifier
                        .fillMaxHeight()
                        .padding(top = 0.dp),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    letterSpacing = 0.sp
                )
            }
        }
    }
}

@Composable
private fun SessionItem(
    modifier: Modifier = Modifier,
    activityInfo: CultureDetailResponse.CultureInfoBean.TourActivity.ActivityInfo,
    renderingStyleEnum: CultureDetailResponse.RenderingStyle,
    isLast: Boolean = false,
    onClick: () -> Unit
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(indication = null, interactionSource = remember { MutableInteractionSource() }) {
                onClick()
            },
    ) {

        val content = if (CultureDetailResponse.RenderingStyle.DIFFERENT == renderingStyleEnum) {
            activityInfo.activityStartTime.convert(format = "M月d日") to activityInfo.activityStartTime.convert(format = "EE")
        } else if (CultureDetailResponse.RenderingStyle.SAME_CITY == renderingStyleEnum) {
            activityInfo.activityStartTime.convert(format = "HH:mm") to activityInfo.activityEndTime.convert(format = "HH:mm")
        } else {
            "" to ""
        }

        SessionItemCalendarView(
            renderingStyleEnum = renderingStyleEnum,
            topContent = content.first,
            bottomContent = content.second,
            isExpired = activityInfo.activityStatus == CultureDetailResponse.ActivityStatus.OVER
        )

        Column(
            modifier = Modifier
                .fillMaxHeight()
                .padding(start = 12.dp)
                .align(Alignment.Top)
        ) {
            val dateColor = if (CultureDetailResponse.ActivityStatus.OVER == activityInfo.activityStatus) {
                Color(0xFF999999)
            } else {
                Color.Black
            }

            if (CultureDetailResponse.RenderingStyle.DIFFERENT == renderingStyleEnum) {
                Text(
                    text = activityInfo.areaCity,
                    fontSize = 14.sp,
                    color = dateColor,
                    style = TextStyle(fontWeight = FontWeight.Medium),
                    modifier = Modifier
                )
            } else {
                Text(
                    text = activityInfo.activitySecondaryTitle,
                    fontSize = 14.sp,
                    color = dateColor,
                    style = TextStyle(fontWeight = FontWeight.Medium),
                    modifier = Modifier
                )
            }

            if (CultureDetailResponse.RenderingStyle.DIFFERENT == renderingStyleEnum) {
                Text(
                    text = String.format("%s-%s", activityInfo.activityStartTime.convert("yyyy年M月d日 HH:mm"), activityInfo.activityEndTime.convert("HH:mm")),
                    fontSize = 12.sp,
                    color = dateColor,
                    modifier = Modifier.padding(top = 8.dp),
                    style = TextStyle(fontWeight = FontWeight.Medium),
                    letterSpacing = (-0.2).sp
                )
            }

            val stationName = activityInfo.stationName
            if (stationName.isNotEmpty()) {
                Text(
                    text = stationName,
                    modifier = Modifier.padding(top = 4.dp),
                    fontSize = 12.sp,
                    color = dateColor,
                    style = TextStyle(fontWeight = FontWeight.Medium)
                )
            }

            val addressColor = if (CultureDetailResponse.ActivityStatus.OVER == activityInfo.activityStatus) {
                Color(0xFF999999)
            } else {
                Color(0xFF7A7A7A)
            }

            Text(
                text = activityInfo.addressDetail,
                fontSize = 12.sp,
                color = addressColor,
                modifier = Modifier.padding(top = 4.dp, end = 8.dp),
                letterSpacing = (-0.2).sp,
                maxLines = 2,
                style = TextStyle(fontWeight = FontWeight.Normal),
                overflow = TextOverflow.Ellipsis
            )

            if (!isLast) {
                Box(modifier = Modifier.padding(top = 16.dp)) {
                    Spacer(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(0.5.dp)
                            .background(color = Color(0xFFE6E6E6))
                    )
                }
            }
        }
    }
}

/**
 * 无网络 View
 */
@Composable
private fun NetWorkErrorView(modifier: Modifier = Modifier, onClick: () -> Unit) {
    Box(modifier = modifier.fillMaxSize()) {
        Column(modifier = Modifier.align(Alignment.Center)) {
            Image(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 18.dp),
                painter = painterResource(id = com.sisyphe.framework.R.mipmap.lib_framework_v2_net_failed),
                contentDescription = null,
                contentScale = ContentScale.Inside
            )
            Text(
                text = "网络连接不顺畅，请检查网络",
                fontSize = 14.sp,
                color = Color(0x40000000),
                textAlign = TextAlign.Center,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )
            Box(
                modifier = Modifier
                    .padding(top = 8.dp)
                    .border(width = 1.dp, color = Color(0x40000000), shape = RoundedCornerShape(4.dp))
                    .align(Alignment.CenterHorizontally),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "刷新", fontSize = 14.sp, color = Color(0x40000000),
                    modifier = Modifier
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                        .clickable(onClick = onClick)
                )
            }
        }
    }
}

@Composable
private fun DeletedView(modifier: Modifier = Modifier, title: String) {
    Box(modifier = modifier.fillMaxSize()) {
        Column(modifier = Modifier.align(Alignment.Center)) {
            Image(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 18.dp),
                painter = painterResource(id = com.sisyphe.framework.R.mipmap.lib_framework_v2_no_data),
                contentDescription = null,
                contentScale = ContentScale.Inside
            )
            Text(
                text = title,
                fontSize = 14.sp,
                color = Color(0x40000000),
                textAlign = TextAlign.Center,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )
        }
    }
}

internal class SessionListCultureViewModel(application: Application) : com.gaea.viewModel.CultureViewModel(application) {

    val isNetworkAvailable = mutableStateOf(true)

    /**
     * 检查网络是否可用
     */
    fun checkNetworkAvailable(context: Context) {
        isNetworkAvailable.value = NetworkUtils.isNetworkAvailable(context)
    }

    val tourActivity = mutableStateOf<CultureDetailResponse.CultureInfoBean.TourActivity?>(null)

    val isDeleted = mutableStateOf(false)

    val sessionColor = mutableStateOf(
        Brush.linearGradient(
            colors = listOf(Color(0xFF000000), Color(0xFFFFFFFF)),
            start = Offset(0F, Float.POSITIVE_INFINITY),
            end = Offset(Float.POSITIVE_INFINITY, 0f)
        )
    )

    private val colorType = mutableIntStateOf(0)

    val tag = MediatorLiveData<RemoteWrapResponse<CultureSessionResponse>>().apply {
        addSource(sessionListOfLiveData) { response ->
            when (response) {
                is RemoteWrapResponse.Error -> {
                    isDeleted.value = true
                }

                is RemoteWrapResponse.Success -> {
                    val data = response.response?.data
                    tourActivity.value = data

                    data?.imgUrl.getThemeColorTemplate { palette ->
                        when (palette) {
                            PaletteEnum.RED -> {
                                colorType.intValue = 1
                                sessionColor.value = Brush.linearGradient(
                                    colors = listOf(Color(0xFF2E0101), Color(0xFF472102)),
                                    start = Offset(0F, Float.POSITIVE_INFINITY),
                                    end = Offset(Float.POSITIVE_INFINITY, 0f)
                                )
                            }

                            PaletteEnum.YELLOW -> {
                                colorType.intValue = 2
                                sessionColor.value = Brush.linearGradient(
                                    colors = listOf(Color(0xFF32220B), Color(0xFF574400)),
                                    start = Offset(0F, Float.POSITIVE_INFINITY),
                                    end = Offset(Float.POSITIVE_INFINITY, 0f)
                                )
                            }

                            PaletteEnum.BLUE -> {
                                colorType.intValue = 3
                                sessionColor.value = Brush.linearGradient(
                                    colors = listOf(Color(0xFF1D2900), Color(0xFF021400)),
                                    start = Offset(0F, Float.POSITIVE_INFINITY),
                                    end = Offset(Float.POSITIVE_INFINITY, 0f)
                                )
                            }

                            PaletteEnum.GREEN -> {
                                colorType.intValue = 4
                                sessionColor.value = Brush.linearGradient(
                                    colors = listOf(Color(0xFF001C24), Color(0xFF13001F)),
                                    start = Offset(0F, Float.POSITIVE_INFINITY),
                                    end = Offset(Float.POSITIVE_INFINITY, 0f)
                                )
                            }

                            PaletteEnum.PURPLE -> {
                                colorType.intValue = 5
                                sessionColor.value = Brush.linearGradient(
                                    colors = listOf(Color(0xFF13001F), Color(0xFF000000)),
                                    start = Offset(0F, Float.POSITIVE_INFINITY),
                                    end = Offset(Float.POSITIVE_INFINITY, 0f)
                                )
                            }

                            else -> {
                                colorType.intValue = 0
                                sessionColor.value = Brush.linearGradient(
                                    colors = listOf(Color(0xFF000000), Color(0xFFFFFFFF)),
                                    start = Offset(0F, Float.POSITIVE_INFINITY),
                                    end = Offset(Float.POSITIVE_INFINITY, 0f)
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    /**
     * 活动集合页的分享
     */
    fun getCultureSessionListShareObject(sessionId: String): ShareObject {
        //处理分享链接
        val title = tourActivity.value?.tourActivityName
        val desc = tourActivity.value?.description
        val coverUrl = tourActivity.value?.imgUrl
        var shareUrl = tourActivity.value?.tourActivityShareUrl

        if (true == shareUrl?.isNotEmpty()) {
            shareUrl = shareUrl.urlDecode()
        }
        val linkObject = ShareObject.LinkObject(
            wechatTitle = title,
            momentsTitle = title,
            weiboTitle = title,
            desc = desc,
            linkUrl = "${shareUrl}&colorType=${colorType.intValue}",
            coverUrl = coverUrl
        )

        val normalObject = ShareObject.NormalObject(
            title = title,
            desc = desc,
            coverUrl = coverUrl,
            bitmaps = null,
            imageUrls = null,
            authorPress = null,
            posterType = ShareEnum.PosterType.MARKETING
        )

        val cultureDetailObject = ShareObject.CultureDetailObject(
            type = 1,
            activityId = sessionId,
            title = String.format("%s", title),
            description = desc,
            avatarUrl = coverUrl,
        )

        val personalLetterObj = ShareObject.PersonalLetterObject(type = ShareObject.MessageType.Culture, cultureDetailObject = cultureDetailObject)

        return ShareObject(
            stype = ShareEnum.SourceType.MARKETING,
            qrUrl = null,
            linkUrl = null,
            normalObject = normalObject,
            marketingObject = null,
            commentObject = null,
            userObject = null,
            linkObject = linkObject,
            personalLetterObject = personalLetterObj
        )
    }

}