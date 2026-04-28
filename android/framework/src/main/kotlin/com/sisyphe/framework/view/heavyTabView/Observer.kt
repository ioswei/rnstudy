package com.sisyphe.framework.view.heavyTabView

/**
 * 观察者接口
 */
interface Observer {
    fun update(position: Int)

    fun update()
}