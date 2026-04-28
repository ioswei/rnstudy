package com.sisyphe.framework.view

import android.content.Context
import android.graphics.Color
import android.util.AttributeSet
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.widget.HorizontalScrollView
import android.widget.LinearLayout
import android.widget.TextView

/**
 * 面包屑控件
 */
class BreadCrumbsView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : HorizontalScrollView(context, attrs) {

    private var leftPadding: Int = 0
    private var rightPadding: Int = 0
    private var separatorChar: Char = '/'
    private var breadTextColor: Int = Color.BLACK
    private var separatorTextColor: Int = Color.BLACK
    private var breadClick: (Int, BreadCrumbsEntity) -> Unit = { _, _ -> }

    fun setOnBreadItemClickListener(breadClick: (index: Int, breadCrumbsEntity: BreadCrumbsEntity) -> Unit) {
        this.breadClick = breadClick
    }

    init {
        layoutParams = LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.MATCH_PARENT)
        isHorizontalScrollBarEnabled = false
        isVerticalScrollBarEnabled = false
        overScrollMode = View.OVER_SCROLL_NEVER
    }

    private val separatorItemLP by lazy { LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.MATCH_PARENT) }
    private val breadItemLP by lazy { LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.MATCH_PARENT) }

    fun insert(arrayList: ArrayList<BreadCrumbsEntity>) {
        removeAllViews()
        val linearLayoutContainer = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
        }
        addView(linearLayoutContainer, LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT).apply {
            gravity = Gravity.LEFT
        })
        arrayList.forEachIndexed { index, breadCrumbsEntity ->
            if (0 != index) {
                linearLayoutContainer.addView(TextView(context).apply {
                    text = String.format("%s", separatorChar)
                    setTextColor(separatorTextColor)
                    setTextSize(TypedValue.COMPLEX_UNIT_DIP, 12f)
                    gravity = Gravity.CENTER
                }, separatorItemLP.apply {
                    setMargins(leftPadding, 0, rightPadding, 0)
                    gravity = Gravity.CENTER
                })
            }
            linearLayoutContainer.addView(TextView(context).apply {
                text = String.format("%s", breadCrumbsEntity.breadCrumbsName)
                setTextColor(breadTextColor)
                setTextSize(TypedValue.COMPLEX_UNIT_DIP, 12f)
                gravity = Gravity.CENTER
                setOnClickListener {
                    breadClick.invoke(index, breadCrumbsEntity)
                }
            }, breadItemLP.apply {
                gravity = Gravity.CENTER
            })
        }
    }

    /**
     * 设置面包屑间距
     */
    fun setSeparatorPadding(left: Int = 0, right: Int = 0) {
        this.leftPadding = left
        this.rightPadding = right
    }

    /**
     * 设置面包屑符号，默认 /
     */
    fun setSeparator(char: Char = '/') {
        this.separatorChar = char
    }

    /**
     * 设置面包屑字体颜色
     */
    fun setBreadTextColor(color: Int) {
        this.breadTextColor = color
    }

    /**
     * 设置分隔符字体颜色
     */
    fun setSeparatorTextColor(color: Int) {
        this.separatorTextColor = color
    }

    data class BreadCrumbsEntity(val breadCrumbsName: String, val breadCrumbsCode: String)

}