package com.everydayplus.app.features.habit.widget

import android.content.Context
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.action.ActionParameters
import androidx.glance.action.actionParametersOf
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.action.ActionCallback
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.provideContent
import androidx.glance.appwidget.updateAll
import androidx.glance.background
import androidx.glance.layout.Column
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.padding
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.everydayplus.app.features.habit.data.HabitRepository

private val habitIdKey = ActionParameters.Key<String>("habit_id")

class ToggleHabitAction : ActionCallback {
    override suspend fun onAction(context: Context, glanceId: GlanceId, parameters: ActionParameters) {
        val habitId = parameters[habitIdKey] ?: return
        HabitRepository(context).toggleToday(habitId)
        HabitChecklistWidget().updateAll(context)
    }
}

class HabitChecklistWidget : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val repository = HabitRepository(context)
        val habits = repository.getAll()
        val todayKey = repository.todayKey()

        provideContent {
            Column(
                modifier = GlanceModifier.fillMaxSize().background(Color(0xFFFAF7F2)).padding(8.dp)
            ) {
                Text("Habits", style = TextStyle(fontWeight = FontWeight.Bold, fontSize = 14.sp))
                if (habits.isEmpty()) {
                    Text("No habits yet", style = TextStyle(fontSize = 12.sp, color = ColorProvider(Color.Gray)))
                } else {
                    habits.take(5).forEach { habit ->
                        val done = habit.completedDates.contains(todayKey)
                        Text(
                            text = (if (done) "\u2713 " else "\u25cb ") + habit.name,
                            style = TextStyle(
                                fontSize = 13.sp,
                                color = ColorProvider(if (done) Color(0xFF4A6B5A) else Color(0xFF2B2824))
                            ),
                            modifier = GlanceModifier.fillMaxWidth().padding(vertical = 3.dp)
                                .clickable(actionRunCallback<ToggleHabitAction>(actionParametersOf(habitIdKey to habit.id)))
                        )
                    }
                }
            }
        }
    }
}

class HabitWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = HabitChecklistWidget()
}
