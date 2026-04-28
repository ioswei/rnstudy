package com.sisyphe.user.activity

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.text.SpannableString
import android.text.Spanned
import android.text.TextPaint
import android.text.method.LinkMovementMethod
import android.text.style.ClickableSpan
import android.text.style.UnderlineSpan
import android.view.LayoutInflater
import android.view.View
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationManagerCompat
import androidx.recyclerview.widget.SimpleItemAnimator
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.gaea.ext.exec.entity.RemoteWrapResponse
import com.gaea.viewModel.UserViewModel
import com.poseidon.Poseidon
import com.sisyphe.framework.Cache
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.setStatusBarColor
import com.sisyphe.framework.statusBarLightMode
import com.sisyphe.framework.utils.PermissionUtil
import com.sisyphe.framework.view.FailedView
import com.sisyphe.gaea.pojo.request.UserPrivacyRequest
import com.sisyphe.gaea.pojo.response.UserPrivacyResponse

import com.sisyphe.framework.networkAvailable
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.getUserPrivacy
import com.sisyphe.toolkit.toast
import com.sisyphe.mobile.R
import com.sisyphe.user.activity.adapter.PrivacySettingAdapter
import com.sisyphe.mobile.databinding.LibUserActivityPersonalPrivacyBinding
import com.sisyphe.mobile.databinding.LibUserPrivacySettingFooterViewBinding
import dagger.hilt.android.AndroidEntryPoint


@Route(path = Router.ActivityScope.settingPrivacyAct, name = "隐私设置")
@AndroidEntryPoint
class PersonalPrivacySettingActivity : AppCompatActivity() {

    private lateinit var mainBinding: LibUserActivityPersonalPrivacyBinding

    private lateinit var footerBinding: LibUserPrivacySettingFooterViewBinding

    private val privacyItemAdapter by lazy {
        PrivacySettingAdapter(null) { position, privacyItems ->
            onCheckClick(position, privacyItems)
        }
    }

    private val userViewModel: UserViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        mainBinding = LibUserActivityPersonalPrivacyBinding.inflate(layoutInflater)
        setContentView(mainBinding.root)

        setStatusBarColor(R.color.lib_user_white)
        statusBarLightMode()

        mainBinding.libUserActivityPersonalPrivacyTitle.apply {
            setTitleContent(contentStr = "隐私设置", fontSize = 18f)
            setClickBlock {
                finish()
            }
        }

        with(mainBinding.libUserActivityPersonalPrivacyRecyclerView) {
            this.layoutManager = androidx.recyclerview.widget.LinearLayoutManager(this@PersonalPrivacySettingActivity)
            this.adapter = privacyItemAdapter

            (this.itemAnimator as SimpleItemAnimator).supportsChangeAnimations = false
        }

        footerBinding = LibUserPrivacySettingFooterViewBinding.inflate(LayoutInflater.from(this), mainBinding.libUserActivityPersonalPrivacyRecyclerView, false)

        requestGetPrivacy()

