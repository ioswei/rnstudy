package com.sisyphe.market.view.themebook.utils

import android.content.Context

import com.sisyphe.gaea.pojo.topic.TopicAnimEntity
import com.sisyphe.toolkit.roundPx
import com.troy.Trojan

class ViewOverlappingUtil {

    private val trojan by lazy { Trojan.getFactory(this::class.java) }

    /**
     * 记录某一组最大空间大小
     */
    val mGroupRectList: ArrayList<TopicAnimEntity.RectPoint> = ArrayList()
    private lateinit var mCallback: NextViewCenterCallback

    /***
     * 单个重叠判断
     */
    fun checkIsOverlapping(rectPoint: TopicAnimEntity.RectPoint, overlappingDataList: ArrayList<TopicAnimEntity.RectPoint>): Boolean {
        for (i in overlappingDataList.indices) {
            val currentRect: TopicAnimEntity.RectPoint = overlappingDataList[i]
            if (rectPoint.left_x > currentRect.right_x || rectPoint.left_top_y > currentRect.right_bottom_y || rectPoint.right_bottom_y < currentRect.left_top_y || rectPoint.right_x < currentRect.left_x) {
                trojan.debug("i=" + i + "没有重叠")
            } else {
                return true
            }
        }
        return false
    }

    /**
     * 通过单个view
     * 计算得到某个组空间大小
     */
    fun plantGroupRectSize(list: ArrayList<TopicAnimEntity.RectPoint>, id: String) {
        var mTopY = 0
        var mEndX = 0
        var mStartX = 0
        var mBottomY = 0
        for (i in list.indices) {
            val currentRect: TopicAnimEntity.RectPoint = list[i]
            if (mStartX == 0) {
                mStartX = currentRect.left_x
            }
            val startX = currentRect.left_x
            if (startX < mStartX) {
                mStartX = startX
            }

            if (mTopY == 0) {
                mTopY = currentRect.left_top_y
            }
            val topY = currentRect.left_top_y
            if (topY < mTopY) {
                mTopY = topY
            }

            val endX = currentRect.right_x
            if (endX > mEndX) {
                mEndX = endX
            }

            val bottomY = currentRect.right_bottom_y
            if (bottomY > mBottomY) {
                mBottomY = bottomY
            }
        }
        trojan.debug("plantGroupRectSize mStartX=$mStartX mTopY=$mTopY mEndX=$mEndX mBottomY=$mBottomY")
        mGroupRectList.add(TopicAnimEntity.RectPoint(mStartX, mTopY, mEndX, mBottomY, id))
    }

    /**
     * 整组位置计算
     * 默认位置为当前水平线延长
     * 角度有360/40=9个 0,40,80,120....360
     * 优先延长当前的直线
     * 其次判断9个不同的角度，如果9个方向都不行，
     * 则增加长度，在考虑角度，依次循环
     */
    private fun getNextViewCenterPosition(bean: TopicAnimEntity, context: Context, diameter: Int, angle: Int) {

        trojan.debug("getNextViewCenterPosition angle=$angle  diameter=$diameter")
        //点击按钮位置
        val centerX: Int = bean.x_center
        val centerY: Int = bean.y_center

        //点击按钮上一层位置
        val afterXCenter: Int = bean.last_x_center
        val afterYCenter: Int = bean.last_y_center

        //预测按钮位置
        val nextItemX: Int
        val nextItemY: Int

        //这里的意思是优先通过切换角度解决页面重复问题，当完整切换了360后，则通过修改直径来再次进行位置判断
        //直径每次添加50dp,如果直径修改后还是不满足当前的位置重叠计算，则再次切换角度，直到满足效果为止
        val positionUtil = PositionUtil()
        if (angle != 0) {
            //绘制得出X ,Y 的位置

            val itemPosition: PositionUtil.ItemPosition =
                positionUtil.getPositionSize(afterXCenter, afterYCenter, diameter, angle)
            nextItemX = itemPosition.x
            nextItemY = itemPosition.y
        } else {

            //开始计算下一个点的坐标
            nextItemX = if (centerX > afterXCenter) {
                centerX + diameter
            } else if (centerX < afterXCenter) {
                centerX - diameter
            } else {
                centerX + getRandoms()
            }
            nextItemY = if (centerY > afterYCenter) {
                centerY + diameter
            } else if (centerY < afterYCenter) {
                centerY - diameter
            } else {
                centerY + getRandoms()
            }
        }

        val leoPoint = predictSizeData(bean.children.size, nextItemX, nextItemY)
        var addDiameter = diameter
        if (checkIsOverlapping(leoPoint, mGroupRectList)) {
            trojan.debug("和原有位置重叠")
            val addAngle =
                if (angle >= 360) {
                    trojan.debug("angle=360,即将赋值为0")
                    0
                } else {
                    angle + 40
                }
            if (addAngle == 0) {
                addDiameter = diameter + 50.roundPx()
            }
            getNextViewCenterPosition(bean, context, addDiameter, addAngle)
        } else {
            mCallback.nextItemPositionCallback(nextItemX, nextItemY)
        }
    }

    /**
     * 提前预测自身需要的小大
     */
    private fun predictSizeData(size: Int, nextItemX: Int, nextItemY: Int): TopicAnimEntity.RectPoint {
        //圈数量
        val count = size / 8 + 1
        trojan.debug("getNextViewCenterPosition 预计需要圈的数量=$count")
        val viewSize = HeadViewSize.getInstance().getBigViewSize()
        //需要的位置=圈数*2 +(viewSize*3) {(viewSize*3) 表示内边距大小}
        val needSize = viewSize * count + (viewSize * 3)
        trojan.debug("getNextViewCenterPosition 预计单圈需要的大小=$needSize")
        val nextItemRightX = nextItemX + needSize
        val nextItemBottomY = nextItemY + needSize
        val nextItemStartX = nextItemX - needSize / 2
        val nextItemStartY = nextItemY - needSize / 2
        trojan.debug("nextItemStartX $nextItemStartX nextItemStartY $nextItemStartY nextItemRightX $nextItemRightX  nextItemBottomY $nextItemBottomY")
        return TopicAnimEntity.RectPoint(nextItemStartX, nextItemStartY, nextItemRightX, nextItemBottomY)
    }

    fun setNextViewCenterCallback(callback: NextViewCenterCallback, bean: TopicAnimEntity, context: Context, diameter: Int, angle: Int) {
        mCallback = callback
        getNextViewCenterPosition(bean, context, diameter, angle)
    }

    /**
     * 获取-30-30的随机数，让view 从充满趣味性
     */
    private fun getRandoms(): Int {
        return (-100..100).random()
    }

    interface NextViewCenterCallback {
        fun nextItemPositionCallback(x: Int, y: Int)
    }

    companion object {
        fun getInstance() = InstanceHelper.sSingle
    }

    object InstanceHelper {
        val sSingle = ViewOverlappingUtil()
    }
}