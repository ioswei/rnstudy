package com.sisyphe.market.view.themebook.utils

import android.content.Context
import android.os.Handler
import android.os.Looper

import android.view.View
import android.widget.FrameLayout
import android.widget.Toast
import androidx.core.view.get
import com.sisyphe.gaea.pojo.topic.TopicAnimEntity
import com.sisyphe.market.view.themebook.anim.AnimConfig
import com.troy.Trojan

/**
 * 整体需求如下
 * 如果有已经展开的大主题
 * 随机的主题为已展开的大主题之外的大主题，
 * 如果大主题都是展开状态，
 * 则随机选取一个没有展开末级末级主题的中间主题展开。
 */
class RandomClickUtil(private var mLayoutPoints: FrameLayout) {

    private val trojan by lazy { Trojan.getFactory(this::class.java) }

    /**
     * 随机数记录
     */
    private var mRandomFirstCount = 0
    private var mRandomSecondCount = 0

    private lateinit var mContext: Context
    private var mRandomUnFirstCount = 0
    private lateinit var randomCallback: RandomListener

    fun start(context: Context, randomCallback: RandomListener) {
        mContext = context
        this.randomCallback = randomCallback
        mRandomFirstCount = 0
        val randomCount = (0..5).random()
        randomFirstData(randomCount)
    }

    /**
     * 随机第一层
     * 第一层固定数量6个
     */
    private fun randomFirstData(randomCount: Int) {
        if (DataUtil.getInstance().mSourceList.isEmpty()) {
            randomCallback.randomDone()
            return
        }

        val topicAnimEntity = DataUtil.getInstance().mSourceList[randomCount]

        //不满足条件，则随机数+1
        if (topicAnimEntity.isOpen && mRandomFirstCount < 5) {
            mRandomFirstCount++
            var nextRandomCount = randomCount + 1
            if (nextRandomCount > 5) {
                nextRandomCount = 0
            }
            randomFirstData(nextRandomCount)
        } else {
            if (mRandomFirstCount >= 5) {
                //全部打开过了，直接计算下一个位置
                displayPositionCalculation(mRandomFirstCount)
            } else {
                //第一层通过
                val view = getHeadAnimView(topicAnimEntity.categoryCode)
                viewPerformClick(topicAnimEntity, randomCount, view!!)
            }
        }
    }


    /**
     * 计算第二层未点击的item
     */
    private fun displayPositionCalculation(randomCount: Int) {
        val id = getTargetClickView(randomCount)

        if (id.isNotEmpty()) {
            val view = getHeadAnimView(id)
            val topicAnimEntity = DataUtil.getInstance().allData[id]
            if (view != null) {
                viewPerformClick(topicAnimEntity, randomCount, view)
            } else {
                randomCallback.randomDone()
            }
        } else {
            mRandomSecondCount++
            if (mRandomSecondCount >= 5) {
                //第二层也全部展示完成 ，不在进行循环
                randomCallback.randomDone()
                Toast.makeText(mContext, "你已展开所有主题", Toast.LENGTH_SHORT).show()
            } else {
                //全部都展开了
                var nextRandomCount = randomCount + 1
                if (nextRandomCount > 5) {
                    nextRandomCount = 0
                }
                displayPositionCalculation(nextRandomCount)
            }
        }
    }


    /**
     * 得到第二层未展开的view
     * 理论上不用算第三层了，数据太多了
     * randomCount 随机的第一层大类
     * 返回为”“ 表示这一层全部结束了
     */
    private fun getTargetClickView(randomCount: Int): String {
        val topicAnimEntity = DataUtil.getInstance().mSourceList[randomCount]
        var id = ""
        run outside@{
            topicAnimEntity.children.forEach {
                if (!it.isOpen) {
                    // 有未展开的view
                    id = it.categoryCode
                    return@outside
                }
            }
        }
        return id
    }


    /***
     * 模拟点击
     */
    private fun viewPerformClick(topicAnimEntity: TopicAnimEntity?, chooseCount: Int, view: View) {
        if (topicAnimEntity?.children != null && topicAnimEntity.children.size > 0) {
            DataUtil.getInstance().mSimulateList.add(chooseCount)
            //模拟点击
            view.performClick()
            clickChildrenView(topicAnimEntity)
        } else {
            randomCallback.randomDone()
            trojan.debug("已经最外层")
        }
    }


    /**
     * 2000 总动画时长
     * 这里是为了配合动画，动画一般设置时长为2s 动画完成后
     * 在触发模拟点击
     */
    private fun clickChildrenView(topicAnimEntity: TopicAnimEntity) {
        val duration = AnimConfig.COPY_ITEM_SPEED + AnimConfig.SPREAD_VIEW_SPEED + 500
        Handler(Looper.getMainLooper()).postDelayed({
            val count = topicAnimEntity.children.size - 1
            val chooseCount = (0..count).random()
            mRandomUnFirstCount = 0
            randomNotFirstData(chooseCount, topicAnimEntity, count)
        }, duration)
    }

    /**
     * 非第一层的随机
     */
    private fun randomNotFirstData(randomCount: Int, topicAnimEntity: TopicAnimEntity, count: Int) {
        val childrenEntity = topicAnimEntity.children[randomCount]
        if (childrenEntity.isOpen && mRandomUnFirstCount < count) {
            var nextRandomCount = randomCount + 1
            if (nextRandomCount > count) {
                nextRandomCount = 0
            }
            mRandomUnFirstCount++
            randomNotFirstData(nextRandomCount, topicAnimEntity, count)
        } else {
            val view = getHeadAnimView(childrenEntity.categoryCode)
            if (view != null) {
                viewPerformClick(childrenEntity, randomCount, view)
            }
        }
    }


    /**
     * 通过categoryCode得到当前的view对象
     */
    private fun getHeadAnimView(id: String): View? {
        val count = mLayoutPoints.childCount
        for (i in 0 until count) {
            val view = mLayoutPoints[i]
            val tag = view.tag
            if (id == tag) {
                return view
            }
        }
        return null
    }


    interface RandomListener {
        fun randomDone()
    }

}