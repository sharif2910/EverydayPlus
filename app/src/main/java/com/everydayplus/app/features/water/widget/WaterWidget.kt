package com.everydayplus.app.features.water.widget

import android.content.Context
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.action.ActionParameters
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.action.ActionCallback
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.provideContent
import androidx.glance.appwidget.updateAll
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.padding
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.everydayplus.app.features.water.data.WaterRepository

class AddWaterAction : ActionCallback {
    override suspend fun onAction(context: Context, glanceId: GlanceId, parameters: ActionParameters) {
        WaterRepository(context).addIntake(250)
        WaterTrackerWidget().updateAll(context)
    }
}

class WaterTrackerWidget : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val repository = WaterRepository(context)
        val state = repository.getState()
        val today = repository.todayIntake()

        provideContent {
            Column(
                modifier = GlanceModifier.fillMaxSize().background(Color(0xFFE6ECE9)).padding(8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("Water", style = TextStyle(fontWeight = FontWeight.Bold, fontSize = 14.sp))
                Text(
                    "$today / ${state.dailyGoalMl} ml",
                    style = TextStyle(fontSize = 13.sp, color = ColorProvider(Color(0xFF2B2824)))
                )
                Text(
                    "+ Add 250ml",
                    style = TextStyle(fontSize = 13.sp, fontWeight = FontWeight.Bold, color = ColorProvider(Color(0xFF4A6B5A))),
                    modifier = GlanceModifier.fillMaxWidth().padding(top = 6.dp)
                        .clickable(actionRunCallback<AddWaterAction>())
                )
            }
        }
    }
}

class WaterWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = WaterTrackerWidget()
}
