package com.sisyphe.mobile.activity.ai.view

import android.annotation.SuppressLint
import androidx.compose.foundation.layout.Column
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.ModalBottomSheetLayout
import androidx.compose.material.ModalBottomSheetValue
import androidx.compose.material.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.graphics.Color
import kotlinx.coroutines.launch

/**
 * ai通用底部弹出栏
 */
@OptIn(ExperimentalMaterialApi::class)
@SuppressLint("CoroutineCreationDuringComposition")
@Composable
fun AiBottomSheetCompose(
    isExpanded: MutableState<Boolean>,
    content: @Composable () -> Unit
) {

    Column {
        val scope = rememberCoroutineScope()
        val state = rememberModalBottomSheetState(
            ModalBottomSheetValue.Hidden,
            skipHalfExpanded = true
        )

        LaunchedEffect(state.currentValue) {
            val currentValue = state.currentValue
            when (currentValue) {
                ModalBottomSheetValue.HalfExpanded -> {
                    isExpanded.value = true
                }

                ModalBottomSheetValue.Expanded -> {
                    isExpanded.value = true
                }

                else -> {
                    isExpanded.value = false
                }
            }
        }

        ModalBottomSheetLayout(
            sheetState = state,
            sheetBackgroundColor = Color.Transparent,
            sheetGesturesEnabled = false,
            sheetContent = {
                content.invoke()
            }
        ) {
        }

        if (isExpanded.value) {
            scope.launch {
                state.show()
            }
        } else {
            scope.launch {
                state.hide()
            }
        }
    }


}
