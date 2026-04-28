package com.sisyphe.user.activity

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.KeyEvent
import android.view.View
import android.view.inputmethod.InputMethodManager
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.content.res.ResourcesCompat
import com.alibaba.android.arouter.facade.annotation.Autowired
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.gaea.viewModel.WorkManagerViewModel
import com.luck.picture.lib.entity.LocalMedia
import com.poseidon.Poseidon
import com.sisyphe.authorization.GenderCode
import com.sisyphe.authorization.response.UserInfoResponse
import com.sisyphe.authorization.retrofit.AuthorizationViewModel
import com.sisyphe.authorization.retrofit.request.AuthorizationBaseRequest
import com.sisyphe.authorization.retrofit.request.ModifyUserInfoRequest
import com.sisyphe.authorization.retrofit.response.convert
import com.sisyphe.framework.Cache
import com.sisyphe.framework.DatePickerUtils

import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.dialog.PermissionDescriptionDialog
import com.sisyphe.framework.dialog.PermissionDescriptionDialogHelper
import com.sisyphe.framework.event.ClearSearchHistoryEvent
import com.sisyphe.framework.event.LoginOutEvent
import com.sisyphe.framework.event.MainSwitchTabEvent
import com.sisyphe.framework.image.loadSrcImage
import com.sisyphe.framework.setStatusBarColor
import com.sisyphe.framework.statusBarLightModeFullScreen
import com.sisyphe.framework.view.CitySlidDialogFragment
import com.sisyphe.framework.workmanager.viewModel.FileOperatorViewModel
import com.sisyphe.gaea.entity.AreaEntity
import com.sisyphe.im.utils.camera
import com.sisyphe.im.utils.gallery
import com.sisyphe.login.event.LoginResultEvent
import com.sisyphe.login.util.LoginInvalidInterceptor
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.toast
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibUserActivityPersonalInfoRegisterBinding
import com.sisyphe.user.util.CoverUtil
import com.sisyphe.user.widget.DialogFragmentPhoto
import com.sisyphe.user.widget.DialogFragmentPhoto.TYPE_ALBUM
import com.sisyphe.user.widget.DialogFragmentPhoto.TYPE_PHOTO
import com.sisyphe.user.widget.DialogFragmentSex
import com.sisyphe.user.widget.IDialogPhotoResultListener
import com.sisyphe.user.widget.IDialogSexResultListener
import com.troy.Trojan
import dagger.hilt.android.AndroidEntryPoint
import org.greenrobot.eventbus.EventBus
import java.io.File
import java.util.Calendar
import java.util.Date
import javax.inject.Inject

@Route(path = Router.ActivityScope.userInfoRegisterAct, name = "注册个人信息")
@AndroidEntryPoint
class PersonalInfo2RegisterActivity : AppCompatActivity(), View.OnClickListener {

    private val trojan by lazy { Trojan.getFactory(this::class.java) }

    private val authorizationViewModel: AuthorizationViewModel by viewModels()

    private val workManagerViewModel: WorkManagerViewModel by viewModels()

    @Inject
    lateinit var fileOperatorViewModel: FileOperatorViewModel


    /**
     * 新用户注册来源
     */
    @Autowired(name = CommonConstant.BundleKey.NEW_USER_REGISTER_SOURCE)
    @JvmField
    var loginType = 1

    private var provinces: MutableList<AreaEntity> = mutableListOf()

    private lateinit var mainBinding: LibUserActivityPersonalInfoRegisterBinding

    private var userInfo: UserInfoResponse? = null

    private val ImageExchangeCode = 10093

    private var clickMillis = 0L

    private var avatarUrl: String? = null

    //上次选择生日数据
    private var lastSelectYear: Int? = null
    private var lastSelectMonth: Int? = null
    private var lastSelectDay: Int? = null

    /**
     * 是否统一提交
     */
    private val isUnifiedCommit = true

    //是否已经编辑头像
    private var isEditorAvatar = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        mainBinding = LibUserActivityPersonalInfoRegisterBinding.inflate(layoutInflater)
        setContentView(mainBinding.root)

        statusBarLightModeFullScreen()
        setStatusBarColor(android.R.color.transparent)

        ARouter.getInstance().inject(this)

