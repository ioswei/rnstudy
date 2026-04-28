package com.sisyphe.culture.activity

import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.Rect
import android.os.Bundle
import android.view.View
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.RecyclerView.ItemDecoration
import com.alibaba.android.arouter.facade.annotation.Autowired
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.gaea.ext.exec.entity.RemoteWrapResponse
import com.gaea.viewModel.CultureViewModel
import com.pocket.doraemon.screenWidth
import com.pocket.doraemon.statusBarHeight
import com.sisyphe.culture.adapter.QAAdapter
import com.sisyphe.mobile.databinding.LibCultureActivityCultureApplyConfirmBinding
import com.sisyphe.culture.dialog.AddApplicantDialog
import com.sisyphe.culture.event.AddApplicantEvent
import com.sisyphe.culture.event.ApplicantSyncEvent
import com.sisyphe.culture.event.CultureApplySucceedDetailEvent
import com.sisyphe.culture.event.CulturePreFilledInformationEvent
import com.sisyphe.culture.event.DeleteApplicantEvent
import com.sisyphe.culture.event.RefreshCultureBottomRegistrationEvent
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.event.EventType
import com.sisyphe.framework.event.MyCultureListEvent
import com.sisyphe.framework.setStatusBarColor
import com.sisyphe.framework.statusBarDarkModeFullScreen
import com.sisyphe.framework.statusBarLightModeFullScreen
import com.sisyphe.gaea.pojo.response.ApplicantBean
import com.sisyphe.gaea.pojo.response.CultureApplyRequest
import com.sisyphe.gaea.pojo.response.CultureDetailResponse
import com.sisyphe.gaea.pojo.response.CultureGetPreFilledRequest
import com.sisyphe.gaea.pojo.response.CulturePreFilledRequest
import com.sisyphe.gaea.pojo.response.CultureQuestionInfo
import com.sisyphe.gaea.pojo.response.QuestionType
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.alphaColor
import com.sisyphe.toolkit.hideIME
import com.sisyphe.toolkit.pick
import com.sisyphe.toolkit.px
import com.sisyphe.toolkit.roundPx
import com.sisyphe.toolkit.toast
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.greenrobot.eventbus.EventBus
import org.greenrobot.eventbus.Subscribe
import org.greenrobot.eventbus.ThreadMode
import javax.inject.Inject

@AndroidEntryPoint
@Route(path = Router.ActivityScope.cultureApplicantInfoActivity, name = "报名人信息预填、修改/报名确认")
class CultureInfoApplyActivity : AppCompatActivity() {

    private lateinit var binding: LibCultureActivityCultureApplyConfirmBinding

    /**
     * 活动ID
     */
    @Autowired(name = CommonConstant.BundleKey.ACTIVITY_ID)
    lateinit var activityId: String

    @Autowired(name = CommonConstant.BundleKey.DATA)
    lateinit var cultureBaseInfo: CultureDetailResponse.CultureInfoBean.BaseInfo

    @Autowired(name = CommonConstant.BundleKey.IS_REAL_NAME_APPLY)
    @JvmField
    var isRealNameApply: Boolean = false

    /**
     * 信息页面场景
     */
    @Autowired(name = CommonConstant.BundleKey.CULTURE_INFO_SCENE)
    lateinit var cultureInfoScene: CultureInfoScene

    /**
     * 用户当前位置与目标地点的距离
     */
    @Autowired(name = CommonConstant.BundleKey.DISTANCE_CONTENT)
    lateinit var distanceContent: String

    enum class CultureInfoScene {
        /**
         * 预填写信息
         */
        PRE_FILLED_INFO,

        /**
         * 修改信息
         */
        MODIFY_INFO,

        /**
         * 填写信息（用于未预填写时从报名按钮过来）
         */
        FILLED_INFO,
    }

    private val cultureViewModel: CultureViewModel by viewModels()

    @Inject
    lateinit var qaAdapter: QAAdapter

    /**
     * 是否有问卷
     */
    private var isHaveQuestion = false

