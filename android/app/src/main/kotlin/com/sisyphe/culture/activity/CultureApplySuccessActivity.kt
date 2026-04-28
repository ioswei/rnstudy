package com.sisyphe.culture.activity

import android.app.Application
import android.graphics.Bitmap
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.text.SpannableString
import android.text.Spanned
import android.text.style.DynamicDrawableSpan
import android.text.style.ImageSpan
import android.view.View
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.content.res.AppCompatResources
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.alibaba.android.arouter.facade.annotation.Autowired
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.gaea.ext.exec.entity.RemoteWrapResponse
import com.gaea.viewModel.CultureViewModel
import com.pocket.doraemon.statusBarHeight
import com.poseidon.Poseidon
import com.sisyphe.culture.event.RefreshCultureBottomRegistrationEvent
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibCultureActivityCultureApplySuccessBinding
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.event.EventType
import com.sisyphe.framework.event.MyCultureListEvent
import com.sisyphe.framework.manager.YearJudgmentManage
import com.sisyphe.framework.setStatusBarColor
import com.sisyphe.framework.statusBarLightModeFullScreen
import com.sisyphe.framework.utils.QRCodeCreate
import com.sisyphe.framework.view.showNormalDialog
import com.sisyphe.gaea.exec.entity.ErrorType
import com.sisyphe.gaea.pojo.response.CultureApplySuccessResponse
import com.sisyphe.gaea.pojo.response.CultureDetailResponse
import com.sisyphe.gaea.pojo.response.CultureRefreshQRCodeResponse
import com.sisyphe.gaea.pojo.response.CultureShareResponse
import com.sisyphe.gaea.pojo.response.WriteOff
import com.sisyphe.mobile.MainApplication
import com.sisyphe.mobile.MainApplication.OnAppForegroundListener
import com.sisyphe.share.ShareNaviBarDialog
import com.sisyphe.share.bean.ShareEnum
import com.sisyphe.share.bean.ShareObject
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.convert
import com.sisyphe.toolkit.roundPx
import com.sisyphe.toolkit.toast
import com.sisyphe.toolkit.urlDecode
import com.troy.Trojan
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import org.greenrobot.eventbus.EventBus
import java.util.Calendar
import java.util.Locale
import java.util.Timer
import kotlin.concurrent.scheduleAtFixedRate

@AndroidEntryPoint
@Route(path = Router.ActivityScope.cultureApplySuccess, name = "文化活动报名成功页")
class CultureApplySuccessActivity : AppCompatActivity() {

    private val trojan by lazy { Trojan.getFactory(this::class.java) }

    lateinit var binding: LibCultureActivityCultureApplySuccessBinding

    private val cultureViewModel: CultureApplySuccessViewModel by viewModels()

    @Autowired(name = CommonConstant.BundleKey.ACTIVITY_ID)
    lateinit var activityId: String

    @Autowired(name = CommonConstant.BundleKey.SOURCE_FROM)
    @JvmField
    var isFromDetail: Boolean = false

    private var mQRPath: String = ""

    private val mLoopDuration = 1000L

    private var cultureApplySuccessEntity: CultureApplySuccessResponse.CultureApplySuccessEntity? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = LibCultureActivityCultureApplySuccessBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setStatusBarColor(android.R.color.transparent)
        statusBarLightModeFullScreen()

        ARouter.getInstance().inject(this)

        (application as MainApplication).setOnAppForegroundListener(object : OnAppForegroundListener {
            override fun onAppForeground(isIntoBackground: Boolean) {
                cultureViewModel.isAppInForeground = isIntoBackground
            }
        })

