package com.sisyphe.culture.viewmodel

import android.app.Application
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.lifecycle.MediatorLiveData
import com.gaea.ext.exec.entity.RemoteWrapResponse
import com.gaea.viewModel.CultureViewModel
import com.sisyphe.gaea.pojo.response.ApplicantBean
import com.sisyphe.gaea.pojo.response.CityListResponse
import com.sisyphe.gaea.pojo.response.CredentialsType

/**
 * 报告人管理viewmodel
 */
class SubscriberManagementViewModel(application: Application) : CultureViewModel(application) {

    var subscriberList: SnapshotStateList<ApplicantBean> = mutableStateListOf()

    var subscriberManagementViewModel = mutableStateOf(false)

    var isRequestData = mutableStateOf(true)

    var isNumberError = mutableStateOf(false)
    var isNumberErrorMessage = ""

    var isNameError = mutableStateOf(false)
    var isNameErrorMessage = ""

    var hasRequestList = mutableStateOf(false)

    var nowChooseCredentialsType: CredentialsType = CredentialsType.ID_CARD

    var cardTypeName = mutableStateOf("身份证")

    var isShowDropdownMenu = mutableStateOf(false)

    var isCheckedAgreement = mutableStateOf(false)

    //文化活动城市定位信息
    var locationData: MutableList<CityListResponse.CityBean> = mutableListOf()

    fun updateLocationData(data: MutableList<CityListResponse.CityBean>) {
        isLocationSuccess.value = false
        locationData.clear()
        locationData.addAll(data)
        isLocationSuccess.value = true
    }

    var isLocationSuccess = mutableStateOf(false)

    /**
     * 获取报名人管理
     */
    val applicantListTag = MediatorLiveData<Unit>().apply {
        addSource(applicantListOfLiveData) { response ->
            hasRequestList.value = true
            when (response) {
                is RemoteWrapResponse.Error -> {}
                is RemoteWrapResponse.Success -> {
                    val data = response.response?.data
                    data?.let {
                        subscriberList.clear()
                        subscriberList.addAll(it)
                    }
                }
            }
        }
    }

}