package com.sisyphe.mobile.components

import androidx.compose.animation.core.DecayAnimationSpec
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.spring
import androidx.compose.animation.rememberSplineBasedDecay
import androidx.compose.foundation.gestures.FlingBehavior
import androidx.compose.foundation.gestures.ScrollScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import kotlin.math.abs

/***
 * LazyRow模拟ViewPager，解决最后一条无法填满，但需要贴边需求
 */
/*
@Composable
fun PagerLazyRowFlingBehavior(
    state: LazyListState,
    childNum: Int,
    maxWidth: Int,
): PagerFling {
    val flingSpec = rememberSplineBasedDecay<Float>()
    return remember(flingSpec) {
        //PagerFling(flingDecay,state, childNum = childNum, maxWidth = maxWidth)
        PagerFling(state, maxWidth = maxWidth, childNum = childNum)
    }
}

class PagerFling(
    //private val flingDecay: DecayAnimationSpec<Float>,
    private val state: LazyListState,
    var childNum: Int,
    var maxWidth: Int,
) : FlingBehavior {
    override suspend fun ScrollScope.performFling(initialVelocity: Float): Float {
        val stateVal = state.firstVisibleItemScrollOffset

        val childWidth = maxWidth//state.maxValue / (childNum - 1)
        val destValue: Float
        val childLeft = stateVal % childWidth

        return if (abs(initialVelocity) >= 0f) {
            destValue = if (abs(initialVelocity) < 500) {
                if (childLeft < childWidth / 2 && state.firstVisibleItemIndex < childNum - 2) {
                    com.sisyphe.framework.trojan.error("FlingBehavior----- 1")
                    stateVal.toFloat() - childLeft
                } else {
                    com.sisyphe.framework.trojan.error("FlingBehavior----- 2")
                    stateVal.toFloat() - childLeft + childWidth
                }
            } else {
                if (initialVelocity < 0) {
                    com.sisyphe.framework.trojan.error("FlingBehavior----- 3")
                    stateVal.toFloat() - childLeft
                } else {
                    com.sisyphe.framework.trojan.error("FlingBehavior----- 4")
                    stateVal.toFloat() - childLeft + childWidth
                }
            }

            com.sisyphe.framework.trojan.error("FlingBehavior----- start anima")
            var velocityLeft = initialVelocity
            var startPos = stateVal
            animate(stateVal.toFloat(), destValue, initialVelocity) { value, velocity ->
                com.sisyphe.framework.trojan.error("FlingBehavior----- startPos:$startPos value:$value velocity:$velocity")
                velocityLeft = value - startPos
                scrollBy(velocityLeft)
                startPos = value.toInt()
            }
            com.sisyphe.framework.trojan.error("FlingBehavior-----stateVal:$stateVal childLeft:$childLeft destValue:$destValue initialVelocity:$initialVelocity velocityLeft:$velocityLeft")
            velocityLeft
        } else {
            com.sisyphe.framework.trojan.error("FlingBehavior----- 5 ****** childWidth:$childWidth childLeft:$childLeft")
            initialVelocity
        }
    }
}
 */


@Composable
fun PagerLazyRowFlingBehavior(
    state: LazyListState,
    childNum: Int,
    maxWidth: Int,
): FlingBehavior {
    val flingSpec = rememberSplineBasedDecay<Float>()
    return remember(flingSpec) {
        ScrollFlingBehavior(flingDecay = flingSpec, state = state, childNum = childNum, maxWidth = maxWidth)
    }
}

private class ScrollFlingBehavior(
    private val flingDecay: DecayAnimationSpec<Float>,
    private val state: LazyListState,
    var childNum: Int,
    var maxWidth: Int,
) : FlingBehavior {
    override suspend fun ScrollScope.performFling(initialVelocity: Float): Float {
        val stateVal = state.firstVisibleItemScrollOffset

        val newVelocity = if (initialVelocity > 0F) minOf(initialVelocity, 15_000F)
        else maxOf(initialVelocity, -15_000F)

//        val childWidth = maxWidth//state.maxValue / (childNum - 1)
        val childWidth = state.layoutInfo.visibleItemsInfo.firstOrNull()?.size ?: maxWidth
        val destValue: Float
        val childLeft = stateVal % childWidth
        return if (abs(newVelocity) >= 0f) {
            destValue = if (abs(newVelocity) < 500) {
                if (childLeft < childWidth / 2 && state.firstVisibleItemIndex < childNum - 2) {
                    stateVal.toFloat() - childLeft
                } else {
                    stateVal.toFloat() - childLeft + childWidth
                }
            } else {
                if (newVelocity < 0) {
                    stateVal.toFloat() - childLeft
                } else {
                    stateVal.toFloat() - childLeft + childWidth
                }
            }

            var velocityLeft = newVelocity
            var startPos = stateVal.toFloat()

            animate(
                initialValue = stateVal.toFloat(),
                targetValue = destValue,
                initialVelocity = newVelocity,
                animationSpec = spring(
                    stiffness = 5000f
                ),
            ) { value, velocity ->
                val delta = value - startPos
                scrollBy(delta)
                startPos = value
                velocityLeft = velocity
            }
            velocityLeft
        } else {
            newVelocity
        }
    }
}