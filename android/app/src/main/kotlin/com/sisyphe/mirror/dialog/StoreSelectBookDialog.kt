package com.sisyphe.mirror.dialog

import android.content.Context
import android.content.DialogInterface
import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import androidx.core.widget.addTextChangedListener
import androidx.fragment.app.FragmentManager
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.room.Room
import com.alibaba.android.arouter.launcher.ARouter
import com.gaea.viewModel.SearchViewModel
import com.pocket.doraemon.SystemBarIconAppearance
import com.pocket.doraemon.systemBarAppearance
import com.sisyphe.framework.IMirrorDialogGlue
import com.sisyphe.framework.InputMethodTool
import com.sisyphe.framework.LoginJumpUtils
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.view.showNormalDialog
import com.sisyphe.framework.widget.BaseDialogFragment
import com.sisyphe.gaea.entity.StoreInfoEntity
import com.sisyphe.gaea.pojo.request.AutomatedWordXRequest
import com.sisyphe.gaea.pojo.request.SearchPageRequest
import com.sisyphe.gaea.pojo.response.AssociationalResponse
import com.sisyphe.mirror.adapter.StoreSelectBookHotAdapter
import com.sisyphe.mirror.adapter.StoreSelectBookSearchAdapter
import com.sisyphe.mobile.databinding.LibMirrorDialogStoreSelectBookBinding
import com.sisyphe.search.storage.SearchStoreBookHistoryDB
import com.sisyphe.search.storage.SearchStoreBookHistoryEntity
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.toast
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject


/**
 * 门店找书
 */
