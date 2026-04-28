package com.sisyphe.user.activity

import android.content.res.ColorStateList
import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.constraintlayout.widget.ConstraintLayout.LayoutParams
import androidx.recyclerview.widget.GridLayoutManager
import com.alibaba.android.arouter.facade.annotation.Route
import com.gaea.viewModel.UserViewModel
import com.pocket.doraemon.SystemBarIconAppearance
import com.pocket.doraemon.statusBarHeight
import com.pocket.doraemon.systemBarAppearance
import com.poseidon.Poseidon
import com.sisyphe.framework.MedalTypeEnum
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.image.loadSrcSupportGif
import com.sisyphe.framework.utils.jumpNewAction

import com.sisyphe.gaea.pojo.response.ActivityConfigResponse
import com.sisyphe.gaea.pojo.user.response.UserMedalResponse
import com.sisyphe.share.BasePosterShareDialog
import com.sisyphe.share.bean.ShareEnum
import com.sisyphe.share.bean.ShareObject
import com.sisyphe.share.utils.PagePosterType
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.alphaColor
import com.sisyphe.toolkit.roundPx
import com.sisyphe.user.activity.adapter.MedalAdapter
import com.sisyphe.mobile.databinding.LibUserActivityUserMedalBinding
import com.sisyphe.user.dialog.MedalDetailDialog
import dagger.hilt.android.AndroidEntryPoint
import java.math.BigDecimal
import java.math.RoundingMode

@AndroidEntryPoint
@Route(path = Router.ActivityScope.userMedalAct, name = "我的勋章")
class UserMedalActivity : AppCompatActivity() {

    private lateinit var binding: LibUserActivityUserMedalBinding

    private val userViewModel: UserViewModel by viewModels()

    private var shareText: String = ""

    private val mAdapter by lazy {
        MedalAdapter { medalEntity ->
            into30YearMedalDialog(medalEntity)
        }
    }

    private fun into30YearMedalDialog(medalEntity: UserMedalResponse.UserMedalBean.UserMedalEntity) {
        MedalDetailDialog(medalEntity) {
            if (medalEntity.light) {
                if ("badge_30" == medalEntity.type) {
                    BasePosterShareDialog(
                        PagePosterType.PAGE_TYPE_POSTER_ANNIVERSARY_MEDAL,
                        shareDataConverter(medalEntity, PagePosterType.PAGE_TYPE_POSTER_ANNIVERSARY_MEDAL),
                        null,
                        this
                    ).open(supportFragmentManager)
                } else {
                    BasePosterShareDialog(
                        PagePosterType.PAGE_TYPE_POSTER_MEDAL,
                        shareDataConverter(medalEntity, PagePosterType.PAGE_TYPE_POSTER_MEDAL),
                        null,
                        this
                    ).open(supportFragmentManager)
                }
            } else {
                jumpNewAction(
                    linkType = medalEntity.linkType,
                    sourceName = "我的勋章",
                    skipValue = medalEntity.skipValue,
                )
            }
        }.show(supportFragmentManager, "MedalDetailDialog")
    }

    /**
     * 分享数据转换器
     */
    private fun shareDataConverter(medalEntity: UserMedalResponse.UserMedalBean.UserMedalEntity, type: PagePosterType): ShareObject {
        val shareTextContent = when (type) {
            PagePosterType.PAGE_TYPE_POSTER_MEDAL -> {
                shareText
            }

            PagePosterType.PAGE_TYPE_POSTER_ANNIVERSARY_MEDAL -> {
                medalEntity.ranking.toString()
            }

            else -> {
                ""
            }
        }
        val normalObject = ShareObject.NormalObject(
            title = medalEntity.badgeName,
            desc = medalEntity.badgeRemark,
            coverUrl = medalEntity.badgeImage,
            authorPress = medalEntity.getTime.toString(),
            shareText = shareTextContent,
            medalType = getMedalType(medalEntity.type)
        )
        return ShareObject(
            stype = ShareEnum.SourceType.USER_MEDAL,
            qrUrl = medalEntity.skipValue,
            null,
            normalObject = normalObject
        )
    }


