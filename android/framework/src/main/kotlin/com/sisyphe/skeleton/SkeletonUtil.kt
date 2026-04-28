package com.sisyphe.skeleton

import android.view.View
import com.ethanhua.skeleton.Skeleton
import com.ethanhua.skeleton.ViewSkeletonScreen
import com.sisyphe.framework.R

object SkeletonUtil {

    /**
     * 显示骨架并返回
     * @param view 绑定view
     * @param loadId 预览加载的View 布局，会替换绑定view内的view
     */
    fun show(view: View, loadId: Int): ViewSkeletonScreen {
        return Skeleton.bind(view)
            .load(loadId)
            .shimmer(false)
            .angle(20)
            .duration(1000)
            .color(R.color.lib_framework_shimmer_color)
            .show()
    }

}