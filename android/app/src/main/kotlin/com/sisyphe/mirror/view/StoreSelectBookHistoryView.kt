package com.sisyphe.mirror.view

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.widget.addTextChangedListener
import androidx.fragment.app.FragmentManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.room.Room
import com.alibaba.android.arouter.launcher.ARouter
import com.gaea.viewModel.SearchViewModel
import com.pocket.doraemon.statusBarHeight
import com.sisyphe.framework.IMirrorDialogGlue
import com.sisyphe.framework.InputMethodTool
import com.sisyphe.framework.LoginJumpUtils
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.view.showNormalDialog
import com.sisyphe.gaea.entity.StoreInfoEntity
import com.sisyphe.gaea.pojo.request.AutomatedWordXRequest
import com.sisyphe.gaea.pojo.request.SearchPageRequest
import com.sisyphe.gaea.pojo.response.AssociationalResponse
import com.sisyphe.mirror.adapter.StoreSelectBookHotAdapter
import com.sisyphe.mirror.adapter.StoreSelectBookSearchAdapter
import com.sisyphe.mobile.databinding.LibMirrorViewStoreSelectBookHistoryBinding
import com.sisyphe.search.storage.SearchStoreBookHistoryDB
import com.sisyphe.search.storage.SearchStoreBookHistoryEntity
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.roundPx
import com.sisyphe.toolkit.toast
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

@AndroidEntryPoint
class StoreSelectBookHistoryView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs), CoroutineScope by MainScope() {

    private val binding = LibMirrorViewStoreSelectBookHistoryBinding.inflate(LayoutInflater.from(context), this, true)

    private var searchViewModel: SearchViewModel? = null

    @Inject
    lateinit var searchHistoryViewModel: com.sisyphe.search.viewModel.SearchViewModel

    private var storeInfoEntity: StoreInfoEntity? = null
    private var configBean: IMirrorDialogGlue.ConfigBean? = null
    private var blockBean: IMirrorDialogGlue.BlockBean? = null
    private var mFragmentManager: FragmentManager? = null

    private val searchHistoryDao by lazy {
        Room.databaseBuilder(
            context,
            SearchStoreBookHistoryDB::class.java,
            SearchStoreBookHistoryDB.databaseName
        )
            .fallbackToDestructiveMigration()
            .build()
            .dao()
    }

    private var mAdapter: StoreSelectBookHotAdapter? = null

    private var mSearchAdapter: StoreSelectBookSearchAdapter? = null

    private var searchStr: String = ""

    private var clickBlock: (() -> Unit)? = null

    init {
        initView()
    }

    fun bindData(
        storeInfoEntity: StoreInfoEntity?,
        configBean: IMirrorDialogGlue.ConfigBean?,
        blockBean: IMirrorDialogGlue.BlockBean?,
        searchViewModel: SearchViewModel,
        mFragmentManager: FragmentManager
    ) {
        this.storeInfoEntity = storeInfoEntity
        this.configBean = configBean
        this.blockBean = blockBean
        this.searchViewModel = searchViewModel
        this.mFragmentManager = mFragmentManager
        binding.libMirrorDialogStoreSelectBookResultSearch.setText("")
        initData()
    }

    fun setClickBlock(clickBlock: (() -> Unit)? = null) {
        this.clickBlock = clickBlock
    }

    fun setVisibilityGone() {
        visibility = View.GONE
        hideKeyboard()
    }

