package com.sisyphe.read.viewModel

import android.app.Application
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.MediatorLiveData
import com.gaea.ext.exec.entity.RemoteWrapResponse
import com.gaea.viewModel.ReadViewModel
import com.sisyphe.gaea.pojo.response.CalendarDragonWordAchievementWallResponse
import com.sisyphe.gaea.pojo.response.CalendarEasterEggRecordResponse
import java.text.SimpleDateFormat
import java.util.Locale

class CalendarAchievementViewModel(application: Application) : ReadViewModel(application) {

    val calendarAchievementWallMapList = mutableStateListOf<Pair<String, List<List<CalendarDragonWordAchievementWallResponse.CalendarDragonWordAchievementWallEntity>>>>()

    val calendarAchievementWallListTag = MediatorLiveData<Unit>().apply {
        addSource(requestCalendarDragonWordAchievementWallOfLiveData) { response ->
            when (response) {
                is RemoteWrapResponse.Error -> {}
                is RemoteWrapResponse.Success -> {
                    response.response?.data?.apply {
                        calendarAchievementWallMapList.clear()
                        this.groupBy { it.litUpTimeFormat }.forEach { (title, list) ->
                            calendarAchievementWallMapList.add(title to list.reversed().chunked(4))
                        }
                    }
                }
            }
        }
    }

    val pageNum = mutableIntStateOf(1)

    val canLoadMore = mutableStateOf(true)

    val isInLoadMore = mutableStateOf(false)

    fun setInLoadMore() {
        this.isInLoadMore.value = true
    }

    private fun increasePageNum() {
        this.pageNum.intValue += 1
    }

    val calendarEasterEggRecordMapList = mutableStateListOf<Pair<String, ArrayList<CalendarEasterEggRecordResponse.CalendarEasterEggRecordEntity>>>()

    private val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.CHINA)

    private val sdf1 = SimpleDateFormat("yyyy年MM月", Locale.CHINA)

    val calendarEasterEggRecordListTag = MediatorLiveData<Unit>().apply {
        addSource(calendarEasterEggRecordListOfLiveData) { response ->
            when (response) {
                is RemoteWrapResponse.Error -> {}
                is RemoteWrapResponse.Success -> {
                    response.response?.data?.apply {
                        if (this.hasNextPage) {
                            increasePageNum()
                        }
                        canLoadMore.value = this.hasNextPage

                        this.records.groupBy {
                            try {
                                sdf1.format(sdf.parse(it.receiveTime.split(" ")[0])!!)
                            } catch (e: Exception) {
                                it.receiveTime.split(" ")[0]
                            }
                        }.forEach { (title, list) ->
                            if (calendarEasterEggRecordMapList.any { it.first == title }) {
                                calendarEasterEggRecordMapList.find { it.first == title }?.second?.addAll(list)
                            } else {
                                calendarEasterEggRecordMapList.add(title to list.toCollection(ArrayList()))
                            }
                        }
                    }
                }
            }

            isInLoadMore.value = false
        }
    }

}