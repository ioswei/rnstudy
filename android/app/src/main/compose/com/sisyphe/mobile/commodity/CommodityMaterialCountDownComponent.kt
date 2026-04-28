package com.sisyphe.mobile.commodity

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.lego.basic.LegoText
import com.lego.design.lego_design_color_text_icon_black_3
import com.lego.design.lego_design_color_text_icon_black_4
import com.lego.design.lego_design_color_text_icon_brand_tertiary
import com.lego.design.lego_design_label_03_400
import com.lego.design.lego_design_label_03_500
import com.lego.design.lego_design_label_05_400
import com.lego.design.lego_design_spacing_xxs
import com.sisyphe.toolkit.intervalHeavyAggregate
import com.troy.Trojan
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.Locale

@Composable
fun CommodityMaterialCountDownComponent(
    modifier: Modifier = Modifier,
    remainingTime: Long,
    commodityMaterialCountDownViewModel: CommodityMaterialCountDownViewModel = viewModel(),
    onTimeEnd: () -> Unit,
) {
    if (0L == remainingTime) {
        return
    }

    val countDownTimeDay by remember { commodityMaterialCountDownViewModel.countDownTimeDay }
    val countDownTimeHour by remember { commodityMaterialCountDownViewModel.countDownTimeHour }
    val countDownTimeMinute by remember { commodityMaterialCountDownViewModel.countDownTimeMinute }
    val countDownTimeSecond by remember { commodityMaterialCountDownViewModel.countDownTimeSecond }
    val currentOnTimeEnd by rememberUpdatedState(onTimeEnd)

    val leftTime by remember { mutableLongStateOf(remainingTime) }

    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        var height by remember { mutableStateOf(0.dp) }
        val density = LocalDensity.current

        LegoText(
            text = "倒计时",
            attribute = lego_design_label_03_400,
            color = lego_design_color_text_icon_black_3,
            modifier = Modifier.onGloballyPositioned {
                height = with(density) { it.size.height.toDp() }
            }
        )

        if (countDownTimeDay.isNotEmpty()) {
            Box(
                modifier = Modifier
                    .height(height)
                    .padding(horizontal = lego_design_spacing_xxs)
                    .background(color = lego_design_color_text_icon_brand_tertiary, shape = RoundedCornerShape(2.dp))
                    .aspectRatio(1f, true),
                contentAlignment = Alignment.Center
            ) {
                LegoText(
                    text = countDownTimeDay,
                    attribute = lego_design_label_03_500,
                    color = Color.White,
                )
            }

            LegoText(
                text = "天",
                attribute = lego_design_label_05_400,
                color = lego_design_color_text_icon_black_4,
            )
        }

        /* 时 */
        Box(
            modifier = Modifier
                .height(height)
                .padding(horizontal = lego_design_spacing_xxs)
                .background(color = lego_design_color_text_icon_brand_tertiary, shape = RoundedCornerShape(2.dp))
                .aspectRatio(1f, true),
            contentAlignment = Alignment.Center
        ) {
            LegoText(
                text = countDownTimeHour,
                attribute = lego_design_label_03_500,
                color = Color.White,
            )
        }

        LegoText(
            text = ":",
            attribute = lego_design_label_05_400,
            color = lego_design_color_text_icon_black_4,
        )

        /* 分 */
        Box(
            modifier = Modifier
                .height(height)
                .padding(horizontal = lego_design_spacing_xxs)
                .background(color = lego_design_color_text_icon_brand_tertiary, shape = RoundedCornerShape(2.dp))
                .aspectRatio(1f, true),
            contentAlignment = Alignment.Center
        ) {
            LegoText(
                text = countDownTimeMinute,
                attribute = lego_design_label_03_500,
                color = Color.White
            )
        }

        if (countDownTimeSecond.isNotEmpty()) {
            LegoText(
                text = ":",
                attribute = lego_design_label_05_400,
                color = lego_design_color_text_icon_black_4,
            )

            Box(
                modifier = Modifier
                    .height(height)
                    .padding(horizontal = lego_design_spacing_xxs)
                    .background(color = lego_design_color_text_icon_brand_tertiary, shape = RoundedCornerShape(2.dp))
                    .aspectRatio(1f, true),
                contentAlignment = Alignment.Center
            ) {
                LegoText(
                    text = countDownTimeSecond,
                    attribute = lego_design_label_03_500,
                    color = Color.White
                )
            }
        }
    }

    LaunchedEffect(Unit) {
        if (commodityMaterialCountDownViewModel.viewModelScope.isActive) {
            commodityMaterialCountDownViewModel.startCountDown(leftTime) {
                currentOnTimeEnd()
            }
        }
    }
}

class CommodityMaterialCountDownViewModel : ViewModel() {

    private val trojan by lazy { Trojan.getFactory(CommodityMaterialCountDownViewModel::class.java) }

    val countDownTimeDay = mutableStateOf("00")
    val countDownTimeHour = mutableStateOf("00")
    val countDownTimeMinute = mutableStateOf("00")
    val countDownTimeSecond = mutableStateOf("00")

    private var job: Job? = null

    fun startCountDown(time: Long, onTimeEnd: () -> Unit) {
        job?.cancel()

        job = viewModelScope.launch {
            var timeLeft = time
            while (0L < timeLeft) {
                formatTime(timeLeft)
                delay(1000L)
                timeLeft -= 1000L
            }
            onTimeEnd()
        }
    }

    private fun formatTime(time: Long) {
        val interval = time.intervalHeavyAggregate()

        trojan.debug("interval: $interval")

        this.countDownTimeHour.value = if (interval.hour in 0..9) String.format(Locale.CHINA, "0%d", interval.hour) else interval.hour.toString()
        this.countDownTimeMinute.value = if (interval.minute in 0..9) String.format(Locale.CHINA, "0%d", interval.minute) else interval.minute.toString()
        this.countDownTimeSecond.value = if (interval.second in 0..9) String.format(Locale.CHINA, "0%d", interval.second) else interval.second.toString()

        /* 当倒计时小于一天时显示天不显示秒 */
        if (1000L * 60L * 60L * 24L > time) {
            this.countDownTimeDay.value = ""
        } else {
            this.countDownTimeDay.value = interval.day.toString()
        }
    }

    override fun onCleared() {
        super.onCleared()
        job?.cancel()
        job = null
    }
}