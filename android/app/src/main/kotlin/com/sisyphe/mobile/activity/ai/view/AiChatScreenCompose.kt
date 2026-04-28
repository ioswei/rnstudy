package com.sisyphe.mobile.activity.ai.view

import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.lifecycle.viewmodel.compose.viewModel
import com.lego.design.lego_design_spacing_m
import com.sisyphe.gaea.pojo.request.ShopAroundProblemQueryRequest
import com.sisyphe.mobile.activity.ai.function.AiMessageItem
import com.sisyphe.mobile.activity.ai.viewModel.AiIntentViewModel
import com.sisyphe.mobile.activity.ai.viewModel.AiMessageViewModel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

/**
 * 消息页面
 */
@Composable
fun AiChatScreenCompose(
    aiMessageViewModel: AiMessageViewModel = viewModel(),
    aiIntentViewModel: AiIntentViewModel = viewModel(),
) {
    aiIntentViewModel.aiDefaultDynamicQuestionTag.observeAsState()
    aiIntentViewModel.aiDefaultDynamicQuestionStoreVisitTag.observeAsState()
    aiIntentViewModel.requestDynamicProblemQueryTag.observeAsState()
    val messageDataList = remember { aiMessageViewModel.messageDataList }
    val lazyListState = rememberLazyListState()

    val coroutineScope = rememberCoroutineScope()
    val inputBoxHeight = remember { mutableStateOf(0) }

    val isShowAlertView by remember {
        aiIntentViewModel.isShowChatCoverCompose
    }

    LaunchedEffect(inputBoxHeight.value) {
        lazyListState.animateScrollToItem(messageDataList.size)
    }


    Column(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                detectTapGestures(
                    onPress = {
                        isShowAlertView.isShowChatCoverCompose.value = false
                        aiIntentViewModel.isHideKeyBord.value = true
                    }
                )
            }
    ) {

        // 显示消息列表
        LazyColumn(
            state = lazyListState,
            verticalArrangement = Arrangement.spacedBy(lego_design_spacing_m),
            contentPadding = PaddingValues(
                start = lego_design_spacing_m,
                end = lego_design_spacing_m,
                top = lego_design_spacing_m,
                bottom = lego_design_spacing_m
            ),
            modifier = Modifier
                .weight(1f)
                .pointerInput(Unit) {
                    detectTapGestures(
                        onPress = {
                            aiMessageViewModel.fingerOnTheScreen.value = true
                        }
                    )
                },
        ) {

            items(messageDataList.size) { index ->
                Box(
                    modifier = Modifier.animateItem(),
                ) {
                    AiMessageItem(
                        messageDataList[index].also {
                            it.itemIndex = index
                        }
                    )
                }

            }
        }

        Spacer(modifier = Modifier.height(lego_design_spacing_m))

        Box(
            modifier = Modifier
                .onSizeChanged { inputBoxHeight.value = it.height }
        ) {
            AiInputView()
        }

    }

    //滑动到底部
    LaunchedEffect(key1 = aiMessageViewModel.isScrollToBottom.value) {
        // 当 gtpMessage 更新时，滚动到列表底部
        if (messageDataList.size > 0) {
            coroutineScope.launch {
                if (!aiMessageViewModel.fingerOnTheScreen.value) {
                    lazyListState.animateScrollToItem(messageDataList.size)
                }
            }
        }
    }

    //滑动到底部
    LaunchedEffect(key1 = aiIntentViewModel.isScrollNoAnimToBottom.value) {
        // 当 gtpMessage 更新时，滚动到列表底部
        if (messageDataList.size > 0) {
            coroutineScope.launch {
                lazyListState.scrollToItem(messageDataList.size)
            }
        }
    }

    //首次进入请求欢迎页数据
    LaunchedEffect(Unit) {
        if (aiIntentViewModel.comeFrom.value == "AI") {
            aiIntentViewModel.requestDynamicProblemQuestionForCompose()
        } else {
            if (aiIntentViewModel.comeFromShopAroundSpuCode.isEmpty()) {
                aiIntentViewModel.requestDynamicProblemQuestionStoreVisitForCompose()
            } else {
                aiIntentViewModel.requestDynamicProblemQueryForCompose(ShopAroundProblemQueryRequest(aiIntentViewModel.comeFromShopAroundSpuCode))
            }
        }
    }

    val inputClickType = remember { aiIntentViewModel.inputClickType }

    var lastScrollOffset by remember { mutableStateOf(0) }
    var isScrollingDown by remember { mutableStateOf(false) }
    //滑动到底部按钮显示逻辑
    LaunchedEffect(key1 = lazyListState) {
        snapshotFlow { lazyListState.layoutInfo }
            .collectLatest { layoutInfo ->
                val totalItemsCount = layoutInfo.totalItemsCount
                val visibleItems = layoutInfo.visibleItemsInfo
                val lastVisibleItemIndex = if (visibleItems.isNotEmpty()) {
                    visibleItems.last().index
                } else {
                    -1 // 如果没有可见项
                }

                //滑动到底部按钮显示逻辑 -没在屏幕底部
                if (lastVisibleItemIndex != totalItemsCount - 1 && inputClickType.value == 0) {
                    if (!aiIntentViewModel.isUserClickScrollToBottom.value) {
                        aiIntentViewModel.isScrollToBottom.value = true
                    }
                } else {
                    aiIntentViewModel.isScrollToBottom.value = false
                    aiIntentViewModel.isUserClickScrollToBottom.value = false
                }
                isShowAlertView.isShowChatCoverCompose.value = false

                val lastVisibleItem = visibleItems.lastOrNull()
                //是否已经滑动到底部
                aiIntentViewModel.isAtBottom.value = lastVisibleItem != null &&
                                lastVisibleItem.index == layoutInfo.totalItemsCount - 1 &&
                                lastVisibleItem.size + lastVisibleItem.offset <= layoutInfo.viewportEndOffset


                //只要屏幕是向上滑动，都不会触发自动滚动到底部,解决点击事件冲突问题
                val currentScrollOffset = lazyListState.firstVisibleItemScrollOffset
                isScrollingDown = currentScrollOffset >= lastScrollOffset
                aiMessageViewModel.isScrollingDown.value = isScrollingDown
                lastScrollOffset = currentScrollOffset

            }
    }

    val isAtBottom = remember { aiIntentViewModel.isAtBottom }


    // 当 isAtBottom 变化时触发逻辑
    LaunchedEffect(isAtBottom.value) {
        if (isAtBottom.value && aiMessageViewModel.fingerOnTheScreen.value && !aiMessageViewModel.gptMessageIsDone.value) {
            val currentScrollOffset = lazyListState.firstVisibleItemScrollOffset
            lastScrollOffset = currentScrollOffset
            if (isScrollingDown) {
                aiIntentViewModel.isAtBottom.value = false
                aiMessageViewModel.fingerOnTheScreen.value = false
            }
        }
    }

}
