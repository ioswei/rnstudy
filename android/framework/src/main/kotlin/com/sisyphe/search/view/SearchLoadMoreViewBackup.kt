//package com.sisyphe.search.view
//
//import android.content.Context
//import android.util.AttributeSet
//import android.view.LayoutInflater
//import com.scwang.smartrefresh.layout.api.RefreshHeader
//import com.scwang.smartrefresh.layout.api.RefreshLayout
//import com.scwang.smartrefresh.layout.constant.RefreshState
//import com.scwang.smartrefresh.layout.internal.InternalAbstract
//import com.sisyphe.framework.databinding.LibSearchLoadMoreViewBinding
//
//class SearchLoadMoreViewBackup @JvmOverloads constructor(context: Context?, attrs: AttributeSet? = null, defStyleAttr: Int = 0) :
//    InternalAbstract(context, attrs, defStyleAttr), RefreshHeader {
//    var binding: LibSearchLoadMoreViewBinding? = null
//
//    init {
//        binding = LibSearchLoadMoreViewBinding.inflate(LayoutInflater.from(context), this, true)
//    }
//
//    override fun onFinish(refreshLayout: RefreshLayout, success: Boolean): Int {
//        return super.onFinish(refreshLayout, success)
//    }
//
//    override fun onStateChanged(refreshLayout: RefreshLayout, oldState: RefreshState, newState: RefreshState) {
//        super.onStateChanged(refreshLayout, oldState, newState)
//    }
//}