package com.sisyphe.user.viewModel

import android.app.Application
import androidx.lifecycle.MutableLiveData
import com.gaea.viewModel.PreferenceViewModel
import com.sisyphe.gaea.pojo.request.FeedbackRequest

class LocalPreferenceViewModel(application: Application) : PreferenceViewModel(application) {

    private val _feedBackRequestLiveData = MutableLiveData(FeedbackRequest())

    val feedBackRequestLiveData: MutableLiveData<FeedbackRequest> = _feedBackRequestLiveData

    fun updateTextState(value: String) {
        _feedBackRequestLiveData.value = _feedBackRequestLiveData.value?.copy(description = value)
    }

}