        binding.libCultureActivityCultureApplySuccessNavBack.apply {
            layoutParams = (this.layoutParams as ConstraintLayout.LayoutParams).apply {
                setMargins(0, statusBarHeight(), 0, 0)
            }
            setOnClickListener { finish() }
        }
        binding.libCultureActivityCultureApplySuccessName.setOnClickListener {
            if (isFromDetail) {
                finish()
            } else {
                ARouter.getInstance().build(Router.ActivityScope.cultureDetail)
                    .withString(CommonConstant.BundleKey.ACTIVITY_ID, activityId)
                    .navigation()
            }
        }
    }

    override fun onPostCreate(savedInstanceState: Bundle?) {
        super.onPostCreate(savedInstanceState)
        requestApplySuccess()
    }

    override fun onDestroy() {
        cultureViewModel.stopRefreshQRCodeThread()
        super.onDestroy()
    }

    private fun requestApplySuccess() {
        cultureViewModel.getApplySuccess(activityId).observe(this) {
            val response = it.response
            if (null != response) {
                loadData(response.data)
            } else {
                toast(it.errorResponse?.errorMessage)
            }
        }
    }

    private fun loadData(cultureApplySuccessEntity: CultureApplySuccessResponse.CultureApplySuccessEntity) {
        this.cultureApplySuccessEntity = cultureApplySuccessEntity
        val startTime = cultureApplySuccessEntity.activityStartTime
        val standardData = YearJudgmentManage.formatToStandardDate(startTime)
        val standardDataTimestamp = YearJudgmentManage.standardDateTransitionTimestamp(standardData)
        val todayTimestamp = System.currentTimeMillis() - Poseidon.getLong(
            CommonConstant.SpKey.SYSTEM_TIME_DURING_LOCAL_TIME,
            Calendar.getInstance(Locale.CHINA).timeInMillis
        ) * 1000L

        val startActivityIsToday = YearJudgmentManage.areSameDay(standardDataTimestamp, todayTimestamp)


        when (cultureApplySuccessEntity.publishStatus) {
            CultureDetailResponse.PublishStatus.CANCEL_RELEASE, CultureDetailResponse.PublishStatus.DELETED -> {
                /*活动下架或删除*/
                cultureViewModel.stopRefreshQRCodeThread()

                binding.libCultureActivityCultureApplySuccessHeader.visibility = View.GONE

                binding.libCultureActivityCultureApplySuccessRefreshContent.visibility = View.GONE
                binding.libCultureActivityCultureApplySuccessRefreshButton.visibility = View.GONE

                with(binding.libCultureActivityCultureApplySuccessQrCode) {
                    setImageResource(R.mipmap.lib_culture_ic_qr_code_default)

                    binding.libCultureActivityCultureApplySuccessQrCodeDefault.visibility = View.VISIBLE
                    if (cultureApplySuccessEntity.publishStatus == CultureDetailResponse.PublishStatus.CANCEL_RELEASE) {
                        binding.libCultureActivityCultureApplySuccessQrCodeDefault.setImageResource(R.drawable.lib_culture_ic_verify_remove)
                    } else if (cultureApplySuccessEntity.publishStatus == CultureDetailResponse.PublishStatus.DELETED) {
                        binding.libCultureActivityCultureApplySuccessQrCodeDefault.setImageResource(R.drawable.lib_culture_ic_verify_delete)
                    }

                    layoutParams = ConstraintLayout.LayoutParams(180f.roundPx(), 180f.roundPx()).apply {
                        leftToLeft = ConstraintLayout.LayoutParams.PARENT_ID
                        rightToRight = ConstraintLayout.LayoutParams.PARENT_ID
                        topToBottom = R.id.lib_culture_activity_culture_apply_success_address
                        setMargins(0, 46f.roundPx(), 0, 0)
                    }
                    scaleType = android.widget.ImageView.ScaleType.CENTER_INSIDE
                }

                binding.libCultureActivityCultureApplySuccessBottomBar.visibility = View.GONE
            }

            else -> {
                /*活动正常*/
                when (cultureApplySuccessEntity.activityStatus) {
                    CultureDetailResponse.ActivityStatus.NOT_START, CultureDetailResponse.ActivityStatus.IN_PROGRESS -> {
                        when (cultureApplySuccessEntity.verifyStatus) {
                            /* 未核销 */
                            WriteOff.UN_VERIFY -> {
                                binding.libCultureActivityCultureApplySuccessHeader.visibility = View.VISIBLE

                                if (cultureApplySuccessEntity.enableCancelApply) {
                                    binding.libCultureActivityCultureApplySuccessCancelButton.visibility = View.VISIBLE
                                } else {
                                    binding.libCultureActivityCultureApplySuccessCancelButton.visibility = View.GONE
                                }

                                binding.libCultureActivityCultureApplySuccessRefreshContent.visibility = View.VISIBLE
                                binding.libCultureActivityCultureApplySuccessRefreshButton.visibility = View.VISIBLE

                                with(binding.libCultureActivityCultureApplySuccessQrCode) {
                                    binding.libCultureActivityCultureApplySuccessQrCodeDefault.visibility = View.GONE

                                    layoutParams = ConstraintLayout.LayoutParams(180f.roundPx(), 180f.roundPx()).apply {
                                        leftToLeft = ConstraintLayout.LayoutParams.PARENT_ID
                                        rightToRight = ConstraintLayout.LayoutParams.PARENT_ID
                                        topToBottom = R.id.lib_culture_activity_culture_apply_success_address
                                        setMargins(0, 46f.roundPx(), 0, 0)
                                    }
                                    scaleType = android.widget.ImageView.ScaleType.FIT_XY

                                    setImageBitmap(createQRBitmap(cultureApplySuccessEntity.code))
                                    requestQRResult(startActivityIsToday)
                                    cultureViewModel.startRefreshQRCodeThread(activityId = activityId)
                                        .observe(this@CultureApplySuccessActivity) {
                                            if (null != it) {
                                                if (it.width == 1 && it.height == 1) {
                                                    cultureViewModel.stopRefreshQRCodeThread()
                                                    requestApplySuccess()
                                                } else {
                                                    setImageBitmap(it)
                                                }
                                            } else {
                                                toast("刷新失败")
                                            }
                                        }
                                }

                                binding.libCultureActivityCultureApplySuccessBottomBar.visibility = View.VISIBLE
                            }
                            /* 已核销 */
                            WriteOff.OVER -> {
                                /* 核销后手动停止刷新线程 */
                                cultureViewModel.stopRefreshQRCodeThread()

                                binding.libCultureActivityCultureApplySuccessHeader.visibility = View.GONE

                                binding.libCultureActivityCultureApplySuccessRefreshContent.visibility = View.GONE
                                binding.libCultureActivityCultureApplySuccessRefreshButton.visibility = View.GONE

                                with(binding.libCultureActivityCultureApplySuccessQrCode) {
                                    setImageResource(R.mipmap.lib_culture_ic_qr_code_default)

                                    binding.libCultureActivityCultureApplySuccessQrCodeDefault.visibility = View.VISIBLE
                                    binding.libCultureActivityCultureApplySuccessQrCodeDefault.setImageResource(R.drawable.lib_culture_ic_verify_over)

                                    layoutParams = ConstraintLayout.LayoutParams(180f.roundPx(), 180f.roundPx()).apply {
                                        leftToLeft = ConstraintLayout.LayoutParams.PARENT_ID
                                        rightToRight = ConstraintLayout.LayoutParams.PARENT_ID
                                        topToBottom = R.id.lib_culture_activity_culture_apply_success_dash_line
                                        setMargins(0, 46f.roundPx(), 0, 0)
                                    }
                                    scaleType = android.widget.ImageView.ScaleType.CENTER_INSIDE
                                }

                                binding.libCultureActivityCultureApplySuccessBottomBar.visibility = View.GONE
                            }
                            /* 已取消 */
                            WriteOff.CANCELED -> {
                                cultureViewModel.stopRefreshQRCodeThread()

                                binding.libCultureActivityCultureApplySuccessHeader.visibility = View.GONE

                                binding.libCultureActivityCultureApplySuccessRefreshContent.visibility = View.GONE
                                binding.libCultureActivityCultureApplySuccessRefreshButton.visibility = View.GONE

                                with(binding.libCultureActivityCultureApplySuccessQrCode) {
                                    setImageResource(R.mipmap.lib_culture_ic_qr_code_default)

                                    binding.libCultureActivityCultureApplySuccessQrCodeDefault.visibility = View.VISIBLE
                                    binding.libCultureActivityCultureApplySuccessQrCodeDefault.setImageResource(R.drawable.lib_culture_ic_verify_cancel)

                                    layoutParams = ConstraintLayout.LayoutParams(180f.roundPx(), 180f.roundPx()).apply {
                                        leftToLeft = ConstraintLayout.LayoutParams.PARENT_ID
                                        rightToRight = ConstraintLayout.LayoutParams.PARENT_ID
                                        topToBottom = R.id.lib_culture_activity_culture_apply_success_address
                                        setMargins(0, 46f.roundPx(), 0, 0)
                                    }
                                    scaleType = android.widget.ImageView.ScaleType.CENTER_INSIDE
                                }

                                binding.libCultureActivityCultureApplySuccessBottomBar.visibility = View.GONE
                            }
                        }
                    }

                    CultureDetailResponse.ActivityStatus.OVER -> {
                        cultureViewModel.stopRefreshQRCodeThread()

                        binding.libCultureActivityCultureApplySuccessHeader.visibility = View.GONE

                        binding.libCultureActivityCultureApplySuccessRefreshContent.visibility = View.GONE
                        binding.libCultureActivityCultureApplySuccessRefreshButton.visibility = View.GONE

                        with(binding.libCultureActivityCultureApplySuccessQrCode) {
                            setImageResource(R.mipmap.lib_culture_ic_qr_code_default)

                            binding.libCultureActivityCultureApplySuccessQrCodeDefault.visibility = View.VISIBLE
                            binding.libCultureActivityCultureApplySuccessQrCodeDefault.setImageResource(R.drawable.lib_culture_ic_verify_finish)

                            layoutParams = ConstraintLayout.LayoutParams(180f.roundPx(), 180f.roundPx()).apply {
                                leftToLeft = ConstraintLayout.LayoutParams.PARENT_ID
                                rightToRight = ConstraintLayout.LayoutParams.PARENT_ID
                                topToBottom = R.id.lib_culture_activity_culture_apply_success_address
                                setMargins(0, 46f.roundPx(), 0, 0)
                            }
                            scaleType = android.widget.ImageView.ScaleType.CENTER_INSIDE
                        }

                        binding.libCultureActivityCultureApplySuccessBottomBar.visibility = View.GONE
                    }
                }
            }
        }

        binding.libCultureActivityCultureApplySuccessName.text = String.format("%s", cultureApplySuccessEntity.activityName)

        binding.libCultureActivityCultureApplySuccessTime.text = String.format(
            "%s - %s",
            cultureApplySuccessEntity.activityStartTime.convert("yyyy.M.d HH:mm"),
            cultureApplySuccessEntity.activityEndTime.convert("HH:mm")
        )

//        binding.libCultureActivityCultureApplySuccessAddress.text = String.format("%s", cultureApplySuccessEntity.addressDetail)

        val sbStr = SpannableString("#\u0020" + cultureApplySuccessEntity.addressDetail)

        AppCompatResources.getDrawable(this, R.drawable.local_line)?.apply {
            setBounds(0, 1.roundPx(), 13.roundPx(), 14.roundPx())
            setTint(Color.parseColor("#667A7A7A"))
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                sbStr.setSpan(ImageSpan(this, DynamicDrawableSpan.ALIGN_CENTER), 0, 1, Spanned.SPAN_INCLUSIVE_EXCLUSIVE)
            } else {
                sbStr.setSpan(ImageSpan(this, DynamicDrawableSpan.ALIGN_BASELINE), 0, 1, Spanned.SPAN_INCLUSIVE_EXCLUSIVE)
            }
        }
        binding.libCultureActivityCultureApplySuccessAddress.text = sbStr

        binding.libCultureActivityCultureApplySuccessRefreshButton.setRepeatClickListener {
            cultureViewModel.refreshQRCode(activityId).observe(this) { response ->
                when (response) {
                    is RemoteWrapResponse.Error -> {
                        when (response.errorResponse?.errorType) {
                            ErrorType.CULTURAL_LOST.code,
                            ErrorType.CULTURAL_OVER.code,
                            ErrorType.CULTURAL_VERIFY.code,
                            ErrorType.CULTURAL_CANCEL_RELEASE.code -> {
                                cultureViewModel.stopRefreshQRCodeThread()
                                requestApplySuccess()
                            }

                            else -> toast(response.errorResponse?.errorMessage)
                        }
                    }

                    is RemoteWrapResponse.Success -> {
                        response.response?.data?.apply {
                            binding.libCultureActivityCultureApplySuccessQrCode.setImageBitmap(createQRBitmap(this))

                            binding.libCultureActivityCultureApplySuccessQrCodeDefault.visibility = View.GONE
                        }
                    }
                }
            }
        }

        binding.libCultureActivityCultureApplySuccessRule.text = String.format("%s", cultureApplySuccessEntity.entryInstructions)

        binding.libCultureActivityCultureApplySuccessCancelButton.setRepeatClickListener {
            showNormalDialog(
                contentStr = "是否确认取消报名？",
                cancelStr = "是",
                confirmStr = "否",
                mFragmentManager = supportFragmentManager
            ) {
                if (!it) {
                    cultureViewModel.cancelApply(activityId).observe(this) { it1 ->


                        val response = it1.response
                        if (null != response) {
                            /* 取消成功后停止定时器线程 */
                            cultureViewModel.stopRefreshQRCodeThread()

                            EventBus.getDefault().post(
                                MyCultureListEvent(
                                    EventType.CANCEL_CULTURE,
                                    mutableMapOf("id" to activityId, "isCancel" to true)
                                )
                            )
//                            EventBus.getDefault().post(RefreshCultureDetailEvent())
                            EventBus.getDefault().post(RefreshCultureBottomRegistrationEvent())
                            requestApplySuccess()
                        } else {
                            toast(it1.errorResponse?.errorMessage)
                        }
                    }
                }
            }
        }

        binding.libCultureActivityCultureApplySuccessShareButton.setRepeatClickListener {
            requestCultureShareData {
                ShareNaviBarDialog(
                    getCultureDetailShareObject(cultureApplySuccessEntity = cultureApplySuccessEntity, shareBean = it), true, this
                ).open()
            }
        }
    }

    private fun createQRBitmap(path: String): Bitmap {
        mQRPath = path
        return cultureViewModel.createQR(mQRPath)
    }

    private fun requestCultureShareData(block: (CultureShareResponse.ShareBean) -> Unit) {
        cultureViewModel.share(activityId).observe(this) {
            val response = it.response
            if (null != response) {
                val shareBean = response.data
                block(shareBean)
            } else {
                val failureResponse = it.errorResponse
                toast(failureResponse?.errorMessage)
            }
        }
    }

    private fun getCultureDetailShareObject(
        cultureApplySuccessEntity: CultureApplySuccessResponse.CultureApplySuccessEntity,
        shareBean: CultureShareResponse.ShareBean,
    ): ShareObject {
        //处理分享链接
        val title = cultureApplySuccessEntity.activityName
        val formatTitle = String.format(
            "%s %s丨%s",
            cultureApplySuccessEntity.activityStartTime.convert("MM/dd"),
            shareBean.areaCity,
            title
        )
        val desc = shareBean.activityDescription
        val time = String.format(
            "%s - %s", cultureApplySuccessEntity.activityStartTime.convert("yyyy.MM.dd HH:mm"),
            cultureApplySuccessEntity.activityEndTime.convert("HH:mm")
        )
        val address = cultureApplySuccessEntity.addressDetail
        val coverUrl = shareBean.placardImg
        var shareUrl = shareBean.h5Url

        if ("" != shareUrl) {
            shareUrl = shareUrl.urlDecode()
        }
        val linkObject = ShareObject.LinkObject(
            wechatTitle = formatTitle,
            momentsTitle = formatTitle,
            weiboTitle = formatTitle,
            desc = desc,
            linkUrl = shareUrl,
            coverUrl = coverUrl
        )

        val normalObject = ShareObject.NormalObject(
            title = formatTitle,
            desc = desc,
            coverUrl = coverUrl,
            bitmaps = null,
            imageUrls = null,
            authorPress = null,
            posterType = ShareEnum.PosterType.MARKETING
        )

        val marketingObject = ShareObject.MarketingObject(
            title = title,
            subTitle = desc,
            coverUrl = coverUrl,
            time = time,
            address = address,
            shareUrl = shareUrl,
            posterType = ShareEnum.PosterType.MARKETING
        )

        val cultureDetailObject = ShareObject.CultureDetailObject(
            type = 0,
            activityId = activityId,
            title = formatTitle,
            description = desc,
            avatarUrl = coverUrl,
        )

        val personalLetterObj =
            ShareObject.PersonalLetterObject(type = ShareObject.MessageType.Culture, cultureDetailObject = cultureDetailObject)

        return ShareObject(
            stype = ShareEnum.SourceType.MARKETING,
            qrUrl = shareUrl,
            linkUrl = shareUrl,
            normalObject = normalObject,
            marketingObject = marketingObject,
            commentObject = null,
            userObject = null,
            linkObject = linkObject,
            personalLetterObject = personalLetterObj,
        )
    }

    /**
     * 新需求，只有当天才需要刷新数据
     */
    private fun requestQRResult(startActivityIsToday: Boolean) {
        cultureViewModel.verifyStatusQRCode(mQRPath).observe(this) {
            val response = it.response
            when (response?.data) {
                "3" -> {
                    trojan.debug("已核销")
                    requestApplySuccess()
                }

                "2" -> {
                    trojan.debug("已取消")
                }

                "1" -> {
                    trojan.debug("未核销")
                    if (startActivityIsToday) {
                        loopRequestQRResult()
                    }

                }
            }
        }
    }

    /**
     * 轮询得到二维码数据
     */
    private fun loopRequestQRResult() {
        Handler(Looper.getMainLooper()).postDelayed({
            requestQRResult(true)
        }, mLoopDuration)
    }

}