    private fun initView() {
        mAdapter = StoreSelectBookHotAdapter()
        mAdapter?.setClickBlock {
            searchStr = it.shadingKey
            searchData()
        }

        binding.libMirrorDialogStoreSelectBookResultRoot.apply {
            val mLayoutParams: LayoutParams = layoutParams as LayoutParams
            mLayoutParams.setMargins(0, statusBarHeight() + 103f.roundPx(), 0, 0)
            layoutParams = mLayoutParams
        }

        binding.libMirrorDialogStoreSelectBookResultSearch.apply {
            addTextChangedListener {
                searchStr = text.toString()
                if (searchStr.isNotEmpty()) {
                    binding.libMirrorDialogStoreSelectBookResultClear.visibility = View.VISIBLE
                    getSearchWords()
                } else {
                    binding.libMirrorDialogStoreSelectBookResultClear.visibility = View.GONE
                    getSearchHistory()
                }
            }
            setOnEditorActionListener { _, i, _ ->
                if (i == EditorInfo.IME_ACTION_SEARCH) {
                    if (searchStr.isEmpty()) {
                        context?.toast("请输入搜索内容")
                    } else {
                        searchData()
                    }
                }
                false
            }
        }
        binding.libMirrorDialogStoreSelectBookResultClear.setRepeatClickListener {
            binding.libMirrorDialogStoreSelectBookResultSearch.setText("")
        }
        binding.libMirrorDialogStoreSelectBookResultSearchButton.apply {
            setRepeatClickListener {
                if (searchStr.isEmpty()) {
                    context?.toast("请输入搜索内容")
                } else {
                    searchData()
                }
            }
        }

        mSearchAdapter = StoreSelectBookSearchAdapter()
        mSearchAdapter?.setClickBlock { clickType, any ->
            when (clickType) {
                StoreSelectBookSearchAdapter.ClickType.CLICK_HISTORY -> {
                    searchStr = (any as SearchStoreBookHistoryEntity).keyword
                    searchData()
                }

                StoreSelectBookSearchAdapter.ClickType.CLICK_WORDS -> {
                    searchStr = (any as AssociationalResponse.AssociationalDTO).associationalWord
                    searchData()
                }
            }
        }
        binding.libMirrorDialogStoreSelectBookResultContent.apply {
            layoutManager = LinearLayoutManager(context, RecyclerView.VERTICAL, false)
            adapter = mSearchAdapter
        }

        binding.libMirrorDialogStoreSelectBookResultDel.setRepeatClickListener {
            clearHistory()
        }

        binding.libMirrorDialogStoreSelectBookResultRoot.setRepeatClickListener { }
        binding.libMirrorDialogStoreSelectBookRootView.setRepeatClickListener {
            clickBlock?.invoke()
            hideKeyboard()
            onDismiss()
        }
    }

    private fun initData() {
        getSearchHistory()
        showKeyboard()
    }

    private fun getSearchHistory() {
        searchViewModel?.getSearchPage(SearchPageRequest(searchPageDetailChannel = "3"))?.observeForever {
            it.response?.data?.let { data ->
                // 历史记录
                if (context?.let { it1 -> LoginJumpUtils.isLoginJump(context = it1, isJump = false) } == true) {
                    // 已登录
                    val historyList = mutableListOf<SearchStoreBookHistoryEntity>()
                    data.searchHistory?.forEach { searchHistoryEntity ->
                        historyList.add(SearchStoreBookHistoryEntity(keyword = searchHistoryEntity))
                    }
                    mSearchAdapter?.setHistoryData(historyList)
                    if (historyList.isNotEmpty()) {
                        binding.libMirrorDialogStoreSelectBookResultHistoryTitle.visibility = View.VISIBLE
                        binding.libMirrorDialogStoreSelectBookResultDel.visibility = View.VISIBLE
                    } else {
                        binding.libMirrorDialogStoreSelectBookResultHistoryTitle.visibility = View.GONE
                        binding.libMirrorDialogStoreSelectBookResultDel.visibility = View.GONE
                    }
                } else {
                    // 未登录,获取本地搜索历史
                    getLocalHistory()
                }
            }
        }
    }

    /**
     * 获取搜索历史
     */
    private fun getLocalHistory() {
        val observable = searchHistoryDao.let { searchHistoryViewModel.getStoreBookSearchHistory(it) }
        observable.observeForever {
            if (it.isNotEmpty()) {
                setEmptyHistory(it)
            } else {
                setEmptyHistory()
            }
        }
    }

    private var isLock = false

    @Synchronized
    private fun saveHistory(keyword: String) {
        synchronized(this) {
            if (!isLock) {
                isLock = true
                launch(Dispatchers.IO) {
                    searchHistoryDao.insertIfNoExist(SearchStoreBookHistoryEntity(keyword = keyword))
                    withContext(Dispatchers.Main) {
                        isLock = false
                    }
                }
            }
        }
    }

