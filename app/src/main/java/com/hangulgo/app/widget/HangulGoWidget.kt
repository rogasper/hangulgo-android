package com.hangulgo.app.widget

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.LocalSize
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxHeight
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.hangulgo.app.MainActivity
import com.hangulgo.app.core.widget.HangulGoWidgetSnapshot
import com.hangulgo.app.core.widget.WidgetDeepLink
import com.hangulgo.app.core.widget.WidgetSnapshotStore

private object WidgetColors {
    val Volt500 = Color(0xFFD9F93D)
    val Volt400 = Color(0xFFE2FF54)
    val Onyx800 = Color(0xFF1C1D21)
    val Onyx700 = Color(0xFF27292F)
    val Paper50 = Color(0xFFFFFFFF)
    val Slate300 = Color(0xFFCBD5E1)
    val PopViolet = Color(0xFF9B7BFF)
    val PopSky = Color(0xFF38BDF8)
}

class HangulGoWidget : GlanceAppWidget() {
    override val sizeMode: SizeMode = SizeMode.Responsive(
        setOf(SMALL_SIZE, MEDIUM_SIZE)
    )

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val snapshot = WidgetSnapshotStore.load(context)
        val reviewIntent = Intent(context, MainActivity::class.java).apply {
            action = Intent.ACTION_VIEW
            data = Uri.parse(WidgetDeepLink.FSRS_REVIEW_URI)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }

        provideContent {
            val size = LocalSize.current
            if (size.width >= MEDIUM_SIZE.width) {
                MediumWidgetContent(snapshot = snapshot, reviewIntent = reviewIntent)
            } else {
                SmallWidgetContent(snapshot = snapshot, reviewIntent = reviewIntent)
            }
        }
    }

    companion object {
        private val SMALL_SIZE = DpSize(130.dp, 110.dp)
        private val MEDIUM_SIZE = DpSize(240.dp, 110.dp)
    }
}

@Composable
private fun SmallWidgetContent(
    snapshot: HangulGoWidgetSnapshot,
    reviewIntent: Intent
) {
    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .cornerRadius(20.dp)
            .background(WidgetColors.Onyx800)
            .clickable(actionStartActivity(reviewIntent))
    ) {
        // Volt500 top header bar
        Row(
            modifier = GlanceModifier
                .fillMaxWidth()
                .background(WidgetColors.Volt500)
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "한글GO!",
                style = TextStyle(
                    color = ColorProvider(WidgetColors.Onyx800),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            )
            Spacer(modifier = GlanceModifier.defaultWeight())
            Box(
                modifier = GlanceModifier
                    .cornerRadius(99.dp)
                    .background(WidgetColors.Onyx800)
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            ) {
                Text(
                    text = "${snapshot.dueCount} due",
                    style = TextStyle(
                        color = ColorProvider(WidgetColors.Volt400),
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold
                    )
                )
            }
        }

        Column(
            modifier = GlanceModifier
                .fillMaxSize()
                .padding(12.dp)
        ) {
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = snapshot.hangul,
                    style = TextStyle(
                        color = ColorProvider(WidgetColors.Paper50),
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    maxLines = 1
                )
                if (snapshot.spokenHangul != snapshot.hangul) {
                    Spacer(modifier = GlanceModifier.width(4.dp))
                    Text(
                        text = "[${snapshot.spokenHangul}]",
                        style = TextStyle(
                            color = ColorProvider(WidgetColors.Volt400),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        maxLines = 1
                    )
                }
            }

            Spacer(modifier = GlanceModifier.height(3.dp))

            Text(
                text = snapshot.meaningId,
                style = TextStyle(
                    color = ColorProvider(WidgetColors.Slate300),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium
                ),
                maxLines = 2
            )

            Spacer(modifier = GlanceModifier.defaultWeight())

            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = GlanceModifier
                        .cornerRadius(99.dp)
                        .background(if (snapshot.freezeNewCards) WidgetColors.PopSky else WidgetColors.Volt500)
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = "${snapshot.streakDays}d",
                        style = TextStyle(
                            color = ColorProvider(WidgetColors.Onyx800),
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }

                Spacer(modifier = GlanceModifier.width(5.dp))

                Box(
                    modifier = GlanceModifier
                        .cornerRadius(99.dp)
                        .background(WidgetColors.Onyx700)
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = "${snapshot.averageMasteryPct}%",
                        style = TextStyle(
                            color = ColorProvider(WidgetColors.Paper50),
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
            }
        }
    }
}

