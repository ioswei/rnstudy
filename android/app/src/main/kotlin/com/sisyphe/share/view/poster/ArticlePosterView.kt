package com.sisyphe.share.view.poster

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import androidx.constraintlayout.widget.ConstraintLayout
import com.sisyphe.framework.image.loadSrcImage
import com.sisyphe.framework.share.Type
import com.sisyphe.mobile.databinding.LibShareLayoutArticlePosterBinding
import com.sisyphe.share.entity.poster.ArticlePosterShareEntity
import com.sisyphe.share.view.bus.PosterFooterView
import com.sisyphe.share.view.bus.PosterHeaderView
import com.totoro.annotation.PosterOverlayType
import com.totoro.annotation.PosterViewScanner
import com.totoro.tracker.PosterOverlayBlurTracker
import com.totoro.tracker.PosterViewRenderTracker

/**
 * 文章详情海报分享
 */
@PosterViewScanner(posterType = Type.PosterType.ARTICLE, posterPriority = 0U, posterOverlayType = PosterOverlayType.OVERLAY_BLUR)
class ArticlePosterView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs), PosterViewRenderTracker<ArticlePosterShareEntity>, PosterOverlayBlurTracker {

    private val binding: LibShareLayoutArticlePosterBinding = LibShareLayoutArticlePosterBinding.inflate(LayoutInflater.from(context), this, true)

    override fun render(posterShareTracker: ArticlePosterShareEntity) {
        binding.libShareLayoutArticlePosterTopView.apply {
            setTitle("书单")
            setTheme(PosterHeaderView.Theme.WHITE)
        }

        binding.libShareLayoutArticlePosterBottomView.apply {
            setTheme(PosterFooterView.Theme.WHITE)
        }

        binding.libShareLayoutArticlePosterTitle.text = posterShareTracker.title
        binding.libShareLayoutArticlePosterDescription.text = posterShareTracker.description
        binding.libShareLayoutArticlePosterCategory.text = posterShareTracker.category
        binding.libShareLayoutArticlePosterCoversContainer.insertData(posterShareTracker.coverList)
        binding.libShareLayoutArticlePosterBackgroundImageView.loadSrcImage(url = posterShareTracker.posterImageUrl)
    }

    override fun getOverlayView(): View {
        return binding.libShareLayoutArticlePosterContentView
    }

    override fun getBlurRadius(): Float {
        return 25f
    }
}