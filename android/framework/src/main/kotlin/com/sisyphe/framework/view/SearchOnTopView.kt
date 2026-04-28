package com.sisyphe.framework.view

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.constraintlayout.widget.ConstraintLayout
import coil3.compose.rememberAsyncImagePainter
import com.lego.design.lego_design_spacing_s
import com.sisyphe.framework.R
import com.sisyphe.framework.databinding.LibFrameworkViewSearchResultOnTopBinding
import com.sisyphe.framework.trackLambda
import com.sisyphe.framework.utils.jumpNewAction
import com.sisyphe.gaea.entity.SearchTopEntity
import com.sisyphe.search.SearchSession
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put


/**
 * 搜索置顶功能
 */
class SearchOnTopView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs) {

    private var mBinding = LibFrameworkViewSearchResultOnTopBinding.inflate(LayoutInflater.from(context), this, true)

    fun setData(searchTopEntity: SearchTopEntity, searchWord: String, position: Int, hasBest: Boolean) {
        mBinding.libFrameworkSearchFragmentSearchResultTopView.setContent {
            Surface {
                Column(
                    modifier = Modifier
                        .wrapContentHeight()
                        .fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(color = Color(0xffffffff), shape = RoundedCornerShape(8.dp))
                            .clickable {
                                statistics(searchTopEntity, searchWord, position, hasBest)
                                onclick(searchTopEntity)
                            }
                            .padding(end = lego_design_spacing_s)
                    ) {
                        Spacer(modifier = Modifier.width(12.dp))
                        Image(
                            painter = rememberAsyncImagePainter(model = searchTopEntity.imgUrl),
                            contentDescription = "图片",
                            modifier = Modifier
                                .width(48.dp)
                                .height(48.dp)
                                .clip(CircleShape) // 设置圆形裁剪
                                .align(Alignment.CenterVertically)
                        )
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .padding(start = 12.dp),
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = searchTopEntity.title,
                                fontSize = 14.sp,
                                color = Color.Black,
                                textAlign = TextAlign.Start
                            )

                            if (searchTopEntity.subTitle.isNotBlank()) {
                                Spacer(modifier = Modifier.height(5.dp))
                                Text(
                                    text = searchTopEntity.subTitle,
                                    fontSize = 12.sp,
                                    maxLines = 1,
                                    color = Color(0xff999999),
                                    overflow = TextOverflow.Ellipsis,
                                    textAlign = TextAlign.Start
                                )
                            }
                        }

                        Image(
                            painter = painterResource(id = R.drawable.lib_fargment_ic_more_gray),
                            contentDescription = "图片",
                            modifier = Modifier
                                .width(14.dp)
                                .height(14.dp)
                                .align(Alignment.CenterVertically)
                        )
                    }
                }
            }
        }
    }


    /**
     * 这里的逻辑和正常的jumpNewAction 有点区别
     * 原因为linkType 和 传递过来的searchTopEntity.linkType 不一致和ios保持一致
     * 不支持传值
     * skipValue 比较特殊，android 和ios 都没取这个字段，但是APP_HEAVYWEIGHT_RELEASE 需要这个字段
     */
    fun onclick(searchTopEntity: SearchTopEntity) {
        var skipValue = ""
        if (searchTopEntity.skipPageCode == "APP_HEAVYWEIGHT_RELEASE") {
            skipValue = searchTopEntity.skipPageCode
        }
        jumpNewAction(
            sourceName = "搜索置顶",
            linkType = searchTopEntity.skipPageCode,
            skipValue = skipValue
        )
    }


    private fun statistics(searchTopEntity: SearchTopEntity, searchStr: String, position: Int, hasBest: Boolean) {
        trackLambda("SearchResultPageSearchResultCardClick") {
            buildJsonObject {
                put("SearchWord", searchStr)
                put("CurrentTab", "综合")
                put("IsExistBestMatch", if (hasBest) "是" else "否")
                put("IsBestMatch", "是")
                put("SearchResultType", "商品")
                put("SearchResultCode", searchTopEntity.linkType)
                put("SearchResultName", searchTopEntity.title)
                put("DisplaySortNo", position + 1)
                put("SearchSession", SearchSession.getSessionId(SearchSession.SearchClassType.NORM))
                put("SearchRoutine", "")
            }
        }
    }

}