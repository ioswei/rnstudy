package com.sisyphe.culture

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sisyphe.gaea.pojo.response.CultureDetailResponse
import com.sisyphe.mobile.R

/**
 * 场次日历控件
 */
@Composable
fun SessionItemCalendarView(
    modifier: Modifier = Modifier,
    renderingStyleEnum: CultureDetailResponse.RenderingStyle,
    topContent: String,
    bottomContent: String,
    isExpired: Boolean = false
) {

    Box(
        modifier = modifier
            .size(width = 72.dp, height = if (CultureDetailResponse.RenderingStyle.SAME_CITY == renderingStyleEnum) 72.dp else 64.dp)
            .background(shape = RoundedCornerShape(size = 4.dp), color = if (isExpired) Color(0xFFF5F5F5) else Color(0xFFEDF4F0)),
        contentAlignment = Alignment.Center
    ) {
        if (isExpired) {
            Image(
                painter = painterResource(id = R.mipmap.lib_culture_adapter_session_list_ic_tag_over_time), contentDescription = null, modifier = Modifier
                    .size(width = 32.dp, height = 32.dp)
                    .align(
                        Alignment.TopEnd
                    )
            )
        }
        val color = if (isExpired) {
            Color(0xFF999999)
        } else {
            Color(0xFF046626)
        }
        Column(
            modifier = Modifier
        ) {
            Box(
                modifier = Modifier
                    .width(72.dp), contentAlignment = Alignment.BottomCenter
            ) {
                Text(
                    text = topContent, fontSize = 14.sp, color = color,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.align(Alignment.Center),
                    textAlign = TextAlign.Center
                )
            }
            if (CultureDetailResponse.RenderingStyle.SAME_CITY == renderingStyleEnum) {
                Box(
                    modifier = Modifier
                        .width(72.dp)
                ) {
                    Text(
                        text = "|", fontSize = 10.sp, color = color,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
            }
            Box(
                modifier = Modifier
                    .width(72.dp), contentAlignment = Alignment.TopCenter
            ) {
                Text(
                    text = bottomContent, fontSize = 14.sp, color = color,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.align(Alignment.Center),
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
@Preview
fun Preview() {
    SessionItemCalendarView(renderingStyleEnum = CultureDetailResponse.RenderingStyle.SAME_CITY, topContent = "6月1日", bottomContent = "周六", isExpired = true)
}