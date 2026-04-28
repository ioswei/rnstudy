package com.sisyphe.framework.workmanager.storage

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

/**
 * 榜单列表-商品分类
 */
@Dao
interface ListCategoryDao {

    @Insert(onConflict = OnConflictStrategy.ABORT)
    fun insert(marketCategoryBeanList: MutableList<MarketCategoryBean>)

    /**
     * 查询所有分类
     */
    @Query("SELECT * FROM MarketCategory ORDER BY createTime")
    fun queryAll(): MutableList<MarketCategoryBean>

    /**
     * 条件查询分类
     */
    @Query("SELECT * FROM MarketCategory WHERE level = :level ORDER BY createTime")
    fun queryWithLevel(level: String): MutableList<MarketCategoryBean>

    /**
     * 条件查询分类
     */
    @Query("SELECT * FROM MarketCategory WHERE parentCode = :parent ORDER BY createTime")
    fun queryWithParent(parent: String): MutableList<MarketCategoryBean>

    /**
     * 条件查询分类
     */
    @Query("SELECT * FROM MarketCategory WHERE level = :level AND parentCode = :parentCode ORDER BY createTime")
    fun queryWithCondition(level: String, parentCode: String): MutableList<MarketCategoryBean>

    /**
     * 条件查询分类
     */
    @Query("SELECT * FROM MarketCategory WHERE categoryCode = :categoryCode ORDER BY createTime")
    fun queryParentWithCode(categoryCode: String): MutableList<MarketCategoryBean>

    @Query("DELETE FROM MarketCategory WHERE id > 0")
    fun deleteAll()
}