package com.sisyphe.culture.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import com.alibaba.android.arouter.launcher.ARouter
import com.lego.basic.LegoText
import com.lego.design.Lego
import com.lego.design.lego_design_color_background_brand_primary_6
import com.lego.design.lego_design_color_background_brand_tertiary_6
import com.lego.design.lego_design_color_background_gray_3
import com.lego.design.lego_design_color_background_white
import com.lego.design.lego_design_color_text_icon_black_1
import com.lego.design.lego_design_color_text_icon_black_3
import com.lego.design.lego_design_color_text_icon_black_4
import com.lego.design.lego_design_color_text_icon_black_5
import com.lego.design.lego_design_color_text_icon_white_1
import com.lego.design.lego_design_label_01_500
import com.lego.design.lego_design_label_03_400
import com.lego.design.lego_design_label_03_500
import com.lego.design.lego_design_label_05_400
import com.lego.design.lego_design_spacing_m
import com.lego.design.lego_design_spacing_xxs
import com.poseidon.Poseidon
import com.sisyphe.framework.LoginJumpUtils
import com.sisyphe.framework.click.SafeClickUtil
import com.sisyphe.gaea.pojo.response.CultureDetailResponse
import com.sisyphe.gaea.pojo.response.CultureDetailResponse.ActivityStatus
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.convert
import com.sisyphe.toolkit.convertToTimestamp
import com.sisyphe.toolkit.intervalHeavyAggregate
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.Locale

@Composable
internal fun CultureBottomBarComponent(
    modifier: Modifier = Modifier,
    cultureBottomBarLocalViewModel: CultureBottomBarLocalViewModel = viewModel(),
    doApplyLogic: () -> Unit,
    doRemindLogic: () -> Unit,
    doRefreshLogic: (isCountdown: Boolean) -> Unit,
) {
    Row(
        modifier = modifier
            .padding(top = 8.dp)
            .background(color = Color.White),
    ) {
        //评论组件
        ActionComponent(cultureBottomBarLocalViewModel)
        Spacer(modifier = Modifier.width(lego_design_spacing_m))
        //报名组件
        ApplyInfoComponent(cultureBottomBarLocalViewModel, doRefreshLogic)
        ApplyButtonComponent(cultureBottomBarLocalViewModel, doApplyLogic, doRemindLogic)
    }
}

/**
 * 交互组件
 */
@Composable
private fun RowScope.ActionComponent(cultureBottomBarLocalViewModel: CultureBottomBarLocalViewModel = viewModel()) {
    val activityId by remember { cultureBottomBarLocalViewModel.activityId }
    val commentCount by remember { cultureBottomBarLocalViewModel.commentCount }

    Column(
        modifier = Modifier
            .clickable {
                ARouter
                    .getInstance()
                    .build(Router.ActivityScope.allCommentsX)
                    .withString(CommonConstant.BundleKey.CATEGORY_ID, activityId)
                    .withInt(CommonConstant.BundleKey.COMMENT_REFTYPE, 5)
                    .navigation()
            }
            .align(Alignment.CenterVertically)
    ) {
        Box(modifier = Modifier) {
            Icon(
                imageVector = Lego.Default.Comment(),
                contentDescription = null,
                modifier = Modifier.size(24.dp),
                tint = lego_design_color_text_icon_black_1
            )

            if (commentCount in 1..999) {
                LegoText(
                    text = "$commentCount",
                    attribute = lego_design_label_05_400,
                    color = lego_design_color_text_icon_black_1,
                    modifier = Modifier
                        .offset(x = 24.dp, y = (-4).dp)
                )
            } else if (999 < commentCount) {
                LegoText(
                    text = "999+",
                    attribute = lego_design_label_05_400,
                    color = lego_design_color_text_icon_black_1,
                    modifier = Modifier
                        .offset(x = 24.dp, y = (-4).dp)
                )
            }
        }
        LegoText(
            text = "评论",
            attribute = lego_design_label_03_400,
            color = lego_design_color_text_icon_black_3,
            modifier = Modifier.padding(top = lego_design_spacing_xxs)
        )
    }
}

