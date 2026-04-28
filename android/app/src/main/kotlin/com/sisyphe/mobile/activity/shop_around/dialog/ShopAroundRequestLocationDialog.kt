package com.sisyphe.mobile.activity.shop_around.dialog

import android.os.Bundle
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.fragment.app.FragmentManager
import com.lego.basic.LegoText
import com.lego.basic.pxToDp
import com.lego.design.lego_design_body_02_400
import com.lego.design.lego_design_color_background_brand_primary_6
import com.lego.design.lego_design_label_02_500
import com.lego.design.lego_design_spacing_xl
import com.lego.modifier.clickableNoInteraction
import com.sisyphe.framework.widget.BaseDialogFragment
import com.sisyphe.mobile.R

/**
 * 请求定位权限弹窗
 */
class ShopAroundRequestLocationDialog : BaseDialogFragment() {

    var onClickListener: OnClickListener? = null

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        return ComposeView(requireContext()).apply {
            setContent {
                ShopAroundPermissionContent { isClickOpenBtn ->
                    onClickListener?.isOpenCallback(isClickOpenBtn)
                    dismiss()
                }
            }
        }
    }


    override fun getGravity(): Int {
        return Gravity.CENTER
    }

    fun open(
        fragmentManager: FragmentManager, onClickListener: OnClickListener

    ) {
        this.onClickListener = onClickListener
        show(fragmentManager, ShopAroundRequestLocationDialog::class.simpleName)
    }

    interface OnClickListener {
        fun isOpenCallback(isOpen: Boolean)
    }
}


@Preview
@Composable
fun ShopAroundPreview() {
    ShopAroundPermissionContent {
    }
}


@Composable
fun ShopAroundPermissionContent(
    clickRequestPermission: (isOpen: Boolean) -> Unit = {}
) {
    var size by remember { mutableStateOf(IntSize(0, 0)) }
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 32.dp, end = 32.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(size.height.pxToDp() + (20.dp))
                .padding(top = 20.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(
                    brush = Brush.linearGradient(
                        colors = arrayListOf(
                            Color.White,
                            Color(0xFFEDFDF2),
                        ),
                        start = Offset(0f, size.height.toFloat()),
                        end = Offset(size.width.toFloat(), 0f)
                    )
                )
        )

        Column(
            modifier = Modifier
                .onGloballyPositioned {
                    size = it.size
                }
                .padding(start = lego_design_spacing_xl, end = lego_design_spacing_xl),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Image(
                painter = painterResource(id = R.mipmap.ic_ai_request_location_p_icon),
                "",
                modifier = Modifier.zIndex(1f)
            )

            Image(
                painter = painterResource(id = R.drawable.ic_ai_request_location_p_background),
                "",
                modifier = Modifier.offset { IntOffset(0, -50) }
            )

            LegoText(
                "允许访问地理位置", attribute = lego_design_label_02_500,
                modifier = Modifier.padding(top = 24.dp)
            )

            Spacer(modifier = Modifier.height(2.dp))

            LegoText(
                "解锁门店体验与热门推荐，逛店模式需要获得您的定位哦",
                attribute = lego_design_body_02_400,
                color = Color(0x99000000)
            )

            Spacer(modifier = Modifier.height(24.dp))

            Box(
                modifier = Modifier
                    .height(40.dp)
                    .clickableNoInteraction {
                        clickRequestPermission.invoke(true)
                    }
                    .fillMaxWidth()
                    .background(
                        color = lego_design_color_background_brand_primary_6,
                        shape = RoundedCornerShape(4.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                LegoText("立即开启", color = Color.White)
            }

            Box(
                modifier = Modifier
                    .height(40.dp)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                LegoText(
                    "取消", modifier = Modifier.clickableNoInteraction {
                        clickRequestPermission.invoke(false)
                    },
                    color = Color(0x99000000)
                )
            }
        }
    }
}