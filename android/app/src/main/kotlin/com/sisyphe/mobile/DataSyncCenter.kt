package com.sisyphe.mobile

import android.content.Context
import androidx.lifecycle.LifecycleOwner
import com.gaea.viewModel.CategoryViewModel
import com.sisyphe.framework.workmanager.storage.ListCategoryConstant
import com.sisyphe.framework.workmanager.storage.ListCategoryDao
import com.sisyphe.framework.workmanager.storage.MarketCategoryBean
import com.sisyphe.framework.workmanager.storage.MarketCategoryConstant
import com.sisyphe.framework.workmanager.storage.MarketCategoryDao
import com.sisyphe.gaea.pojo.response.MarketCategoryListResponse
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.launch

object DataSyncCenter : CoroutineScope by MainScope() {

    private lateinit var dao: MarketCategoryDao

    private lateinit var listCategoryDao: ListCategoryDao

    fun init(context: Context): DataSyncCenter {
        if (!this::dao.isInitialized) {
            dao = MarketCategoryConstant.dao(context.applicationContext)
        }
        if (!this::listCategoryDao.isInitialized) {
            listCategoryDao = ListCategoryConstant.dao(context.applicationContext)
        }
        return this
    }

    fun syncCategoryOfMarket(owner: LifecycleOwner, categoryViewModel: CategoryViewModel) {
        categoryViewModel.marketCategoryList().observe(owner) { response ->
            response.cacheResponse?.let {
                storeCategoryList(it.data)
            }
        }
    }

    fun syncCategoryOfList(owner: LifecycleOwner, categoryViewModel: CategoryViewModel) {
        categoryViewModel.listCategoryList().observe(owner) { response ->
            response.cacheResponse?.let {
                storeListCategoryList(it.data)
            }
        }
    }

    /**
     * 存储分类数据
     */
    private fun storeCategoryList(arrayList: ArrayList<MarketCategoryListResponse.MarketCategoryEntity>) {
        launch(Dispatchers.IO) {
            dao.deleteAll()
            dao.insert(arrayList.expandCategoryList())
        }
    }

    /**
     * 存储商城榜单列表分类数据
     */
    private fun storeListCategoryList(arrayList: ArrayList<MarketCategoryListResponse.MarketCategoryEntity>) {
        launch(Dispatchers.IO) {
            listCategoryDao.deleteAll()
            listCategoryDao.insert(arrayList.expandCategoryList())
        }
    }

    /**
     * 展开所有分类树
     */
    private fun ArrayList<MarketCategoryListResponse.MarketCategoryEntity>.expandCategoryList(): ArrayList<MarketCategoryBean> {
        val marketCategoryBeanList = arrayListOf<MarketCategoryBean>()
        forEach {
            marketCategoryBeanList.appendCategoryList(it)
        }
        return marketCategoryBeanList
    }

    /**
     * 追加数据
     */
    private fun ArrayList<MarketCategoryBean>.appendCategoryList(marketCategoryEntity: MarketCategoryListResponse.MarketCategoryEntity, parentCode: String = "-1") {
        add(
            MarketCategoryBean(
                categoryCode = marketCategoryEntity.categoryCode,
                categoryName = marketCategoryEntity.categoryName,
                categoryFullName = marketCategoryEntity.categoryFullName,
                categoryDescription = marketCategoryEntity.categoryDescription,
                parentCode = parentCode,
                level = marketCategoryEntity.level,
                hasCulture = marketCategoryEntity.hasCulture,
                iconUrl = marketCategoryEntity.iconUrl
            )
        )

        val child = marketCategoryEntity.childList
        child.forEach { childBean ->
            appendCategoryList(childBean, marketCategoryEntity.categoryCode)
        }
    }

}