@AndroidEntryPoint
class StoreSelectBookDialog(
    private val storeInfoEntity: StoreInfoEntity,
    private val configBean: IMirrorDialogGlue.ConfigBean?,
    private val blockBean: IMirrorDialogGlue.BlockBean?,
) : BaseDialogFragment() {

    private var binding: LibMirrorDialogStoreSelectBookBinding? = null

    private val searchViewModel: SearchViewModel by viewModels()

    @Inject
    lateinit var searchHistoryViewModel: com.sisyphe.search.viewModel.SearchViewModel

    private val searchHistoryDao by lazy {
        context?.let {
            Room.databaseBuilder(
                it,
                SearchStoreBookHistoryDB::class.java,
                SearchStoreBookHistoryDB.databaseName
            )
                .fallbackToDestructiveMigration()
                .build()
                .dao()
        }
    }

    private var mAdapter: StoreSelectBookHotAdapter? = null

    private var mSearchAdapter: StoreSelectBookSearchAdapter? = null

    // 0-搜索页 1-结果页
    private var nowPage = 0

    private var searchStr: String = ""

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        binding = LibMirrorDialogStoreSelectBookBinding.inflate(inflater, container, false)
        return binding?.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        activity?.systemBarAppearance {
            systemWindowFits(true)
            statusBarIconAppearance(SystemBarIconAppearance.BLACK)
            navigationBarColor(Color.WHITE)
        }

        initView()
        initData()
    }

    override fun onResume() {
        super.onResume()
        if (nowPage == 1) {
            binding?.libMirrorDialogStoreSelectBookResultSearch?.setText("")
        }
    }

    private fun initView() {
        mAdapter = StoreSelectBookHotAdapter()
        mAdapter?.setClickBlock {
            searchStr = it.shadingKey
            searchData()
        }

        binding?.libMirrorDialogStoreSelectBookResultSearch?.apply {
            addTextChangedListener {
                searchStr = text.toString()
                if (searchStr.isNotEmpty()) {
                    binding?.libMirrorDialogStoreSelectBookResultClear?.visibility = View.VISIBLE
                    getSearchWords()
                } else {
                    binding?.libMirrorDialogStoreSelectBookResultClear?.visibility = View.GONE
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
        binding?.libMirrorDialogStoreSelectBookResultClear?.setRepeatClickListener {
            binding?.libMirrorDialogStoreSelectBookResultSearch?.setText("")
        }
        binding?.libMirrorDialogStoreSelectBookResultSearchButton?.apply {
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
        binding?.libMirrorDialogStoreSelectBookResultContent?.apply {
            layoutManager = LinearLayoutManager(context, RecyclerView.VERTICAL, false)
            adapter = mSearchAdapter
        }

        binding?.libMirrorDialogStoreSelectBookResultDel?.setRepeatClickListener {
            clearHistory()
        }

        binding?.libMirrorDialogStoreSelectBookResultRoot?.setRepeatClickListener { }
        binding?.libMirrorDialogStoreSelectBookRootView?.setRepeatClickListener {
            dismiss()
        }
    }

    private fun initData() {
        getSearchHistory()
        showKeyboard()
    }

    private fun getSearchHistory() {
        searchViewModel.getSearchPage(SearchPageRequest(searchPageDetailChannel = "3")).observe(viewLifecycleOwner) {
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
                        binding?.libMirrorDialogStoreSelectBookResultHistoryTitle?.visibility = View.VISIBLE
                        binding?.libMirrorDialogStoreSelectBookResultDel?.visibility = View.VISIBLE
                    } else {
                        binding?.libMirrorDialogStoreSelectBookResultHistoryTitle?.visibility = View.GONE
                        binding?.libMirrorDialogStoreSelectBookResultDel?.visibility = View.GONE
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
        val observable = searchHistoryDao?.let { searchHistoryViewModel.getStoreBookSearchHistory(it) }
        observable?.observe(this) {
            if (it.isNotEmpty()) {
                setEmptyHistory(it)
            } else {
                setEmptyHistory()
            }
            observable.removeObservers(this)
        }
    }

    private var isLock = false

    @Synchronized
    private fun saveHistory(keyword: String) {
        synchronized(this) {
            if (!isLock) {
                isLock = true
                lifecycleScope.launch(Dispatchers.IO) {
                    searchHistoryDao?.insertIfNoExist(SearchStoreBookHistoryEntity(keyword = keyword))
                    withContext(Dispatchers.Main) {
                        isLock = false
                    }
                }
            }
        }
    }

    private fun clearHistory() {
        showNormalDialog(
            contentStr = "确定删除全部历史记录?", confirmStr = "确定", cancelStr = "取消",
            mFragmentManager = childFragmentManager
        ) {
            if (it) {
                if (context?.let { it1 -> LoginJumpUtils.isLoginJump(context = it1, isJump = false) } == true) {
                    // 已登录,删除云端数据
                    searchViewModel.deleteSearch(SearchPageRequest(searchPageDetailChannel = "3")).observe(viewLifecycleOwner) {
                        setEmptyHistory()
                    }
                } else {
                    // 未登录,删除本地数据
                    searchHistoryDao?.let { dao ->
                        searchHistoryViewModel.clearStoreBookSearchHistory(dao).observe(viewLifecycleOwner) {
                            setEmptyHistory()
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
            binding?.libMirrorDialogStoreSelectBookResultHistoryTitle?.visibility = View.GONE
            binding?.libMirrorDialogStoreSelectBookResultDel?.visibility = View.GONE
        } else {
            mSearchAdapter?.setHistoryData(historyList)
            binding?.libMirrorDialogStoreSelectBookResultHistoryTitle?.visibility = View.VISIBLE
            binding?.libMirrorDialogStoreSelectBookResultDel?.visibility = View.VISIBLE
        }
    }

    private fun getSearchWords() {
        searchViewModel.getSelectAssociationalWord(
            AutomatedWordXRequest(
                searchKey = searchStr,
                searchType = "2",
                searchPageDetailChannel = "4"
            )
        ).observe(viewLifecycleOwner) {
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
            .withString(CommonConstant.BundleKey.STORE_CURRENT_CODE, storeInfoEntity.stationCode)
            .withParcelable(CommonConstant.BundleKey.STORE_INFO_ENTITY, storeInfoEntity)
            .withString(CommonConstant.BundleKey.COME_FROM_INFO, "StoreSelectBookDialog")
            .withString(CommonConstant.BundleKey.TITLE, searchStr)
            .withInt(CommonConstant.BundleKey.SOURCE_FROM, if (storeInfoEntity.mirrorType == StoreInfoEntity.MirrorType.WINWILL) 1 else 0)
            .navigation()
        dismiss()
    }

    private fun showKeyboard() {
        binding?.libMirrorDialogStoreSelectBookResultSearch?.postDelayed({
            binding?.libMirrorDialogStoreSelectBookResultSearch?.apply {
                isFocusable = true
                isFocusableInTouchMode = true
                requestFocus()
                val imeManager = context.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
                imeManager.showSoftInput(this, InputMethodManager.SHOW_IMPLICIT)
            }
        }, 200)
    }

    private fun hideKeyboard() {
        binding?.root?.apply {
            isFocusable = true
            isFocusableInTouchMode = true
        }
        binding?.libMirrorDialogStoreSelectBookResultSearch?.apply {
            clearFocus()
            InputMethodTool.hideSoftInput(context, this)
        }
    }

    fun open(fm: FragmentManager) {
        show(fm, "${StoreSelectBookDialog::class.simpleName}_${System.currentTimeMillis()}")
    }

    override fun onDismiss(dialog: DialogInterface) {
        super.onDismiss(dialog)
        blockBean?.storeCallback?.invoke(IMirrorDialogGlue.BackBean(isDismiss = true))
    }
}