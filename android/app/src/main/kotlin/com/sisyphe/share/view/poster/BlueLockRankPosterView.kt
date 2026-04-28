package com.sisyphe.share.view.poster

import android.content.Context
import android.graphics.Color
import android.util.AttributeSet
import android.view.View
import androidx.constraintlayout.widget.ConstraintLayout
import com.sisyphe.framework.share.Type
import com.sisyphe.mobile.R
import com.sisyphe.share.entity.poster.PosterBlueLockRankShareData
import com.sisyphe.toolkit.px
import com.totoro.annotation.CornerSize
import com.totoro.annotation.PosterOverlayType
import com.totoro.annotation.PosterViewScanner
import com.totoro.tracker.PosterOverlayBlurTracker
import com.totoro.tracker.PosterViewCornerTracker
import com.totoro.tracker.PosterViewRenderTracker

/**
 * 蓝色禁区投票海报页面
 */
@PosterViewScanner(posterType = Type.PosterType.BLUE_LOCK_RANK, posterOverlayType = PosterOverlayType.OVERLAY_BLUR)
class BlueLockRankPosterView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs), PosterViewRenderTracker<PosterBlueLockRankShareData>, PosterOverlayBlurTracker, PosterViewCornerTracker {

    private var contentView = BlueLockRankView(context)

    init {
        addView(contentView)
    }

    override fun render(posterShareTracker: PosterBlueLockRankShareData) {
        contentView.render(posterShareTracker)
    }

    override fun getCornerSize(): CornerSize {
        return CornerSize.of(0.px())
    }

    override fun getBlurRadius(): Float {
        return 25f
    }

    override fun getOverlayView(): View {
        return contentView.getOverlayViewDeclaration()
    }
}