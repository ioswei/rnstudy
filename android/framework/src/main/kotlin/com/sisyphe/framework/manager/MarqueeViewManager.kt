package com.sisyphe.framework.manager


/**
 * 在使用MarqueeView的时候，产品添加新的需求1.16.2
 * 1、提示文案：搜书名/搜作者/搜分类
 * 2、出现位置：首页搜索框、商城页搜索框
 * 3、出现时机：底纹框词第一个推荐词条前增加默认推荐语
 * 4、出现次数：启动 App 后只出现 1 次，不参与底纹框词的重复循环
 * 5、出现时点击：在出现默认提示语时，点击搜索框，进入搜索页后的引导语也显示
 *
 * 重启后生效
 */
class MarqueeViewManager {
    companion object {
        fun getInstance() = InstanceHelper.sSingle
    }

    /**
     * 首页和商城页面
     */
    private val mShadingList = mutableListOf<String>()

    /**
     * 少儿页面
     */
    private val mShadingChildrenList = mutableListOf<String>()

    private val mAllAlertList = mutableListOf<String>()

    init {
        mAllAlertList.add("搜书名/搜作者/搜分类")
        mAllAlertList.add("搜少儿图书")
        mAllAlertList.add("搜文创好物")
        mShadingList.add(mAllAlertList[0])
        mShadingChildrenList.add(mAllAlertList[1])
    }


    fun getDefaultAlertList(): MutableList<String> {
        return mShadingList
    }


    fun getDefaultChildrenAlertList(): MutableList<String> {
        return mShadingChildrenList
    }

    fun getAllAlertList(): MutableList<String> {
        return mAllAlertList
    }

    object InstanceHelper {
        val sSingle = MarqueeViewManager()
    }


}