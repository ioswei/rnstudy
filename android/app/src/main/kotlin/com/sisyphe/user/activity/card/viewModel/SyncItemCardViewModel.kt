package com.sisyphe.user.activity.card.viewModel

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.sisyphe.gaea.entity.StoredValueCardEntity
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SyncItemCardViewModel @Inject constructor() : ViewModel() {

    private val _cardEntity: MutableLiveData<StoredValueCardEntity?> = MutableLiveData<StoredValueCardEntity?>(null)

    fun getCardEntity() = _cardEntity

    fun clear() {
        this._cardEntity.postValue(null)
    }

    fun update(cardBean: StoredValueCardEntity) {
        this._cardEntity.value = cardBean
    }
}