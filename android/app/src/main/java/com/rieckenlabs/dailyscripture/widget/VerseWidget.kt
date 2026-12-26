package com.rieckenlabs.dailyscripture.widget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.rieckenlabs.dailyscripture.MainActivity
import com.rieckenlabs.dailyscripture.data.AppRepository
import com.rieckenlabs.dailyscripture.data.ScriptureLibraryLoader
import com.rieckenlabs.dailyscripture.domain.WidgetPayload
import com.rieckenlabs.dailyscripture.domain.WidgetPayloadFactory
import java.time.LocalDate

class VerseWidget : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val library = ScriptureLibraryLoader.load(context)
        val settings = AppRepository(context).currentSettings()
        val payload = WidgetPayloadFactory.create(library, settings.scriptureChoice, LocalDate.now())
        provideContent {
            VerseWidgetContent(payload)
        }
    }
}

@Composable
private fun VerseWidgetContent(payload: WidgetPayload) {
    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .background(ColorProvider(android.graphics.Color.parseColor("#F6F1E7")))
            .padding(16.dp)
            .clickable(actionStartActivity<MainActivity>()),
        verticalAlignment = Alignment.Top,
        horizontalAlignment = Alignment.Start,
    ) {
        Text(
            text = payload.traditionLabel.uppercase(),
            style = TextStyle(
                color = ColorProvider(android.graphics.Color.parseColor("#3D4A7A")),
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
            ),
        )
        Spacer(GlanceModifier.height(8.dp))
        Text(
            text = payload.text,
            style = TextStyle(
                color = ColorProvider(android.graphics.Color.parseColor("#1C1A16")),
                fontSize = 15.sp,
            ),
            maxLines = 6,
        )
        Spacer(GlanceModifier.height(8.dp))
        Text(
            text = payload.reference,
            style = TextStyle(
                color = ColorProvider(android.graphics.Color.parseColor("#6B6458")),
                fontSize = 12.sp,
            ),
        )
    }
}

class VerseWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = VerseWidget()
}
