package com.sisyphe.user.viewModel

import android.app.Application
import androidx.compose.runtime.mutableIntStateOf
import com.gaea.viewModel.UserViewModel


class IntegralListViewModel(application: Application) : UserViewModel(application) {

    val nowChooseIndex = mutableIntStateOf(0)

//    // 初始化值（可选）
//    init {
//        intValue.intValue = 0
//    }
//
//    // 更新值的方法
//    fun updateIntValue(newValue: Int) {
//        intValue.intValue = newValue
//    }

}