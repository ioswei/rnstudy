package com.sisyphe.culture.activity

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.lego.button.LegoBoxButton
import com.lego.button.LegoBoxButtonSize
import com.lego.design.lego_design_spacing_m
import com.sisyphe.culture.component.CultureInfoComponent
import com.sisyphe.culture.component.CultureInfoScaffold

@Preview
@Composable
private fun CultureInfoPreview() {
    CultureInfoScaffold(
        bottomBar = {
            LegoBoxButton(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = lego_design_spacing_m),
                size = LegoBoxButtonSize.SIZE_XL,
                contentStr = "提交",
                isBlockButton = true
            ) {

            }
        }
    ) {
        CultureInfoComponent(modifier = Modifier)
    }
}