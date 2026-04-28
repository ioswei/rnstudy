package com.sisyphe.market.view.themebook.anim

import android.graphics.Point
import android.os.Handler
import android.os.Looper

import android.view.View
import android.view.animation.Animation
import android.widget.FrameLayout
import androidx.core.view.get
import com.sisyphe.gaea.pojo.topic.TopicAnimEntity
import com.sisyphe.market.view.themebook.BookAnimView
import com.sisyphe.market.view.themebook.LineImageView
import com.sisyphe.market.view.themebook.utils.DataUtil
import com.troy.Trojan


/**
 * 收回按钮动画
 * 显示收回动画主要分为以下几个步骤 1 子中心抖动 2 item向子中心收回  3 子中心回到主中心
 * 如果有多层层级的情况下,动画只执行点击这一层的动画，如果点击之外的动画，则提前移除隐藏
 */

class ShowCloseAnim(
    private val mLayoutPoints: FrameLayout,
    private val mLineImageView: LineImageView,
    /**
     * 关闭动画需要关闭的code集合
     */
    private var mCloseItemCodeList: ArrayList<String>,
    /**
     * 关闭动画不相关层级view集合
     */
    private var mCloseOtherItemCodeList: ArrayList<String>,
) {

    private val trojan by lazy { Trojan.getFactory(this::class.java) }

    private var mDeleteViewLists: ArrayList<View> = ArrayList()
    private lateinit var mViewStateChange: BookAnimView.ViewStateChange
    private lateinit var mCloseAnimListener: CloseAnimListener

    /**
     * 开启关闭动画
     */
    fun start(centerPositionChange: BookAnimView.ViewStateChange, closeAnimListener: CloseAnimListener) {
        this.mViewStateChange = centerPositionChange
        this.mCloseAnimListener = closeAnimListener
        removeSecondData()
        centerShakeAnim()
    }


    /**
     * 1 子中心抖动
     */
    private fun centerShakeAnim() {
        val count = mLayoutPoints.childCount
        val center = mCloseItemCodeList[0]
        var isMatching = false
        for (i in 0 until count) {
            val view = mLayoutPoints[i]
            val tag = view.tag
            if (center == tag) {
                isMatching = true
                val animation: Animation = ThemeBookAnim.getClickAnimationBackAnim(object :
                    ThemeBookAnim.CloseAnimListener {
                    override fun callback(isEnd: Boolean) {
                        subCenterViewBackAnim()
                    }
                })
                view.startAnimation(animation)
            } else {
                //没找到
                if (i == count - 1 && !isMatching) {
                    mCloseAnimListener.isDone()
                }
            }
        }
    }


    /**
     * 判断是否有多层级
     * 删除外层展开的view以及对应画线
     * 不做动画的view 层级及划线
     */
    private fun removeSecondData() {
        val count = mLayoutPoints.childCount
        for (i in 0 until count) {
            val view = mLayoutPoints[i]
            val tag = view.tag
            mCloseOtherItemCodeList.forEach {
                if (it == tag) {
                    val topicAnimEntity = DataUtil.getInstance().allData[view.tag]
                    if (topicAnimEntity != null) {
                        topicAnimEntity.isOpen = false
                        mLineImageView.closeSingleItemView(topicAnimEntity.parentId)
                        mDeleteViewLists.add(view)
                    }
                }
            }
        }

        mDeleteViewLists.forEach {
            removeAllView(it)
        }

    }


    /**
     * 2 item 向子中心收回
     * 线也需要跟随
     */
    private fun subCenterViewBackAnim() {
        val count = mLayoutPoints.childCount
        var centerView: View? = null
        //当前点击的item ，复制出来的按钮以及原按钮数据都是这个
        val startParentTopicAnimEntity = DataUtil.getInstance().getCopyBeanParentBean(mCloseItemCodeList[0])
        var startPoint: Point
        val endPoint = Point(startParentTopicAnimEntity.copy_x_center, startParentTopicAnimEntity.copy_y_center)
        val lastEndPoint = Point(startParentTopicAnimEntity.x_center, startParentTopicAnimEntity.y_center)
        var lastStartPoint = Point()
        for (i in 0 until count) {
            val view = mLayoutPoints[i]
            val tag = view.tag
            mCloseItemCodeList.forEach {
                if (it == tag) {

                    //非中心按钮
                    if (!it.contains("_copy")) {
                        //如果没对应查找到数据，则会返回一个空的对象，里面什么值都没
                        val topicAnimEntity = DataUtil.getInstance().allData[view.tag]
                        if (topicAnimEntity != null) {
                            topicAnimEntity.isOpen = false
                            startPoint = Point(topicAnimEntity.x_center, topicAnimEntity.y_center)
                            val animation: Animation = ThemeBookAnim.getTranslateAnimationBackAnim(startPoint, endPoint, object :
                                ThemeBookAnim.CloseAnimListener {
                                override fun callback(isEnd: Boolean) {
                                    removeAllView(view)
                                }
                            }, AnimConfig.SPREAD_VIEW_SPEED)
                            setLineBackAnim(topicAnimEntity)
                            view.startAnimation(animation)
                        }
                    } else {

                        //中心按钮
                        lastStartPoint = Point(startParentTopicAnimEntity.copy_x_center, startParentTopicAnimEntity.copy_y_center)
                        centerView = view
                    }
                }
            }
        }
        Handler(Looper.getMainLooper()).postDelayed(
            { centerTakeBackAnim(centerView!!, lastStartPoint, lastEndPoint, startParentTopicAnimEntity) },
            AnimConfig.SPREAD_VIEW_SPEED
        )
    }


    /**
     * 收回画线动画已经展开动画唯一的区别就是
     * 结束位置对应的时间差不同
     */
    private fun setLineBackAnim(bean: TopicAnimEntity, isCopyCenter: Boolean = false) {
        val valueAnimator = AnimatorUtil()
        //第一圈以及中心是没有parentId的，默认值为parent ,而复制出来的item 默认也是parent
        var parentId = bean.parentId
        if (isCopyCenter) {
            parentId = bean.categoryCode
        }
        val duration =
            if (isCopyCenter) {
                AnimConfig.COPY_ITEM_SPEED
            } else {
                AnimConfig.SPREAD_VIEW_SPEED
            }
        valueAnimator.startSpreadLineViewValueAnimator(object : AnimatorUtil.AnimCallback {
            override fun animValue(value: Float, parentId: String) {
                mLineImageView.setAnimValue(value, parentId)
                if (value == 0f) {
                    mLineImageView.closeSingleItemView(parentId)
                }
            }
        }, parentId, duration, 1f, 0f)
    }


    /**
     * 3：子中心回到主中心
     * 动画完成
     */
    private fun centerTakeBackAnim(view: View, start: Point, endPoint: Point, bean: TopicAnimEntity) {
        view.setLayerType(View.LAYER_TYPE_HARDWARE, null)
        val animation: Animation = ThemeBookAnim.getCopyTranslateAnimationCloseAnim(start, endPoint, bean, object :
            ThemeBookAnim.CloseAnimListener {
            override fun callback(isEnd: Boolean) {
                view.setLayerType(View.LAYER_TYPE_NONE, null)
                removeAllView(view)
                trojan.debug("动画完成")
                mCloseAnimListener.isDone()
            }
        }, AnimConfig.COPY_ITEM_SPEED)
        mViewStateChange.scrollPosition(endPoint.x, endPoint.y, start.x, start.y)
        setLineBackAnim(bean, true)
        view.startAnimation(animation)
    }

    interface CloseAnimListener {
        fun isDone()
    }

    fun removeAllView(view: View) {
        Handler(Looper.getMainLooper()).post {
            mLayoutPoints.removeView(view)
        }
    }


}
