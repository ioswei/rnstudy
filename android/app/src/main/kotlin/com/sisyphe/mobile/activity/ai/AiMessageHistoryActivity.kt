package com.sisyphe.mobile.activity.ai

import android.os.Bundle
import android.util.Log
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import com.alibaba.android.arouter.facade.annotation.Autowired
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.lego.LegoSkeleton
import com.lego.LegoSwitchBar
import com.lego.basic.LegoText
import com.lego.design.Lego
import com.lego.design.lego_design_color_line_gray_2
import com.lego.design.lego_design_color_text_icon_black_1
import com.lego.design.lego_design_color_text_icon_black_2
import com.lego.design.lego_design_color_text_icon_black_3
import com.lego.design.lego_design_color_text_icon_black_4
import com.lego.design.lego_design_color_text_icon_white_1
import com.lego.design.lego_design_label_02_400
import com.lego.design.lego_design_label_02_500
import com.lego.design.lego_design_label_03_400
import com.lego.design.lego_design_spacing_m
import com.lego.design.lego_design_spacing_s
import com.lego.design.lego_design_spacing_xs
import com.lego.design.lego_design_spacing_xxs
import com.lego.design.lego_design_title_03_500
import com.lego.modifier.clickableNoInteraction
import com.poseidon.Poseidon
import com.sisyphe.framework.actualWidth
import com.sisyphe.framework.setStatusBarColor
import com.sisyphe.framework.statusBarLightMode
import com.sisyphe.framework.utils.VibratorUtils
import com.sisyphe.mobile.R
import com.sisyphe.mobile.activity.ai.event.CloseAiConversationEvent
import com.sisyphe.mobile.activity.ai.event.ConversationListChangedEvent
import com.sisyphe.mobile.activity.ai.viewModel.AiMessageSnapshotViewModel
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import kotlinx.coroutines.delay
import org.greenrobot.eventbus.EventBus


/**
 * ai 历史记录
 */
@Route(path = Router.ActivityScope.aiMessageHistoryActivity, name = "ai聊天历史记录")
class AiMessageHistoryActivity : AppCompatActivity() {

    private val aiMessageSnapshotViewModel: AiMessageSnapshotViewModel by viewModels()

    @Autowired(name = CommonConstant.BundleKey.UUID)
    lateinit var uuid: String


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setStatusBarColor(android.R.color.white)
        statusBarLightMode()

        ARouter.getInstance().inject(this)

