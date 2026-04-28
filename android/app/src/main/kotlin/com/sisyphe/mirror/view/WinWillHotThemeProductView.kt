package com.sisyphe.mirror.view

import android.content.Context
import android.util.AttributeSet

import android.view.View
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.sisyphe.gaea.entity.GoodsEntity
import com.sisyphe.gaea.pojo.mirror.request.MirrorProductRequest
import com.sisyphe.mobile.R
import com.sisyphe.mirror.adapter.WinWillHotThemeProductAdapter
import com.sisyphe.mirror.viewModel.MirrorDetailViewModel
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

/**
 * 镜像店-问闻书店-热门主题Item商品（默认前3条）
 */
@AndroidEntryPoint
class WinWillHotThemeProductView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0
) : ConstraintLayout(context, attrs, defStyleAttr) {

    @Inject
    lateinit var viewModel: MirrorDetailViewModel

    private val mHotThemeProductAdapter by lazy { WinWillHotThemeProductAdapter(context) }

    var sourceName: String = ""

    init {
        View.inflate(context, R.layout.lib_mirror_activity_win_will_hot_theme_item_product_view, this)
        initView()
    }

    private fun initView() {
        val mLayoutManager = LinearLayoutManager(context, LinearLayoutManager.HORIZONTAL, false)
        val mRecyclerView = findViewById<RecyclerView>(R.id.lib_mirror_activity_win_will_hot_theme_item_product_item_recycle_view)
        mRecyclerView.apply {
            adapter = mHotThemeProductAdapter
            layoutManager = mLayoutManager
        }
    }

    fun setDatas(productInfos: MutableList<GoodsEntity>, tagCode: String, stationCode: String?) {
        mHotThemeProductAdapter.tagCode = tagCode
        mHotThemeProductAdapter.setDatas(productInfos)
        mHotThemeProductAdapter.sourceName = this.sourceName
    }

    fun dealRequest(stationCode: String, tagCode: String) {
        if (stationCode == "") {
            return
        }
        if (stationCode.isNotEmpty()) {
            val request = MirrorProductRequest(
                type = 3,
                stationCode = stationCode,
                tagCode = tagCode,
                pageSize = 3
            )
            request.let { mRequest ->
                viewModel.doStoreProducts(mRequest).observeForever {
                    // 站点门店信息
                    if (it?.response?.data == null) {
                        return@observeForever
                    }
                    it.response?.data?.records?.let { mProducts ->
                        mHotThemeProductAdapter.setDatas(
                            mProducts
                        )
                    }
                }
            }
        }
    }
}