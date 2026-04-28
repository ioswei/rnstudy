package com.sisyphe.mirror.view

import android.content.Context
import android.util.AttributeSet

import android.view.MotionEvent
import android.view.View
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.sisyphe.gaea.entity.StoreShowLayoutModelEntity
import com.sisyphe.gaea.pojo.mirror.request.MirrorProductRequest
import com.sisyphe.mobile.R
import com.sisyphe.mirror.adapter.StoreDetailGridBookShelfAdapter
import com.sisyphe.mirror.decoration.SpacesItemDecoration
import com.sisyphe.mirror.viewModel.MirrorDetailViewModel
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject


/**
 * 镜像店-详情-底部GridView模块两本书
 */
@AndroidEntryPoint
class StoreGridBookShelfView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0,
) : ConstraintLayout(context, attrs, defStyleAttr) {
    @Inject
    lateinit var viewModel: MirrorDetailViewModel
    private val mBookShelfAdapter by lazy { StoreDetailGridBookShelfAdapter(context) }

    init {
        View.inflate(context, R.layout.lib_mirror_activity_store_detail_grid_bookshelf, this)
        initView()
    }

    private fun initView() {
        val mLayoutManager = GridLayoutManager(context, 2)
        val mRecyclerView =
            findViewById<RecyclerView>(R.id.lib_mirror_activity_store_detail_grid_bookshelf_recycle_view)
        mRecyclerView.apply {
            adapter = mBookShelfAdapter
            addItemDecoration(SpacesItemDecoration(2, 9, 0))
            layoutManager = mLayoutManager
        }
    }

    fun setOnClickListener(parentItemView: View) {
        findViewById<RecyclerView>(R.id.lib_mirror_activity_store_detail_grid_bookshelf_recycle_view).setOnTouchListener { _, event ->
            if (event.action == MotionEvent.ACTION_UP) {
                parentItemView.performClick() //模拟父控件的点击
            }
            false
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
                pageSize = 2
            )
        } else if (type == 2) {
            request = MirrorProductRequest(
                type = type,
                stationCode = stationCode,
                frontCategoryCode = code,
                pageSize = 2
            )
        }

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