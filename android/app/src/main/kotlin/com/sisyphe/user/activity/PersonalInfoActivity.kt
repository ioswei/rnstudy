package com.sisyphe.user.activity

import android.Manifest
import android.annotation.SuppressLint
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.view.View
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.content.res.ResourcesCompat
import com.alibaba.android.arouter.facade.annotation.Autowired
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.gaea.viewModel.WorkManagerViewModel
import com.luck.picture.lib.entity.LocalMedia
import com.pocket.doraemon.SystemBarIconAppearance
import com.pocket.doraemon.SystemBarVisibility
import com.pocket.doraemon.systemBarAppearance
import com.poseidon.Poseidon
import com.sisyphe.authorization.GenderCode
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
import com.sisyphe.framework.image.loadSrcImage
import com.sisyphe.framework.view.CitySlidDialogFragment
import com.sisyphe.framework.viewModel.UserViewModel
import com.sisyphe.framework.workmanager.viewModel.FileOperatorViewModel
import com.sisyphe.gaea.entity.AreaEntity
import com.sisyphe.gaea.pojo.response.UserExtInfoResponse
import com.sisyphe.im.utils.camera
import com.sisyphe.im.utils.gallery
import com.sisyphe.login.util.LoginInvalidInterceptor
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.toast
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibUserActivityPersonalInfoNewBinding
import com.sisyphe.user.util.CoverUtil
import com.sisyphe.user.widget.DialogFragmentPhoto
import com.sisyphe.user.widget.DialogFragmentPhoto.TYPE_ALBUM
import com.sisyphe.user.widget.DialogFragmentPhoto.TYPE_PHOTO
import com.sisyphe.user.widget.DialogFragmentSex
import com.sisyphe.user.widget.IDialogPhotoResultListener
import com.sisyphe.user.widget.IDialogSexResultListener
import dagger.hilt.android.AndroidEntryPoint
import org.greenrobot.eventbus.EventBus
import java.io.File
import java.io.FileNotFoundException
import java.util.Calendar
import java.util.Date
import javax.inject.Inject

@Route(path = Router.ActivityScope.userInfoAct, name = "个人信息")
@AndroidEntryPoint
class PersonalInfoActivity : AppCompatActivity(), View.OnClickListener {

    private lateinit var binding: LibUserActivityPersonalInfoNewBinding

    private var provinces = mutableListOf<AreaEntity>()

    private val authorizationViewModel: AuthorizationViewModel by viewModels()

    private val workManagerViewModel: WorkManagerViewModel by viewModels()

    @Inject
    lateinit var userViewModel: UserViewModel

    @Inject
    lateinit var fileOperatorViewModel: FileOperatorViewModel

    @Autowired(name = "userExtInfo")
    @JvmField
    var userExtInfoResponse: UserExtInfoResponse? = null

    private val UserNameCode = 10094

    private val ImageExchangeCode = 10093

    /**
     * 本地图片路径
     */
    private var mLocalPath: String? = null

    /**
     * 第一次初始化将在onResume后完成
     */
    private var isFirstIninted = false

    private var clickMillis = 0L

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = LibUserActivityPersonalInfoNewBinding.inflate(layoutInflater)
        setContentView(binding.root)

        systemBarAppearance {
            systemWindowFits(false)
            statusBarColor(Color.WHITE)
            navigationBarColor(Color.parseColor("#FAFAFA"))
            statusBarVisibility(SystemBarVisibility.VISIBLE)
            navigationBarVisibility(SystemBarVisibility.VISIBLE)
            statusBarIconAppearance(SystemBarIconAppearance.BLACK)
            navigationBarIconAppearance(SystemBarIconAppearance.BLACK)
        }

        ARouter.getInstance().inject(this)

        binding.libUserActivityPersonalInfoNewTitle.config {
            setTitle(mutableStateOf("个人信息"))
            setNavigationClick {
                finish()
            }
            setNavigationIconRes(mutableIntStateOf(R.drawable.lib_framework_ic_back_dark))
        }

