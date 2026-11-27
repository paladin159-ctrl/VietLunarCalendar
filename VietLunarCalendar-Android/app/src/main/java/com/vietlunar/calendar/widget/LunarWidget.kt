package com.vietlunar.calendar.widget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.*
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import com.vietlunar.calendar.lunar.VietLunarConverter
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale

class LunarWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = LunarWidget()
}

class LunarWidget : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        provideContent {
            GlanceTheme {
                WidgetContent()
            }
        }
    }

    @Composable
    private fun WidgetContent() {
        val nowDate = LocalDate.now()
        val nowTime = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm"))
        val solarDateText = nowDate.format(DateTimeFormatter.ofPattern("EEEE, dd/MM", Locale("vi", "VN")))
            .replaceFirstChar { it.uppercase() }
        val lunar = VietLunarConverter.solarToLunar(nowDate)

        Row(
            modifier = GlanceModifier
                .fillMaxSize()
                .background(GlanceTheme.colors.surface)
                .cornerRadius(28.dp)
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // CỘT TRÁI (42%): Thời tiết (mm) + Đồng hồ + Thẻ Âm Lịch (không tiết khí)
            Column(
                modifier = GlanceModifier
                    .defaultWeight()
                    .fillMaxHeight()
                    .padding(end = 8.dp),
                verticalAlignment = Alignment.SpaceBetween
            ) {
                // Hàng thời tiết & lượng mưa theo mm
                Row(
                    modifier = GlanceModifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.SpaceBetween
                ) {
                    Text(
                        text = "☀️ 26° • Huế",
                        style = TextStyle(color = GlanceTheme.colors.onSurfaceVariant, fontSize = 11.sp)
                    )
                    Text(
                        text = "💧 12mm",
                        style = TextStyle(
                            color = GlanceTheme.colors.primary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }

                // Giờ & Ngày dương lịch
                Column {
                    Text(
                        text = nowTime,
                        style = TextStyle(
                            color = GlanceTheme.colors.onSurface,
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Text(
                        text = solarDateText,
                        style = TextStyle(
                            color = GlanceTheme.colors.onSurfaceVariant,
                            fontSize = 11.sp
                        )
                    )
                }

                // Thẻ Âm Lịch bo góc 20dp
                Column(
                    modifier = GlanceModifier
                        .fillMaxWidth()
                        .background(GlanceTheme.colors.secondaryContainer)
                        .cornerRadius(18.dp)
                        .padding(horizontal = 10.dp, vertical = 7.dp)
                ) {
                    Row(
                        modifier = GlanceModifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${lunar.day}/${lunar.month}",
                            modifier = GlanceModifier.defaultWeight(),
                            style = TextStyle(
                                color = GlanceTheme.colors.onSecondaryContainer,
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold
                            )
                        )
                        if (lunar.isHoangDao) {
                            Text(
                                text = "H.Đạo",
                                modifier = GlanceModifier
                                    .background(GlanceTheme.colors.primary)
                                    .cornerRadius(10.dp)
                                    .padding(horizontal = 6.dp, vertical = 2.dp),
                                style = TextStyle(
                                    color = GlanceTheme.colors.onPrimary,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }
                    }
                    Text(
                        text = "Năm ${lunar.yearCanChi}",
                        style = TextStyle(
                            color = GlanceTheme.colors.onSecondaryContainer,
                            fontSize = 10.sp
                        )
                    )
                }
            }

            // CỘT PHẢI (58%): Đếm ngược Ngày Giỗ + Agenda trong ngày + Giờ tốt
            Column(
                modifier = GlanceModifier
                    .defaultWeight()
                    .fillMaxHeight()
                    .background(GlanceTheme.colors.surfaceVariant)
                    .cornerRadius(20.dp)
                    .padding(10.dp),
                verticalAlignment = Alignment.SpaceBetween
            ) {
                // Thanh đếm ngược Ngày Giỗ
                Row(
                    modifier = GlanceModifier
                        .fillMaxWidth()
                        .background(GlanceTheme.colors.tertiaryContainer)
                        .cornerRadius(12.dp)
                        .padding(horizontal = 8.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "🕯️ Giỗ Ông Nội",
                        modifier = GlanceModifier.defaultWeight(),
                        style = TextStyle(
                            color = GlanceTheme.colors.onTertiaryContainer,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Text(
                        text = "Còn 3 ngày",
                        style = TextStyle(
                            color = GlanceTheme.colors.tertiary,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }

                // Danh sách Agenda
                Column(modifier = GlanceModifier.padding(vertical = 4.dp)) {
                    Text(
                        text = "09:30  Họp giao ban đầu tuần",
                        maxLines = 1,
                        style = TextStyle(color = GlanceTheme.colors.onSurface, fontSize = 11.sp)
                    )
                    Spacer(modifier = GlanceModifier.height(4.dp))
                    Text(
                        text = "17:00  Mua hoa quả chuẩn bị lễ",
                        maxLines = 1,
                        style = TextStyle(color = GlanceTheme.colors.onSurface, fontSize = 11.sp)
                    )
                }

                // Thanh Giờ Hoàng Đạo
                Text(
                    text = "✨ Giờ tốt: ${lunar.goodHours}",
                    maxLines = 1,
                    style = TextStyle(
                        color = GlanceTheme.colors.primary,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Medium
                    )
                )
            }
        }
    }
}