    /**
     * 把后端返回的type 数据转换成枚举
     * 便于区分和扩展
     */
    private fun getMedalType(type: String): MedalTypeEnum.SourceType {
        return if (type.isEmpty()) {
            MedalTypeEnum.SourceType.OTHER
        } else if (type == "badge_30") {
            MedalTypeEnum.SourceType.THIRTY_YEAR
        } else {
            MedalTypeEnum.SourceType.OTHER
        }
    }


    /**
     * 列表向上滚动的阈值
     */
    private val threshold = 112.roundPx()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = LibUserActivityUserMedalBinding.inflate(LayoutInflater.from(this), null, false)
        setContentView(binding.root)
        systemBarAppearance {
            systemWindowFits(true)
            statusBarIconAppearance(SystemBarIconAppearance.WHITE)
        }
        initView()
        loadData()

    }

    private fun initView() {
        val activityConfig = Poseidon.getObject(CommonConstant.SpKey.ACTIVITY_CONFIG_ENTRANCE, ActivityConfigResponse.ActivityConfigEntity::class.java)
        activityConfig?.let {
            binding.libUserActivityUserMedalMarketImage.loadSrcSupportGif(
                url = it.thirdOperation.operationPositionPatternUrl,
                loopCount = 1
            )

            binding.libUserActivityUserMedalMarketImage.setRepeatClickListener {
                jumpNewAction(
                    linkType = it.thirdOperation.linkType,
                    sourceName = "我的勋章",
                    skipValue = it.thirdOperation.skipValue,
                    subSkipValue = it.thirdOperation.subSkipValue,
                    subSkipType = it.thirdOperation.subSkipType,
                    skipName = it.thirdOperation.skipName,
                )
            }
        }

        binding.libUserActivityUserMedalTitleBar.apply {
            layoutParams = (layoutParams as LayoutParams).apply {
                height = statusBarHeight() + 44f.roundPx()
                setPadding(0, statusBarHeight(), 0, 0)
            }
        }
        binding.libUserActivityUserMedalBack.apply {
            layoutParams = (layoutParams as LayoutParams).apply {
                setMargins(0, statusBarHeight(), 0, 0)
            }
            val backStates = arrayOf(
                intArrayOf(android.R.attr.state_selected),
                intArrayOf()
            )
            val backColors = intArrayOf(
                Color.parseColor("#000000"),
                Color.parseColor("#ffffff")
            )
            imageTintList = ColorStateList(backStates, backColors)
            setRepeatClickListener {
                finish()
            }
        }

        binding.libUserActivityUserMedalScrollView.setOnScrollChangeListener { v, scrollX, scrollY, oldScrollX, oldScrollY ->
            val alpha = BigDecimal(scrollY).divide(BigDecimal(threshold), 2, RoundingMode.HALF_EVEN).toDouble()
            binding.libUserActivityUserMedalTitleText.setTextColor(alphaColor(Color.BLACK, alpha))
            with(binding.libUserActivityUserMedalTitleBar) {
                setBackgroundColor(alphaColor(Color.WHITE, alpha))
            }
            binding.libUserActivityUserMedalBack.apply {
                isSelected = alpha >= 1
            }
        }

        binding.libUserActivityUserMedalRv.apply {
            layoutManager = GridLayoutManager(this@UserMedalActivity, 3)
            adapter = mAdapter
        }
    }


    /**
     * 获取勋章列表数据
     */
    private fun loadData() {
        userViewModel.getMedalList().observe(this) { res ->
            res?.response?.let {
                shareText = it.data.sharText
                val data = ArrayList<Any>()
                data.addAll(it.data.data)
                if (it.data.more) {
                    data.add(MedalAdapter.ItemType.TYPE_MORE_MEDAL)
                }
                mAdapter.setData(data)
            }
        }
    }

}