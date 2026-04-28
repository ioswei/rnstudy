package com.sisyphe.share.view.poster

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import androidx.constraintlayout.widget.ConstraintLayout
import com.sisyphe.framework.Cache
import com.sisyphe.framework.LoginJumpUtils
import com.sisyphe.framework.R
import com.sisyphe.framework.image.loadSrcImage
import com.sisyphe.framework.share.Type
import com.sisyphe.mobile.databinding.LibShareLayoutBlockBusterPosterBinding
import com.sisyphe.share.entity.poster.ActivityBlockbusterShareEntity
import com.sisyphe.share.view.bus.PosterBlockbusterFooterView
import com.totoro.annotation.PosterOverlayType
import com.totoro.annotation.PosterViewScanner
import com.totoro.tracker.PosterOverlayBlurTracker
import com.totoro.tracker.PosterViewRenderTracker

/**
 * 活动海报分享
 */
@PosterViewScanner(posterType = Type.PosterType.BLOCKBUSTER, posterPriority = 0u, posterOverlayType = PosterOverlayType.OVERLAY_BLUR)
class BlockbusterPosterView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs), PosterViewRenderTracker<ActivityBlockbusterShareEntity>, PosterOverlayBlurTracker {

    private val mBinding = LibShareLayoutBlockBusterPosterBinding.inflate(LayoutInflater.from(context), this, true)

    override fun getOverlayView(): View {
        return mBinding.libShareLayoutActivityPosterImage
    }

    override fun getBlurRadius(): Float {
        return 25f
    }

    override fun render(posterShareTracker: ActivityBlockbusterShareEntity) {

        //显示图片
        mBinding.libShareLayoutActivityPosterImage.loadSrcImage(
            url = posterShareTracker.posterImageUrl
        )


        //设置分享url
        val shareUrl = posterShareTracker.url + "&isShare=1"
        mBinding.libShareLayoutActivityPosterBottomView.apply {
            setTheme(PosterBlockbusterFooterView.Theme.WHITE)
            setUrl(shareUrl)
            setDescription("发现更多重磅好物")
        }

        mBinding.libShareLayoutBlockBusterPosterContent.text = posterShareTracker.posterDesc

        //用户登录情况下
        if (LoginJumpUtils.isLoginJump(context, false)) {
            val userInfo = Cache.userInfo
            userInfo?.apply {
                mBinding.libShareLayoutBlockBusterPosterHead.loadSrcImage(
                    url = this.avatarUrl ?: "",
                    placeResource = R.drawable.lib_framework_man,
                    errorResource = R.drawable.lib_framework_man,
                    isCircleCrop = true
                )
                mBinding.libShareLayoutBlockBusterPosterTitle.text = this.nickName
            }
            return
        }

        //用户未登录的情况
        mBinding.libShareLayoutBlockBusterPosterUserInfo.visibility = View.GONE

        //动态设置底部margin
        mBinding.libShareLayoutPosterFooterTypeNullSpace.visibility = View.VISIBLE
    }

}