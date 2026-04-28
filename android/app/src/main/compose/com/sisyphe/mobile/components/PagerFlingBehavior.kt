//package com.sisyphe.mobile.components
//
//import androidx.compose.animation.core.animate
//import androidx.compose.animation.rememberSplineBasedDecay
//import androidx.compose.foundation.ScrollState
//import androidx.compose.foundation.gestures.FlingBehavior
//import androidx.compose.foundation.gestures.ScrollScope
//import androidx.compose.runtime.Composable
//import androidx.compose.runtime.remember
//import kotlin.math.abs
//
//@Composable
//fun pagerFlingBehavior(
//    state: ScrollState,
//    //childNum: Int,
//    maxWidth: Int
//): FlingBehavior {
//    val flingSpec = rememberSplineBasedDecay<Float>()
//    return remember(flingSpec) {
//        //PagerFling(flingDecay,state, childNum = childNum, maxWidth = maxWidth)
//        PagerFling(state, maxWidth = maxWidth)
//    }
//}
//
//class PagerFling(
//    //val flingDecay: DecayAnimationSpec<Float>,
//    val state: ScrollState,
//    //var childNum: Int,
//    var maxWidth: Int
//) : FlingBehavior {
//    override suspend fun ScrollScope.performFling(initialVelocity: Float): Float {
//        return if (abs(initialVelocity) > 0f) {
//            val childWidth = maxWidth//state.maxValue / (childNum - 1)
//            val destValue: Float
//            val childLeft = state.value % childWidth
//            destValue = if (abs(initialVelocity) < 500) {
//                if (childLeft < childWidth / 2) {
//                    state.value.toFloat() - childLeft
//                } else {
//                    state.value.toFloat() - childLeft + childWidth
//                }
//            } else {
//                if (initialVelocity < 0)
//                    state.value.toFloat() - childLeft
//                else
//                    state.value.toFloat() - childLeft + childWidth
//            }
//
//            var velocityLeft = initialVelocity
//            var startPos = state.value
//            animate(state.value.toFloat(), destValue, 0f) { value, velocity ->
//                velocityLeft = value - startPos
//                scrollBy(velocityLeft)
//                startPos = value.toInt()
//            }
//            velocityLeft
//        } else {
//            initialVelocity
//        }
//    }
//}