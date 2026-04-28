package com.sisyphe.framework.view.heavyTabView

open class Observable {
    private val mObservers = arrayListOf<Observer>()

    /**
     * 订阅被观察者
     */
    fun addObserver(observer: Observer) {
        mObservers.add(observer)
    }

    /**
     * 解除订阅
     */
    fun removeObserver(observer: Observer) {
        mObservers.remove(observer)
    }

    /**
     * 通知当个item进行更新
     */
    fun notifyObservers(position: Int) {
        mObservers.forEach {
            it.update(position)
        }
    }

    /**
     * 通知全部item更新
     */
    fun notifyObservers() {
        mObservers.forEach {
            it.update()
        }
    }

}
