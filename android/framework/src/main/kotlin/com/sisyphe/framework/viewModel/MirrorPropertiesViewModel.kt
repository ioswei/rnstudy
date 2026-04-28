package com.sisyphe.framework.viewModel

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.sisyphe.framework.MirrorStoreType
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MirrorPropertiesViewModel @Inject constructor() : ViewModel() {

    private val _mirrorName = MutableLiveData<String>()

    private val _mirrorStoreType = MutableLiveData<MirrorStoreType>()

    fun setMirrorStoreProperty(mirrorStoreType: MirrorStoreType, mirrorName: String) {
        if (this._mirrorStoreType.value != mirrorStoreType) {
            this._mirrorStoreType.postValue(mirrorStoreType)
        }
        if (this._mirrorName.value != mirrorName) {
            this._mirrorName.postValue(mirrorName)
        }
    }
}