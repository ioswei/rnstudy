package com.sisyphe.read.activities.view

import android.content.Context
import android.graphics.Color
import android.graphics.Rect
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.GridLayoutManager.SpanSizeLookup
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.RecyclerView.ItemDecoration
import com.gaea.mixin.ViewModelAccessor
import com.gaea.mixin.ViewModelInjector
import com.sisyphe.framework.widget.card.CardView
import com.sisyphe.gaea.pojo.request.DragonWordExplainRequest
import com.sisyphe.gaea.pojo.response.CalendarDragonWordAchievementWallResponse
import com.sisyphe.gaea.pojo.response.DragonWordExplainResponse
import com.sisyphe.mobile.databinding.LibReadLayoutCalendarDragonWordAchievementBinding
import com.sisyphe.read.activities.adapter.CalendarDragonWordAchievementWallAdapter
import com.sisyphe.read.activities.dialog.BufferingDialog
import com.sisyphe.read.activities.dialog.CalendarDragonWordDialog
import com.sisyphe.toolkit.calculateAxis
import com.sisyphe.toolkit.px
import com.sisyphe.toolkit.roundPx
import com.sisyphe.toolkit.toast
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

/**
 * 阅历龙字成就
 */
@Deprecated(
    message = "龙字签到页面于2024年12月31日废弃，2025年将启用新签到页面",
    level = DeprecationLevel.WARNING
)
@AndroidEntryPoint
class CalendarDragonWordAchievementView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : CardView(context, attrs), ViewModelAccessor by ViewModelInjector(context), CoroutineScope by MainScope() {

    private val binding = LibReadLayoutCalendarDragonWordAchievementBinding.inflate(LayoutInflater.from(context), this)

    @Inject
    lateinit var calendarDragonWordAchievementWallAdapter: CalendarDragonWordAchievementWallAdapter

    private companion object {
        const val gridLayoutManagerSpanCount = 4
    }

    private val gridLayoutManager by lazy {
        GridLayoutManager(context, gridLayoutManagerSpanCount)
    }

    init {
        layoutParams = LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT).apply {

        }

        cardElevation = 8.px()
        radius = 8.px()
        useCompatPadding = true
        setContentPadding(0, 0, 0, 0)
        setCardBackgroundColor(Color.WHITE)

