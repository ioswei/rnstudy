package com.sisyphe.share.view.poster

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import androidx.constraintlayout.widget.ConstraintLayout
import com.sisyphe.framework.image.loadSrcImage
import com.sisyphe.framework.share.Type
import com.sisyphe.mobile.databinding.LibShareLayoutDefaultPosterBinding
import com.sisyphe.share.entity.poster.DefaultPosterShareEntity
import com.sisyphe.share.view.bus.PosterBlockbusterFooterView
import com.totoro.annotation.PosterOverlayType
import com.totoro.annotation.PosterViewScanner
import com.totoro.tracker.PosterOverlayBlurTracker
import com.totoro.tracker.PosterViewRenderTracker

@PosterViewScanner(posterType = Type.PosterType.DEFAULT, posterPriority = 0u, posterOverlayType = PosterOverlayType.OVERLAY_BLUR)
class DefaultPosterView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs), PosterViewRenderTracker<DefaultPosterShareEntity>, PosterOverlayBlurTracker {

    private val binding: LibShareLayoutDefaultPosterBinding = LibShareLayoutDefaultPosterBinding.inflate(LayoutInflater.from(context), this, true)

    override fun render(posterShareTracker: DefaultPosterShareEntity) {
        binding.libShareLayoutDefaultPosterImage.loadSrcImage(posterShareTracker.postImageUrl)
        binding.libShareLayoutDefaultPosterBottomView.apply {
            setTheme(PosterBlockbusterFooterView.Theme.WHITE)
            setUrl(posterShareTracker.shareUrl)
            setDescription("查看更多活动内容")
        }
    }

    override fun getBlurRadius(): Float {
        return 25f
    }

    override fun getOverlayView(): View {
        return binding.libShareLayoutDefaultPosterImage
    }

}