    /**
     * 最大可滑动距离
     */
    private val maxScrollOffset = screenWidth / 1.5 - statusBarHeight() - 44.px()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = LibCultureActivityCultureApplyConfirmBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setStatusBarColor(android.R.color.transparent)
        statusBarDarkModeFullScreen()

        ARouter.getInstance().inject(this)
        EventBus.getDefault().register(this)

        /* 根据上个页面传递的场景动态显示不同的标题 */
        when (cultureInfoScene) {
            CultureInfoScene.PRE_FILLED_INFO -> {
                binding.libCultureActivityCultureApplyConfirmTitle.text = String.format("%s", "预填信息")
            }

            CultureInfoScene.MODIFY_INFO -> {
                binding.libCultureActivityCultureApplyConfirmTitle.text = String.format("%s", "预填信息")
            }

            CultureInfoScene.FILLED_INFO -> {
                binding.libCultureActivityCultureApplyConfirmTitle.text = String.format("%s", "报名信息")
            }
        }

        /* 动态计算状态栏的位置 */
        binding.libCultureActivityCultureApplyConfirmActionBar.apply {
            layoutParams =
                ConstraintLayout.LayoutParams(ConstraintLayout.LayoutParams.MATCH_PARENT, statusBarHeight() + 44.roundPx())
                    .apply {
                        setPadding(0, statusBarHeight(), 0, 0)
                    }
        }

        binding.libCultureActivityCultureApplyConfirmBody.apply {
            setOnScrollChangeListener { _, _, scrollY, _, _ ->
                val scrollOffsetPercent = (scrollY.toDouble() / maxScrollOffset).coerceIn(0.0..1.0)
                binding.libCultureActivityCultureApplyConfirmActionBar.setBackgroundColor(
                    alphaColor(
                        Color.WHITE,
                        scrollOffsetPercent
                    )
                )
                if (scrollOffsetPercent in 0.0..0.5) {
                    this@CultureInfoApplyActivity.setStatusBarColor(android.R.color.transparent)
                    this@CultureInfoApplyActivity.statusBarDarkModeFullScreen()

                    binding.libCultureActivityCultureApplyConfirmNavBack.imageTintList = ColorStateList.valueOf(Color.WHITE)
                    binding.libCultureActivityCultureApplyConfirmTitle.setTextColor(Color.WHITE)
                } else {
                    this@CultureInfoApplyActivity.setStatusBarColor(android.R.color.transparent)
                    this@CultureInfoApplyActivity.statusBarLightModeFullScreen()

                    binding.libCultureActivityCultureApplyConfirmNavBack.imageTintList = ColorStateList.valueOf(Color.BLACK)
                    binding.libCultureActivityCultureApplyConfirmTitle.setTextColor(Color.BLACK)
                }
            }
        }

        binding.libCultureActivityCultureApplyConfirmNavBack.setOnClickListener { finish() }

        loadHeaderData()

        initQARecyclerView()

        binding.libCultureActivityCultureApplyConfirmSureButton.apply {
            when (cultureInfoScene) {
                CultureInfoScene.MODIFY_INFO, CultureInfoScene.PRE_FILLED_INFO -> {
                    this.text = String.format("%s", "提交")
                }

                CultureInfoScene.FILLED_INFO -> {
                    this.text = String.format("%s", "立即报名")
                }
            }

            setRepeatClickListener {
                if (isRealNameApply) {
                    if (!checkIfTheApplicantHasBeenSelected()) {
                        toast("请选择报名人")
                        return@setRepeatClickListener
                    }
                    if (isHaveQuestion) {
                        if (!checkIfTheRequestHasBeenAnswered()) {
                            toast("请先完成必填问卷")
                            return@setRepeatClickListener
                        }
                    }
                } else {
                    if (!checkIfTheApplicantHasBeenFilled()) {
                        toast("请填写报名人")
                        return@setRepeatClickListener
                    }
                    if (isHaveQuestion) {
                        if (!checkIfTheRequestHasBeenAnswered()) {
                            toast("请先完成必填问卷")
                            return@setRepeatClickListener
                        }
                    }
                }

                when (cultureInfoScene) {
                    CultureInfoScene.MODIFY_INFO, CultureInfoScene.PRE_FILLED_INFO -> {
                        updatePreFilledInfo(isRealNameApply)
                    }

                    CultureInfoScene.FILLED_INFO -> {
                        requestApply(isRealNameApply)
                    }
                }
            }
        }

