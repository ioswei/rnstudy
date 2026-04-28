package com.sisyphe.share.view.poster

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import androidx.constraintlayout.widget.ConstraintLayout
import com.poseidon.Poseidon
import com.sisyphe.authorization.response.UserInfoResponse
import com.sisyphe.framework.Cache
import com.sisyphe.framework.image.loadSrcImage
import com.sisyphe.framework.share.Type
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibShareLayoutBlueLockPartnerExtractBinding
import com.sisyphe.share.entity.poster.PosterBlueLockPartnerShareData
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.px
import com.totoro.annotation.CornerSize
import com.totoro.annotation.PosterOverlayType
import com.totoro.annotation.PosterViewScanner
import com.totoro.tracker.PosterOverlayBlurTracker
import com.totoro.tracker.PosterViewCornerTracker
import com.totoro.tracker.PosterViewRenderTracker
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

/**
 * 蓝色禁区搭档海报页面
 */
@PosterViewScanner(posterType = Type.PosterType.BLUE_LOCK_PARTNER, posterPriority = 0u, posterOverlayType = PosterOverlayType.OVERLAY_BLUR)
class BlueLockPartnerView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs), PosterViewRenderTracker<PosterBlueLockPartnerShareData>, PosterOverlayBlurTracker, PosterViewCornerTracker {

    private val binding = LibShareLayoutBlueLockPartnerExtractBinding.inflate(LayoutInflater.from(context), this, true)

