package com.sisyphe.framework

import android.os.Bundle
import android.view.LayoutInflater
import androidx.appcompat.app.AppCompatActivity
import androidx.viewbinding.ViewBinding
import java.lang.reflect.ParameterizedType

/**
 * activity绑定基类
 * VM: 数据ViewModel
 * VB: 视图ViewBinding
 */
abstract class BaseBindingActivity<VB : ViewBinding> : AppCompatActivity() {
    private val lazyViewBinding = lazy { initViewBinding() }
    protected val mViewBinding: VB by lazyViewBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(mViewBinding.root)
        initView()
    }

    override fun onPostCreate(savedInstanceState: Bundle?) {
        super.onPostCreate(savedInstanceState)
        loadData()
    }

    /**
     * 连接视图
     */
    protected abstract fun initView()

    /**
     * 连接数据
     */
    protected abstract fun loadData()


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