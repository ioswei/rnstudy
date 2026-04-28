package com.sisyphe.framework

import androidx.fragment.app.FragmentManager
import com.alibaba.android.arouter.facade.template.IProvider

interface IBufferingInvoke : IProvider {

    fun open(fragmentManager: FragmentManager)

    fun close()
}