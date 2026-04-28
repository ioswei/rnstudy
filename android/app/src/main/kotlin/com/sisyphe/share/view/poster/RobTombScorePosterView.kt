package com.sisyphe.share.view.poster

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color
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
import com.sisyphe.mobile.databinding.LibShareLayoutRobTombScorePosterBinding
import com.sisyphe.share.entity.poster.RobTombScorePosterShareEntity
import com.sisyphe.toolkit.CommonConstant
import com.poseidon.Poseidon
import com.sisyphe.framework.image.loadSrcImage
import com.sisyphe.toolkit.roundPx
import com.totoro.annotation.PosterOverlayType
import com.totoro.annotation.PosterViewScanner
import com.totoro.tracker.PosterOverlaySolidColorTracker
import com.totoro.tracker.PosterViewRenderTracker

/**
 * 盗墓分数页面
 */
@PosterViewScanner(posterType = Type.PosterType.ROB_TOMB_SCORE, posterPriority = 0u, posterOverlayType = PosterOverlayType.OVERLAY_SOLID_COLOR)
class RobTombScorePosterView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs), PosterViewRenderTracker<RobTombScorePosterShareEntity>, PosterOverlaySolidColorTracker {

    private val mBinding = LibShareLayoutRobTombScorePosterBinding.inflate(LayoutInflater.from(context), this, true)

    override fun render(posterShareTracker: RobTombScorePosterShareEntity) {
        val score = posterShareTracker.score
        if (score == 100) {
            mBinding.libShareLayoutRobTombScorePoster0.visibility = View.VISIBLE
            mBinding.libShareLayoutRobTombScorePoster0.setImageResource(R.mipmap.lib_share_layout_rob_tomb_poster_score_1)
            mBinding.libShareLayoutRobTombScorePoster1.visibility = View.VISIBLE
            mBinding.libShareLayoutRobTombScorePoster1.setImageResource(R.mipmap.lib_share_layout_rob_tomb_poster_score_0)
            mBinding.libShareLayoutRobTombScorePoster2.visibility = View.VISIBLE
            mBinding.libShareLayoutRobTombScorePoster2.setImageResource(R.mipmap.lib_share_layout_rob_tomb_poster_score_0)
        } else if (score < 10) {
            mBinding.libShareLayoutRobTombScorePoster0.visibility = View.VISIBLE
            mBinding.libShareLayoutRobTombScorePoster0.setImageResource(getScoreImg(score))
            mBinding.libShareLayoutRobTombScorePoster1.visibility = View.GONE
            mBinding.libShareLayoutRobTombScorePoster2.visibility = View.GONE
            if (score == 5) {
                mBinding.libShareLayoutRobTombScorePoster0.setImageResource(R.mipmap.lib_share_layout_rob_tomb_poster_score_5)
            } else {
                mBinding.libShareLayoutRobTombScorePoster0.setImageResource(R.mipmap.lib_share_layout_rob_tomb_poster_score_0)
            }
        } else {
            val stringScore = score.toString()
            val number0: String = stringScore.substring(0, 1)
            val number1: String = stringScore.substring(1, 2)
            mBinding.libShareLayoutRobTombScorePoster0.visibility = View.VISIBLE
            mBinding.libShareLayoutRobTombScorePoster0.setImageResource(getScoreImg(number0.toInt()))
            mBinding.libShareLayoutRobTombScorePoster1.visibility = View.VISIBLE
            mBinding.libShareLayoutRobTombScorePoster1.setImageResource(getScoreImg(number1.toInt()))
            mBinding.libShareLayoutRobTombScorePoster2.visibility = View.GONE
        }

        //勋章不能点亮
        if (score < 60) {
            mBinding.libShareLayoutRobTombScorePosterMedal.setImageResource(R.mipmap.lib_share_ic_score_no_good_bg)
        } else {
            //勋章已点亮
            mBinding.libShareLayoutRobTombScorePosterMedal.setImageResource(R.mipmap.lib_share_ic_score_good_bg)
        }

        val token = Poseidon.getString(CommonConstant.SpKey.AUTHORIZATION)
        // 判断是否登录
        if (token.isNotEmpty()) {
            if (Cache.userInfo != null) {
                val data: UserInfoResponse = Cache.userInfo!!
                data.avatarUrl?.let {
                    mBinding.libShareLayoutRobTombScorePosterHead.loadSrcImage(
                        url = it,
                        isCircleCrop = true,
                        placeResource = R.drawable.lib_framework_man,
                        errorResource = R.drawable.lib_framework_man,
                    )
                }

                mBinding.libShareLayoutRobTombScorePosterName.text = data.nickName
            }
        }

        val qrUrl = "${SisypheConfig.H5_URL}/h5/activity/2024/dm01.html?from=dati"
        //二维码分享
        mBinding.libShareLayoutRobTombScorePosterQr.setImageBitmap(createQRCodeBitmap(qrUrl))


    }


    private fun getScoreImg(score: Int): Int {
        when (score) {
            0 -> {
                return R.mipmap.lib_share_layout_rob_tomb_poster_score_0
            }

            1 -> {
                return R.mipmap.lib_share_layout_rob_tomb_poster_score_1
            }

            2 -> {
                return R.mipmap.lib_share_layout_rob_tomb_poster_score_2
            }

            3 -> {
                return R.mipmap.lib_share_layout_rob_tomb_poster_score_3
            }

            4 -> {
                return R.mipmap.lib_share_layout_rob_tomb_poster_score_4
            }

            5 -> {
                return R.mipmap.lib_share_layout_rob_tomb_poster_score_5
            }

            6 -> {
                return R.mipmap.lib_share_layout_rob_tomb_poster_score_6
            }

            7 -> {
                return R.mipmap.lib_share_layout_rob_tomb_poster_score_7
            }

            8 -> {
                return R.mipmap.lib_share_layout_rob_tomb_poster_score_8
            }

            9 -> {
                return R.mipmap.lib_share_layout_rob_tomb_poster_score_9
            }

            else -> {
                return R.mipmap.lib_share_layout_rob_tomb_poster_score_0
            }
        }

    }


    /**
     * 生成二维码
     */
    private fun createQRCodeBitmap(url: String): Bitmap {
        return QRCodeCreate.createQRCode(url, 100.roundPx(), 100.roundPx(), 0, "#254F73", false)
    }

    override fun getOverlayColor(): Int {
        return Color.parseColor("#242D35")
    }
}