    override fun render(posterShareTracker: PosterBlueLockPartnerShareData) {

        posterShareTracker.data.data.roleInfo.let {
            if (it.isNotEmpty()) {
                val firstRole = it[0]
                binding.libShareLayoutBlueLockPartnerExtractImageLeft.loadSrcImage(
                    url = firstRole.img
                )
                binding.libShareLayoutBlueLockPartnerExtractTitleLeft.text = firstRole.name

                if (it.size > 1) {
                    val secondRole = it[1]
                    binding.libShareLayoutBlueLockPartnerExtractImageRight.loadSrcImage(
                        url = secondRole.img
                    )
                    binding.libShareLayoutBlueLockPartnerExtractTitleRight.text = secondRole.name
                }
            }
        }

        val token = Poseidon.getString(CommonConstant.SpKey.AUTHORIZATION)
        // 判断是否登录
        if (token.isNotEmpty()) {
            if (Cache.userInfo != null) {
                val data: UserInfoResponse = Cache.userInfo!!
                binding.libShareLayoutBlueLockPartnerExtractVoteHead.loadSrcImage(
                    url = data.avatarUrl ?: "",
                    placeResource = R.drawable.lib_framework_man,
                    errorResource = R.drawable.lib_framework_man,
                    isCircleCrop = true
                )
                binding.libShareLayoutBlueLockPartnerExtractVoteName.text = data.nickName
            }
        }

        //我投的票数
        binding.libShareLayoutBlueLockPartnerExtractForHimVoteNum.text = posterShareTracker.data.data.myRankNum.toString()

        //当前排名
        binding.libShareLayoutBlueLockPartnerExtractRank.text = String.format("No.%s", posterShareTracker.data.data.rankNum.toString())

        //当前票数
        binding.libShareLayoutBlueLockPartnerExtractVoteNum.text = formatNumberWithoutCurrency(posterShareTracker.data.data.num.toLong())


        //前三名排行数据

        posterShareTracker.data.ranks.let {

            //显示排行榜第一行数据
            if (it.isNotEmpty()) {
                val name1 = it[0].roleInfo[0].name
                val name2 = it[0].roleInfo[1].name
                binding.libShareLayoutBlueLockPartnerExtractRank1.libShareItemBlueLockRankName.text = String.format("%s&%s", name1, name2)

                binding.libShareLayoutBlueLockPartnerExtractRank1.libShareItemBlueLockRankPartnerLeft.loadSrcImage(
                    url = it[0].roleInfo[0].img
                )

                binding.libShareLayoutBlueLockPartnerExtractRank1.libShareItemBlueLockRankPartnerRight.loadSrcImage(
                    url = it[0].roleInfo[1].img
                )

                val percentage = it[0].percentage
                binding.libShareLayoutBlueLockPartnerExtractRank1.libShareItemBlueLockRankIndex.text = String.format("%s", 1)

                binding.libShareLayoutBlueLockPartnerExtractRank1.libShareItemBlueLockRankTicket.apply {
                    val mLayoutParams = this.layoutParams as LayoutParams
                    mLayoutParams.horizontalWeight = (percentage.toFloat() / 100f)
                    this.layoutParams = mLayoutParams
                    text = formatNumberWithoutCurrency(it[0].num.toLong())
                }
                binding.libShareLayoutBlueLockPartnerExtractRank1.libShareItemBlueLockRankTicketEmpty.apply {
                    val mLayoutParams = this.layoutParams as LayoutParams
                    mLayoutParams.horizontalWeight = 1f - (percentage.toFloat() / 100f)
                    this.layoutParams = mLayoutParams
                }
            }

            //显示排行榜第二行数据
            if (it.size > 1) {
                val data = it[1]
                val name1 = data.roleInfo[0].name
                val name2 = data.roleInfo[1].name
                binding.libShareLayoutBlueLockPartnerExtractRank2.libShareItemBlueLockRankName.text = String.format("%s&%s", name1, name2)
                binding.libShareLayoutBlueLockPartnerExtractRank2.libShareItemBlueLockRankPartnerLeft.loadSrcImage(
                    url = data.roleInfo[0].img
                )

                binding.libShareLayoutBlueLockPartnerExtractRank2.libShareItemBlueLockRankPartnerRight.loadSrcImage(
                    url = data.roleInfo[1].img
                )
                val percentage = data.percentage
                binding.libShareLayoutBlueLockPartnerExtractRank2.libShareItemBlueLockRankIndex.text = String.format("%s", 2)
                binding.libShareLayoutBlueLockPartnerExtractRank2.libShareItemBlueLockRankTicket.apply {
                    val mLayoutParams = this.layoutParams as LayoutParams
                    mLayoutParams.horizontalWeight = (percentage.toFloat() / 100f)
                    this.layoutParams = mLayoutParams
                    text = formatNumberWithoutCurrency(it[1].num.toLong())
                }
                binding.libShareLayoutBlueLockPartnerExtractRank2.libShareItemBlueLockRankTicketEmpty.apply {
                    val mLayoutParams = this.layoutParams as LayoutParams
                    mLayoutParams.horizontalWeight = 1f - (percentage.toFloat() / 100f)
                    this.layoutParams = mLayoutParams
                }
            }

            //显示第三行代码
            if (it.size > 2) {
                val data = it[2]
                val name1 = data.roleInfo[0].name
                val name2 = data.roleInfo[1].name
                binding.libShareLayoutBlueLockPartnerExtractRank3.libShareItemBlueLockRankName.text = String.format("%s&%s", name1, name2)

                binding.libShareLayoutBlueLockPartnerExtractRank3.libShareItemBlueLockRankPartnerLeft.loadSrcImage(
                    url = data.roleInfo[0].img
                )

                binding.libShareLayoutBlueLockPartnerExtractRank3.libShareItemBlueLockRankPartnerRight.loadSrcImage(
                    url = data.roleInfo[1].img
                )

                val percentage = data.percentage
                binding.libShareLayoutBlueLockPartnerExtractRank3.libShareItemBlueLockRankIndex.text = String.format("%s", 3)
                binding.libShareLayoutBlueLockPartnerExtractRank3.libShareItemBlueLockRankTicket.apply {
                    val mLayoutParams = this.layoutParams as LayoutParams
                    mLayoutParams.horizontalWeight = (percentage.toFloat() / 100f)
                    this.layoutParams = mLayoutParams
                    text = formatNumberWithoutCurrency(it[2].num.toLong())
                }
                binding.libShareLayoutBlueLockPartnerExtractRank3.libShareItemBlueLockRankTicketEmpty.apply {
                    val mLayoutParams = this.layoutParams as LayoutParams
                    mLayoutParams.horizontalWeight = 1f - (percentage.toFloat() / 100f)
                    this.layoutParams = mLayoutParams
                }
            }
        }

        //二维码分享
        binding.libSharePosterBottomView.setRqcode(descrip = "参与线上活动", qrUrl = posterShareTracker.data.shareUrl)
    }

    private fun formatNumberWithoutCurrency(amount: Long): String {
        val symbols = DecimalFormatSymbols(Locale.getDefault()).apply {
            groupingSeparator = ','
        }
        val formatter = DecimalFormat("#,###", symbols)
        return formatter.format(amount)
    }


    override fun getCornerSize(): CornerSize {
        return CornerSize.of(8.px())
    }

    override fun getBlurRadius(): Float {
        return 20f
    }

    override fun getOverlayView(): View {
        return binding.libShareLayoutBlueLockPartnerExtractGaussianBg
    }

}