@Composable
private fun MediumWidgetContent(
    snapshot: HangulGoWidgetSnapshot,
    reviewIntent: Intent
) {
    Row(
        modifier = GlanceModifier
            .fillMaxSize()
            .cornerRadius(22.dp)
            .background(WidgetColors.Onyx800)
            .clickable(actionStartActivity(reviewIntent))
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Left Volt500 term tile
        Column(
            modifier = GlanceModifier
                .width(114.dp)
                .fillMaxHeight()
                .cornerRadius(16.dp)
                .background(WidgetColors.Volt500)
                .padding(10.dp)
        ) {
            Box(
                modifier = GlanceModifier
                    .cornerRadius(99.dp)
                    .background(WidgetColors.Onyx800)
                    .padding(horizontal = 7.dp, vertical = 3.dp)
            ) {
                Text(
                    text = "#${snapshot.tagKey}",
                    style = TextStyle(
                        color = ColorProvider(WidgetColors.Volt400),
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    maxLines = 1
                )
            }

            Spacer(modifier = GlanceModifier.defaultWeight())

            Text(
                text = snapshot.hangul,
                style = TextStyle(
                    color = ColorProvider(WidgetColors.Onyx800),
                    fontSize = 30.sp,
                    fontWeight = FontWeight.Bold
                ),
                maxLines = 1
            )

            if (snapshot.spokenHangul != snapshot.hangul) {
                Text(
                    text = "[${snapshot.spokenHangul}]",
                    style = TextStyle(
                        color = ColorProvider(WidgetColors.Onyx800),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    maxLines = 1
                )
            } else if (!snapshot.noRomanizationActive) {
                Text(
                    text = snapshot.romanization,
                    style = TextStyle(
                        color = ColorProvider(WidgetColors.Onyx700),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    maxLines = 1
                )
            }
        }

        Spacer(modifier = GlanceModifier.width(12.dp))

        // Right FSRS-6 status & breakdown column
        Column(
            modifier = GlanceModifier
                .defaultWeight()
                .fillMaxHeight()
        ) {
            Row(
                modifier = GlanceModifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = GlanceModifier
                        .cornerRadius(6.dp)
                        .background(WidgetColors.Onyx700)
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = "FSRS-6",
                        style = TextStyle(
                            color = ColorProvider(WidgetColors.Volt400),
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }

                if (snapshot.freezeNewCards) {
                    Spacer(modifier = GlanceModifier.width(5.dp))
                    Box(
                        modifier = GlanceModifier
                            .cornerRadius(99.dp)
                            .background(WidgetColors.PopSky)
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "FROZEN",
                            style = TextStyle(
                                color = ColorProvider(WidgetColors.Onyx800),
                                fontSize = 8.sp,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                }

                Spacer(modifier = GlanceModifier.defaultWeight())

                Text(
                    text = "${snapshot.dueCount} due",
                    style = TextStyle(
                        color = ColorProvider(WidgetColors.Paper50),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                )
            }

            Spacer(modifier = GlanceModifier.height(6.dp))

            Text(
                text = snapshot.meaningId,
                style = TextStyle(
                    color = ColorProvider(WidgetColors.Paper50),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                ),
                maxLines = 2
            )

            Spacer(modifier = GlanceModifier.height(4.dp))

            Text(
                text = snapshot.batchimBreakdown,
                style = TextStyle(
                    color = ColorProvider(WidgetColors.Slate300),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Normal
                ),
                maxLines = 2
            )

            Spacer(modifier = GlanceModifier.defaultWeight())

            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = GlanceModifier
                        .cornerRadius(99.dp)
                        .background(WidgetColors.Volt500)
                        .padding(horizontal = 7.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = "Streak ${snapshot.streakDays}d",
                        style = TextStyle(
                            color = ColorProvider(WidgetColors.Onyx800),
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }

                Spacer(modifier = GlanceModifier.width(6.dp))

                Box(
                    modifier = GlanceModifier
                        .cornerRadius(99.dp)
                        .background(WidgetColors.PopViolet)
                        .padding(horizontal = 7.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = "Mastery ${snapshot.averageMasteryPct}%",
                        style = TextStyle(
                            color = ColorProvider(WidgetColors.Paper50),
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
            }
        }
    }
}