/**
 * 报名信息组件
 */
@Composable
private fun RowScope.ApplyInfoComponent(
    cultureBottomBarLocalViewModel: CultureBottomBarLocalViewModel = viewModel(),
    onRefresh: (isCountdown: Boolean) -> Unit
) {
    val applyStartTime by remember { cultureBottomBarLocalViewModel.applyStartTime }
    val applyEndTime by remember { cultureBottomBarLocalViewModel.applyEndTime }
    val applyTimeForDay by remember { cultureBottomBarLocalViewModel.applyTimeForDay }
    val applyTimeForHour by remember { cultureBottomBarLocalViewModel.applyTimeForHour }
    val applyTimeForMinute by remember { cultureBottomBarLocalViewModel.applyTimeForMinute }
    val applyTimeForSecond by remember { cultureBottomBarLocalViewModel.applyTimeForSecond }
    val cultureInfoBean by remember { cultureBottomBarLocalViewModel.cultureInfoBean }
    val isApply by remember { cultureBottomBarLocalViewModel.isApply }

    if (false == isApply) {
        Column(
            modifier = Modifier
                .fillMaxHeight()
                .align(Alignment.CenterVertically)
                .padding(
                    end = if (CultureDetailResponse.ApplyStatus.OVER == cultureInfoBean?.baseInfo?.applyStatus ||
                        CultureDetailResponse.ApplyStatus.NOT_START == cultureInfoBean?.baseInfo?.applyStatus
                    ) 0.dp else lego_design_spacing_m
                ),
            verticalArrangement = Arrangement.spacedBy(lego_design_spacing_xxs)
        ) {

            val applyStatus = remember {
                cultureBottomBarLocalViewModel.applyStatus
            }

            when (applyStatus.value) {
                CultureDetailResponse.ApplyStatus.NOT_START -> {
                    val coroutineScope = rememberCoroutineScope()
                    val isCountDownInWork by remember { cultureBottomBarLocalViewModel.isCountDownInWork }

                    if (isCountDownInWork) {
                        Box(
                            modifier = Modifier
                                .weight(.8f)
                                .align(Alignment.End)
                        ) {
                            LegoText(
                                text = String.format(Locale.CHINA, "%s开始报名", applyStartTime),
                                attribute = lego_design_label_05_400,
                                color = lego_design_color_text_icon_black_3,
                                modifier = Modifier.align(Alignment.BottomEnd)
                            )
                        }

                        Box(
                            modifier = Modifier
                                .weight(1.2f)
                                .align(Alignment.End)
                        ) {
                            Row(
                                modifier = Modifier,
                                horizontalArrangement = Arrangement.End
                            ) {
                                if (applyTimeForDay.isNotEmpty()) {
                                    CustomizedBoxForCulture(text = applyTimeForDay)
                                    CustomizedDividerBoxForCulture(text = "天")
                                } else {
                                    CustomizedBoxForCulture(text = "00")
                                    CustomizedDividerBoxForCulture(text = "天")
                                }

                                if (applyTimeForHour.isNotEmpty()) {
                                    CustomizedBoxForCulture(text = applyTimeForHour)
                                    CustomizedDividerBoxForCulture(text = ":")
                                } else {
                                    CustomizedBoxForCulture(text = "00")
                                    CustomizedDividerBoxForCulture(text = ":")
                                }

                                if (applyTimeForMinute.isNotEmpty()) {
                                    CustomizedBoxForCulture(text = applyTimeForMinute)
                                    CustomizedDividerBoxForCulture(text = ":")
                                } else {
                                    CustomizedBoxForCulture(text = "00")
                                    CustomizedDividerBoxForCulture(text = ":")
                                }

                                if (applyTimeForSecond.isNotEmpty()) {
                                    CustomizedBoxForCulture(text = applyTimeForSecond)
                                } else {
                                    CustomizedBoxForCulture(text = "00")
                                }
                            }
                        }
                    }

                    DisposableEffect(key1 = true) {
                        coroutineScope.launch {
                            while (isCountDownInWork) {
                                delay(1000L)
                                cultureBottomBarLocalViewModel.calculateRemainingTime()
                            }
                        }

                        onDispose {
                            cultureBottomBarLocalViewModel.stopCountDown(false)
                        }
                    }

                    LaunchedEffect(key1 = isCountDownInWork) {
                        if (!isCountDownInWork) {
                            coroutineScope.launch {
                                onRefresh(cultureBottomBarLocalViewModel.isCountDown.value)
                            }
                        }
                    }
                }

                CultureDetailResponse.ApplyStatus.IN_PROGRESS -> {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .align(Alignment.End)
                    ) {
                        LegoText(
                            text = String.format(Locale.CHINA, "%s", "截止时间"),
                            attribute = lego_design_label_05_400,
                            color = lego_design_color_text_icon_black_3,
                            textAlign = TextAlign.End,
                            modifier = Modifier.align(Alignment.BottomEnd)
                        )
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .align(Alignment.End)
                    ) {
                        LegoText(
                            text = String.format(Locale.CHINA, "%s", applyEndTime),
                            attribute = lego_design_label_03_500,
                            color = lego_design_color_text_icon_black_1,
                            textAlign = TextAlign.End,
                            modifier = Modifier
                        )
                    }
                }

                CultureDetailResponse.ApplyStatus.PEOPLE_FULL -> {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .align(Alignment.End)
                    ) {
                        LegoText(
                            text = String.format(Locale.CHINA, "%s", "截止时间"),
                            attribute = lego_design_label_05_400,
                            color = lego_design_color_text_icon_black_3,
                            textAlign = TextAlign.End,
                            modifier = Modifier.align(Alignment.BottomEnd)
                        )
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .align(Alignment.End)
                    ) {
                        LegoText(
                            text = String.format(Locale.CHINA, "%s", applyEndTime),
                            attribute = lego_design_label_03_500,
                            color = lego_design_color_text_icon_black_1,
                            textAlign = TextAlign.End,
                            modifier = Modifier
                        )
                    }
                }

                CultureDetailResponse.ApplyStatus.OVER -> {}

                else -> {}
            }
        }
    }
}

