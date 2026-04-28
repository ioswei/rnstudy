package com.sisyphe.mobile.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.sisyphe.mobile.R
import com.sisyphe.mobile.activity.ai.AiConversationActivity
import com.sisyphe.read.activities.CalendarAnimActivity
import com.sisyphe.user.activity.UserMemberCodeActivity

class SisypheAppWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(context: Context?, appWidgetManager: AppWidgetManager?, appWidgetIds: IntArray?) {
        super.onUpdate(context, appWidgetManager, appWidgetIds)
    }

    override fun onReceive(context: Context?, intent: Intent?) {
        super.onReceive(context, intent)
        if (null != context) {
            val appWidgetManager = AppWidgetManager.getInstance(context)
            val appWidgetIds = appWidgetManager.getAppWidgetIds(ComponentName(context, SisypheAppWidgetProvider::class.java))
            for (appWidgetId in appWidgetIds) {
                updateAppWidget(context, appWidgetManager, appWidgetId)
            }
        }
    }

    companion object {
        private fun updateAppWidget(context: Context, appWidgetManager: AppWidgetManager, appWidgetId: Int) {
            val views = RemoteViews(context.packageName, R.layout.sisyphe_app_widget)
            views.setOnClickPendingIntent(
                R.id.ai_app_widget_button,
                PendingIntent.getActivity(
                    context,
                    0,
                    Intent(context, AiConversationActivity::class.java),
                    PendingIntent.FLAG_IMMUTABLE
                )
            )

            views.setOnClickPendingIntent(
                R.id.calendar_app_widget_button,
                PendingIntent.getActivity(
                    context,
                    1,
                    Intent(context, CalendarAnimActivity::class.java),
                    PendingIntent.FLAG_IMMUTABLE
                )
            )

            views.setOnClickPendingIntent(
                R.id.user_app_widget_button,
                PendingIntent.getActivity(
                    context,
                    2,
                    Intent(context, UserMemberCodeActivity::class.java),
                    PendingIntent.FLAG_IMMUTABLE
                )
            )

            appWidgetManager.updateAppWidget(appWidgetId, views)
        }
    }
}