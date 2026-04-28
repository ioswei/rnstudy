import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.viewmodel.compose.viewModel
import com.alibaba.android.arouter.launcher.ARouter
import com.lego.basic.LegoText
import com.lego.design.Lego
import com.lego.design.lego_design_color_text_icon_white_1
import com.lego.design.lego_design_color_text_icon_white_3
import com.lego.design.lego_design_label_02_400
import com.lego.design.lego_design_spacing_xxs
import com.lego.modifier.clickableNoInteraction
import com.sisyphe.framework.Cache
import com.sisyphe.framework.LoginJumpUtils
import com.sisyphe.framework.clickTrack
import com.sisyphe.framework.utils.VibratorUtils
import com.sisyphe.framework.utils.debouncedClickable
import com.sisyphe.gaea.pojo.request.ShopAroundDetailCollectRequest
import com.sisyphe.gaea.pojo.request.ShopAroundUninterestedRequest
import com.sisyphe.gaea.pojo.response.ShopAroundChildrenRecommendListResponse
import com.sisyphe.mobile.R
import com.sisyphe.mobile.activity.shop_around.ShopAroundTinderViewPagerView
import com.sisyphe.mobile.activity.shop_around.viewmodel.ShopAroundAiRecommendationViewModel
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

@Composable
fun ShopAroundRecommendationItem(
    list: SnapshotStateList<ShopAroundChildrenRecommendListResponse.ShopAroundChildrenRecommendListItem.childrenRecommendListItem>,
    stationCode: String = "",
    rcmndType: String = "",
    shopAroundAiRecommendationViewModel: ShopAroundAiRecommendationViewModel = viewModel()
) {
    val context = LocalContext.current
    shopAroundAiRecommendationViewModel.setUninterestedTag.observeAsState()
    shopAroundAiRecommendationViewModel.getCollectFromStoreTag.observeAsState()
    shopAroundAiRecommendationViewModel.getCancelCollectFromStoreTag.observeAsState()

    val isResetViewpager = remember { shopAroundAiRecommendationViewModel.isResetViewpager }

    val scope = rememberCoroutineScope()
    Box(modifier = Modifier.fillMaxSize()) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            AndroidView(
                factory = { context ->
                    // 创建一个 TextView
                    ShopAroundTinderViewPagerView(
                        context,
                        lifecycleScope = scope, stationCode = stationCode, list = list.toList(),
                        rcmndType = rcmndType,
                        isDisLike = { _, spuCode, rcmndId: String, rcmndReqId: String, spucode: String ->
                            clickTrack {
                                buildJsonObject {
                                    put("Page", "逛店模式主页")
                                    put("Component", "AI荐书主页—不感兴趣")
                                    put("rcmndId", rcmndId)
                                    put("rcmndReqId", rcmndReqId)
                                    put("spuCode", spucode)
                                }
                            }

                            shopAroundAiRecommendationViewModel.setUninterestedForCompose(
                                ShopAroundUninterestedRequest(
                                    spuCode = spuCode
                                )
                            )
                        },

                        isCollect = { isCollect, spuCode, rcmndId: String, rcmndReqId: String, spucode: String ->

                            clickTrack {
                                buildJsonObject {
                                    put("Page", "逛店模式主页")
                                    put("Component", "AI荐书主页—收藏")
                                    put("rcmndId", rcmndId)
                                    put("rcmndReqId", rcmndReqId)
                                    put("spuCode", spucode)
                                }
                            }

                            if (isCollect) {
                                shopAroundAiRecommendationViewModel.getCollectFromStoreForCompose(
                                    ShopAroundDetailCollectRequest(stationCode = stationCode, spuCode = spuCode)
                                )
                            } else {
                                shopAroundAiRecommendationViewModel.getCancelCollectFromStoreForCompose(
                                    ShopAroundDetailCollectRequest(stationCode = stationCode, spuCode = spuCode)
                                )
                            }
                        },
                        shopAroundAiRecommendationViewModel = shopAroundAiRecommendationViewModel,
                    )
                },

                update = { view ->
                    if (isResetViewpager.value) {
                        view.resetState()
                        isResetViewpager.value = false
                    }
                },

                modifier = Modifier.fillMaxWidth()
            )

            Box(modifier = Modifier
                .offset(y = (-32).dp)
                .debouncedClickable {
                    clickTrack {
                        buildJsonObject {
                            put("Page", "AI荐书主页")
                            put("Component", "AI荐书主页-换一批")
                        }
                    }
                    shopAroundAiRecommendationViewModel.refreshData()
                }) {
                Row(
                    modifier = Modifier

                        .padding(start = 20.dp, end = 20.dp, bottom = 20.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Lego.Default.Refresh(),
                        contentDescription = null,
                        tint = lego_design_color_text_icon_white_1,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(lego_design_spacing_xxs))
                    LegoText("换一批", attribute = lego_design_label_02_400, color = lego_design_color_text_icon_white_1)
                }

            }

        }

        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 32.dp)
                .clickableNoInteraction {
                    if (LoginJumpUtils.isLoginJump(context, true)) {

                        clickTrack {
                            buildJsonObject {
                                put("Page", "逛店模式主页")
                                put("Component", "AI荐书主页—我的收藏")
                            }
                        }

                        VibratorUtils.showSoftVibrator(context)
                        ARouter
                            .getInstance()
                            .build(Router.ActivityScope.myFavoritesList)
                            .withString(CommonConstant.BundleKey.PERSONAL_HOMEPAGE_USER_CODE, Cache.userInfo?.userCode)
                            .withInt(CommonConstant.BundleKey.SET_CURRENT_ITEM_INDEX, 0)
                            .navigation()
                    }
                },
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = ImageVector.vectorResource(R.drawable.lib_read_ic_collection_unsel),
                contentDescription = null,
                tint = lego_design_color_text_icon_white_3,
                modifier = Modifier
                    .padding(end = 4.dp)
                    .size(16.dp)
            )
            LegoText("我的收藏", attribute = lego_design_label_02_400, color = lego_design_color_text_icon_white_3)
        }
    }

}