        setOnClickListener()
    }

    override fun onPostCreate(savedInstanceState: Bundle?) {
        super.onPostCreate(savedInstanceState)
        authorizationViewModel.queryUserInfo(AuthorizationBaseRequest()).observe(this) { response ->
            response.response?.let {
                userInfo = it.data.convert()
                updateBaseUserInfo2UI()
            } ?: response.errorResponse?.let {
                val code = it.errorType
                if (code == 401 || code == 403) {
                    LoginInvalidInterceptor.invalidLoginInterceptorDeal(String.format("%d", code))
                    Poseidon.putString(CommonConstant.SpKey.ORDER_SEARCH_HISTORY, "")
                    EventBus.getDefault().post(ClearSearchHistoryEvent())
                    EventBus.getDefault().post(LoginOutEvent())
                    Poseidon.putString(CommonConstant.SpKey.AUTHORIZATION, "")
                    Cache.userInfo = null
                } else {
                    toast(it.errorMessage)
                }
            }
        }
    }

    /**
     * 更新基本用户信息数据
     */
    private fun updateBaseUserInfo2UI() {
        val sex = CoverUtil.covertSex(userInfo?.gender ?: GenderCode.UNKNOWN)
        val nickName = userInfo?.nickName
        val phone = userInfo?.phone
        val avatarUrl = userInfo?.avatarUrl
        val birthDate = userInfo?.birthDate
        val cityCode = userInfo?.cityCode
        val cityName = userInfo?.cityName ?: ""

        //头像or性别
        dealAvatarSexShow(sex = sex, avatarUrl = avatarUrl ?: "")
        //昵称
        if (nickName.isNullOrEmpty()) {
            mainBinding.libUserActivityPersonalInfoRegisterNickName.setText(phone)
        } else {
            mainBinding.libUserActivityPersonalInfoRegisterNickName.setText(nickName)
        }
        //生日
        if (birthDate != null) {
            dealBirthShow(birthDate)
        }
        //城市
        if (provinces.size == 0) {
            requestCity()
        } else {
            cityCode?.let { dealProvinceShow(cityCode = it, cityName = cityName) }
        }
    }

    /**
     * 处理头像和性别的显示
     */
    private fun dealAvatarSexShow(sex: String, avatarUrl: String) {
        //头像or性别
        var drawable = ResourcesCompat.getDrawable(resources, R.drawable.lib_framework_man, null)
        when (sex) {
            "1" -> {
                drawable = ResourcesCompat.getDrawable(resources, R.drawable.lib_framework_woman, null)
                mainBinding.libUserActivityPersonalInfoRegisterSexName.text = "女"
            }

            "0" -> {
                mainBinding.libUserActivityPersonalInfoRegisterSexName.text = "男"
            }
        }
        //加载头像图片（请注意：这里需防止性别加载后面，否则会出现加载默认图片的问题，请注意顺序）
        if (!isEditorAvatar) {
            drawable?.let {
                mainBinding.libUserActivityPersonalInfoRegisterAvatar.loadSrcImage(
                    url = avatarUrl,
                    placeDrawable = it,
                    errorDrawable = it,
                )
            }
        }
    }

    /**
     * 查询省份，并显示地址
     */
    @SuppressLint("SetTextI18n")
    private fun dealProvinceShow(cityCode: String, cityName: String) {
        val mAddress: String?
        mAddress = cityName

        if ("" != mAddress && "null" != mAddress) {
            mainBinding.libUserActivityPersonalInfoRegisterCityName.text = mAddress
            mainBinding.libUserActivityPersonalInfoRegisterCityName.tag = "${cityCode},${cityName}"
        }
    }

    private fun setOnClickListener() {
        mainBinding.libUserActivityPersonalInfoRegisterTitleBarSkip.setRepeatClickListener(this)
        mainBinding.libUserActivityPersonalInfoRegisterAvatar.setRepeatClickListener(this)
        mainBinding.libUserActivityPersonalInfoRegisterAvatarEditor.setRepeatClickListener(this)
        //mainBinding.libUserActivityPersonalInfoRegisterNickLayout.setRepeatClickListener(this)
        mainBinding.libUserActivityPersonalInfoRegisterSexLayout.setRepeatClickListener(this)

        mainBinding.libUserActivityPersonalInfoRegisterBirthdayLayout.setRepeatClickListener(this)
        mainBinding.libUserActivityPersonalInfoRegisterCityLayout.setRepeatClickListener(this)

        mainBinding.libUserActivityPersonalInfoRegisterCommit.setRepeatClickListener(this)

        mainBinding.libUserActivityPersonalInfoRegisterRoot.setRepeatClickListener {
            hideKeyBord()
        }
    }

    override fun onClick(view: View) {
        if (isDoubleClick()) {
            //此处防重复点击
            return
        }
        when (view.id) {
            R.id.lib_user_activity_personal_info_register_avatar -> {
                hideKeyBord()
                //头像预览
                if (userInfo?.avatarUrl.isNullOrEmpty()) {
                    return
                }
                val defaultAvatarRid = if (GenderCode.FEMALE == userInfo?.gender) {
                    R.drawable.lib_framework_ic_default_woman
                } else {
                    R.drawable.lib_framework_ic_default_man
                }
                ARouter.getInstance().build(Router.ActivityScope.avatarPreAct)
                    .withString(
                        CommonConstant.BundleKey.TURN_URL,
                        userInfo?.avatarUrl
                    )
                    .withInt(
                        CommonConstant.BundleKey.LOCAL_IMAGE_ID,
                        defaultAvatarRid
                    )
                    .navigation(this, ImageExchangeCode, null)
            }

            R.id.lib_user_activity_personal_info_register_avatar_editor -> {
                hideKeyBord()
                showSelectAvatarDialog()
            }

            R.id.lib_user_activity_personal_info_register_sex_layout -> {
                //选择性别
                showSelectSex()
            }

            R.id.lib_user_activity_personal_info_register_birthday_layout -> {
                // 日期选择器
                showSelectDate(showYear = lastSelectYear, showMonth = lastSelectMonth, showDay = lastSelectDay)
            }

            R.id.lib_user_activity_personal_info_register_city_layout -> {
                // 城市选择器
                showSelectCity()
            }

            R.id.lib_user_activity_personal_info_register_title_bar_skip -> {
                //完成登录
                EventBus.getDefault().post(MainSwitchTabEvent(0))
                EventBus.getDefault().post(LoginResultEvent(0, loginType, null))
                finish()
            }

            R.id.lib_user_activity_personal_info_register_commit -> {
                unifiedCommit()
            }
        }
    }

    private fun requestCity() {
        workManagerViewModel.getAddressList().observe(this) {
            val data = it.response
            if (null != data) {
                provinces = data.data ?: mutableListOf()
                val cityCode = userInfo?.cityCode ?: ""
                val cityName = userInfo?.cityName ?: ""
                dealProvinceShow(cityCode = cityCode, cityName = cityName)
            }
        }
    }

    private fun uploadFile(selectList: ArrayList<LocalMedia>) {
        if (selectList.size > 0) {
            val mLocalPath = selectList[0].realPath
            toast("头像正在上传中...")
            fileOperatorViewModel.uploadFile(File(mLocalPath)).observe(this) {
                val response = it.response
                if (null != response) {
                    this.avatarUrl = response.data?.url
//                    Glide.with(this)
//                        .load(mLocalPath)
//                        .into(mainBinding.libUserActivityPersonalInfoRegisterAvatar)

                    mainBinding.libUserActivityPersonalInfoRegisterAvatar.loadSrcImage(mLocalPath)

                    isEditorAvatar = true
                } else {
                    toast(it.errorResponse?.errorMessage)
                }
            }
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (resultCode == RESULT_OK) {
            when (requestCode) {
                ImageExchangeCode -> {
                    showSelectAvatarDialog()
                }

                CommonConstant.ResultCode.CODE_USER_INFO_DESC_EDITOR_REQUEST -> {
                    //编辑后回显个人简介，可以不使用
                }
            }
        }
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (CommonConstant.Permission.PERMISSION_REQUEST_CODE_CAMERA == requestCode) {
            if (PackageManager.PERMISSION_GRANTED == grantResults[0] && Manifest.permission.CAMERA == permissions[0]) {
                camera(activity = this) {
                    uploadFile(it)
                }
            }
        }
    }

    /**
     * 选择头像框
     */
    private fun showSelectAvatarDialog() {
        DialogFragmentPhoto.showSelectPhotoDialog(
            supportFragmentManager,
            "拍摄新照片",
            "从手机相册选择",
            object : IDialogPhotoResultListener<String> {
                override fun onDataResult(result: String) {
                    if (TYPE_PHOTO == result) {
                        requestPermission()
                    } else if (TYPE_ALBUM == result) {
                        if (Build.VERSION_CODES.TIRAMISU <= Build.VERSION.SDK_INT) {
                            gallery(activity = this@PersonalInfo2RegisterActivity, maxSelectNum = 1u) {
                                uploadFile(it)
                            }
                        } else {
                            if (PackageManager.PERMISSION_GRANTED == ContextCompat.checkSelfPermission(this@PersonalInfo2RegisterActivity, Manifest.permission.WRITE_EXTERNAL_STORAGE)) {
                                gallery(activity = this@PersonalInfo2RegisterActivity, maxSelectNum = 1u) {
                                    uploadFile(it)
                                }
                            } else {
                                PermissionDescriptionDialogHelper.showPermissionDescription(fragmentManager = supportFragmentManager, permissionType = PermissionDescriptionDialog.PHOTO_TYPE) { type ->
                                    if (type == 1) {
                                        gallery(activity = this@PersonalInfo2RegisterActivity, maxSelectNum = 1u) {
                                            uploadFile(it)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            },
            false,
            true
        )
    }

    /**
     * 选择生日
     */
    private fun showSelectDate(
        showYear: Int? = null,
        showMonth: Int? = null,
        showDay: Int? = null
    ) {
        var birthYear = showYear
        var birthMonth = showMonth
        var birthDay = showDay

        val calendar = Calendar.getInstance()
        val userInfobirthDate = userInfo?.birthDate ?: Date()
        calendar.time = userInfobirthDate
        if (showYear == null && showMonth == null && showDay == null) {
            birthYear = calendar.get(Calendar.YEAR)
            birthMonth = calendar.get(Calendar.MONTH) + 1
            birthDay = calendar.get(Calendar.DAY_OF_MONTH)
        }

        DatePickerUtils.showDatePickerDialog(
            this,
            DatePickerUtils.THEME_HOLO_DARK,
            "请选择您的出生日期",
            birthYear ?: calendar.get(Calendar.YEAR),
            birthMonth ?: (calendar.get(Calendar.MONTH) + 1),
            birthDay ?: calendar.get(Calendar.DAY_OF_MONTH),
            object : DatePickerUtils.OnDatePickerListener {
                override fun onConfirm(year: Int, month: Int, dayOfMonth: Int) {
                    val birthDate = "${year}-${month}-${dayOfMonth}"
                    lastSelectYear = year
                    lastSelectMonth = month
                    lastSelectDay = dayOfMonth
                    //注意提交日期格式（错误格式会导致崩溃）
                    val timeLong = DatePickerUtils.getLongTimeOfYMD(birthDate)
                    if (isUnifiedCommit) {
                        mainBinding.libUserActivityPersonalInfoRegisterBirthdayName.tag = timeLong
                        dealBirthShow(
                            birthDate = null,
                            year = year,
                            month = month,
                            dayOfMonth = dayOfMonth
                        )
                    } else {
                        authorizationViewModel.modifyAccountInfo(ModifyUserInfoRequest(birthDate = birthDate)).observe(this@PersonalInfo2RegisterActivity) { response ->
                            response.response?.let {
                                userInfo?.birthDate = Date(birthDate.toLong())
                                toast("修改成功")
                                updateBaseUserInfo2UI()
                            } ?: response.errorResponse?.let {
                                val code = it.errorType
                                if (code == 401 || code == 403) {
                                    LoginInvalidInterceptor.invalidLoginInterceptorDeal(String.format("%d", code))
                                } else {
                                    toast(it.errorMessage)
                                }
                            }
                        }
                    }
                }

                override fun onCancel() {
                }
            })
    }

    private fun dealBirthShow(
        birthDate: Date? = null,
        year: Int? = 0,
        month: Int? = 0,
        dayOfMonth: Int? = 0
    ) {
        var yearBirth = 0
        var monthBirth = 0
        var dayBirth = 0
        if (birthDate != null) {
            val calendar = Calendar.getInstance()
            calendar.time = birthDate
            yearBirth = calendar.get(Calendar.YEAR)
            monthBirth = calendar.get(Calendar.MONTH) + 1
            dayBirth = calendar.get(Calendar.DAY_OF_MONTH)
        } else {
            yearBirth = year ?: 0
            monthBirth = month ?: 0
            dayBirth = dayOfMonth ?: 0
        }

        // 显示规则：展示结果用“xx后”格式展示（如05后、00后、90后、95后。0、5结尾，五年一变）。未填写信息时，默认文案：不会展示您的具体年龄
        val picker2Read = yearBirth.toString().substring(
            startIndex = yearBirth.toString().length - 2,
            endIndex = yearBirth.toString().length - 1
        )
        val picker2Tally =
            yearBirth.toString().substring(startIndex = yearBirth.toString().length - 1).toInt()
        trojan.debug("Date Picker val:picker2Read=$picker2Read picker2Tally=$picker2Tally")
        val picker2Show = if (picker2Tally < 5) {
            "${picker2Read}0后"
        } else {
            "${picker2Read}5后"
        }
        mainBinding.libUserActivityPersonalInfoRegisterBirthdayName.text = picker2Show
    }

    /**
     * 选择性别
     */
    private fun showSelectSex() {
        var sex = "-1"
        if (GenderCode.FEMALE == userInfo?.gender) {
            sex = "1"
        } else if (GenderCode.MALE == userInfo?.gender) {
            sex = "0"
        }
        if (sex == "-1" && mainBinding.libUserActivityPersonalInfoRegisterSexName.tag != null) {
            sex = if (mainBinding.libUserActivityPersonalInfoRegisterSexName.tag as GenderCode == GenderCode.MALE) {
                "0"
            } else {
                "1"
            }
        }
        DialogFragmentSex.showSelectSexDialog(
            this@PersonalInfo2RegisterActivity,
            supportFragmentManager,
            object : IDialogSexResultListener<String> {
                override fun onDataResult(result: String) {
                    var sexCode: GenderCode = GenderCode.MALE
                    if ("0" == result) {
                        sexCode = GenderCode.MALE
                    } else if ("1" == result) {
                        sexCode = GenderCode.FEMALE
                    }
                    if (isUnifiedCommit) {
                        mainBinding.libUserActivityPersonalInfoRegisterSexName.tag = sexCode
                        dealAvatarSexShow(sex = result, avatarUrl = userInfo?.avatarUrl ?: "")
                    } else {
                        authorizationViewModel.modifyAccountInfo(ModifyUserInfoRequest(gender = sexCode.name)).observe(this@PersonalInfo2RegisterActivity) { response ->
                            response.response?.let {
                                userInfo?.gender = sexCode
                                toast("修改成功")
                                updateBaseUserInfo2UI()
                            } ?: response.errorResponse?.let {
                                val code = it.errorType
                                if (code == 401 || code == 403) {
                                    LoginInvalidInterceptor.invalidLoginInterceptorDeal(String.format("%d", code))
                                } else {
                                    toast(it.errorMessage)
                                }
                            }
                        }
                    }
                }
            },
            sex
        )
    }

    /**
     * 选择城市
     */
    private fun showSelectCity() {
        CitySlidDialogFragment(
            provinceCode = "",
            cityCode = "",
            areaCode = null,
            iDialogResultListener = object : CitySlidDialogFragment.IDialogResultListener<String> {
                override fun onDataResult(result: String) {
                    val strAddress = result.split("&".toRegex()).toTypedArray()
                    var mCityName = ""
                    var mCityCode = ""
                    var mAddress = ""

                    if (strAddress.size > 2) {
                        mCityCode = strAddress[3]

                        val mProvinceName = strAddress[0]
                        mCityName = strAddress[2]

                        mAddress = mProvinceName + mCityName
                    } else if (strAddress.size > 1) {
                        mCityCode = strAddress[1]
                        val mProvinceName = strAddress[0]
                        mAddress = mProvinceName
                        mCityName = mProvinceName
                    }
                    if (isUnifiedCommit) {
                        mainBinding.libUserActivityPersonalInfoRegisterCityName.tag =
                            "$mCityCode,$mCityName"
                        dealProvinceShow(cityCode = mCityCode, cityName = mCityName)
                    } else {
                        authorizationViewModel.modifyAccountInfo(ModifyUserInfoRequest(cityCode = mCityCode, cityName = mCityName))
                            .observe(this@PersonalInfo2RegisterActivity) { response ->
                                response.response?.let {
                                    userInfo?.cityCode = mCityCode
                                    userInfo?.cityName = mCityName
                                    toast("修改成功")
                                    updateBaseUserInfo2UI()
                                } ?: response.errorResponse?.let {
                                    val code = it.errorType
                                    if (code == 401 || code == 403) {
                                        LoginInvalidInterceptor.invalidLoginInterceptorDeal(String.format("%d", code))
                                    } else {
                                        toast(it.errorMessage)
                                    }
                                }
                            }
                    }
                }
            },
            isShowArea = false
        ).show(supportFragmentManager, null)
    }

    /**
     * 统一提交数据
     */
    private fun unifiedCommit() {
        val nickName = mainBinding.libUserActivityPersonalInfoRegisterNickName.text.toString().trim()
        val sexCode = if (mainBinding.libUserActivityPersonalInfoRegisterSexName.tag != null) {
            mainBinding.libUserActivityPersonalInfoRegisterSexName.tag as GenderCode
        } else {
            null
        }
        val birthDate = if (mainBinding.libUserActivityPersonalInfoRegisterBirthdayName.tag != null) {
            val birthStamp = mainBinding.libUserActivityPersonalInfoRegisterBirthdayName.tag as Long
            DatePickerUtils.getStringTimeOfYMD(birthStamp)
        } else {
            null
        }

        val cityId: String?
        val cityName: String?
        if (mainBinding.libUserActivityPersonalInfoRegisterCityName.tag != null) {
            val cityInfo = mainBinding.libUserActivityPersonalInfoRegisterCityName.tag as String
            val cityInfoArr = cityInfo.split(",")
            cityId = cityInfoArr[0]
            cityName = cityInfoArr[1]
        } else {
            cityId = null
            cityName = null
        }

        val name = userInfo?.nickName
        if (
            (avatarUrl == null || avatarUrl == "") &&
            (nickName == "" || nickName == name) &&
            (birthDate == null || birthDate == "") &&
            (sexCode == null) &&
            (cityId == null || cityId == "") &&
            (cityName == null || cityName == "")
        ) {
            EventBus.getDefault().post(LoginResultEvent(0, loginType, null))
            EventBus.getDefault().post(MainSwitchTabEvent(0))
            finish()
            return
        }

        authorizationViewModel.modifyUserInfoBatch(
            ModifyUserInfoRequest(
                avatarUrl = this.avatarUrl,
                nickName = nickName,
                birthDate = birthDate,
                gender = sexCode?.name,
                cityCode = cityId,
                cityName = cityName
            )
        ).observe(this) { response ->
            response.response?.let {
                toast("信息提交成功，头像昵称通过审核后即可展示。")
                EventBus.getDefault().post(MainSwitchTabEvent(0))
                EventBus.getDefault().post(LoginResultEvent(0, loginType, null))
                finish()
            } ?: response.errorResponse?.let {
                toast(it.errorMessage)
            }
        }
    }

    /**
     * 请求读取相机、存储权限
     */
    private fun requestPermission() {
        if (Build.VERSION_CODES.TIRAMISU <= Build.VERSION.SDK_INT) {
            camera(activity = this) {
                uploadFile(it)
            }
        } else {
            if (PackageManager.PERMISSION_GRANTED == ActivityCompat.checkSelfPermission(this, Manifest.permission.CAMERA)) {
                camera(activity = this) {
                    uploadFile(it)
                }
            } else {
                PermissionDescriptionDialogHelper.showPermissionDescription(fragmentManager = supportFragmentManager, permissionType = PermissionDescriptionDialog.CAMERA_TYPE) { type ->
                    if (type == 1) {
                        requestPermissions(
                            arrayOf(Manifest.permission.CAMERA),
                            CommonConstant.Permission.PERMISSION_REQUEST_CODE_CAMERA
                        )
                    } else {
                        onRequestPermissionsResult(
                            CommonConstant.Permission.PERMISSION_REQUEST_CODE_CAMERA,
                            arrayOf(Manifest.permission.CAMERA),
                            IntArray(1).apply {
                                set(0, -1)
                            },
                        )
                    }
                }
            }
        }
    }

    /**
     * 隐藏键盘
     */
    private fun hideKeyBord() {
        val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
        imm.hideSoftInputFromWindow(
            mainBinding.libUserActivityPersonalInfoRegisterRoot.windowToken,
            0
        )
    }

    /**
     * 防重复点击
     */
    private fun isDoubleClick(): Boolean {
        val currentMillis = System.currentTimeMillis()
        if (currentMillis - clickMillis < 800) {
            return true
        }
        clickMillis = currentMillis
        return false
    }


    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
        if (keyCode == KeyEvent.KEYCODE_BACK) {
            EventBus.getDefault().post(LoginResultEvent(0, loginType, null))
        }
        return super.onKeyDown(keyCode, event)
    }
}