    private fun clearHistory() {
        mFragmentManager?.let {
            showNormalDialog(
                contentStr = "确定删除全部历史记录?", confirmStr = "确定", cancelStr = "取消",
                mFragmentManager = it
            ) { isOk ->
                if (isOk) {
                    if (context?.let { it1 -> LoginJumpUtils.isLoginJump(context = it1, isJump = false) } == true) {
                        // 已登录,删除云端数据
                        searchViewModel?.deleteSearch(SearchPageRequest(searchPageDetailChannel = "3"))?.observeForever {
                            setEmptyHistory()
                        }
                    } else {
                        // 未登录,删除本地数据
                        searchHistoryDao.let { dao ->
                            searchHistoryViewModel.clearStoreBookSearchHistory(dao).observeForever {
                                setEmptyHistory()
                            }
                        }
                    }
                }
            }
        }

    }

    /**
     * 设置历史记录为空样式
     */
    private fun setEmptyHistory(historyList: MutableList<SearchStoreBookHistoryEntity>? = null) {
        if (historyList.isNullOrEmpty()) {
            mSearchAdapter?.setHistoryData()
            binding.libMirrorDialogStoreSelectBookResultHistoryTitle.visibility = View.GONE
            binding.libMirrorDialogStoreSelectBookResultDel.visibility = View.GONE
        } else {
            mSearchAdapter?.setHistoryData(historyList)
            binding.libMirrorDialogStoreSelectBookResultHistoryTitle.visibility = View.VISIBLE
            binding.libMirrorDialogStoreSelectBookResultDel.visibility = View.VISIBLE
        }
    }

    private fun getSearchWords() {
        searchViewModel?.getSelectAssociationalWord(
            AutomatedWordXRequest(
                searchKey = searchStr,
                searchType = "2",
                searchPageDetailChannel = "4"
            )
        )?.observeForever {
            it.response?.let { response ->
                setEmptyHistory()
                mSearchAdapter?.setWordsData(response.data?.result, searchStr)
            }
        }
    }

    /**
     * 搜索
     */
    private fun searchData() {
        hideKeyboard()
        if (context?.let { LoginJumpUtils.isLoginJump(it, false) } != true) {
            saveHistory(searchStr)
        }
        ARouter.getInstance()
            .build(Router.ActivityScope.mirrorSearchGoods)
            .withString(CommonConstant.BundleKey.STORE_CURRENT_CODE, storeInfoEntity?.stationCode)
            .withParcelable(CommonConstant.BundleKey.STORE_INFO_ENTITY, storeInfoEntity)
            .withString(CommonConstant.BundleKey.COME_FROM_INFO, "StoreSelectBookDialog")
            .withBoolean(CommonConstant.BundleKey.SHOW_STORE_INFO, (configBean?.comeFromInfo ?: 0) == 3 || (configBean?.comeFromInfo ?: 0) == 2)
            .withString(CommonConstant.BundleKey.TITLE, searchStr)
            .withInt(CommonConstant.BundleKey.SOURCE_FROM, if (storeInfoEntity?.mirrorType == StoreInfoEntity.MirrorType.WINWILL) 1 else 0)
            .navigation()
        binding.libMirrorDialogStoreSelectBookRootView.performClick()
        onDismiss()
    }

    private fun showKeyboard() {
        binding.libMirrorDialogStoreSelectBookResultSearch.postDelayed({
            binding.libMirrorDialogStoreSelectBookResultSearch.apply {
                isFocusable = true
                isFocusableInTouchMode = true
                requestFocus()
                val imeManager = context.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
                imeManager.showSoftInput(this, InputMethodManager.SHOW_IMPLICIT)
            }
        }, 200)
    }

    private fun hideKeyboard() {
        binding.root.apply {
            isFocusable = true
            isFocusableInTouchMode = true
        }
        binding.libMirrorDialogStoreSelectBookResultSearch.apply {
            clearFocus()
            InputMethodTool.hideSoftInput(context, this)
        }
    }

    private fun onDismiss() {
        blockBean?.storeCallback?.invoke(IMirrorDialogGlue.BackBean(isDismiss = true))
    }

}