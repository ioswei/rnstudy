package com.sisyphe.indoormap.view

import android.content.Context
import android.text.TextUtils
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.fragment.app.FragmentManager
import androidx.room.Room
import com.gaea.mixin.ViewModelAccessor
import com.gaea.mixin.ViewModelInjector
import com.sisyphe.framework.LoginJumpUtils
import com.sisyphe.framework.view.NewTagFlowLayout
import com.sisyphe.framework.view.adapter.NewTagAdapter
import com.sisyphe.framework.view.showNormalDialog
import com.sisyphe.gaea.pojo.request.SearchPageRequest
import com.sisyphe.mobile.databinding.LibIndoorLayoutIndoorSearchHistoryBinding
import com.sisyphe.indoormap.event.IndoorSearchHistoryUpdateEvent
import com.sisyphe.search.storage.SearchStoreBookHistoryDB
import com.sisyphe.toolkit.limit
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.greenrobot.eventbus.EventBus
import org.greenrobot.eventbus.Subscribe
import org.greenrobot.eventbus.ThreadMode

/**
 * 门店找书搜索-搜索历史
 */
class IndoorSearchHistoryView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs), CoroutineScope by MainScope(), ViewModelAccessor by ViewModelInjector(context) {

    private val binding = LibIndoorLayoutIndoorSearchHistoryBinding.inflate(LayoutInflater.from(context), this, true)

    private var isDown = false

    private var onItemClickListener: (String) -> Unit = {}

    private val historyLinkedSet = arrayListOf<String>()

    private val searchHistoryDao by lazy {
        Room.databaseBuilder(
            context.applicationContext,
            SearchStoreBookHistoryDB::class.java,
            SearchStoreBookHistoryDB.databaseName
        ).fallbackToDestructiveMigration()
            .build()
            .dao()
    }

    private val historyAdapter by lazy {
        NewTagAdapter(
            context = context,
            arrayListOf(),
            layout = binding.libIndoorLayoutIndoorSearchHistoryView
        )
    }

    fun setOnItemClickListener(onItemClickListener: (String) -> Unit) {
        this.onItemClickListener = onItemClickListener
    }

    init {
        initHistoryList()
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        requestHistoryList()
        EventBus.getDefault().register(this)
    }

    override fun onDetachedFromWindow() {
        EventBus.getDefault().unregister(this)
        super.onDetachedFromWindow()
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    fun onEvent(event: Any) {
        if (event is IndoorSearchHistoryUpdateEvent) {
            requestHistoryList()
//            requestHistoryListFromLocal {
//                insertDataToAdapter()
//            }
        }
    }

    private fun requestHistoryList() {
        requestHistoryListFromLocal {
            if (LoginJumpUtils.isLoginJump(context, false)) {
                requestHistoryListFromRemote()
            } else {
                insertDataToAdapter()
            }
        }
    }

    private fun requestHistoryListFromLocal(block: () -> Unit) {
        launch(Dispatchers.IO) {
            val historyList = searchHistoryDao.queryAll()
            historyLinkedSet.clear()
            historyList.forEach {
                historyLinkedSet.add(it.keyword)
            }
            withContext(Dispatchers.Main) {
                block()
            }
        }
    }

    private fun requestHistoryListFromRemote() {
        searchViewModel.getSearchPage(SearchPageRequest(searchPageDetailChannel = "3")).observe(activity) { response ->
            response?.response?.let {
                val historyList = it.data.searchHistory ?: arrayListOf()
                historyLinkedSet.addAll(historyList)
                insertDataToAdapter()
            }
        }
    }

    private fun insertDataToAdapter() {
        visibility = if (historyLinkedSet.isNotEmpty()) {
            historyAdapter.arrayList.apply {
                clear()
                addAll(historyLinkedSet.filter { it.isNotEmpty() }
                    .distinct()
                    .limit(20u))
            }
            historyAdapter.notifyDataChanged()

            View.VISIBLE
        } else {
            View.GONE
        }
    }

    fun resume() {
        requestHistoryList()
    }

    fun bindingView(fm: FragmentManager) {
        binding.libIndoorLayoutIndoorSearchHistoryDeleteButton.setOnClickListener {
            showNormalDialog(contentStr = "确定删除全部历史记录?", confirmStr = "确定", cancelStr = "取消", mFragmentManager = fm) {
                if (it) {
                    if (LoginJumpUtils.isLoginJump(context = context, isJump = false)) {
                        // 已登录,删除云端数据
                        searchViewModel.deleteSearch(SearchPageRequest(searchPageDetailChannel = "3")).observe(activity) {
                            visibility = View.GONE
                        }
                    }

                    // 未登录,删除本地数据
                    launch(Dispatchers.IO) {
                        searchHistoryDao.clear()
                        withContext(Dispatchers.Main) {
                            historyAdapter.arrayList.clear()
                            historyAdapter.notifyDataChanged()
                            visibility = View.GONE
                        }
                    }
                }
            }
        }
    }

    private fun initHistoryList() {
        with(binding.libIndoorLayoutIndoorSearchHistoryView) {
            setAdapter(historyAdapter)
            setOnTagClickListener(object : NewTagFlowLayout.OnTagClickListener {
                override fun onTagClick(view: View?, position: Int, parent: NewTagFlowLayout): Boolean {
                    if (position == historyAdapter.arrayList.size) {
                        isDown = !isDown
                        //设置值
                        setDown(isDown)
                    } else {
                        val keyWord = historyAdapter.arrayList[position]
                        if (!TextUtils.isEmpty(keyWord)) {
                            onItemClickListener(keyWord)
                        }
                    }
                    historyAdapter.notifyDataChanged()
                    return true
                }
            })
        }
    }
}