        setContent {
            MaterialTheme(colorScheme = lightColorScheme(background = Color.White)) {
                Surface(contentColor = Color.White) {
                    var isShowAlertView by remember { mutableStateOf(false) }
                    var position by remember { mutableStateOf(Offset.Zero) }
                    val conversationList = remember { aiMessageSnapshotViewModel.conversationList }
                    val isRequestData = remember { aiMessageSnapshotViewModel.isRequestData }
                    val isShowKeyboard = Poseidon.getBoolean(CommonConstant.SpKey.AI_IS_SHOW_KEYBOARD, true)
                    aiMessageSnapshotViewModel.isDefaultShowKeyboard.value = isShowKeyboard

                    val isFinishHistoryActivity = remember {
                        aiMessageSnapshotViewModel.isFinishHistoryActivity
                    }

                    Scaffold(
                        topBar = {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(44.dp),
                                contentAlignment = Alignment.CenterStart
                            ) {

                                Icon(
                                    imageVector = Lego.Default.ArrowLeft(),
                                    contentDescription = null,
                                    tint = lego_design_color_text_icon_black_1,
                                    modifier = Modifier
                                        .clickable {
                                            finish()
                                        }
                                        .padding(start = lego_design_spacing_m)
                                )

                                Box(
                                    modifier = Modifier.fillMaxSize(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    LegoText("历史记录", attribute = lego_design_title_03_500)
                                }
                            }
                        }
                    ) {

                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .pointerInput(Unit) {
                                    detectTapGestures(onPress = {
                                        if (isShowAlertView) {
                                            isShowAlertView = false
                                        }
                                    })
                                },
                            contentAlignment = Alignment.BottomCenter
                        ) {
                            if (conversationList.isNotEmpty()) {

                                val lazyListState = rememberLazyListState()

                                LazyColumn(
                                    state = lazyListState,
                                    contentPadding = PaddingValues(
                                        horizontal = lego_design_spacing_m,
                                        vertical = lego_design_spacing_s
                                    ),
                                    verticalArrangement = Arrangement.spacedBy(lego_design_spacing_s),
                                    modifier = Modifier
                                        .padding(it)
                                        .fillMaxSize()
                                ) {
                                    itemsIndexed(
                                        items = conversationList,
                                    ) { index, conversation ->
                                        var itemPosition by remember { mutableStateOf(Offset.Zero) }

                                        val context = LocalContext.current
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(
                                                lego_design_spacing_xs
                                            ),
                                            modifier = Modifier
                                                .background(
                                                    color = Color.White,
                                                    shape = RoundedCornerShape(4.dp)
                                                )
                                                .border(
                                                    width = .5.dp,
                                                    color = lego_design_color_line_gray_2,
                                                    shape = RoundedCornerShape(4.dp)
                                                )
                                                .padding(lego_design_spacing_s)
                                                .onGloballyPositioned { layoutCoordinates ->
                                                    itemPosition =
                                                        layoutCoordinates.positionInParent()
                                                }
                                                .pointerInput(Unit) {
                                                    detectTapGestures(
                                                        onLongPress = { offset ->
                                                            VibratorUtils.triggerHaptic(
                                                                context,
                                                                VibratorUtils.FeedbackLevel.MEDIUM
                                                            )

                                                            val absolutePosition = Offset(
                                                                x = offset.x,
                                                                y = itemPosition.y + offset.y
                                                            )
                                                            position = absolutePosition
                                                            aiMessageSnapshotViewModel.longClickConversationId.value =
                                                                conversationList[index].conversationId
                                                            isShowAlertView = true
                                                        },
                                                    ) {
                                                        if (isShowAlertView) {
                                                            isShowAlertView = false
                                                        } else {
                                                            EventBus
                                                                .getDefault()
                                                                .post(CloseAiConversationEvent(uuid))
//                                                            finish()
                                                            aiMessageSnapshotViewModel.getHistoryDetail(conversation.conversationId)
                                                        }
                                                    }
                                                }
                                                .animateItem(
                                                    fadeOutSpec = spring(stiffness = Spring.StiffnessMediumLow),
                                                )
                                        ) {
                                            Icon(
                                                imageVector = Lego.Default.Comment(),
                                                contentDescription = null,
                                                tint = lego_design_color_text_icon_black_1,
                                                modifier = Modifier.size(16.dp)
                                            )

                                            LegoText(
                                                text = conversation.title.ifEmpty { "新建对话" },
                                                attribute = lego_design_label_02_400,
                                                color = lego_design_color_text_icon_black_2,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.weight(1f)
                                            )

                                            LegoText(
                                                text = conversation.createTime,
                                                attribute = lego_design_label_03_400,
                                                color = lego_design_color_text_icon_black_4
                                            )
                                        }
                                    }

                                    item {
                                        if (conversationList.isNotEmpty()) {
                                            LegoText(
                                                text = "没有更多了",
                                                attribute = lego_design_label_03_400,
                                                color = lego_design_color_text_icon_black_3,
                                                textAlign = TextAlign.Center,
                                                modifier = Modifier
                                                    .padding(bottom = 120.dp)
                                                    .fillMaxWidth()
                                            )
                                        }
                                    }
                                }


                                // 监听滚动位置
                                LaunchedEffect(lazyListState) {
                                    snapshotFlow { lazyListState.firstVisibleItemIndex }
                                        .collect { index ->
                                            if (isShowAlertView) {
                                                isShowAlertView = false
                                            }
                                        }
                                }

                            } else {
                                if (!isRequestData.value) {
                                    LegoSkeleton(modifier = Modifier
                                        .fillMaxSize()
                                        .padding(top = 44.dp))
                                } else {
                                    val configure = LocalConfiguration.current
                                    Column(
                                        verticalArrangement = Arrangement.spacedBy(lego_design_spacing_m),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        modifier = Modifier
                                            .padding(top = configure.screenHeightDp.dp * .25f)
                                            .fillMaxWidth()
                                            .align(Alignment.TopCenter)
                                    ) {
                                        Image(
                                            painter = painterResource(com.sisyphe.framework.R.mipmap.lib_framework_v2_no_data),
                                            contentDescription = null,
                                            modifier = Modifier
                                        )
                                        LegoText(
                                            text = "暂无使用记录",
                                            attribute = lego_design_label_03_400,
                                            color = lego_design_color_text_icon_black_4
                                        )
                                    }
                                }
                            }


                            //底部键盘设置
                            keyBordSetting(aiMessageSnapshotViewModel)
                        }

                        LaunchedEffect(Unit) {
                            aiMessageSnapshotViewModel.getHistory()
                        }


                        LaunchedEffect(isFinishHistoryActivity.value) {
                            if (isFinishHistoryActivity.value) {
                                delay(1000)
                                finish()
                            }
                        }
                    }

                    AnimatedVisibility(
                        visible = isShowAlertView,
                        enter = fadeIn() + scaleIn(),
                        exit = fadeOut() + scaleOut()
                    ) {
                        val density = LocalDensity.current
                        Popup(
                            offset = IntOffset(
                                x = position.x.toInt(),
                                y = position.y.toInt() - with(density) { 33.dp.toPx().toInt() }
                            )
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Top
                            ) {
                                Column(
                                    verticalArrangement = Arrangement.Center,
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier
                                        .width(80.dp.actualWidth())
                                        .aspectRatio(80f / 66f)
                                        .background(
                                            color = Color(0xFF222222),
                                            shape = RoundedCornerShape(8.dp)
                                        )
                                        .clickable {
                                            if (isShowAlertView) {
                                                isShowAlertView = false
                                            }
                                            aiMessageSnapshotViewModel.deleteHistoryDetail()
                                        }
                                ) {
                                    Icon(
                                        imageVector = Lego.Line.Trash(),
                                        contentDescription = null,
                                        tint = lego_design_color_text_icon_white_1,
                                        modifier = Modifier
                                            .size(20.dp)
                                            .padding(bottom = lego_design_spacing_xxs / 2)
                                    )

                                    LegoText(
                                        text = "删除",
                                        attribute = lego_design_label_03_400,
                                        color = lego_design_color_text_icon_white_1,
                                        modifier = Modifier
                                            .padding(top = lego_design_spacing_xxs / 2)
                                    )
                                }

                                Image(
                                    imageVector = ImageVector.vectorResource(R.drawable.ic_ai_polygon),
                                    contentDescription = null,
                                    contentScale = ContentScale.FillBounds,
                                    modifier = Modifier
                                        .width(18.dp.actualWidth())
                                        .aspectRatio(18f / 12f)
                                )
                            }
                        }
                    }

