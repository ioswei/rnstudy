package com.sisyphe.framework.jump

import android.content.Context
import com.sisyphe.framework.jump.impl.IJumpImpl
import com.sisyphe.framework.toCalendar
import java.util.Calendar

/**
 * 惜福阅历
 */
class AppCalendar : IJumpImpl {
    override fun jumpTarget(
        linkType: String,
        skipValue: String?,
        subSkipValue: String?,
        subSkipType: String?,
        skipName: String?,
        sourceName: String,
        sourceNameComponent: String,
        context: Context?,
        block: (linkType: String) -> Unit
    ) {
        if (true == skipValue?.isNotEmpty() && skipValue != "APP_CALENDAR") {
            skipValue.toCalendar()
        } else {
            val calendar = Calendar.getInstance()
            val year = calendar.get(Calendar.YEAR)
            val month = calendar.get(Calendar.MONTH) + 1
            val day = calendar.get(Calendar.DAY_OF_MONTH)
            "$year-$month-$day".toCalendar()
        }
    }
}