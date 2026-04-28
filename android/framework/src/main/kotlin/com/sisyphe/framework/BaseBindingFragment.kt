package com.sisyphe.framework

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.viewbinding.ViewBinding
import java.lang.reflect.ParameterizedType

/**
 * 视图绑定与懒加载fragment基类
 * 视图绑定: 只需继承时传入布局Binding对象,即可直接调用mViewBinding.XXX
 * 懒加载: viewpager的适配器需设置最大生命周期:FragmentPagerAdapter(fm, BEHAVIOR_RESUME_ONLY_CURRENT_FRAGMENT)
 */
abstract class BaseBindingFragment<VB : ViewBinding> : Fragment() {

    private val lazyViewBinding = lazy { initViewBinding() }

    protected val mViewBinding: VB by lazyViewBinding

    /**
     * 懒加载变量
     */
    /* rootView是否初始化标志，防止回调函数在rootView为空的时候触发*/
    private var hasCreateView: Boolean = false

    /* 当前Fragment是否处于可见状态标志，防止因ViewPager的缓存机制而导致回调函数的触发*/
    protected var isFragmentVisible: Boolean = false

    /* 标识是否已经记载过数据*/
    private var hasFetchData: Boolean = false

    /** 初始化view(创建时回调)*/
    protected abstract fun initView()

    /** fragment是否可见回调*/
    protected abstract fun onVisibleChange(isVisible: Boolean)

    /** 懒加载调用(创建成功&&第一次可见时回调)*/
    protected abstract fun loadDataLazy()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        hasCreateView = false
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        if (!hasCreateView) {
            hasCreateView = true
            initView()
        }
        return mViewBinding.root
    }

    // 用户可见
    override fun onResume() {
        super.onResume()
        hasCreateView = true
        isFragmentVisible = true
        onVisibleChange(true)
        dealLazy()
    }

    // 用户不可见
    override fun onPause() {
        super.onPause()
        hasCreateView = true
        isFragmentVisible = false
        onVisibleChange(false)
        dealLazy()
    }

    protected open fun dealLazy() {
        // 用户可见fragment && 没有加载过数据 && 视图已经准备完毕
        if (isFragmentVisible && !hasFetchData && hasCreateView) {
            hasFetchData = true
            loadDataLazy()
        }
    }

    /**
     *  默认生成对应的[ViewBinding],也可以重写
     */
    @Suppress("UNCHECKED_CAST")
    open fun initViewBinding(): VB {
        return getClazz<VB>(this).getMethod("inflate", LayoutInflater::class.java)
            .invoke(null, layoutInflater) as VB
    }

    @Suppress("UNCHECKED_CAST")
    private fun <C> getClazz(obj: Any, position: Int = 0): Class<C> {
        return (obj.javaClass.genericSuperclass as ParameterizedType).actualTypeArguments[position] as Class<C>
    }
}