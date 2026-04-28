package com.sisyphe.mirror.fragment.dialog

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.View
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.PagerSnapHelper
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.gaea.entity.StoreInfoEntity
import com.sisyphe.mobile.R
import com.sisyphe.mirror.fragment.dialog.adapter.MirrorStoreClickableBubbleAdapter
import com.sisyphe.mobile.databinding.LibMirrorLayoutMirrorStoreClickableBubbleBinding
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.*
import javax.inject.Inject

/**
 * 镜像店气泡点击弹窗
 *
 * 门店列表 Adapter @see [com.sisyphe.mirror.fragment.dialog.adapter.MirrorStoreClickableBubbleAdapter]
 */
@AndroidEntryPoint
class MirrorStoreClickableBubbleView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs), CoroutineScope by MainScope() {

    @Inject
    lateinit var mirrorStoreClickableBubbleAdapter: MirrorStoreClickableBubbleAdapter

    private val binding = LibMirrorLayoutMirrorStoreClickableBubbleBinding.inflate(LayoutInflater.from(context), this, true)

    private var onDismissListener: () -> Unit = {}

    fun setOnDismissListener(onDismissListener: () -> Unit) {
        this.onDismissListener = onDismissListener
    }

    init {
        setBackgroundResource(R.drawable.lib_mirror_layout_store_clickable_bubble_ic_corner_bg)

        binding.libMirrorDialogMirrorStoreClickableBubbleNavBack.setRepeatClickListener {
            performDismissClick()
        }

        binding.libMirrorDialogMirrorStoreClickableBubbleRecyclerView.apply {
            layoutManager = LinearLayoutManager(context, LinearLayoutManager.HORIZONTAL, false)
            adapter = mirrorStoreClickableBubbleAdapter
            PagerSnapHelper().attachToRecyclerView(this)

            setOnTouchListener { v, event ->
                v.performClick()
                when (event.action) {
                    MotionEvent.ACTION_DOWN -> {
                        false
                    }

                    MotionEvent.ACTION_MOVE -> {
                        true
                    }

                    MotionEvent.ACTION_UP -> {
                        false
                    }

                    else -> {
                        true
                    }
                }
            }
        }

        setOnClickListener { }
    }

    fun setData(arrayList: ArrayList<StoreInfoEntity>, position: Int = 0) {
        var mPosition = position
        if (-1 == position) {
            mPosition = 0
        }
        mirrorStoreClickableBubbleAdapter.insert(arrayList, mPosition)

        launch(Dispatchers.IO) {
            delay(300)
            withContext(Dispatchers.Main) {
                binding.libMirrorDialogMirrorStoreClickableBubbleRecyclerView.smoothScrollToPosition(mPosition)
            }
        }
    }

    fun performDismissClick() {
        binding.libMirrorDialogMirrorStoreClickableBubbleRecyclerView.scrollToPosition(0)
        visibility = View.GONE
        onDismissListener.invoke()
    }

    fun setShowDistance(isShowDistance: Boolean) {
        mirrorStoreClickableBubbleAdapter.setShowDistance(isShowDistance)
    }
}