@Composable
private fun RowScope.CustomizedBoxForCulture(text: String) {
    LegoText(
        text = text,
        attribute = lego_design_label_03_500,
        color = lego_design_color_background_white,
        textAlign = TextAlign.Center,
        modifier = Modifier
            .padding(start = 2.dp)
            .size(18.dp)
            .background(color = lego_design_color_background_brand_tertiary_6, shape = RoundedCornerShape(2.dp))
    )
}

@Composable
private fun RowScope.CustomizedDividerBoxForCulture(text: String) {
    LegoText(
        text = text,
        attribute = lego_design_label_05_400,
        color = lego_design_color_text_icon_black_4,
        textAlign = TextAlign.Center,
        modifier = Modifier
            .padding(horizontal = 4.dp)
            .padding(bottom = 2.dp)
            .align(Alignment.CenterVertically)
    )
}

/**
 * 操作按钮组件
 */
@Composable
private fun RowScope.ApplyButtonComponent(
    cultureBottomBarLocalViewModel: CultureBottomBarLocalViewModel = viewModel(),
    doApplyLogic: () -> Unit,
    doRemindLogic: () -> Unit
) {
    val activityId by remember { cultureBottomBarLocalViewModel.activityId }
    val isApply by remember { cultureBottomBarLocalViewModel.isApply }

    val activityStatus = remember {
        cultureBottomBarLocalViewModel.activityStatus
    }

    val applyStatus = remember {
        cultureBottomBarLocalViewModel.applyStatus
    }
    when (activityStatus.value) {
        ActivityStatus.NOT_START, ActivityStatus.IN_PROGRESS -> {
            if (true == isApply) {
                AppliedButton(activityId)
            } else {
                when (applyStatus.value) {
                    CultureDetailResponse.ApplyStatus.NOT_START -> {
                        NotStartButton(cultureBottomBarLocalViewModel, doRemindLogic)
                    }

                    CultureDetailResponse.ApplyStatus.IN_PROGRESS -> {
                        ApplyingButton(doApplyLogic)
                    }

                    CultureDetailResponse.ApplyStatus.PEOPLE_FULL -> {
                        PeopleFullButton()
                    }

                    CultureDetailResponse.ApplyStatus.OVER -> {
                        OverButton()
                    }

                    else -> {}
                }
            }
        }

        ActivityStatus.OVER -> {
            ActivityOverButton()
        }

        else -> {}
    }

}

