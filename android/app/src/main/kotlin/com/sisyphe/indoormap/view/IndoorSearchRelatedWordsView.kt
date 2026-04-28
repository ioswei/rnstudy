package com.sisyphe.indoormap.view

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.recyclerview.widget.LinearLayoutManager
import com.gaea.mixin.ViewModelAccessor
import com.gaea.mixin.ViewModelInjector
import com.sisyphe.gaea.pojo.request.AutomatedWordXRequest
import com.sisyphe.indoormap.adapter.IndoorRelatedWordsAdapter
import com.sisyphe.mobile.databinding.LibIndoorLayoutSearchRelatedWordsBinding
import com.sisyphe.indoormap.view.observer.OnTextChangeListener
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

/**
 * 门店找书搜索-关联词列表
 */
@AndroidEntryPoint
class IndoorSearchRelatedWordsView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs), ViewModelAccessor by ViewModelInjector(context), OnTextChangeListener {

    private val binding = LibIndoorLayoutSearchRelatedWordsBinding.inflate(LayoutInflater.from(context), this, true)

    @Inject
    lateinit var relatedWordsAdapter: IndoorRelatedWordsAdapter

    private var onRelatedWordClickListener: (String) -> Unit = {}

    fun setOnRelatedWordClickListener(onRelatedWordClickListener: (String) -> Unit) {
        this.onRelatedWordClickListener = onRelatedWordClickListener
    }

    init {
        visibility = View.GONE
        with(binding.libIndoorLayoutSearchRelatedWordsRecyclerView) {
            layoutManager = LinearLayoutManager(context)
            adapter = relatedWordsAdapter.apply {
                setOnClickListener {
//                    visibility = View.GONE
                    onRelatedWordClickListener(it.associationalWord)
                }
            }
        }
    }

    fun getOnTextChangeListener(): OnTextChangeListener = this

    /**
     * 请求关联词
     */
    private fun requestRelatedWords(keywords: String) {
        searchViewModel.getSelectAssociationalWord(AutomatedWordXRequest(searchKey = keywords, searchType = "2", searchPageDetailChannel = "4")).observe(activity) { response ->
            response.response?.let {
                val arrayList = it.data?.result
                visibility = if (true == arrayList?.isNotEmpty()) {
                    relatedWordsAdapter.insert(arrayList)
                    View.VISIBLE
                } else {
                    View.GONE
                }
            }
        }
    }

    override fun onTextChanged(onChangedText: CharSequence?) {
        if (true == onChangedText?.isNotEmpty()) {
            requestRelatedWords(keywords = onChangedText.toString())
        } else {
            release()
        }
    }

    fun release() {
        relatedWordsAdapter.clear()
        visibility = View.GONE
    }

}