internal class CultureApplySuccessViewModel(application: Application) : CultureViewModel(application) {

    private var refreshQRCodeTimer = Timer()

    var isAppInForeground = false

    /**
     * 启动刷新二维码定时器线程
     */
    fun startRefreshQRCodeThread(activityId: String): MutableLiveData<Bitmap?> {
        return MutableLiveData<Bitmap?>().also {
            refreshQRCodeTimer.scheduleAtFixedRate(delay = 60000, period = 60000) {
                if (!isAppInForeground) {
                    viewModelScope.launch {
                        when (val wrapResponse =
                            executor.runByRemote(CultureRefreshQRCodeResponse.serializer(), provider.refreshQRCode(activityId))) {
                            is RemoteWrapResponse.Error -> {
                                when (wrapResponse.errorResponse?.errorType) {
                                    ErrorType.CULTURAL_LOST.code,
                                    ErrorType.CULTURAL_OVER.code,
                                    ErrorType.CULTURAL_VERIFY.code,
                                    ErrorType.CULTURAL_CANCEL_RELEASE.code -> it.value =
                                        Bitmap.createBitmap(1, 1, Bitmap.Config.ARGB_8888)

                                    else -> it.value = null
                                }
                            }

                            is RemoteWrapResponse.Success -> {
                                it.value = createQR(wrapResponse.response?.data ?: "")
                            }
                        }
                    }
                }
            }
        }
    }

    /**
     * 停止刷新二维码定时器线程
     */
    fun stopRefreshQRCodeThread() {
        refreshQRCodeTimer.cancel()
        refreshQRCodeTimer.purge()
        refreshQRCodeTimer = Timer()
    }

    /**
     * 生成二维码
     * @param content 生成的内容
     */
    fun createQR(content: String): Bitmap {
        return QRCodeCreate.createQRCode(content, 500, 500, 1, "#000000", true)
    }


}