        setOnClickListener()
    }

    override fun onPostCreate(savedInstanceState: Bundle?) {
        super.onPostCreate(savedInstanceState)
        updateBaseUserInfo2UI()
    }

    override fun onResume() {
        super.onResume()
        if (isFirstIninted) {
            authorizationViewModel.queryUserInfo(AuthorizationBaseRequest()).observe(this) { response ->
                response.response?.let {
                    Cache.userInfo = it.data.convert()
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
        } else {
            isFirstIninted = true
        }
        requestExtUserInfo()
    }

    /**
     * 更新基本用户信息数据
     */
    private fun updateBaseUserInfo2UI() {
        val userInfo = Cache.userInfo ?: return
        val sex = CoverUtil.covertSex(userInfo.gender)
        val nickName = userInfo.nickName
        val phone = userInfo.phone
        val avatarUrl = userInfo.avatarUrl
        val birthDate = userInfo.birthDate
        val cityCode = userInfo.cityCode
        val cityName = userInfo.cityName ?: ""

        //头像or性别
        dealAvatarSexShow(sex = sex, avatarUrl = avatarUrl ?: "")
        //昵称
        if (nickName.isNullOrEmpty()) {
            binding.libUserActivityPersonalNickName.text = phone
        } else {
            binding.libUserActivityPersonalNickName.text = nickName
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
                binding.libUserActivityPersonalSexName.text = "女"
            }

            "0" -> {
                binding.libUserActivityPersonalSexName.text = "男"
            }

            else -> {
                binding.libUserActivityPersonalSexName.text = "未知"
            }
        }
        //加载头像图片（请注意：这里需防止性别加载后面，否则会出现加载默认图片的问题，请注意顺序）
        drawable?.let {
            binding.libUserActivityPersonalAvatar.loadSrcImage(
                url = avatarUrl,
                placeDrawable = it,
                errorDrawable = it
            )
        }
    }

    /**
     * 处理生日
     */
    private fun dealBirthShow(
        birthDate: Date? = null,
        year: Int? = 0,
        month: Int? = 0,
        dayOfMonth: Int? = 0
    ) {
        var yearBirth = 0
        //var monthBirth = 0
        //var dayBirth = 0
        if (birthDate != null) {
            val calendar = Calendar.getInstance()
            calendar.time = birthDate
            yearBirth = calendar.get(Calendar.YEAR)
            //monthBirth = calendar.get(Calendar.MONTH) + 1
            //dayBirth = calendar.get(Calendar.DAY_OF_MONTH)
        } else {
            yearBirth = year ?: 0
            //monthBirth = month ?: 0
            //dayBirth = dayOfMonth ?: 0
        }

        // 显示规则：展示结果用“xx后”格式展示（如05后、00后、90后、95后。0、5结尾，五年一变）。未填写信息时，默认文案：不会展示您的具体年龄
        val picker2Read = yearBirth.toString().substring(
            startIndex = yearBirth.toString().length - 2,
            endIndex = yearBirth.toString().length - 1
        )
        val picker2Tally =
            yearBirth.toString().substring(startIndex = yearBirth.toString().length - 1).toInt()
        val picker2Show = if (picker2Tally < 5) {
            "${picker2Read}0后"
        } else {
            "${picker2Read}5后"
        }
        binding.libUserActivityPersonalBirthdayName.text = picker2Show
    }

    /**
     * 查询省份，并显示地址
     */
    @SuppressLint("SetTextI18n")
    private fun dealProvinceShow(cityCode: String, cityName: String) {
        var mAddress = ""
        /*
        if (
            cityName.contains("北京") ||
            cityName.contains("天津") ||
            cityName.contains("上海") ||
            cityName.contains("重庆") ||
            cityName.contains("香港") ||
            cityName.contains("澳门") ||
            cityName.contains("台湾")
        ) {
            mAddress = cityName.replace("省", "").replace("市", "").replace("特别行政区", "")
        } else {
        var provinceName: String? = null
        var provinceCode: String? = null

        val mapObject: Map<String, String>? = mPersonalInfoEditorUtils.queryProvince2CityCode(
            cityCode = cityCode,
            cityName = cityName,
            provinces = provinces
        )
        if (mapObject != null) {
            val keys = mapObject.keys
            val iterator = keys.iterator()
            while (iterator.hasNext()) {
                provinceCode = iterator.next()
                provinceName = mapObject.getValue(provinceCode)
            }
        }

        if (provinceName == null) {
            provinceName = ""
        }
        mAddress = provinceName + cityName
         */
        mAddress = cityName
        //}
        if ("" != mAddress && "null" != mAddress) {
            binding.libUserActivityPersonalCityName.text = mAddress
            binding.libUserActivityPersonalCityName.tag = "${cityCode},${cityName}"
        }
    }

    /**
     * 更新页面数据
     */
    private fun updateExtUserInfo2UI(userExtInfo: UserExtInfoResponse?) {
        //简介
        if (userExtInfo?.data == null || userExtInfo.data?.displayMessage.isNullOrEmpty()) {
            binding.libUserActivityPersonalDescName.apply {
                hint = "这个人很懒，什么都没有介绍。"
                setHintTextColor(Color.parseColor("#7A7A7A"))
            }
        } else {
            var desc = userExtInfo.data?.displayMessage ?: ""
            if (desc.length > 14) {
                desc = userExtInfo.data?.displayMessage?.substring(0, 15) + "..."
            }
            binding.libUserActivityPersonalDescName.apply {
                text = desc
                setTextColor(Color.parseColor("#333333"))//resources.getColor(android.R.color.black)
            }
        }
    }

    private fun setOnClickListener() {
        binding.libUserActivityPersonalAvatar.setRepeatClickListener(this)
        binding.libUserActivityPersonalAvatarEditor.setRepeatClickListener(this)
        binding.libUserActivityPersonalNickLayout.setRepeatClickListener(this)
        binding.libUserActivityPersonalSexLayout.setRepeatClickListener(this)
        binding.libUserActivityPersonalDescLayout.setRepeatClickListener(this)

        binding.libUserActivityPersonalBirthdayLayout.setRepeatClickListener(this)
        binding.libUserActivityPersonalCityLayout.setRepeatClickListener(this)
    }

    override fun onClick(view: View) {
        if (isDoubleClick()) {
            //此处防重复点击
            return
        }
        when (view.id) {
            R.id.lib_user_activity_personal_avatar -> {
                val userInfo = Cache.userInfo
                if (userInfo?.avatarUrl.isNullOrEmpty()) {
                    return
                }
                val defaultAvatarID = if (GenderCode.FEMALE == userInfo?.gender) {
                    R.drawable.lib_framework_ic_default_woman
                } else {
                    R.drawable.lib_framework_ic_default_man
                }
                ARouter.getInstance().build(Router.ActivityScope.avatarPreAct)
                    .withString(CommonConstant.BundleKey.TURN_URL, userInfo?.avatarUrl)
                    .withInt(CommonConstant.BundleKey.LOCAL_IMAGE_ID, defaultAvatarID)
                    .navigation(this, ImageExchangeCode, null)
            }

            R.id.lib_user_activity_personal_nick_layout -> {
                val userInfo = Cache.userInfo
                ARouter.getInstance().build(Router.ActivityScope.updateNickNameAct)
                    .withString(CommonConstant.BundleKey.NICK_NAME_KEY, userInfo?.nickName)
                    .navigation(this, UserNameCode, null)
            }

            R.id.lib_user_activity_personal_desc_layout -> {
                ARouter.getInstance().build(Router.ActivityScope.modifyPersonalIntroduceForCompose)
                    .withParcelable(CommonConstant.BundleKey.USER_EXT_INFO, userExtInfoResponse)
                    .navigation(this, CommonConstant.ResultCode.CODE_USER_INFO_DESC_EDITOR_REQUEST)
            }

            R.id.lib_user_activity_personal_avatar_editor -> {
                showSelectAvatarDialog()
            }

            R.id.lib_user_activity_personal_sex_layout -> {
                showSelectSex()
            }

            R.id.lib_user_activity_personal_birthday_layout -> {
                // 日期选择器
                showSelectDate()
            }

            R.id.lib_user_activity_personal_city_layout -> {
                // 城市选择器
                showSelectCity()
            }
        }
    }

    /**
     * 选择头像框
     */
    private fun showSelectAvatarDialog() {
        DialogFragmentPhoto.showSelectPhotoDialog(
            supportFragmentManager, "拍摄新照片", "从手机相册选择", object : IDialogPhotoResultListener<String> {
                override fun onDataResult(result: String) {
                    if (TYPE_PHOTO == result) {
                        requestPermission()
                    } else if (TYPE_ALBUM == result) {
                        if (Build.VERSION_CODES.TIRAMISU <= Build.VERSION.SDK_INT) {
                            if (PackageManager.PERMISSION_GRANTED != ContextCompat.checkSelfPermission(this@PersonalInfoActivity, Manifest.permission.READ_MEDIA_IMAGES)) {
                                PermissionDescriptionDialogHelper.showPermissionDescription(fragmentManager = supportFragmentManager, permissionType = PermissionDescriptionDialog.PHOTO_TYPE) { type ->
                                    if (type == 1) {
                                        requestPermissions(arrayOf(Manifest.permission.READ_MEDIA_IMAGES), 1000)
                                    }
                                }
                            } else {
                                gallery(activity = this@PersonalInfoActivity, maxSelectNum = 1u) {
                                    uploadFile(it)
                                }
                            }
                        } else {
                            if (PackageManager.PERMISSION_GRANTED == ContextCompat.checkSelfPermission(this@PersonalInfoActivity, Manifest.permission.READ_EXTERNAL_STORAGE)) {
                                gallery(activity = this@PersonalInfoActivity, maxSelectNum = 1u) {
                                    uploadFile(it)
                                }
                            } else {
                                PermissionDescriptionDialogHelper.showPermissionDescription(fragmentManager = supportFragmentManager, permissionType = PermissionDescriptionDialog.PHOTO_TYPE) { type ->
                                    if (type == 1) {
                                        requestPermissions(arrayOf(Manifest.permission.READ_EXTERNAL_STORAGE), 2000)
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
        val userInfobirthDate = Cache.userInfo?.birthDate ?: Date()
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
            birthMonth ?: calendar.get(Calendar.MONTH) + 1,
            birthDay ?: calendar.get(Calendar.DAY_OF_MONTH),
            object : DatePickerUtils.OnDatePickerListener {
                override fun onConfirm(year: Int, month: Int, dayOfMonth: Int) {
                    val birthDate = DatePickerUtils.getLastDayOfMonthOfYMD(year, month, dayOfMonth)
                    authorizationViewModel.modifyAccountInfo(ModifyUserInfoRequest(birthDate = birthDate)).observe(this@PersonalInfoActivity) { response ->
                        response.response?.let {
                            val time = DatePickerUtils.getLongTimeOfYMD(birthDate) ?: 0L
                            Cache.userInfo?.birthDate = Date(time)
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

                override fun onCancel() {
                }
            })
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

                    binding.libUserActivityPersonalCityName.text = mAddress
                    binding.libUserActivityPersonalCityName.tag = mCityCode.trim()

                    authorizationViewModel.modifyAccountInfo(ModifyUserInfoRequest(cityCode = mCityCode, cityName = mCityName))
                        .observe(this@PersonalInfoActivity) { response ->
                            response.response?.let {
                                Cache.userInfo?.cityCode = mCityCode
                                Cache.userInfo?.cityName = mCityName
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

            },
            isShowArea = false
        ).show(supportFragmentManager, null)
    }

    /**
     * 选择性别
     */
    private fun showSelectSex() {
        val userInfo = Cache.userInfo
        var sex = ""
        if (GenderCode.MALE == userInfo?.gender) {
            sex = "0"
        } else if (GenderCode.FEMALE == userInfo?.gender) {
            sex = "1"
        }
        DialogFragmentSex.showSelectSexDialog(
            this@PersonalInfoActivity,
            supportFragmentManager,
            object : IDialogSexResultListener<String> {
                override fun onDataResult(result: String) {
                    var sexCode: GenderCode = GenderCode.MALE
                    if ("0" == result) {
                        sexCode = GenderCode.MALE
                    } else if ("1" == result) {
                        sexCode = GenderCode.FEMALE
                    }
                    authorizationViewModel.modifyAccountInfo(ModifyUserInfoRequest(gender = sexCode.name)).observe(this@PersonalInfoActivity) { response ->
                        response.response?.let {
                            Cache.userInfo?.gender = sexCode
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
            },
            sex
        )
    }

    /**
     * 用户信息获取
     */
    private fun requestExtUserInfo() {
        userViewModel.getExtUserInfo().observe(this) {
            userExtInfoResponse = it.response
            if (null != userExtInfoResponse) {
                updateExtUserInfo2UI(userExtInfoResponse)
            }
        }
    }

    private fun requestCity() {
        workManagerViewModel.getAddressList().observe(this) {
            val data = it.response
            if (null != data) {
                provinces = data.data ?: mutableListOf()
                val userInfo = Cache.userInfo
                val cityCode = userInfo?.cityCode ?: ""
                val cityName = userInfo?.cityName ?: ""
                dealProvinceShow(cityCode = cityCode, cityName = cityName)
            }
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (resultCode == RESULT_OK) {
            when (requestCode) {
                UserNameCode -> {
                    var nickName = data?.getStringExtra("nickName")
                    if (nickName == null) {
                        nickName = ""
                    }
                    binding.libUserActivityPersonalNickName.text = String.format("%s", nickName)
                }

                ImageExchangeCode -> {
                    showSelectAvatarDialog()
                }
            }
        }
    }

    private fun uploadFile(selectList: ArrayList<LocalMedia>) {
        if (selectList.size > 0) {
            mLocalPath = selectList[0].realPath
            try {
                val file = File(mLocalPath ?: "")
                fileOperatorViewModel.uploadUserImage(file).observe(this) {
                    val response = it.response
                    if (null != response) {
                        response.data?.url?.let { url ->
                            authorizationViewModel.modifyUserInfo(ModifyUserInfoRequest(avatarUrl = url)).observe(this) { response ->
                                response.response?.let { successResponse ->
                                    Cache.userInfo?.avatarUrl = url
                                    dealAvatarSexShow(sex = CoverUtil.covertSex(Cache.userInfo?.gender ?: GenderCode.UNKNOWN), avatarUrl = url)
                                    toast(successResponse.message)
                                } ?: response.errorResponse?.let { errorResponse ->
                                    toast(errorResponse.errorMessage)
                                }
                            }
                        }
                    } else {
                        toast(it.errorResponse?.errorMessage)
                    }
                }
            } catch (e: FileNotFoundException) {
                e.printStackTrace()
            }
        }
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        when (requestCode) {
            CommonConstant.Permission.PERMISSION_REQUEST_CODE_CAMERA -> {
                if (PackageManager.PERMISSION_GRANTED == grantResults[0] && Manifest.permission.CAMERA == permissions[0]) {
                    camera(activity = this@PersonalInfoActivity) {
                        uploadFile(it)
                    }
                }
            }

            1000, 2000 -> {
                if (PackageManager.PERMISSION_GRANTED == grantResults[0]) {
                    gallery(activity = this@PersonalInfoActivity, maxSelectNum = 1u) {
                        uploadFile(it)
                    }
                }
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
            if (PackageManager.PERMISSION_GRANTED == ActivityCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
                && PackageManager.PERMISSION_GRANTED == ActivityCompat.checkSelfPermission(this, Manifest.permission.WRITE_EXTERNAL_STORAGE)
            ) {
                camera(activity = this) {
                    uploadFile(it)
                }
            } else {
                PermissionDescriptionDialogHelper.showPermissionDescription(
                    fragmentManager = supportFragmentManager,
                    permissionType = if (PackageManager.PERMISSION_GRANTED != ActivityCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
                        && PackageManager.PERMISSION_GRANTED == ActivityCompat.checkSelfPermission(this, Manifest.permission.WRITE_EXTERNAL_STORAGE)
                    ) {
                        /*没有相机权限*/
                        PermissionDescriptionDialog.CAMERA_TYPE
                    } else if (PackageManager.PERMISSION_GRANTED == ActivityCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
                        && PackageManager.PERMISSION_GRANTED != ActivityCompat.checkSelfPermission(this, Manifest.permission.WRITE_EXTERNAL_STORAGE)
                    ) {
                        /*没有存储权限*/
                        PermissionDescriptionDialog.PHOTO_TYPE
                    } else {
                        /*没有相机和存储权限*/
                        PermissionDescriptionDialog.CUSTOM_TYPE
                    },
                    title = "“西西弗”想访问您的相机和系统存储权限",
                    content = "扫码查书、OCR识别、拍照、客服反馈等需要访问相机"
                ) { type ->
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
}