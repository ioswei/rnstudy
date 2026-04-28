package com.sisyphe.framework.view


import android.content.Context
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View
import android.view.View.OnClickListener
import com.sisyphe.framework.view.adapter.NewTagAdapter
import com.zhy.view.flowlayout.TagView

class NewTagFlowLayout @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0
) : NewFlowLayout(context, attrs, defStyleAttr), NewTagAdapter.OnDataChangedListener {

    private var mTagAdapter: NewTagAdapter? = null
    private var mOnTagClickListener: OnTagClickListener? = null
    private val mSelectedMax = -1 //-1为不限制数量
    private var mSelectedView: MutableSet<Int> = mutableSetOf()

    private val mOnSelectListener: OnSelectListener? = null

    interface OnSelectListener {
        fun onSelected(selectPosSet: Set<Int?>?)
    }

    override fun onChanged() {
        changeAdapter()
    }

    interface OnTagClickListener {
        fun onTagClick(view: View?, position: Int, parent: NewTagFlowLayout): Boolean
    }

    fun setOnTagClickListener(onTagClickListener: OnTagClickListener) {
        mOnTagClickListener = onTagClickListener
    }

    fun setAdapter(adapter: NewTagAdapter) {
        mTagAdapter = adapter
        mTagAdapter?.setOnDataChangedListener(this)
        mSelectedView.clear()
        changeAdapter()
    }

    private fun changeAdapter() {
        removeAllViews()
        val adapter: NewTagAdapter? = mTagAdapter
        var tagViewContainer: TagView? = null
        val preCheckedList: MutableSet<Int>? = mTagAdapter?.getPreCheckedList()
        for (i in 0 until adapter?.getCount()!!) {
            val tagView = adapter.getView(this, i, adapter.getItem(i))
            tagViewContainer = TagView(context)
            tagView.isDuplicateParentStateEnabled = true
            if (tagView.layoutParams != null) {
                tagViewContainer.layoutParams = tagView.layoutParams
            } else {
                val lp = MarginLayoutParams(
                    LayoutParams.WRAP_CONTENT,
                    LayoutParams.WRAP_CONTENT
                )
                lp.setMargins(
                    dip2px(context, 6f),
                    dip2px(context, 6f),
                    dip2px(context, 6f),
                    dip2px(context, 6f)
                )
                tagViewContainer.layoutParams = lp
            }
            val lp = LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT)
            tagView.layoutParams = lp
            tagViewContainer.addView(tagView)
            addView(tagViewContainer)
            if (preCheckedList!!.contains(i)) {
                setChildChecked(i, tagViewContainer)
            }
            if (mTagAdapter!!.setSelected(i, adapter.getItem(i))) {
                setChildChecked(i, tagViewContainer)
            }
            tagView.isClickable = false
            val finalTagViewContainer: TagView = tagViewContainer
            tagViewContainer.setOnClickListener(OnClickListener {
                doSelect(finalTagViewContainer, i)
                if (mOnTagClickListener != null) {
                    mOnTagClickListener?.onTagClick(
                        finalTagViewContainer, i,
                        this@NewTagFlowLayout
                    )
                }
            })
        }
        if (preCheckedList != null) {
            mSelectedView.addAll(preCheckedList)
        }
    }

    private fun setChildChecked(position: Int, view: TagView) {
        view.isChecked = true
        mTagAdapter!!.onSelected(position, view.tagView)
    }

    private fun setChildUnChecked(position: Int, view: TagView) {
        view.isChecked = false
        mTagAdapter!!.unSelected(position, view.tagView)
    }

    private fun doSelect(child: TagView, position: Int) {
        if (!child.isChecked) {
//            处理max_select=1的情况
            if (mSelectedMax == 1 && mSelectedView.size == 1) {
                val iterator: Iterator<Int> = mSelectedView.iterator()
                val preIndex = iterator.next()
                val pre = getChildAt(preIndex) as TagView
                setChildUnChecked(preIndex, pre)
                setChildChecked(position, child)
                mSelectedView.remove(preIndex)
                mSelectedView.add(position)
            } else {
                if (mSelectedMax > 0 && mSelectedView.size >= mSelectedMax) {
                    return
                }
                setChildChecked(position, child)
                mSelectedView.add(position)
            }
        } else {
            setChildUnChecked(position, child)
            mSelectedView.remove(position)
        }
        mOnSelectListener?.onSelected(HashSet<Int>(mSelectedView))
    }

    override fun onInterceptTouchEvent(ev: MotionEvent?): Boolean {
        parent.requestDisallowInterceptTouchEvent(false)
        return super.onInterceptTouchEvent(ev)
    }

}