/**
 * 已经报名按钮
 */
@Composable
private fun RowScope.AppliedButton(activityId: String) {
    Box(
        modifier = Modifier
            .weight(1f)
            .height(48.dp)
            .background(color = lego_design_color_background_brand_primary_6, shape = RoundedCornerShape(4.dp))
            .align(Alignment.CenterVertically)
            .clickable {
                ARouter
                    .getInstance()
                    .build(Router.ActivityScope.cultureApplySuccess)
                    .withBoolean(CommonConstant.BundleKey.SOURCE_FROM, true)
                    .withString(CommonConstant.BundleKey.ACTIVITY_ID, activityId)
                    .navigation()
            },
        contentAlignment = Alignment.Center
    ) {
        LegoText(
            text = "报名成功，查看我的报名信息",
            attribute = lego_design_label_01_500,
            color = lego_design_color_text_icon_white_1
        )
    }
}

/**
 * 报名未开始按钮
 */
@Composable
private fun RowScope.NotStartButton(
    cultureBottomBarLocalViewModel: CultureBottomBarLocalViewModel = viewModel(),
    doRemindLogic: () -> Unit
) {
    val startingTimeOfRegistration by remember { cultureBottomBarLocalViewModel.startingTimeOfRegistration }
    if (startingTimeOfRegistration in 0..1000 * 60 * 5) {
        Box(
            modifier = Modifier
                .weight(1f)
                .height(48.dp)
                .padding(start = 16.dp)
                .background(color = lego_design_color_background_gray_3, shape = RoundedCornerShape(4.dp))
                .align(Alignment.CenterVertically),
            contentAlignment = Alignment.Center
        ) {
            LegoText(
                text = "即将开始报名",
                attribute = lego_design_label_01_500,
                color = lego_design_color_text_icon_black_5
            )
        }
    } else if (1000 * 60 * 5 < startingTimeOfRegistration) {
        val isSubscribe by remember { cultureBottomBarLocalViewModel.isSubscribe }
        if (true == isSubscribe) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .padding(start = 16.dp)
                    .background(color = lego_design_color_background_gray_3, shape = RoundedCornerShape(4.dp))
                    .align(Alignment.CenterVertically),
                contentAlignment = Alignment.Center
            ) {
                LegoText(
                    text = "已设置提醒",
                    attribute = lego_design_label_01_500,
                    color = lego_design_color_text_icon_black_5
                )
            }
        } else {
            val context = LocalContext.current
            Box(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 16.dp)
                    .height(48.dp)
                    .background(color = lego_design_color_background_brand_primary_6, shape = RoundedCornerShape(4.dp))
                    .align(Alignment.CenterVertically)
                    .clickable {
                        LoginJumpUtils.isLoginJump(context) {
                            doRemindLogic()
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                LegoText(
                    text = "订阅提醒",
                    attribute = lego_design_label_01_500,
                    color = lego_design_color_text_icon_white_1
                )
            }
        }
    } else {
        Box(
            modifier = Modifier
                .weight(1f)
                .padding(start = 16.dp)
                .height(48.dp)
                .background(color = lego_design_color_background_gray_3, shape = RoundedCornerShape(4.dp))
                .align(Alignment.CenterVertically),
            contentAlignment = Alignment.Center
        ) {
            LegoText(
                text = "即将开始报名",
                attribute = lego_design_label_01_500,
                color = lego_design_color_text_icon_black_5
            )
        }
    }
}

