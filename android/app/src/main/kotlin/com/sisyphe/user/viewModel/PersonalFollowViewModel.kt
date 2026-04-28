package com.sisyphe.user.viewModel

import androidx.fragment.app.Fragment
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.alibaba.android.arouter.launcher.ARouter
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import javax.inject.Inject

/**
 * 我的关注
 */
class PersonalFollowViewModel @Inject constructor() : ViewModel() {

    val indicatorsMutableLiveData: MutableLiveData<MutableList<String>> = MutableLiveData()
    private val indicators = mutableListOf<String>()
    val mFragmentsMutableLiveData: MutableLiveData<MutableList<Fragment>> = MutableLiveData()
    private val mFragments = mutableListOf<Fragment>()

    private var userCode: String? = null
    private var comeFromInfo: String? = ""

    /**
     * 初始化数据
     */
    fun initData(userCode: String?, comeFromInfo: String?) {
        this.userCode = userCode
        this.comeFromInfo = comeFromInfo
        indicatorsMutableLiveData.value = indicators
        indicators.add("关注")
        indicators.add("被关注")
        mFragmentsMutableLiveData.value = mFragments
        val collectionFragment: Fragment = ARouter.getInstance()
            .build(Router.FragmentScope.personalFollowFragment)
            .withString(CommonConstant.BundleKey.PERSONAL_HOMEPAGE_USER_CODE, userCode)
            .withString(CommonConstant.BundleKey.COME_FROM_INFO, comeFromInfo)
            .withInt(CommonConstant.BundleKey.PERSONAL_FOLLOW_INDEX, 1)
            .navigation() as Fragment
        mFragments.add(collectionFragment)
        val commentFragment: Fragment = ARouter.getInstance()
            .build(Router.FragmentScope.personalFollowFragment)
            .withString(CommonConstant.BundleKey.PERSONAL_HOMEPAGE_USER_CODE, userCode)
            .withString(CommonConstant.BundleKey.COME_FROM_INFO, comeFromInfo)
            .withInt(CommonConstant.BundleKey.PERSONAL_FOLLOW_INDEX, 2)
            .navigation() as Fragment
        mFragments.add(commentFragment)
    }

}