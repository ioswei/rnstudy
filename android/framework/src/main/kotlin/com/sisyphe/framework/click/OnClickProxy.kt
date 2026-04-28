package com.sisyphe.framework.click

import android.view.View

/**
 * 重复点击（代理方式，使用方法：.setOnClickListener(new OnClickProxy(this))）
 */
class OnClickProxy(private val originClickListener: View.OnClickListener) : View.OnClickListener {
    private var lastclick: Long = 0
    private val timems: Long = 1000
    override fun onClick(v: View?) {
        if (System.currentTimeMillis() - lastclick >= timems) {
            originClickListener.onClick(v)
            lastclick = System.currentTimeMillis()
        }
    }

}