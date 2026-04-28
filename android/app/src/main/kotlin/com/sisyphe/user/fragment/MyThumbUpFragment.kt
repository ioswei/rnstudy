package com.sisyphe.user.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.alibaba.android.arouter.facade.annotation.Autowired
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.sisyphe.framework.Cache
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibUserActivityPersonalFabulousBinding
import dagger.hilt.android.AndroidEntryPoint

@Route(path = Router.FragmentScope.myThumbUpFragment, name = "我的点赞")
@AndroidEntryPoint
class MyThumbUpFragment : Fragment() {

    private var binding: LibUserActivityPersonalFabulousBinding? = null

    @Autowired(name = CommonConstant.BundleKey.PERSONAL_HOMEPAGE_USER_CODE)
    @JvmField
    var userCode: String? = null

    @Autowired(name = CommonConstant.BundleKey.SET_CURRENT_ITEM_INDEX)
    @JvmField
    var currentItem: Int? = 0

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        binding = LibUserActivityPersonalFabulousBinding.inflate(inflater, container, false)
        initData()
        initView()
        return binding?.root
    }

    private fun initView() {
        initTitle()
    }

    /**
     * 初始化数据
     */
    fun initData() {
        if (userCode.isNullOrEmpty()) {
            userCode = Cache.userInfo?.userCode
        }

        val commentFragment: Fragment = ARouter.getInstance()
            .build(Router.FragmentScope.personalFabulousCommentFragment)
            .withString(CommonConstant.BundleKey.PERSONAL_HOMEPAGE_USER_CODE, userCode)
            .navigation() as Fragment
        childFragmentManager.beginTransaction()
            .add(R.id.lib_user_activity_personal_fabulous_fragment, commentFragment)
            .commit();
    }

    private fun initTitle() {
        binding?.libUserFabulousNtvTitle?.visibility = View.GONE
    }

}