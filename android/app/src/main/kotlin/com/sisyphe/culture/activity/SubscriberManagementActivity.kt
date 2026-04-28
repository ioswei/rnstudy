package com.sisyphe.culture.activity

import android.os.Bundle
import android.widget.Toast
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.alibaba.android.arouter.facade.annotation.Route
import com.gaea.viewModel.CultureViewModel
import com.lego.LegoSkeleton
import com.lego.basic.LegoText
import com.lego.button.LegoBlockButton
import com.lego.button.LegoBlockButtonSize
import com.lego.button.LegoBoxButton
import com.lego.design.Lego
import com.lego.design.lego_design_body_02_400
import com.lego.design.lego_design_color_text_icon_black_3
import com.lego.design.lego_design_label_02_400
import com.lego.design.lego_design_spacing_m
import com.lego.design.lego_design_spacing_s
import com.lego.design.lego_design_title_03_500
import com.lego.design.lego_design_title_04_500
import com.lego.modifier.clickableNoInteraction
import com.sisyphe.authorization.SmsCode
import com.sisyphe.authorization.api.IGeettestApi
import com.sisyphe.authorization.impl.GeettestApiImpl
import com.sisyphe.culture.compose.AddSubscriberManagement
import com.sisyphe.culture.dialog.SubscriberDeleteAlertDialog
import com.sisyphe.culture.event.AddApplicantEvent
import com.sisyphe.culture.event.DeleteApplicantEvent
import com.sisyphe.culture.viewmodel.SubscriberManagementViewModel
import com.sisyphe.framework.setNavigatorBarColor
import com.sisyphe.framework.setStatusBarColor
import com.sisyphe.framework.statusBarLightModeFullScreen
import com.sisyphe.gaea.pojo.response.ApplicantBean
import com.sisyphe.gaea.pojo.response.CredentialsType
import com.sisyphe.gaea.pojo.response.ValidateTwiceRequest
import com.sisyphe.login.util.GeetestUtils
import com.sisyphe.mobile.R
import com.sisyphe.mobile.activity.ai.view.AiBottomSheetCompose
import com.sisyphe.read.activities.dialog.BufferingDialog.requireActivity
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.toast
import com.sobot.chat.utils.FastClickUtils
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.greenrobot.eventbus.EventBus
import org.greenrobot.eventbus.Subscribe
import org.greenrobot.eventbus.ThreadMode
import org.json.JSONObject

/**
 * 报名人管理
 */
@AndroidEntryPoint
@Route(path = Router.ActivityScope.myApplicantList, name = "我的报名人管理列表")
class SubscriberManagementActivity : AppCompatActivity(), GeetestUtils.GeettestAPIListener,
    GeetestUtils.SimpleRequest2PassGeettestListener,
    IGeettestApi by GeettestApiImpl() {

    private val subscriberManagementViewModel: SubscriberManagementViewModel by viewModels()
    private val cultureViewModel: CultureViewModel by viewModels()
    private lateinit var applicantBean: ApplicantBean
    private var geetestUtils: GeetestUtils? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        statusBarLightModeFullScreen()
        setStatusBarColor(android.R.color.transparent)
        setNavigatorBarColor(R.color.color_f5f5f5)
        EventBus.getDefault().register(this)
        setContent {
            SubscriberManagementContent()
        }
    }

    @Composable
    fun SubscriberManagementContent(subscriberManagementViewModel: SubscriberManagementViewModel = viewModel()) {

        val subscriberList = remember {
            subscriberManagementViewModel.subscriberList
        }

        val isExpandAddSubscriber = remember {
            subscriberManagementViewModel.subscriberManagementViewModel
        }

        val isRequestData = remember {
            subscriberManagementViewModel.isRequestData
        }

        val hasRequestList = remember {
            subscriberManagementViewModel.hasRequestList
        }

        subscriberManagementViewModel.applicantListTag.observeAsState()

        Box {

            Column {

                SubscriberManagementTabBar()

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(0xfff5f5f5))
                ) {
                    if (subscriberList.isNotEmpty()) {

                        LazyColumn(
                            modifier = Modifier
                                .padding(lego_design_spacing_s)
                                .background(Color.White, shape = RoundedCornerShape(4.dp))
                        ) {

                            subscriberList.forEach {
                                item {
                                    SubscriberManagementItem(it)
                                }
                            }
                        }

                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
                            contentAlignment = Alignment.BottomCenter
                        ) {
                            LegoBlockButton(
                                contentStr = "新增",
                                size = LegoBlockButtonSize.SIZE_L,
                                iconLeft = {
                                    androidx.compose.material3.Icon(
                                        imageVector = Lego.Default.Plus(),
                                        contentDescription = null,
                                        tint = it
                                    )
                                },
                            ) {
                                isExpandAddSubscriber.value = true
                            }
                        }

                    } else if (!hasRequestList.value) {
                        LegoSkeleton(modifier = Modifier.fillMaxSize())
                    } else {
                        SubscriberManagementNoData(isExpandAddSubscriber)
                    }
                }
            }



            if (isExpandAddSubscriber.value) {
                AddSubscriberManagement(finish = {
                    isExpandAddSubscriber.value = false
                }) { bean ->
                    if (FastClickUtils.isCanClick(500L)) {
                        applicantBean = bean
                        showGeettest()
                    }
                }
            }

