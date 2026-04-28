package com.sisyphe.mobile.component

import LegoRefreshLayoutState
import android.annotation.SuppressLint
import android.app.Application
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.MediatorLiveData
import com.gaea.viewModel.AnimeViewModel
import com.lego.basic.LegoText
import com.lego.design.lego_design_color_text_icon_black_1
import com.lego.design.lego_design_color_text_icon_black_3
import com.lego.design.lego_design_label_02_400
import com.lego.design.lego_design_spacing_l
import com.lego.design.lego_design_spacing_m
import com.sisyphe.framework.R
import com.sisyphe.gaea.pojo.request.AnimeDoingsRequest
import com.sisyphe.gaea.pojo.response.AnimeDoings
import kotlinx.coroutines.launch

/**
 * @param tabSwitch
 * @param tabPage
 */
@Composable
internal fun AnimeDoingsScaffold(
    modifier: Modifier = Modifier,
    tabSwitch: @Composable () -> Unit,
    tabPage: @Composable () -> Unit,
) {
    Column(modifier = modifier) {
        tabSwitch()
        tabPage()
    }
}


@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun AnimeDoingsBodyComponent(
    modifier: Modifier = Modifier,
    animeDoingsViewModel: AnimeDoingsViewModel,
) {
    val pages = mutableListOf(DoingsType.Doing, DoingsType.Done)
    val pagerState = rememberPagerState(pageCount = { pages.size })

    AnimeDoingsScaffold(
        modifier = modifier, tabSwitch = {
            TabSwitch(pages = pages, pagerState = pagerState)
        }, tabPage = {
            TabPage(pages = pages, pagerState = pagerState, animeDoingsViewModel)
        }
    )
}

@OptIn(ExperimentalFoundationApi::class)
@SuppressLint("UnrememberedMutableState")
@Composable
private fun TabSwitch(pages: MutableList<DoingsType>, pagerState: PagerState) {
    val coroutineScope = rememberCoroutineScope()
    Column {
        Row(modifier = Modifier.padding(vertical = 4.dp)) {
            pages.forEachIndexed { index, type ->
                Text(
                    fontSize = 14.sp,
                    text = type.title,
                    color = if (pagerState.currentPage == index) lego_design_color_text_icon_black_1 else lego_design_color_text_icon_black_3,
                    fontWeight = if (pagerState.currentPage == index) FontWeight.Bold else FontWeight.Normal,
                    modifier = Modifier
                        .height(lego_design_spacing_l)
                        .padding(start = 14.dp)
                        .clickable(
                            //去掉默认的点击效果
                            indication = null, interactionSource = remember { MutableInteractionSource() }
                        ) {
                            coroutineScope.launch {
                                // 同步 HorizontalPager 的状态
                                pagerState.animateScrollToPage(index)
                            }
                        })
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@SuppressLint("UnrememberedMutableState")
@Composable
private fun TabPage(
    pages: MutableList<DoingsType>,
    pagerState: PagerState,
    animeDoingsViewModel: AnimeDoingsViewModel,
) {
    animeDoingsViewModel.tagDoings.observeAsState()
    animeDoingsViewModel.tagDone.observeAsState()


    HorizontalPager(state = pagerState, userScrollEnabled = false) { page ->

        when (pages[page % pages.size]) {
            DoingsType.Doing -> {
                //进行中
                if (animeDoingsViewModel.doingList.isNotEmpty()) {
                    AnimeDoingsPageBodyComponent(animeDoingsViewModel = animeDoingsViewModel, tab = DoingsType.Doing)
                } else if (animeDoingsViewModel.isDoingsEmpty.value) {
                    //空页面
                    EmptyPage()
                } else {
                    //骨架屏
                    LoadingPage()
                }
            }

            DoingsType.Done -> {
                //已结束
                if (animeDoingsViewModel.doneList.isNotEmpty()) {
                    AnimeDoingsPageBodyComponent(animeDoingsViewModel = animeDoingsViewModel, tab = DoingsType.Done)
                } else if (animeDoingsViewModel.isDoneEmpty.value) {
                    //空页面
                    EmptyPage()
                } else {
                    //骨架屏
                    LoadingPage()
                }

            }
        }
    }
}

/**
 * Loading页面
 */
@Composable
private fun LoadingPage() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .fillMaxHeight()
    ) {
        Column(modifier = Modifier.align(Alignment.Center)) {
            //加载框
            CircularProgressIndicator(
                color = lego_design_color_text_icon_black_3,
                strokeWidth = 1.dp,
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .width(19.5.dp)
                    .height(19.5.dp)
            )
            Spacer(modifier = Modifier.height(lego_design_spacing_m))
            //加载文字
            LegoText(
                modifier = Modifier.align(Alignment.CenterHorizontally),
                text = "加载中",
                attribute = lego_design_label_02_400,
                color = lego_design_color_text_icon_black_3
            )
        }
    }
}


/**
 * 空页面
 */
@Composable
private fun EmptyPage() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .fillMaxHeight()
    ) {
        Column(modifier = Modifier.align(Alignment.Center)) {
            //加载框
            Image(painter = painterResource(id = R.mipmap.lib_framework_v2_no_data), contentDescription = null)
            Spacer(modifier = Modifier.height(lego_design_spacing_m))
            //加载文字
            LegoText(
                modifier = Modifier.align(Alignment.CenterHorizontally),
                text = "暂无内容，先看看别的吧",
                attribute = lego_design_label_02_400,
                color = lego_design_color_text_icon_black_3
            )
        }
    }
}

