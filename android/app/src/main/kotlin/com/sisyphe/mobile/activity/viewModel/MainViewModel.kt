package com.sisyphe.mobile.activity.viewModel

import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import androidx.lifecycle.ViewModel
import com.sisyphe.gaea.pojo.response.AdConfigResponse
import com.sisyphe.gaea.pojo.response.QueryFamilyCardGuideResponse

class MainViewModel : ViewModel() {

    /* 用于启动时展示广告还是闪屏，以后有互斥的逻辑可以在此处添加枚举 */
    val isShowAdvOrSplash = mutableStateOf(ShowWhich.UNDEFINED)

    enum class ShowWhich {
        ADV, SPLASH, UNDEFINED
    }

    fun toggleShowWhich(showWhich: ShowWhich) {
        this.isShowAdvOrSplash.value = showWhich
    }

    val currentTabIndex = mutableIntStateOf(0)

    fun updateCurrentTabIndex(currentTabIndex: Int) {
        if (currentTabIndex != this.currentTabIndex.intValue) {
            this.currentTabIndex.intValue = currentTabIndex
        }
    }

    val familyCardGuideBean = mutableStateOf<QueryFamilyCardGuideResponse.FamilyCardGuideBean?>(null)

    val familyCardGuideCountDownTime = mutableStateOf("")

    fun insertFamilyCardGuide(familyCardGuideBean: QueryFamilyCardGuideResponse.FamilyCardGuideBean?) {
        this.familyCardGuideBean.value = familyCardGuideBean
        getDayHourMinuteSecond()
    }

    /**
     * 将毫秒数换算成 1天 00：00:00 形式
     */
    fun getDayHourMinuteSecond() {
        val time = this.familyCardGuideBean.value?.expirationTimeStamp
        if (null != time && 0L < time) {
            val ss = 1000
            val mi = ss * 60
            val hh = mi * 60
            val dd = hh * 24
            val day = time / dd
            val hour = (time - day * dd) / hh
            val minute = (time - day * dd - hour * hh) / mi
            val second = (time - day * dd - hour * hh - minute * mi) / ss

            val strHour = if (hour < 10) "0$hour" else "" + hour
            val strMinute = if (minute < 10) "0$minute" else "" + minute
            val strSecond = if (second < 10) "0$second" else "" + second

            if (day > 0) {
                familyCardGuideCountDownTime.value = "${day}天 $strHour:$strMinute:$strSecond"
            } else {
                familyCardGuideCountDownTime.value = "$strHour:$strMinute:$strSecond"
            }

            this.familyCardGuideBean.value?.expirationTimeStamp = time - 1000
        }
    }

    val previousFragment = mutableStateOf<Fragment?>(null)

    val currentFragment = mutableStateOf<Fragment?>(null)

    private var fragmentList = mutableStateListOf<Fragment>()

    fun insertFragmentList(fragmentList: List<Fragment>) {
        this.fragmentList.clear()
        this.fragmentList.addAll(fragmentList)
    }

    fun attachFragment(position: Int, fragmentManager: FragmentManager, containerId: Int) {
        if (position >= fragmentList.size) {
            throw ArrayIndexOutOfBoundsException("The container requires at least four Fragment, and you need to override the function 'getFragmentList' to return the include four element FragmentList.")
        }
        val transaction = fragmentManager.beginTransaction()
        val fragmentStackList = fragmentManager.fragments
        val fragment = fragmentList[position].apply {
            currentFragment.value = this
        }

        if (fragmentStackList.isEmpty()) {
            transaction.add(containerId, fragment, "FragmentTag_$position")
        } else {
            if (fragmentStackList.any { that -> that.javaClass == fragment.javaClass }) {
                fragmentStackList.forEach { that ->
                    transaction.hide(that)
                }
                val targetFragment = fragmentStackList.find { that -> that.javaClass == fragment.javaClass }
                if (null != targetFragment) {
                    transaction.show(targetFragment)
                } else {
                    transaction.add(containerId, fragment, "FragmentTag_$position")
                }
            } else {
                fragmentStackList.forEach { that ->
                    transaction.hide(that)
                }
                transaction.add(containerId, fragment, "FragmentTag_$position")
            }

            val previousFragment = fragmentStackList.find { it.isVisible }
            this.previousFragment.value = previousFragment
        }

        transaction.commitAllowingStateLoss()
    }

    /**
     * 开屏广告数据实体
     */
    val mAssociatedWordEntity = mutableStateOf<AdConfigResponse.AssociatedWordEntity?>(null)

    /**
     * 设置开屏广告对象
     */
    fun setAdEntity(mAssociatedWordEntity: AdConfigResponse.AssociatedWordEntity?) {
        this.mAssociatedWordEntity.value = mAssociatedWordEntity
    }

    /**
     * 购物车数量
     */
    val shoppingCartCount = mutableIntStateOf(0)

    /**
     * 更新购物车数量
     */
    fun updateShoppingCartCount(shoppingCartCount: Int) {
        this.shoppingCartCount.intValue = shoppingCartCount
    }

    override fun onCleared() {
        super.onCleared()
    }
}