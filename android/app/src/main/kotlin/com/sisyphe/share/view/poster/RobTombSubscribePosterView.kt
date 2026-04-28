package com.sisyphe.share.view.poster

import android.content.Context
import android.graphics.Bitmap
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import androidx.constraintlayout.widget.ConstraintLayout
import com.sisyphe.authorization.response.UserInfoResponse
import com.sisyphe.config.SisypheConfig
import com.sisyphe.framework.Cache
import com.sisyphe.framework.utils.QRCodeCreate
import com.sisyphe.mobile.R
import com.sisyphe.framework.share.Type
import com.sisyphe.mobile.databinding.LibShareLayoutRobTombSubscribePosterBinding
import com.sisyphe.share.entity.poster.RobTombSubscribePosterShareEntity
import com.sisyphe.toolkit.CommonConstant
import com.poseidon.Poseidon
import com.sisyphe.framework.image.loadSrcImage
import com.sisyphe.toolkit.roundPx
import com.totoro.annotation.PosterOverlayType
import com.totoro.annotation.PosterViewScanner
import com.totoro.tracker.PosterOverlayBlurTracker
import com.totoro.tracker.PosterViewRenderTracker

/**
 * 盗墓订阅分享页面
 */
@PosterViewScanner(posterType = Type.PosterType.ROB_TOMB_SUBSCRIBE, posterPriority = 0u, posterOverlayType = PosterOverlayType.OVERLAY_BLUR)
class RobTombSubscribePosterView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs), PosterViewRenderTracker<RobTombSubscribePosterShareEntity>, PosterOverlayBlurTracker {
    private val mBinding = LibShareLayoutRobTombSubscribePosterBinding.inflate(LayoutInflater.from(context), this, true)
    override fun getBlurRadius(): Float {
        return 25f
    }

    override fun getOverlayView(): View {
        return mBinding.root
    }

    override fun render(posterShareTracker: RobTombSubscribePosterShareEntity) {

        //详情
        if (posterShareTracker.status == "CANCEL") {
            //已核销的时候则显示购买成功
            mBinding.libShareLayoutRobTombSubscribePosterSeal.setImageResource(R.mipmap.lib_share_ic_rob_tomb_buy_succeed)
            mBinding.libShareLayoutRobTombSubscribePosterHeadContent.text = String.format("在 %s购买成功", posterShareTracker.stationName)
        } else {
            //显示预约成功
            mBinding.libShareLayoutRobTombSubscribePosterSeal.setImageResource(R.mipmap.lib_share_ic_rob_tomb_subscribe_succeed)
            mBinding.libShareLayoutRobTombSubscribePosterHeadContent.text = String.format("在 %s预约成功", posterShareTracker.stationName)
        }


        val token = Poseidon.getString(CommonConstant.SpKey.AUTHORIZATION)
        // 判断是否登录
        if (token.isNotEmpty()) {
            if (Cache.userInfo != null) {
                val data: UserInfoResponse = Cache.userInfo!!
                data.avatarUrl?.let {
                    mBinding.libShareLayoutRobTombSubscribePosterHead.loadSrcImage(
                        url = it,
                        placeResource = R.drawable.lib_framework_man,
                        errorResource = R.drawable.lib_framework_man,
                        isCircleCrop = true
                    )
                }
                mBinding.libShareLayoutRobTombSubscribePosterHeadTitle.text = data.nickName
            }
        }

        //礼物
        mBinding.libShareLayoutRobTombSubscribePosterGift.loadSrcImage(
            url = posterShareTracker.productImg,
            placeResource = R.drawable.lib_framework_man,
            errorResource = R.drawable.lib_framework_man,
        )

        //礼物名称
        mBinding.libShareLayoutRobTombSubscribePosterContent.text = posterShareTracker.productDesc

        //产品名称
        mBinding.libShareLayoutRobTombSubscribePosterProductName.text = posterShareTracker.productName

        val qrUrl = "${SisypheConfig.H5_URL}/h5/activity/2024/dm01.html?from=detail"
        //二维码
        mBinding.libShareLayoutRobTombSubscribePosterQr.apply {
            setImageBitmap(createQRCodeBitmap(qrUrl))
            visibility = View.VISIBLE
        }
    }

    /**
     * 生成二维码
     */
    private fun createQRCodeBitmap(url: String): Bitmap {
        return QRCodeCreate.createQRCode(url, 420f.roundPx(), 420f.roundPx(), 0, false, "#000000")
    }

}