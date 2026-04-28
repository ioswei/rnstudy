package com.sisyphe.share.view.poster

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import androidx.constraintlayout.widget.ConstraintLayout
import com.sisyphe.framework.image.loadSrcImage
import com.sisyphe.framework.share.Type
import com.sisyphe.mobile.databinding.LibShareLayoutActivityPosterBinding
import com.sisyphe.share.entity.poster.ActivityPosterShareEntity
import com.sisyphe.share.view.bus.PosterFooterView
import com.totoro.annotation.PosterOverlayType
import com.totoro.annotation.PosterViewScanner
import com.totoro.tracker.PosterOverlayBlurTracker
import com.totoro.tracker.PosterViewRenderTracker

/**
 * 活动海报分享
 */
@PosterViewScanner(posterType = Type.PosterType.ACTIVITY, posterPriority = 0u, posterOverlayType = PosterOverlayType.OVERLAY_BLUR)
class ActivityPosterView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs), PosterViewRenderTracker<ActivityPosterShareEntity>, PosterOverlayBlurTracker {

    private val mBinding = LibShareLayoutActivityPosterBinding.inflate(LayoutInflater.from(context), this, true)


    override fun getOverlayView(): View {
        return mBinding.root
    }

    override fun getBlurRadius(): Float {
        return 25f
    }

    override fun render(posterShareTracker: ActivityPosterShareEntity) {
        mBinding.libShareLayoutActivityPosterTitle.text = posterShareTracker.title
        mBinding.libShareLayoutActivityPosterSubtitle.text = posterShareTracker.subtitle
        mBinding.libShareLayoutActivityPosterIntroduce.text = posterShareTracker.introduce
        mBinding.libShareLayoutActivityPosterCoversContainer.insertData(posterShareTracker.bookList)
        mBinding.libShareLayoutActivityPosterBackgroundImageView.loadSrcImage(
            url = posterShareTracker.postImageUrl
        )
        mBinding.libShareLayoutActivityPosterBottomView.apply {
            setTheme(PosterFooterView.Theme.WHITE)
            setUrl(posterShareTracker.shareUrl)
            setDescription("查看更多主题")
        }
    }
}