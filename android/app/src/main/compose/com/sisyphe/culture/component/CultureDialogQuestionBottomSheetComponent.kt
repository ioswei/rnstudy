package com.sisyphe.culture.component

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.lego.button.LegoBoxButton

@Composable
internal fun CultureDialogQuestionBottomSheetComponent(modifier: Modifier = Modifier, onClick: () -> Unit) {
    LegoBoxButton(
        contentStr = "确定",
        modifier = modifier
    ) {
        onClick()
    }
}