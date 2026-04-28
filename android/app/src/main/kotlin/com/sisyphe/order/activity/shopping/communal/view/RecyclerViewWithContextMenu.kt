package com.sisyphe.order.activity.shopping.communal.view

import android.content.Context
import android.util.AttributeSet
import android.view.ContextMenu.ContextMenuInfo
import android.view.View
import androidx.annotation.Nullable
import androidx.recyclerview.widget.RecyclerView

/**
 * 特殊长按弹选项框列表
 */
class RecyclerViewWithContextMenu : RecyclerView {
    private val mContextInfo = RecyclerViewContextInfo()

    constructor(context: Context) : super(context)
    constructor(context: Context, @Nullable attrs: AttributeSet?) : super(context, attrs)
    constructor(context: Context, @Nullable attrs: AttributeSet?, defStyle: Int) : super(
        context,
        attrs,
        defStyle
    )

    override fun showContextMenuForChild(originalView: View?, x: Float, y: Float): Boolean {
        val layoutManager = layoutManager
        if (layoutManager != null) {
            val position = layoutManager.getPosition(originalView!!)
            mContextInfo.mPosition = position
        }
        return super.showContextMenuForChild(originalView, x, y)
    }

    override fun getContextMenuInfo(): ContextMenuInfo {
        return mContextInfo
    }

    class RecyclerViewContextInfo : ContextMenuInfo {
        var mPosition = -1
    }
}