                    LaunchedEffect(conversationList.size) {
                        EventBus.getDefault().post(ConversationListChangedEvent())
                    }


                }
            }
        }

    }

}

@Composable
fun keyBordSetting(aiMessageSnapshotViewModel: AiMessageSnapshotViewModel) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(108.dp),
        contentAlignment = Alignment.BottomCenter
    ) {

        //高斯模糊
        Box(
            Modifier
                .fillMaxSize()
                .background(color = Color(0xEBFFFFFF))
        )

        Box(
            Modifier
                .height(50.dp)
                .fillMaxWidth()
                .background(Color.White)
        )

        //底部键盘设置
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(lego_design_spacing_m)
                .border(
                    width = 1.dp,
                    color = lego_design_color_line_gray_2,
                    shape = RoundedCornerShape(8.dp)
                )
                .background(
                    color = Color.White, shape = RoundedCornerShape(8.dp)
                )
                .padding(12.dp)
                .clickableNoInteraction {
                    Log.d("clickableNoInteraction", "")
                }

        ) {

            LegoText("设置", attribute = lego_design_label_02_500)

            Spacer(modifier = Modifier.height(12.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Lego.Default.Keyboard(),
                    contentDescription = null,
                    tint = lego_design_color_text_icon_black_1,
                    modifier = Modifier
                        .width(16.dp)
                        .height(16.dp)
                )

                LegoText(
                    "启动时弹出键盘", modifier = Modifier
                        .weight(1f)
                        .padding(start = lego_design_spacing_xs),
                    attribute = lego_design_label_02_400
                )

                LegoSwitchBar(
                    switchIsOpen = aiMessageSnapshotViewModel.isDefaultShowKeyboard.value, block = {
                        Poseidon.putBoolean(CommonConstant.SpKey.AI_IS_SHOW_KEYBOARD, it)
                    })
            }
        }
    }
}