/**
 * 报名中按钮
 */
@Composable
private fun RowScope.ApplyingButton(doApplyLogic: () -> Unit) {
    val context = LocalContext.current
    var clickEnable by remember { mutableStateOf(true) }
    Box(
        modifier = Modifier
            .weight(1f)
            .height(48.dp)
            .background(color = lego_design_color_background_brand_primary_6, shape = RoundedCornerShape(4.dp))
            .align(Alignment.CenterVertically)
            .clickable(enabled = clickEnable) {
                if (!SafeClickUtil.isFastClick()) {
                    clickEnable = false
                    LoginJumpUtils.isLoginJump(context) {
                        doApplyLogic()
                    }
                }
            },
        contentAlignment = Alignment.Center
    ) {
        LegoText(
            text = "立即报名",
            attribute = lego_design_label_01_500,
            color = lego_design_color_text_icon_white_1
        )
    }

    LaunchedEffect(clickEnable) {
        if (!clickEnable) {
            launch {
                delay(1200)
                clickEnable = true
            }
        }
    }
}

/**
 * 报名人数满按钮
 */
@Composable
private fun RowScope.PeopleFullButton() {
    Box(
        modifier = Modifier
            .weight(1f)
            .height(48.dp)
            .background(color = lego_design_color_background_gray_3, shape = RoundedCornerShape(4.dp))
            .align(Alignment.CenterVertically),
        contentAlignment = Alignment.Center
    ) {
        LegoText(
            text = "报名人数已满",
            attribute = lego_design_label_01_500,
            color = lego_design_color_text_icon_black_5
        )
    }
}

/**
 * 报名结束按钮
 */
@Composable
private fun RowScope.OverButton() {
    Box(
        modifier = Modifier
            .weight(1f)
            .height(48.dp)
            .background(color = lego_design_color_background_gray_3, shape = RoundedCornerShape(4.dp))
            .align(Alignment.CenterVertically),
        contentAlignment = Alignment.Center
    ) {
        LegoText(
            text = "活动报名已结束",
            attribute = lego_design_label_01_500,
            color = lego_design_color_text_icon_black_5
        )
    }
}

/**
 * 活动结束按钮
 */
@Composable
private fun RowScope.ActivityOverButton() {
    Box(
        modifier = Modifier
            .weight(1f)
            .height(48.dp)
            .background(color = lego_design_color_background_gray_3, shape = RoundedCornerShape(4.dp))
            .align(Alignment.CenterVertically),
        contentAlignment = Alignment.Center
    ) {
        LegoText(
            text = "活动已结束",
            attribute = lego_design_label_01_500,
            color = lego_design_color_text_icon_black_5
        )
    }
}

internal class CultureBottomBarLocalViewModel : ViewModel() {

    val activityStatus = mutableStateOf(ActivityStatus.NOT_START)

    val applyStatus = mutableStateOf(CultureDetailResponse.ApplyStatus.NOT_START)

    val activityId = mutableStateOf("")

    val cultureInfoBean = mutableStateOf<CultureDetailResponse.CultureInfoBean?>(null)

    val isApply = mutableStateOf<Boolean?>(null)

    val isSubscribe = mutableStateOf<Boolean?>(null)

    fun updateActivityId(activityId: String) {
        this.activityId.value = activityId
    }

    fun updateCultureInfoBean(cultureInfoBean: CultureDetailResponse.CultureInfoBean) {
        formatApplyStartTime(cultureInfoBean)
        formatApplyEndTime(cultureInfoBean)
        this.cultureInfoBean.value = cultureInfoBean
        activityStatus.value = cultureInfoBean.baseInfo.activityStatus
        applyStatus.value = cultureInfoBean.baseInfo.applyStatus
    }

    fun updateIsApply(isApply: Boolean) {
        this.isApply.value = isApply
    }

