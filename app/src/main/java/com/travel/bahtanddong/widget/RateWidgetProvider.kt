package com.travel.bahtanddong.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.travel.bahtanddong.MainActivity
import com.travel.bahtanddong.R
import com.travel.bahtanddong.data.TravelRepository
import com.travel.bahtanddong.util.CalcUtils

class RateWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        for (widgetId in appWidgetIds) {
            updateWidget(context, appWidgetManager, widgetId)
        }
    }

    companion object {
        fun refreshAll(context: Context) {
            val manager = AppWidgetManager.getInstance(context)
            val ids = manager.getAppWidgetIds(ComponentName(context, RateWidgetProvider::class.java))
            for (id in ids) {
                updateWidget(context, manager, id)
            }
        }

        private fun updateWidget(context: Context, manager: AppWidgetManager, widgetId: Int) {
            val repo = TravelRepository(context)
            val state = repo.load()
            val spentEur = state.expenses.sumOf { it.eurAmount }

            val views = RemoteViews(context.packageName, R.layout.widget_rate).apply {
                setTextViewText(R.id.widget_thb, "€1 = ฿${CalcUtils.formatLocal(state.thbPerEur, false)}")
                setTextViewText(R.id.widget_vnd, "€1 = ₫${CalcUtils.formatLocal(state.vndPerEur, true)}")
                setTextViewText(
                    R.id.widget_budget,
                    "Spent ${CalcUtils.formatEur(spentEur)} / ${CalcUtils.formatEur(state.tripBudgetEur)}"
                )
            }

            val intent = Intent(context, MainActivity::class.java)
            val pendingIntent = PendingIntent.getActivity(
                context,
                0,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_root, pendingIntent)
            manager.updateAppWidget(widgetId, views)
        }
    }
}
