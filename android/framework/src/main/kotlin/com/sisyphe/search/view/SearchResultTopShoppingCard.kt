package com.sisyphe.search.view

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.constraintlayout.widget.ConstraintLayout
import com.lego.LegoBadge
import com.sisyphe.framework.R
import com.sisyphe.framework.databinding.LibSearchResultShoppingCardBinding
import com.sisyphe.search.viewModel.SearchResultViewModel
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

/**
 * 购物车
 */
@AndroidEntryPoint
class SearchResultTopShoppingCard @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs) {

    @Inject
    lateinit var mSearchResultViewModel: SearchResultViewModel
    var block: (() -> Unit)? = null

    init {
        var binding = LibSearchResultShoppingCardBinding.inflate(LayoutInflater.from(context), this, true)
        binding.libSearchResultShoppingCardCompose.setContent {
            ShoppingCard()
        }
    }


    fun setOnClickListner(
        block: (() -> Unit)
    ) {
        this.block = block
    }


    @Composable
    private fun ShoppingCard() {

        var nowShoppingCardCount by remember {
            mSearchResultViewModel.nowShoppingCardCount
        }

        var isShowAnim by remember {
            mSearchResultViewModel.nowShoppingAnimCount
        }

        // 创建一个可动画化的值
        val scale = remember { Animatable(1f) }

        LaunchedEffect(isShowAnim) {
            scale.animateTo(
                targetValue = 0.8f,
                animationSpec = tween(durationMillis = 100)
            )
            scale.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 100)
            )
            scale.animateTo(
                targetValue = 0.9f,
                animationSpec = tween(durationMillis = 100)
            )
            scale.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 100)
            )
        }


        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer(
                    scaleX = scale.value,
                    scaleY = scale.value
                )
                .clickable(indication = null,
                    interactionSource = remember { MutableInteractionSource() }) {
                    block?.invoke()
                },
            contentAlignment = Alignment.Center
        ) {

            //绘制边框
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawCircle(Color(0xfff0f0f0), radius = 20.dp.toPx())
                drawCircle(Color.White, radius = 19.dp.toPx())
            }

            //购物袋或者到货提醒
            Image(
                painter = painterResource(R.drawable.lib_framework_ic_shopping_cart_new), "",
                colorFilter = ColorFilter.tint(Color(0x99000000)),
                modifier = Modifier
                    .width(24.dp)
                    .height(24.dp),
            )
            AnimatedVisibility(nowShoppingCardCount >= 1) {

                Box(
                    modifier = Modifier
                        .fillMaxSize(),
                    contentAlignment = Alignment.TopEnd
                ) {
                    LegoBadge(nowShoppingCardCount.toString())
                }
            }
        }

    }

    @Preview
    @Composable
    private fun PreviewShoppingCard() {
        ShoppingCard()
    }

}