        initFailed()
    }

    override fun onResume() {
        super.onResume()
        refreshFooter()
        checkPersonalInfo()
    }

    private var personalInfoCheckName = ""

    //更新页面数据
    private fun setUserInfoUI(privacyResponse: UserPrivacyResponse?) {
        // 成功后需要返回对应ID和状态
        val privacyList = privacyResponse?.data
        if (privacyList != null && privacyList.size > 0) {
            privacyList.forEach {
                if ("个人信息查询" == it.name) {
                    personalInfoCheckName = it.name ?: ""
                }
            }
            privacyList.removeIf { "个人信息查询" == it.name }
            for (item: UserPrivacyResponse.Checkbox in privacyList) {
                if (item.name == "已拉黑账号") {
                    item.type = 3
                    break
                }
            }

            privacyList.removeIf { 4 == it.privacyId || 8 == it.privacyId }
            privacyItemAdapter.setNewData(privacyList)
        } else {
            onFailed(FailedView.V2_NO_DATA)
            return
        }

        checkPersonalInfo()

        onFailed(FailedView.FAILED_DEFAULT)
    }

    private fun checkPersonalInfo() {
        if (personalInfoCheckName.isNotEmpty()) {
            footerBinding.libUserPrivacySettingPersonalInfoTitle.visibility = View.VISIBLE
            with(footerBinding.libUserPrivacySettingPersonalInfoBg) {
                visibility = View.VISIBLE
                setRepeatClickListener {
                    ARouter.getInstance().build(Router.ActivityScope.personalInfoCheck).navigation()
                }
            }

            footerBinding.libUserPrivacySettingPersonalInfoName.text = personalInfoCheckName
        } else {
            footerBinding.libUserPrivacySettingPersonalInfoTitle.visibility = View.GONE
            footerBinding.libUserPrivacySettingPersonalInfoBg.visibility = View.GONE
        }
    }

    private fun onCheckClick(position: Int, privacyItems: MutableList<UserPrivacyResponse.Checkbox>) {
        val requestList: MutableList<UserPrivacyRequest.CheckBox> = mutableListOf()
        for (i in 0 until privacyItems.size) {
            if (i == position) {
                privacyItems[i].able.let { requestList.add(UserPrivacyRequest.CheckBox(privacyItems[i].privacyId, !it)) }
            } else {
                requestList.add(UserPrivacyRequest.CheckBox(privacyItems[i].privacyId, privacyItems[i].able))
            }
        }
        requestSetPrivacy(position, requestList)
    }

    private fun requestSetPrivacy(position: Int, requestList: MutableList<UserPrivacyRequest.CheckBox>) {
        val request = UserPrivacyRequest(requestList)
        userViewModel.userPrivacy(request).observe(this) {
            // 成功后需要返回对应ID和状态
            var notifyMessage = ""
            if (it.response != null) {
                privacyItemAdapter.updateData(it.response)
            } else {
                val list = mutableListOf<UserPrivacyResponse.Checkbox>()
                val checkbox = UserPrivacyResponse.Checkbox(
                    requestList[position].privacyId,
                    !requestList[position].able, "", requestList[position].type
                )
                list.add(checkbox)
                val mResponse = UserPrivacyResponse(list)
                privacyItemAdapter.updateData(mResponse)

                if (it.errorResponse != null) {
                    notifyMessage = it.errorResponse?.errorMessage ?: ""
                }
                if ("" == notifyMessage) {
                    notifyMessage = "设置隐私失败"
                }
                toast(notifyMessage)
            }
        }
    }

    private fun requestGetPrivacy() {
        val token = Poseidon.getString(CommonConstant.SpKey.AUTHORIZATION)
        if (token.isEmpty()) {
            footerBinding.libUserPrivacySettingRecommendTitle.visibility = View.VISIBLE
            footerBinding.libUserPrivacySettingRecommendView.visibility = View.VISIBLE

            footerBinding.libUserPrivacySettingRecommendViewCheckBox.apply {
                setOnClickListener {
                    toast("未登录不支持个性化内容推荐，如需体验该服务，请登录APP")
                }
            }

            checkPersonalInfo()
            onFailed(FailedView.FAILED_DEFAULT)
        } else {
            footerBinding.libUserPrivacySettingRecommendTitle.visibility = View.GONE
            footerBinding.libUserPrivacySettingRecommendView.visibility = View.GONE

            userViewModel.userPrivacy(Cache.userInfo?.userCode ?: "").observe(this) { response ->
                when (response) {
                    is RemoteWrapResponse.Error -> {
                        if (this.networkAvailable()) {
                            onFailed(FailedView.V2_FAILED_FAIL)
                        } else {
                            onFailed(FailedView.V2_NET_FAIL)
                        }
                    }

                    is RemoteWrapResponse.Success -> {
                        setUserInfoUI(response.response)
                    }
                }
            }
        }
    }

    /**
     * 系统权限设置与展示
     */
    private fun refreshFooter() {
        val notificationManager: NotificationManagerCompat = NotificationManagerCompat.from(this)
        val isOpened = notificationManager.areNotificationsEnabled()

        if (PackageManager.PERMISSION_GRANTED == ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)) {
            footerBinding.libUserPrivacySettingLocationStatus.text = "已开启"
            footerBinding.libUserPrivacySettingLocationStatus.setTextColor(Color.parseColor("#333333"))
        } else {
            footerBinding.libUserPrivacySettingLocationStatus.text = "去设置"
            footerBinding.libUserPrivacySettingLocationStatus.setTextColor(Color.parseColor("#C1C1C1"))
        }
        if (isOpened) {
            footerBinding.libUserPrivacySettingNotifyStatus.text = "已开启"
            footerBinding.libUserPrivacySettingNotifyStatus.setTextColor(Color.parseColor("#333333"))
        } else {
            footerBinding.libUserPrivacySettingNotifyStatus.text = "去设置"
            footerBinding.libUserPrivacySettingNotifyStatus.setTextColor(Color.parseColor("#C1C1C1"))
        }
        if (PackageManager.PERMISSION_GRANTED == ActivityCompat.checkSelfPermission(this, Manifest.permission.CAMERA)) {
            footerBinding.libUserPrivacySettingCameraStatus.text = "已开启"
            footerBinding.libUserPrivacySettingCameraStatus.setTextColor(Color.parseColor("#333333"))
        } else {
            footerBinding.libUserPrivacySettingCameraStatus.text = "去设置"
            footerBinding.libUserPrivacySettingCameraStatus.setTextColor(Color.parseColor("#C1C1C1"))
        }
        if (PackageManager.PERMISSION_GRANTED == ActivityCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO)) {
            footerBinding.libUserPrivacySettingMicStatus.text = "已开启"
            footerBinding.libUserPrivacySettingMicStatus.setTextColor(Color.parseColor("#333333"))
        } else {
            footerBinding.libUserPrivacySettingMicStatus.text = "去设置"
            footerBinding.libUserPrivacySettingMicStatus.setTextColor(Color.parseColor("#C1C1C1"))
        }
        val permissionStatus = if (Build.VERSION_CODES.TIRAMISU <= Build.VERSION.SDK_INT) {
            ActivityCompat.checkSelfPermission(this, Manifest.permission.READ_MEDIA_IMAGES)
        } else {
            ActivityCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE)
        }
        if (PackageManager.PERMISSION_GRANTED == permissionStatus) {
            footerBinding.libUserPrivacySettingGalleryStatus.text = "已开启"
            footerBinding.libUserPrivacySettingGalleryStatus.setTextColor(Color.parseColor("#333333"))
        } else {
            footerBinding.libUserPrivacySettingGalleryStatus.text = "去设置"
            footerBinding.libUserPrivacySettingGalleryStatus.setTextColor(Color.parseColor("#C1C1C1"))
        }
        footerBinding.libUserPrivacySettingLocation.setRepeatClickListener {
            PermissionUtil.gotoPermissionSettings(this@PersonalPrivacySettingActivity, true)
        }
        footerBinding.libUserPrivacySettingNotify.setRepeatClickListener {
            PermissionUtil.gotoPermissionSettings(this@PersonalPrivacySettingActivity, true, PermissionUtil.PermissionType.NOTIFY)
        }
        footerBinding.libUserPrivacySettingCamera.setRepeatClickListener {
            PermissionUtil.gotoPermissionSettings(this@PersonalPrivacySettingActivity, true)
        }
        footerBinding.libUserPrivacySettingMic.setRepeatClickListener {
            PermissionUtil.gotoPermissionSettings(this@PersonalPrivacySettingActivity, true)
        }
        footerBinding.libUserPrivacySettingGallery.setRepeatClickListener {
            PermissionUtil.gotoPermissionSettings(this@PersonalPrivacySettingActivity, true)
        }

        val ss = SpannableString(resources.getString(R.string.lib_user_text_title_zhengce_content))
        ss.setSpan(object : ClickableSpan() {
            override fun onClick(widget: View) {
                ARouter.getInstance().build(Router.ActivityScope.websiteAct)
                    .withString(CommonConstant.BundleKey.TITLE, resources.getString(R.string.lib_user_text_title_zhengce))
                    .withString(CommonConstant.BundleKey.TURN_URL, getUserPrivacy())
                    .navigation()
            }
        }, 10, 22, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
        ss.setSpan(object : UnderlineSpan() {
            override fun updateDrawState(ds: TextPaint) {
                ds.color = Color.parseColor("#D7A462")
                ds.isUnderlineText = false
            }
        }, 10, 22, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
        footerBinding.libUserPrivacySettingFooter.text = ss
        footerBinding.libUserPrivacySettingFooter.movementMethod = LinkMovementMethod.getInstance()

        privacyItemAdapter.setFooterView(footerBinding.root)
    }

    private fun initFailed() {
        mainBinding.libUserActivityPersonalPrivacyEmpty.setRefreshShow(true)

        mainBinding.libUserActivityPersonalPrivacyEmpty.setOnRefreshClickListener(object : FailedView.OnRefreshClickListener {
            override fun onRefresh() {
                requestGetPrivacy()
            }
        })
    }

    private fun onFailed(failType: Int) {
        when (failType) {
            FailedView.V2_NET_FAIL -> {
                mainBinding.libUserActivityPersonalPrivacyEmpty.setFailedType(FailedView.V2_NET_FAIL)
            }

            FailedView.V2_NO_DATA -> {
                mainBinding.libUserActivityPersonalPrivacyEmpty.setFailedType(FailedView.V2_NO_DATA)
            }

            FailedView.V2_FAILED_FAIL -> {
                mainBinding.libUserActivityPersonalPrivacyEmpty.setFailedType(FailedView.V2_FAILED_FAIL)
                toast("加载失败，请稍后重试")
            }

            else -> {
                /*有网络*/
                mainBinding.libUserActivityPersonalPrivacyEmpty.setFailedType(FailedView.FAILED_NORMAL)
            }
        }
    }
}