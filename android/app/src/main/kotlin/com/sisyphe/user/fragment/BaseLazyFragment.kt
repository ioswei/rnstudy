package com.sisyphe.user.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment

abstract class BaseLazyFragment : Fragment() {
    /*rootView是否初始化标志，防止回调函数在rootView为空的时候触发*/
    var hasCreateView: Boolean = false

    /*当前Fragment是否处于可见状态标志，防止因ViewPager的缓存机制而导致回调函数的触发*/
    var isFragmentVisible: Boolean = false

    /*标识是否已经记载过数据*/
    var hasFetchData: Boolean = false

    private var mFragmentView: View? = null

    protected abstract fun initView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View?
    protected abstract fun onVisibleChange(isVisible: Boolean)
    protected abstract fun loadDataLazy()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        hasCreateView = false
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        if (mFragmentView == null) {
            mFragmentView = initView(inflater, container, savedInstanceState)
        }
        return mFragmentView
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        if (!hasCreateView && userVisibleHint) {
            hasCreateView = true
            isFragmentVisible = true
            onVisibleChange(true)
            dealLazy()
        }
    }

    override fun setUserVisibleHint(isVisibleToUser: Boolean) {
        super.setUserVisibleHint(isVisibleToUser)
        if (mFragmentView == null) {
            return
        }
        hasCreateView = true
        if (isVisibleToUser) {
            isFragmentVisible = true
            onVisibleChange(true)
            dealLazy()
            return
        }
        if (isFragmentVisible) {
            isFragmentVisible = false
            onVisibleChange(false)
            dealLazy()
        }
    }

    protected open fun dealLazy() {
        // 用户可见fragment && 没有加载过数据 && 视图已经准备完毕
        if (isFragmentVisible && !hasFetchData && hasCreateView) {
            hasFetchData = true
            loadDataLazy()
        }
    }

}