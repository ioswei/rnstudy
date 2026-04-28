package com.sisyphe.market.view

import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel

class BrandHomeNewBookCategoryViewModel : ViewModel() {

    val selectedIndex = mutableStateOf(0)

    val tabBarList = mutableStateListOf<String>()

    fun insertTabBarList(tabBarList: List<String>) {
        this.tabBarList.clear()
        this.tabBarList.addAll(tabBarList)
    }
}