//            //新增报名人
//            AiBottomSheetCompose(isExpandAddSubscriber) {
//                AddSubscriberManagement(finish = {
//                    isExpandAddSubscriber.value = false
//                }) { bean ->
//                    if (FastClickUtils.isCanClick(500L)) {
//                        applicantBean = bean
//                        showGeettest()
//                    }
//                }
//            }

            LaunchedEffect(isRequestData.value) {
                if (isRequestData.value) {
                    subscriberManagementViewModel.applicantListForCompose()
                    isRequestData.value = false
                }
            }

            LaunchedEffect(isExpandAddSubscriber.value) {
                if (isExpandAddSubscriber.value) {
                    subscriberManagementViewModel.cardTypeName.value = "身份证"
                    subscriberManagementViewModel.isCheckedAgreement.value = false
                    subscriberManagementViewModel.isShowDropdownMenu.value = false
                    subscriberManagementViewModel.nowChooseCredentialsType = CredentialsType.ID_CARD
                }
            }


        }
    }

    @Composable
    fun SubscriberManagementItem(applicantBean: ApplicantBean) {

        Row(
            modifier = Modifier
                .padding(lego_design_spacing_s),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Column(modifier = Modifier.weight(1f)) {

                val type = when (applicantBean.credentialsType) {
                    CredentialsType.ID_CARD -> {
                        "身份证："
                    }

                    CredentialsType.MTP_HK_MACAO -> {
                        "港澳居民来往内地通行证："
                    }

                    CredentialsType.MTP_TW -> {
                        "台胞证："
                    }

                    else -> {
                        "护照"
                    }
                }


                LegoText(applicantBean.name, attribute = lego_design_title_04_500)

                Spacer(modifier = Modifier.height(1.dp))

                Row {
                    LegoText(type, attribute = lego_design_title_04_500, color = Color(0x99000000))
                    LegoText(applicantBean.credentialsNo, attribute = lego_design_label_02_400, color = Color(0x99000000))
                }


            }

            Image(painter = painterResource(R.drawable.ic_culture_activity_delete_icon), "",
                modifier = Modifier.clickableNoInteraction {
                    SubscriberDeleteAlertDialog().open(supportFragmentManager, applicantBean.applicantId)
                }
            )
        }
    }

    /**
     * 暂无数据
     */
    @Composable
    fun SubscriberManagementNoData(isExpandAddSubscriber: MutableState<Boolean>) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 132.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Image(painter = painterResource(R.mipmap.lib_framework_v2_no_data), "")

            Spacer(modifier = Modifier.height(lego_design_spacing_s))

            LegoText(
                "你还没有添加报名人",
                attribute = lego_design_body_02_400,
                color = lego_design_color_text_icon_black_3
            )

            Spacer(modifier = Modifier.height(lego_design_spacing_s))

            LegoBoxButton(
                contentStr = "新增",
                iconLeft = {
                    androidx.compose.material3.Icon(
                        imageVector = Lego.Default.Plus(),
                        contentDescription = null,
                        tint = it
                    )
                },
            ) {
                isExpandAddSubscriber.value = true
            }
        }
    }


    @Composable
    fun SubscriberManagementTabBar() {
        Box(
            modifier = Modifier
                .background(Color.White)
                .padding(top = 40.dp)
                .height(44.dp)
                .fillMaxWidth(),
            contentAlignment = Alignment.CenterStart
        ) {

            Icon(
                imageVector = Lego.Default.ArrowLeft(),
                contentDescription = null,
                modifier = Modifier
                    .clickableNoInteraction {
                        finish()
                    }
                    .padding(start = lego_design_spacing_m)
            )

            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                LegoText("报名人管理", attribute = lego_design_title_03_500)
            }
        }
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    fun onEvent(any: Any) {
        when (any) {

            //新增报名人
            is AddApplicantEvent ->
                subscriberManagementViewModel.isRequestData.value = true

            //删除报名人
            is DeleteApplicantEvent -> {
                subscriberManagementViewModel.isRequestData.value = true
            }
        }
    }


    @Preview
    @Composable
    fun SubscriberManagementPreview() {
        SubscriberManagementContent()
    }

    override fun onDestroy() {
        super.onDestroy()
        EventBus.getDefault().unregister(this)
    }

    /**
     * 显示处理极验
     */
    private fun showGeettest() {
        //调取极验
        geettestUtilsInit()
        //场景类型
        geetestUtils?.setDealType(SmsCode.REAL_NAME_AUTHORIZATION_CREATE)
        //显示极验证
        geetestUtils?.let { GeetestUtils.requestGeetestShow(it, this) }
    }

    /**
     * 实名并添加
     */
    private fun doRealNameAuthorization(challenge: String, seccode: String, validate: String) {
        applicantBean.validateTwiceRequest = ValidateTwiceRequest(
            challenge = challenge,
            scene = SmsCode.REAL_NAME_AUTHORIZATION_CREATE.code,
            seccode = seccode,
            validate = validate
        )
        cultureViewModel.addApplicant(applicantBean).observe(this) {
            if (null != it.response) {
                if (it.response?.code == "200" || it.response?.code == "000") {
                    this.toast("添加成功")
                    EventBus.getDefault().post(AddApplicantEvent())
                    subscriberManagementViewModel.subscriberManagementViewModel.value = false
                } else if (!it.response?.message.isNullOrEmpty()) {
                    this.toast(it.response?.message)
                }
            } else {
                if (it.errorResponse?.errorType == 200101) {
                    subscriberManagementViewModel.isNumberErrorMessage = it.errorResponse?.errorMessage ?: "添加报名人失败"
                    subscriberManagementViewModel.isNumberError.value = true
                } else {
                    subscriberManagementViewModel.isNameErrorMessage = it.errorResponse?.errorMessage ?: "添加报名人失败"
                    subscriberManagementViewModel.isNameError.value = true

                }
            }
        }
    }

    //请求极验参数
    private fun doRequestGeettestParams(scene: String) {
        geettestParams(
            CommonConstant.GeettestValue.DEVICE_TYPE,
            CommonConstant.GeettestValue.REQUEST_TYPE,
            scene,
            success = {
                val jsonStr: String = Json.encodeToString(it)
                JSONObject(jsonStr).apply {
                    geetestUtils?.gt3ConfigBean?.api1Json = this
                    geetestUtils?.gt3GeetestUtils?.getGeetest()
                }

            },
            failure = { _, msg ->
                if (requireActivity().applicationContext != null) {
                    Toast.makeText(requireActivity(), msg, Toast.LENGTH_SHORT).show()
                }
                geetestUtils?.gt3GeetestUtils?.showFailedDialog()
            })
    }

    /**
     * 初始化极体验（在每次请求时初始化，防止业务类型混乱）
     */
    private fun geettestUtilsInit() {
        geetestUtils = GeetestUtils()
        geetestUtils?.geetestInit(this, this)
    }

    override fun getAPI1Params() {
        val scene = geetestUtils?.geettestType?.code
        if (scene != null) {
            doRequestGeettestParams(scene)
        }
    }

    override fun getAPI2Params(challenge: String, seccode: String, validate: String) {
        //极验处理完成，请求自定义操作
        doRealNameAuthorization(challenge = challenge, seccode = seccode, validate = validate)
    }

    override fun requestLogic2PassGeettest() {
        doRealNameAuthorization(challenge = "", seccode = "", validate = "")
    }
}