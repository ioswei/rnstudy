package com.sisyphe.market.view.themebook.utils

import com.sisyphe.gaea.pojo.topic.TopicAnimEntity


/**
 * 数据管理
 */
class DataUtil {

    companion object {
        fun getInstance() = InstanceHelper.sSingle
    }

    /**
     * hashMap集合，方便数据查找
     */
    var allData = hashMapOf<String, TopicAnimEntity>()

    /**
     * 有结构的TopicAnimEntity集合
     */
    var mSourceList: List<TopicAnimEntity> = ArrayList()

    /**
     * 没有结构的TopicAnimEntity集合
     */
    var mTopicAnimEntityList = mutableListOf<TopicAnimEntity>()

    /**
     * 随便看看数据记录 暂时没用
     */
    var mSimulateList = mutableListOf<Int>()


    /**
     * 得到复制出来对象数据的父类数据
     */
    fun getCopyBeanParentBean(id: String): TopicAnimEntity {
        var convertId: String = id
        if (id.contains("_copy")) {
            val end = id.indexOf("_copy")
            convertId = id.substring(0, end)
        }
        return allData[convertId]!!
    }


    /**
     * 状态值修改
     * 修改父类的状态值
     * 父类和子类都去掉状态
     */
    fun modifyStateValue(categoryCode: String) {
        val convertId: String
        if (categoryCode.contains("_copy")) {
            val end = categoryCode.indexOf("_copy")
            convertId = categoryCode.substring(0, end)
            val topicAnimEntity = allData[convertId]
            topicAnimEntity?.isOpen = false
        }
        val topicAnimEntity = allData[categoryCode]
        topicAnimEntity?.isOpen = false
    }


    /**
     * 增加数据到全部数据里面
     */
    fun addDataToAllData(bean: TopicAnimEntity) {
        allData[bean.categoryCode] = bean
    }


    /**
     * 数据重新封装
     * hashMap
     */
    fun setOpenState(sourceList: List<TopicAnimEntity>) {
        this.mSourceList = sourceList
        assemblyData(sourceList)
    }


    /**
     * 便利数据组装
     */
    private fun assemblyData(sourceList: List<TopicAnimEntity>) {
        sourceList.forEach {
            val code = it.categoryCode
            allData[code] = it
            mTopicAnimEntityList.add(it)
            if (it.children.size > 0) {
                assemblyData(it.children)
            }
        }
    }


    object InstanceHelper {
        val sSingle = DataUtil()
    }
}