package com.sisyphe.framework.fragment


import android.content.Context
import android.os.Bundle
import android.os.Process

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import com.troy.Trojan


/**
 * Created by Elemt
 */
@Deprecated(
    message = "该类废弃，使用androidx.fragment.app.Fragment",
    replaceWith = ReplaceWith(expression = "Fragment", imports = arrayOf("androidx.fragment.app.Fragment")),
    level = DeprecationLevel.WARNING
)
abstract class BaseLazyFragment : Fragment() {

    private val trojan by lazy { Trojan.getFactory(this::class.java) }

    protected var mRootView: View? = null
    protected var mContext: Context? = null
    protected var isVisibled = false
    private var isPrepared = false
    private var isFirst = true

    //--------------------system method callback------------------------//
    override fun onActivityCreated(savedInstanceState: Bundle?) {
        super.onActivityCreated(savedInstanceState)
        isPrepared = true
        initPrepare()
    }

    override fun setUserVisibleHint(isVisibleToUser: Boolean) {
        super.setUserVisibleHint(isVisibleToUser)
        if (userVisibleHint) {
            isVisibled = true
            onVisible()
            lazyLoad()
        } else {
            isVisibled = false
            onInvisible()
        }
    }

    override fun onResume() {
        super.onResume()
        if (userVisibleHint) {
            userVisibleHint = true
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        mContext = activity
        initVariables()
    }

    fun getVisibled(): Boolean {
        return isVisibled
    }

    fun getFragmentActivity(): FragmentActivity? {
        val temp = activity
        if (temp == null) {
            trojan.debug("Fragment getActivity is null")
            val pid = Process.myPid() //获取当前应用程序的PID
            Process.killProcess(pid) //杀死当前进程
            return null
        }
        return temp
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        if (mRootView == null) {
            mRootView = initView(inflater, container, savedInstanceState)
        }
        return mRootView
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        loadView(view, savedInstanceState)
    }

    //--------------------------------method---------------------------//
    /**
     * 懒加载
     */
    private fun lazyLoad() {
        if (!isPrepared || !isVisibled || !isFirst) {
            return
        }
        initData()
        isFirst = false
    }

    //--------------------------abstract method------------------------//
    /**
     * 在onCreated中调用的方法，可以用来进行初始化操作。
     */
    open fun initVariables() {}

    /**
     * 在onActivityCreated中调用的方法，可以用来进行初始化操作。
     */
    protected abstract fun initPrepare()

    /**
     * fragment被设置为不可见时调用
     */
    protected abstract fun onInvisible()

    /**
     * fragment被设置为可见时调用
     */
    protected abstract fun onVisible()

    /**
     * 这里获取数据，刷新界面
     */
    protected abstract fun initData()

    /**
     * 初始化布局，请不要把耗时操作放在这个方法里，这个方法用来提供一个
     * 基本的布局而非一个完整的布局，以免ViewPager预加载消耗大量的资源。
     */
    protected abstract fun initView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View?


    protected abstract fun loadView(view: View, savedInstanceState: Bundle?)

    /**
     * 无网络或者无数据
     */
    open fun onFailed(failType: Int) {}
}
