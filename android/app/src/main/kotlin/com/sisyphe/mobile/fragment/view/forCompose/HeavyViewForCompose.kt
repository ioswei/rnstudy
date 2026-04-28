package com.sisyphe.mobile.fragment.view.forCompose

import android.content.Context
import android.util.AttributeSet
import android.widget.FrameLayout
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.ComposeView
import androidx.lifecycle.ViewModelStoreOwner
import com.sisyphe.gaea.pojo.response.HeavyProductListResponse
import com.sisyphe.mobile.components.HeavyComponent
import com.sisyphe.mobile.components.HeavyViewModel

class HeavyViewForCompose @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null,
    private val viewModelStoreOwner: ViewModelStoreOwner,
    private val heavyViewModel: HeavyViewModel
) : FrameLayout(context, attrs) {

    private var onHighlightStateChangeListener: (id: Int) -> Unit = { _ -> }

    fun setOnHighlightStateChangeListener(listener: (Int) -> Unit) {
        this.onHighlightStateChangeListener = listener
    }

    private var onWantedStateChangeListener: (id: Int, wanted: Boolean, wantedNumber: Int) -> Unit = { _, _, _ -> }

    fun setOnWantedStateChangeListener(listener: (Int, Boolean, Int) -> Unit) {
        this.onWantedStateChangeListener = listener
    }

    init {
        addView(ComposeView(context).apply {
            setContent {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(color = Color.Transparent)
                ) {
                    HeavyComponent(
                        modifier = Modifier.fillMaxWidth(),
                        viewModelStoreOwner = viewModelStoreOwner,
                        heavyViewModel = heavyViewModel,
                        onHighlightStateChangeListener = { id ->
                            onHighlightStateChangeListener(id)
                        },
                        onWantedStateChangeListener = { id, wanted, wantedNumber ->
                            onWantedStateChangeListener(id, wanted, wantedNumber)
                        }
                    )
                }
            }
        }, LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT))
    }

    fun insert(heavyProductList: List<HeavyProductListResponse.HeavyProductListEntity>) {
        heavyViewModel.insertHeavyList(heavyProductList)
    }
}