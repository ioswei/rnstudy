package com.sisyphe.share.view.poster

import android.content.Context
import android.util.AttributeSet
import android.view.View
import androidx.constraintlayout.widget.ConstraintLayout
import com.sisyphe.framework.share.Type
import com.sisyphe.share.entity.poster.CalendarAnimShareEntity
import com.sisyphe.toolkit.px
import com.totoro.annotation.CornerSize
import com.totoro.annotation.PosterOverlayType
import com.totoro.annotation.PosterViewScanner
import com.totoro.tracker.PosterOverlayOverrideTracker
import com.totoro.tracker.PosterViewCornerTracker
import com.totoro.tracker.PosterViewRenderTracker

@PosterViewScanner(posterType = Type.PosterType.CALENDAR_ANIM_NO_COMMENT, posterPriority = 0u, posterOverlayType = PosterOverlayType.OVERLAY_OVERRIDE)
class CalendarAnimExtractViewTwo @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs), PosterViewRenderTracker<CalendarAnimShareEntity>, PosterOverlayOverrideTracker, PosterViewCornerTracker {

    private var contentView = CalendarAnimExtractView(context)

    init {
        addView(contentView)
    }

    override fun getOverlayViewDeclaration(): Class<out View> {
        return contentView.getOverlayViewDeclaration()
    }

    override fun render(posterShareTracker: CalendarAnimShareEntity) {
        contentView.render(posterShareTracker)
    }

    override fun getCornerSize(): CornerSize {
        return CornerSize.of(8.px())
    }

}