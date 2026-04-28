package com.sisyphe.share.view.poster

import android.content.Context
import android.graphics.Color
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import androidx.constraintlayout.widget.ConstraintLayout
import com.sisyphe.framework.Cache
import com.sisyphe.framework.image.loadSrcImage
import com.sisyphe.framework.share.Type
import com.sisyphe.mobile.databinding.LibShareLayoutBadgePosterBinding
import com.sisyphe.share.entity.poster.BadgePosterShareEntity
import com.sisyphe.share.view.bus.PosterBlockbusterFooterView.Theme
import com.totoro.annotation.PosterOverlayType
import com.totoro.annotation.PosterViewScanner
import com.totoro.tracker.PosterOverlayBlurTracker
import com.totoro.tracker.PosterViewRenderTracker

@PosterViewScanner(posterType = Type.PosterType.BADGE, posterPriority = 0u, posterOverlayType = PosterOverlayType.OVERLAY_BLUR)
class BadgePosterView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs), PosterViewRenderTracker<BadgePosterShareEntity>, PosterOverlayBlurTracker {

    private val binding: LibShareLayoutBadgePosterBinding = LibShareLayoutBadgePosterBinding.inflate(LayoutInflater.from(context), this, true)

    override fun render(posterShareTracker: BadgePosterShareEntity) {
        val badgeInfo = posterShareTracker.badgeInfo

        Cache.userInfo?.avatarUrl?.let {
            binding.libShareLayoutBadgePosterAvatar.loadSrcImage(url = it, isCircleCrop = true, placeResource = null)
        }
        Cache.userInfo?.nickName?.let {
            binding.libShareLayoutBadgePosterUserName.apply {
                text = String.format("%s", it)
                setTextColor(Color.parseColor(badgeInfo.themeColor))
            }
        }

        binding.libShareLayoutBadgePosterBackground.loadSrcImage(url = badgeInfo.badgeBgImage)
        binding.libShareLayoutBadgePosterLogo.loadSrcImage(url = badgeInfo.badgeImage)
        binding.libShareLayoutBadgePosterBadgeName.apply {
            text = String.format("%s", badgeInfo.badgeName)
            setTextColor(Color.parseColor(badgeInfo.themeColor))
        }
        binding.libShareLayoutBadgePosterBadgeDescription.apply {
            text = String.format("%s", badgeInfo.badgeRemark)
            setTextColor(Color.parseColor(badgeInfo.themeColor))
        }
        binding.libShareLayoutBadgePosterBadgeTime.apply {
            text = String.format("%s获得", badgeInfo.getTime)
            setTextColor(Color.parseColor(badgeInfo.themeColor))
        }

        binding.libShareLayoutBadgePosterBadgeBottomView.apply {
            setDescription("参与主题活动")
            setUrl(posterShareTracker.url)
            setTheme(Theme.WHITE)
        }
    }

    override fun getBlurRadius(): Float {
        return 20f
    }

    override fun getOverlayView(): View {
        return binding.libShareLayoutBadgePosterBackground
    }

}