        binding.libCultureActivityCultureApplyConfirmHeader.apply {
            setAddApplicantClick {
                AddApplicantDialog().open(supportFragmentManager)
            }

            setOnLimitBlock {
                toast("本次活动单ID只能报名${it}人")
            }

            setOnMaxLimitBlock {
                toast("最多支持10位报名人")
            }
        }
    }

    override fun onPostCreate(savedInstanceState: Bundle?) {
        super.onPostCreate(savedInstanceState)
        request()
    }

    private fun request() {
        when (cultureInfoScene) {
            CultureInfoScene.FILLED_INFO -> {
                /* 正常报名过来的确认信息接口 */
                cultureViewModel.applyConfirmDetail(activityId).observe(this) { response ->
                    when (response) {
                        is RemoteWrapResponse.Error -> {
                            val errorResponse = response.errorResponse
                            toast(errorResponse?.errorMessage)
                        }

                        is RemoteWrapResponse.Success -> {
                            response.response?.data.apply {
                                if (null != this) {
                                    loadApplicantAndQuestionData(
                                        isRealNameApply = isRealNameApply,
                                        singleMaxApplyPeopleNum = this.singleMaxApplyPeopleNum,
                                        applicantNumber = this.applicantNumber,
                                        applicantList = this.applicantInfoList,
                                        questionList = this.questionList
                                    )
                                }
                            }
                        }
                    }
                }
            }

            CultureInfoScene.PRE_FILLED_INFO, CultureInfoScene.MODIFY_INFO -> {
                /* 调用预填信息接口拉取数据 */
                cultureViewModel.getPreFilledInfo(CultureGetPreFilledRequest(activityId)).observe(this) { response ->
                    when (response) {
                        is RemoteWrapResponse.Error -> {
                            val errorResponse = response.errorResponse
                            toast(errorResponse?.errorMessage)
                        }

                        is RemoteWrapResponse.Success -> {
                            response.response?.data.apply {
                                if (null != this) {
                                    loadApplicantAndQuestionData(
                                        isRealNameApply = this.isRealNameApply,
                                        singleMaxApplyPeopleNum = this.singleMaxApplyPeopleNum,
                                        applicantNumber = this.applicantNumber,
                                        applicantList = this.applicantInfoList,
                                        questionList = this.questionList
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    /**
     * 使用上个页面带过来的数据渲染头部
     */
    private fun loadHeaderData() {
        binding.libCultureActivityCultureApplyConfirmHeader.insert(cultureBaseInfo, distanceContent)
    }

    /**
     * 从报名人管理组件中获取选中的报名人
     */
    private fun getSelectedApplicantListFromComponent(): List<ApplicantBean> {
        return binding.libCultureActivityCultureApplyConfirmHeader.getSelectedApplicantList()
    }

    /**
     * 检查是否选择了报名人
     */
    private fun checkIfTheApplicantHasBeenSelected(): Boolean {
        return binding.libCultureActivityCultureApplyConfirmHeader.checkIfTheApplicantHasBeenSelected()
    }

    /**
     * 从报名人管理组件中获取填写的报名人姓名
     */
    private fun getFilledApplicantNameFromComponent(): String {
        return binding.libCultureActivityCultureApplyConfirmHeader.getFilledApplicantName()
    }

    /**
     * 从报名人管理组件中获取填写的报名人数量
     */
    private fun getFilledApplicantCountFromComponent(): Int {
        return binding.libCultureActivityCultureApplyConfirmHeader.getFilledApplicantCount()
    }

    /**
     * 检查是否填写了报名人
     */
    private fun checkIfTheApplicantHasBeenFilled(): Boolean {
        return binding.libCultureActivityCultureApplyConfirmHeader.checkIfTheApplicantHasBeenFilled()
    }

    /**
     * 检测是否存在必填的问题
     */
    private fun checkForMandatoryQuestion(): Boolean {
        val cultureQuestionInfoList = qaAdapter.getArrayList()

        cultureQuestionInfoList.forEach {
            if (it.required) {
                val questionContentList = it.questionContentList
                if (!questionContentList.any { answerItem -> answerItem.isCheck }) {
                    return false
                }
            }
        }
        return true
    }

    /**
     * 从问卷中获取填写的答案
     */
    private fun getAnswerFromComponent(): List<CulturePreFilledRequest.QuestionAnswer> {
        val cultureQuestionInfoList = qaAdapter.getArrayList()

        val answerList = arrayListOf<CulturePreFilledRequest.QuestionAnswer>()
        cultureQuestionInfoList.forEach {
            val questionContentList = it.questionContentList
            if (it.required) {
                if (!questionContentList.any { questionContent -> questionContent.isCheck || it.questionType == QuestionType.SUBJECTIVE }) {
                    return arrayListOf()
                }
            }

            val resultList = arrayListOf<String>()
            questionContentList.filter { questionContent -> questionContent.isCheck || it.questionType == QuestionType.SUBJECTIVE }
                .forEach { questionContent ->
                    resultList.add(questionContent.contentItemId)
                }

            if (resultList.isNotEmpty()) {
                answerList.add(
                    CulturePreFilledRequest.QuestionAnswer(
                        questionId = it.questionId,
                        questionAnswer = resultList
                    )
                )
            }
        }

        return answerList
    }

    /**
     * 检查是否已答复问卷
     */
    private fun checkIfTheRequestHasBeenAnswered(): Boolean {
        return checkForMandatoryQuestion()
    }

    /**
     * 更新预填信息
     *
     * @param isRealName 是否是实名报名
     */
    private fun updatePreFilledInfo(isRealName: Boolean) {
        val applicantList = if (isRealName) {
            getSelectedApplicantListFromComponent().pick {
                CulturePreFilledRequest.CultureApplicantInfo(
                    applicantId = it.applicantId,
                    name = it.name
                )
            }
        } else {
            arrayListOf(
                CulturePreFilledRequest.CultureApplicantInfo(
                    applicantId = "",
                    name = getFilledApplicantNameFromComponent()
                )
            )
        }
        cultureViewModel.updatePreFilledInfo(
            CulturePreFilledRequest(
                activityId = activityId,
                applicantInfoList = applicantList,
                applicantNumber = if (isRealName) 0 else getFilledApplicantCountFromComponent(),
                questionList = getAnswerFromComponent()
            )
        ).observe(this) { response ->
            when (response) {
                is RemoteWrapResponse.Error -> {
                    toast(response.errorResponse?.errorMessage)
                }

                is RemoteWrapResponse.Success -> {
                    toast(response.response?.message)
                    finish()
                    EventBus.getDefault().post(CulturePreFilledInformationEvent())

                }
            }
        }
    }

    /**
     * 报名
     */
    private fun requestApply(isRealName: Boolean) {
        val applicantList = if (isRealName) {
            getSelectedApplicantListFromComponent().pick {
                CulturePreFilledRequest.CultureApplicantInfo(
                    applicantId = it.applicantId,
                    name = it.name
                )
            }
        } else {
            arrayListOf(
                CulturePreFilledRequest.CultureApplicantInfo(
                    applicantId = "",
                    name = getFilledApplicantNameFromComponent()
                )
            )
        }
        cultureViewModel.requestApply(
            CultureApplyRequest(
                activityId = activityId,
                applicantName = if (isRealName) "" else getFilledApplicantNameFromComponent(),
                applicantNumber = if (isRealName) applicantList.size else getFilledApplicantCountFromComponent(),
                applicantIdList = applicantList.pick { it.applicantId },
                questionList = getAnswerFromComponent()
            )
        ).observe(this) { response ->
            when (response) {
                is RemoteWrapResponse.Error -> {
                    toast(response.errorResponse?.errorMessage)
                    if (response.errorResponse?.errorType == 400106) {
                        EventBus.getDefault().post(RefreshCultureBottomRegistrationEvent())
                    }
                }

                is RemoteWrapResponse.Success -> {
                    ARouter.getInstance().build(Router.ActivityScope.cultureApplySuccess)
                        .withString(CommonConstant.BundleKey.ACTIVITY_ID, activityId)
                        .withBoolean(CommonConstant.BundleKey.SOURCE_FROM, true)
                        .navigation()

                    EventBus.getDefault()
                        .post(MyCultureListEvent(EventType.CANCEL_CULTURE, mutableMapOf("id" to activityId, "isCancel" to false)))
//                    EventBus.getDefault().post(RefreshCultureDetailEvent())
                    EventBus.getDefault().post(CultureApplySucceedDetailEvent())
                    //直接显示报名成功

                    finish()
                }
            }
        }
    }

    /**
     * 初始化问卷列表
     */
    private fun initQARecyclerView() {
        with(binding.libCultureActivityCultureApplyConfirmAskAndAnswerList) {
            layoutManager = LinearLayoutManager(this@CultureInfoApplyActivity)
            adapter = qaAdapter.apply {
                setOnCheckClickListener {
                    hideIME(this@with)
                }

                setOnFocusChangeListener {
                    lifecycleScope.launch(Dispatchers.IO) {
                        delay(500L)
                        withContext(Dispatchers.Main) {
                            binding.libCultureActivityCultureApplyConfirmAskAndAnswerList.scrollBy(0, 250.roundPx())
                        }
                    }
                }
            }
            addItemDecoration(object : ItemDecoration() {
                override fun getItemOffsets(outRect: Rect, view: View, parent: RecyclerView, state: RecyclerView.State) {
                    super.getItemOffsets(outRect, view, parent, state)
                    when (parent.getChildAdapterPosition(view)) {
                        0 -> {
                            outRect.top = 0.roundPx()
                            outRect.bottom = 12.roundPx()
                        }

                        qaAdapter.itemCount - 1 -> {
                            outRect.top = 12.roundPx()
                            outRect.bottom = 0.roundPx()
                        }

                        else -> {
                            outRect.top = 0.roundPx()
                            outRect.bottom = 0.roundPx()
                        }
                    }
                }
            })
        }
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    fun onEvent(any: Any) {
        when (any) {
            is AddApplicantEvent -> {
                request()
            }

            is DeleteApplicantEvent -> {
                val activityId = any.applicantId
//                lastApplicantList.removeIf { it.applicantId == activityId }
//                allApplicantList.removeIf { it.applicantId == activityId }
            }

            is ApplicantSyncEvent -> {
                binding.libCultureActivityCultureApplyConfirmHeader.apply {
                    updateApplicantList(applicantList = any.applicantList)
                }
            }
        }
    }

    override fun onDestroy() {
        EventBus.getDefault().unregister(this)
        super.onDestroy()
    }

    private fun loadApplicantAndQuestionData(
        isRealNameApply: Boolean,
        singleMaxApplyPeopleNum: Int,
        applicantNumber: Int,
        applicantList: List<ApplicantBean>,
        questionList: List<CultureQuestionInfo>
    ) {
        this.isRealNameApply = isRealNameApply

        /* 将远程返回的selected值同步给本地变量isCheck */
        applicantList.map { it.isCheck.value = it.selected }

        binding.libCultureActivityCultureApplyConfirmHeader.apply {
            insert(
                isRealName = isRealNameApply,
                maxApplicantCount = singleMaxApplyPeopleNum,
                applicantNumber = applicantNumber,
                applicantList = applicantList
            )
        }

        isHaveQuestion = questionList.isNotEmpty()
        if (isHaveQuestion) {
            qaAdapter.loadData(questionList)
            binding.libCultureActivityCultureApplyConfirmAskAndAnswer.visibility = View.VISIBLE
            binding.libCultureActivityCultureApplyConfirmAskAndAnswerListComponent.visibility = View.VISIBLE
        } else {
            binding.libCultureActivityCultureApplyConfirmAskAndAnswer.visibility = View.GONE
            binding.libCultureActivityCultureApplyConfirmAskAndAnswerListComponent.visibility = View.GONE
        }
    }
}