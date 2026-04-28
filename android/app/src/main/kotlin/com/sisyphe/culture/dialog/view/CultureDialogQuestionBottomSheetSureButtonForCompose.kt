package com.sisyphe.culture.dialog.view

import android.content.Context
import android.util.AttributeSet
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.ComposeView
import androidx.constraintlayout.widget.ConstraintLayout
import com.sisyphe.culture.component.CultureDialogQuestionBottomSheetComponent

class CultureDialogQuestionBottomSheetSureButtonForCompose @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs) {

    private var onClick: () -> Unit = {}

    fun setOnClickListener(onClick: () -> Unit) {
        this.onClick = onClick
    }

    init {
        addView(ComposeView(context).apply {
            setContent {
                CultureDialogQuestionBottomSheetComponent(modifier = Modifier.fillMaxSize()) {
                    onClick()
                }
            }
            layoutParams = LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT)
        })
    }
}