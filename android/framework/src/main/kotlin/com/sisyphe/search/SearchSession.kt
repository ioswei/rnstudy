package com.sisyphe.search

import android.os.Parcelable
import com.google.gson.Gson
import com.sisyphe.framework.trackLambda
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import java.util.UUID


/**
 * 需求描述
 * 发起搜索时生成的唯一id
 * 主要用于搜索埋点
 */
object SearchSession {
    /**
     * SearchNewActivity 对应生成的SessionId
     */
    private var mSearchNewActivitySessionId = ""


    /**
     * SearchChildrenActivity 对应生成的id
     */
    private var mSearchChildrenId = ""


    /**
     * SearchNewActivity 或者 SearchChildrenActivity
     */
    enum class SearchClassType {
        NORM,
        CHILDREN_CULTURAL
    }


    /**
     * 生成SessionId
     */
    fun getSessionId(searchClassType: SearchClassType): String {
        return if (searchClassType == SearchClassType.NORM) {
            mSearchNewActivitySessionId
        } else {
            mSearchChildrenId
        }
    }


    /**
     * 创建对应的SessionId
     * 创建的规则如下:
     * 搜索的内容是否改变
     * 且
     * 是否触发了searchByKey接口
     */
    fun createSessionId(searchClassType: SearchClassType) {
        val searchSession = UUID.randomUUID().toString()
        if (searchClassType == SearchClassType.NORM) {
            mSearchNewActivitySessionId = searchSession
        } else if (searchClassType == SearchClassType.CHILDREN_CULTURAL) {
            mSearchChildrenId = searchSession
        }
    }


    /**
     * 统计数据返回
     * searchWord :搜索key
     * currentTab :当前tab
     * searchSessionId
     * searchRoutine:ab test方案
     * searchRecallQty:统计本次搜索召回的结果数，按照商品、文章、用户分别统计
     * 示例："goods:xxx,article:yyy,user:zzz"
     */
    private fun statisticsResult(searchWord: String, currentTab: String = "", searchSessionId: String, searchRoutine: String, searchRecallQty: String) {
        trackLambda("SearchResultPageSearchResultRecall") {
            buildJsonObject {
                put("SearchWord", searchWord)
                put("CurrentTab", currentTab)
                put("SearchSession", searchSessionId)
                put("SearchRoutine", searchRoutine)
                put("SearchRecallQty", searchRecallQty)
            }
        }
    }


    fun statisticsNormResult(userCount: String?, goodCount: String?, articleCount: String?, searchWord: String, currentTab: String = "", searchRoutine: String) {
        val searchResult = SearchResult(goodCount ?: "", articleCount ?: "", userCount ?: "")
        statisticsResult(searchWord, currentTab, mSearchNewActivitySessionId, searchRoutine, Gson().toJson(searchResult))
    }

    fun statisticsChildrenCulturalResult(userCount: String?, goodCount: String?, articleCount: String?, searchWord: String, searchRoutine: String) {
        val searchResult = SearchResult(goodCount ?: "", articleCount ?: "", userCount ?: "")
        statisticsResult(searchWord, "", mSearchChildrenId, searchRoutine, Gson().toJson(searchResult))
    }


    @Serializable
    @Parcelize
    data class SearchResult(
        /**
         * 商品数据返回数量
         */
        var goods: String? = null,
        /**
         *文章数据内容返回数量
         */
        var article: String? = null,
        /**
         * 用户数量返返回数量
         */
        var user: String? = null,
    ) : Parcelable

}