    fun updateIsSubscribe(isSubscribe: Boolean) {
        this.isSubscribe.value = isSubscribe
    }

    /**
     * 报名开始时间
     */
    val applyStartTime = mutableStateOf("")

    private fun formatApplyStartTime(cultureInfoBean: CultureDetailResponse.CultureInfoBean) {
        this.applyStartTime.value = cultureInfoBean.baseInfo.applyStartTime.convert("yyyy.MM.dd\u0020HH:mm\u0020")
    }

    /**
     * 报名结束时间
     */
    val applyEndTime = mutableStateOf("")

    private fun formatApplyEndTime(cultureInfoBean: CultureDetailResponse.CultureInfoBean) {
        this.applyEndTime.value = cultureInfoBean.baseInfo.applyEndTime.convert("yyyy.MM.dd\u0020HH:mm\u0020")
    }

    val isCountDownInWork = mutableStateOf(true)
    var isCountDown = mutableStateOf(false)

    fun stopCountDown(isCountdown: Boolean) {
        isCountDown.value = isCountdown
        isCountDownInWork.value = false
    }

    fun calculateRemainingTime() {
        if (null != cultureInfoBean.value) {
            val applyStartTimestamp = cultureInfoBean.value?.baseInfo?.applyStartTime?.convertToTimestamp() ?: 0L
            val currentSystemTimestamp =
                System.currentTimeMillis() - Poseidon.getLong(CommonConstant.SpKey.SYSTEM_TIME_DURING_LOCAL_TIME, 0L)
            val interval = applyStartTimestamp - currentSystemTimestamp + 1000L
            startingTimeOfRegistration.longValue = interval

            if (1000 >= interval) {
                stopCountDown(true)
            } else {
                when {
                    interval < 1000 * 60 * 5 -> {
                        val date = interval.intervalHeavyAggregate()
                        applyTimeForDay.value = "0"
                        applyTimeForHour.value = "00"
                        applyTimeForMinute.value = if (date.minute in 0..9) "0${date.minute}" else "${date.minute}"
                        applyTimeForSecond.value = if (date.second in 0..9) "0${date.second}" else "${date.second}"
                    }

                    1000 * 60 * 5 < interval && interval < 1000 * 60 * 60 * 24 -> {
                        val date = interval.intervalHeavyAggregate()
                        applyTimeForDay.value = "00"
                        applyTimeForHour.value = if (date.hour in 0..9) "0${date.hour}" else "${date.hour}"
                        applyTimeForMinute.value = if (date.minute in 0..9) "0${date.minute}" else "${date.minute}"
                        applyTimeForSecond.value = if (date.second in 0..9) "0${date.second}" else "${date.second}"
                    }

                    1000 * 60 * 60 * 24 <= interval -> {
                        val date = interval.intervalHeavyAggregate()
                        applyTimeForDay.value = "${date.day}"
                        applyTimeForHour.value = if (date.hour in 0..9) "0${date.hour}" else "${date.hour}"
                        applyTimeForMinute.value = if (date.minute in 0..9) "0${date.minute}" else "${date.minute}"
                        applyTimeForSecond.value = if (date.second in 0..9) "0${date.second}" else "${date.second}"
                    }
                }
            }
        }
    }

    /**
     * 距离报名开始倒计时：天
     */
    val applyTimeForDay = mutableStateOf("")

    /**
     * 距离报名开始倒计时：时
     */
    val applyTimeForHour = mutableStateOf("")

    /**
     * 距离报名开始倒计时：分
     */
    val applyTimeForMinute = mutableStateOf("")

    /**
     * 距离报名开始倒计时：秒
     */
    val applyTimeForSecond = mutableStateOf("")

    /**
     * 距离报名开始的时间
     */
    val startingTimeOfRegistration = mutableLongStateOf(0L)

    /**
     * 评论数
     */
    val commentCount = mutableIntStateOf(0)

    fun updateCommentCount(commentCount: Int) {
        this.commentCount.intValue = commentCount
    }
}