internal class AnimeDoingsViewModel(application: Application) : AnimeViewModel(application) {

    private val animeDoingsRequest = AnimeDoingsRequest(pageNum = 1, status = 0)
    private val animeDoneRequest = AnimeDoingsRequest(pageNum = 1, status = 1)

    //接口请求状态状态
    val isDoingsRequestRunning = mutableStateOf(false)
    val isDoneRequestRunning = mutableStateOf(false)

    //是否还有更多
    val isDoingsNoLoadMore = mutableStateOf(true)
    val isDoneNoLoadMore = mutableStateOf(true)

    //空页面状态
    val isDoingsEmpty = mutableStateOf(false)
    val isDoneEmpty = mutableStateOf(false)

    var refreshState: LegoRefreshLayoutState? = null

    /**
     * 刷新请求
     */
    fun refreshRequest(tab: DoingsType? = null) {
        when (tab) {
            DoingsType.Doing -> {
                isDoingsRequestRunning.value = true
                doAnimeDoingsFeedListForCompose(animeDoingsRequest.apply { pageNum = 1 })
            }

            DoingsType.Done -> {
                isDoneRequestRunning.value = true
                doAnimeDoneFeedListForCompose(animeDoneRequest.apply { pageNum = 1 })
            }

            else -> {
                isDoingsRequestRunning.value = true
                isDoneRequestRunning.value = true
                doAnimeDoingsFeedListForCompose(animeDoingsRequest.apply { pageNum = 1 })
                doAnimeDoneFeedListForCompose(animeDoneRequest.apply { pageNum = 1 })
            }
        }
    }

    /**
     * 加载更多请求
     */
    fun loadMoreRequest(tab: DoingsType) {
        if (DoingsType.Doing == tab) {
            isDoingsRequestRunning.value = true
            doAnimeDoingsFeedListForCompose(animeDoingsRequest.apply { ++pageNum })
        } else if (DoingsType.Done == tab) {
            isDoneRequestRunning.value = true
            doAnimeDoneFeedListForCompose(animeDoneRequest.apply { ++pageNum })
        }
    }

    //进行中的数据
    val doingList = mutableStateListOf<AnimeDoings>()

    //进行中->请求第一页数据时(page==1)
    private fun replaceDoingList(doingList: List<AnimeDoings>) {
        this.doingList.clear()
        this.doingList.addAll(doingList)
    }

    //进行中->分页数据请求时(page>1)
    private fun updateDoingsList(doingList: List<AnimeDoings>) {
        this.doingList.addAll(doingList)
    }

    //已结束的数据
    val doneList = mutableStateListOf<AnimeDoings>()

    //已结束->请求第一页数据时(page==1)
    private fun replaceDoneList(doingList: List<AnimeDoings>) {
        this.doneList.clear()
        this.doneList.addAll(doingList)
    }

    //已结束->分页数据请求时(page>1)
    private fun updateDoneList(doingList: List<AnimeDoings>) {
        this.doneList.addAll(doingList)
    }


    val tagDoings: MediatorLiveData<Unit> = MediatorLiveData<Unit>().apply {
        addSource(doAnimeDoingsFeedListOfLiveData) { response ->
            refreshState?.finishRefresh()
            isDoingsRequestRunning.value = false

            if (response.response != null) {
                val data = response.response?.data
                isDoingsNoLoadMore.value = data?.hasNextPage != true

                if ((data?.current ?: 1) > 1) {
                    updateDoingsList(data?.records ?: mutableListOf())
                } else {
                    replaceDoingList(data?.records ?: mutableListOf())
                }
                isDoingsEmpty.value = doingList.isEmpty()
            } else if (response.errorResponse != null) {
                animeDoingsRequest.apply { --pageNum }
                isDoingsEmpty.value = doingList.isEmpty()
            }
        }
    }


    val tagDone: MediatorLiveData<Unit> = MediatorLiveData<Unit>().apply {
        addSource(doAnimeDoneFeedListOfLiveData) { response ->
            refreshState?.finishRefresh()
            isDoneRequestRunning.value = false

            if (response.response != null) {
                val data = response.response?.data
                isDoneNoLoadMore.value = data?.hasNextPage != true

                if ((data?.current ?: 1) > 1) {
                    updateDoneList(data?.records ?: mutableListOf())
                } else {
                    replaceDoneList(data?.records ?: mutableListOf())
                }
                isDoneEmpty.value = doneList.isEmpty()
            } else if (response.errorResponse != null) {
                animeDoneRequest.apply { --pageNum }
                isDoneEmpty.value = doneList.isEmpty()
            }

        }
    }
}