        with(binding.libReadLayoutCalendarDragonWordAchievementWall) {
            layoutManager = gridLayoutManager
            adapter = calendarDragonWordAchievementWallAdapter.apply {
                setOnItemClickListener { achievementWallEntity, targetView ->
                    BufferingDialog.open(activity.supportFragmentManager)
                    val calendarDragonWordAchievementWallEntity = achievementWallEntity.calendarDragonWordAchievementWallEntity
                    launch(Dispatchers.IO) {
                        val axis = calculateAxis(targetView)
                        withContext(Dispatchers.Main) {
                            if (null != calendarDragonWordAchievementWallEntity) {
                                requestCalendarDragonWord(calendarDragonWordAchievementWallEntity.calendarDate, axis)
                            }
                        }
                    }
                }
            }

            addItemDecoration(object : ItemDecoration() {
                override fun getItemOffsets(outRect: Rect, view: View, parent: RecyclerView, state: RecyclerView.State) {
                    super.getItemOffsets(outRect, view, parent, state)
                    val position = parent.getChildAdapterPosition(view)
                    when (calendarDragonWordAchievementWallAdapter.getItemViewType(position)) {
                        CalendarDragonWordAchievementWallAdapter.ITEM_ACHIEVEMENT_TITLE -> {
                            outRect.top = 14.roundPx()
                            outRect.left = 4.roundPx()
                        }

                        CalendarDragonWordAchievementWallAdapter.ITEM_ACHIEVEMENT_COIN -> {
                            outRect.top = 12.roundPx()
                            outRect.left = 4.roundPx()
                            outRect.right = 4.roundPx()
                            outRect.bottom = 12.roundPx()
                        }

                        else -> {
                            outRect.left = 0
                            outRect.right = 0
                        }
                    }
                }
            })
        }
    }

    override fun onDetachedFromWindow() {
        cancel()
        super.onDetachedFromWindow()
    }

    private fun requestCalendarDragonWord(calendarData: String, axis: IntArray) {
        readViewModel.requestDragonWordExplainUnlocked(DragonWordExplainRequest(calendarDate = calendarData)).observe(activity) { response ->
            BufferingDialog.close()
            response?.response?.let {
                openDialog(it.data, calendarData, axis)
            } ?: response?.errorResponse?.let {
                activity.toast(it.errorMessage)
            }
        }
    }

    private fun openDialog(dragonWordExplainEntity: DragonWordExplainResponse.DragonWordExplainEntity, calendarData: String, axis: IntArray) {
        CalendarDragonWordDialog(
            sceneType = CalendarDragonWordDialog.SceneType.ACHIEVEMENT_WALL,
            axis = axis,
            calendarDate = calendarData,
            isLitUp = true,
            displayWall = true,
            dragonWordExplainEntity = dragonWordExplainEntity
        ).open(activity.supportFragmentManager)
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        requestCalendarDragonWordAchievementWallList()
    }

    private fun requestCalendarDragonWordAchievementWallList() {
        readViewModel.requestCalendarDragonWordAchievementWall().observe(activity) { response ->
            response.response?.let {
                val arrayList = arrayListOf<CalendarDragonWordAchievementWallAdapter.AchievementWallEntity>()
                repackageData(arrayList, it.data)
                resizeGridLayoutManagerItem(arrayList)
                calendarDragonWordAchievementWallAdapter.insert(arrayList)

                visibility = View.VISIBLE
            } ?: response?.errorResponse?.let {
                visibility = View.GONE
            }
        }
    }

    /**
     * 重包装数据
     */
    private fun repackageData(
        arrayList: ArrayList<CalendarDragonWordAchievementWallAdapter.AchievementWallEntity>,
        srcList: List<CalendarDragonWordAchievementWallResponse.CalendarDragonWordAchievementWallEntity>
    ) {
        srcList.groupBy { date -> date.litUpTimeFormat }.forEach { (date, achievementList) ->
            if (achievementList.isNotEmpty()) {
                arrayList.add(
                    CalendarDragonWordAchievementWallAdapter.AchievementWallEntity(
                        achievementType = CalendarDragonWordAchievementWallAdapter.AchievementWallEntity.AchievementType.ACHIEVEMENT_TITLE,
                        title = date,
                    )
                )
            }
            achievementList.reversed().forEach { calendarDragonWordAchievementWallEntity ->
                arrayList.add(
                    CalendarDragonWordAchievementWallAdapter.AchievementWallEntity(
                        achievementType = CalendarDragonWordAchievementWallAdapter.AchievementWallEntity.AchievementType.ACHIEVEMENT_COIN,
                        title = date,
                        calendarDragonWordAchievementWallEntity = calendarDragonWordAchievementWallEntity
                    )
                )
            }
        }
    }

    /**
     * 重分配布局占宽
     */
    private fun resizeGridLayoutManagerItem(arrayList: ArrayList<CalendarDragonWordAchievementWallAdapter.AchievementWallEntity>) {
        gridLayoutManager.apply {
            spanSizeLookup = object : SpanSizeLookup() {
                override fun getSpanSize(position: Int): Int {
                    if (position in 0 until arrayList.size) {
                        return when (calendarDragonWordAchievementWallAdapter.getItemViewType(position)) {
                            CalendarDragonWordAchievementWallAdapter.ITEM_ACHIEVEMENT_TITLE -> gridLayoutManagerSpanCount
                            CalendarDragonWordAchievementWallAdapter.ITEM_ACHIEVEMENT_COIN -> 1
                            else -> 1
                        }
                    }
                    return 1
                }
            }
        }
    }

}