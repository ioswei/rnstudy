package com.sisyphe.mirror.view

import android.content.Context
import android.util.AttributeSet

import android.view.View
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.sisyphe.gaea.entity.StoreShowLayoutModelEntity
import com.sisyphe.gaea.pojo.mirror.request.MirrorProductRequest
import com.sisyphe.mobile.R
import com.sisyphe.mirror.adapter.StoreDetailHorizontalBookShelfAdapter
import com.sisyphe.mirror.viewModel.MirrorDetailViewModel
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

/**
 * 镜像店-详情-中间滑动区域列表模块
 */
@AndroidEntryPoint
class StoreHorizontalBookShelfView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0
) : ConstraintLayout(context, attrs, defStyleAttr) {
    var sourceName: String = ""

    @Inject
    lateinit var viewModel: MirrorDetailViewModel
    private val mBookShelfAdapter by lazy { StoreDetailHorizontalBookShelfAdapter(context) }

    init {
        View.inflate(context, R.layout.lib_mirror_activity_store_detail_horizontal_bookshelf, this)
        initView()
    }

    private fun initView() {
        val mLayoutManager = LinearLayoutManager(context, LinearLayoutManager.HORIZONTAL, false)
        val mRecyclerView =
            findViewById<RecyclerView>(R.id.lib_mirror_activity_store_detail_horizontal_bookshelf_recycle_view)
        mRecyclerView.apply {
            mBookShelfAdapter.sourceName = sourceName
            adapter = mBookShelfAdapter
            layoutManager = mLayoutManager
        }
    }

    fun dealRequest(stationCode: String, model: StoreShowLayoutModelEntity) {
        if (stationCode == "") {
            return
        }
        val type = model.type
        val code = model.refCode
        var request: MirrorProductRequest? = null
        if (type == 1) {
            request = MirrorProductRequest(
                type = type,
                stationCode = stationCode,
                currentZoneDetail = code,
                pageSize = 30
            )
        } else if (type == 2) {
            request = MirrorProductRequest(
                type = type,
                stationCode = stationCode,
                frontCategoryCode = code,
                pageSize = 30
            )
        }

        mBookShelfAdapter.areaName = model.title
        mBookShelfAdapter.storeCurrentCode = stationCode

        request?.let { mRequest ->
            viewModel.doStoreProducts(mRequest).observeForever {
                // 站点门店信息
                if (it?.response?.data == null) {
                    return@observeForever
                }
                it.response?.data?.records?.let { mProducts ->
                    mBookShelfAdapter.setDatas(
                        mProducts
                    )
                }
            }
        }
    }
}