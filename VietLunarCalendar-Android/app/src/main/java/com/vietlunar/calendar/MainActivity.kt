package com.vietlunar.calendar

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vietlunar.calendar.lunar.VietLunarConverter
import com.vietlunar.calendar.updater.GitHubUpdater
import com.vietlunar.calendar.updater.ReleaseInfo
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(colorScheme = dynamicLightColorScheme(this)) {
                VietLunarAppScreen()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VietLunarAppScreen() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var selectedTab by remember { mutableIntStateOf(0) }
    var availableUpdate by remember { mutableStateOf<ReleaseInfo?>(null) }
    var isDownloading by remember { mutableStateOf(false) }

    val today = remember { LocalDate.now() }
    val lunar = remember { VietLunarConverter.solarToLunar(today) }

    // Tự động kiểm tra bản cập nhật APK mới trên GitHub khi mở app
    LaunchedEffect(Unit) {
        availableUpdate = GitHubUpdater.checkForUpdate()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Lịch Âm Việt", fontWeight = FontWeight.Bold) },
                actions = {
                    IconButton(onClick = {
                        scope.launch {
                            val rel = GitHubUpdater.checkForUpdate()
                            if (rel != null) {
                                availableUpdate = rel
                            } else {
                                Toast.makeText(context, "Bạn đang dùng bản mới nhất (${BuildConfig.VERSION_NAME})", Toast.LENGTH_SHORT).show()
                            }
                        }
                    }) {
                        Icon(Icons.Rounded.SystemUpdate, contentDescription = "Cập nhật GitHub")
                    }
                }
            )
        },
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    icon = { Icon(Icons.Rounded.Today, null) },
                    label = { Text("Hôm nay") }
                )
                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    icon = { Icon(Icons.Rounded.Favorite, null) },
                    label = { Text("Ngày Giỗ") }
                )
                NavigationBarItem(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    icon = { Icon(Icons.Rounded.Settings, null) },
                    label = { Text("Cài đặt") }
                )
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Banner thông báo khi có phiên bản APK mới trên GitHub Releases
            availableUpdate?.let { release ->
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                        shape = RoundedCornerShape(20.dp)
                    ) {
                        Column(Modifier.padding(16.dp)) {
                            Text("🚀 Có bản cập nhật mới v${release.versionTag}", fontWeight = FontWeight.Bold)
                            Text(release.releaseNotes, style = MaterialTheme.typography.bodySmall)
                            Spacer(Modifier.height(8.dp))
                            Button(
                                enabled = !isDownloading,
                                onClick = {
                                    isDownloading = true
                                    scope.launch {
                                        GitHubUpdater.downloadAndInstallApk(context, release.apkDownloadUrl)
                                        isDownloading = false
                                    }
                                }
                            ) {
                                Text(if (isDownloading) "Đang tải APK..." else "Tải & Cài đặt ngay")
                            }
                        }
                    }
                }
            }

            // Thẻ Lịch Âm - Dương chính
            item {
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
                ) {
                    Column(Modifier.padding(20.dp).fillMaxWidth()) {
                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("☀️ 26° • Huế", fontWeight = FontWeight.Medium)
                            Text("💧 12mm", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = today.format(DateTimeFormatter.ofPattern("EEEE, dd/MM/yyyy", Locale("vi", "VN"))),
                            style = MaterialTheme.typography.titleMedium
                        )
                        Spacer(Modifier.height(12.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "Âm lịch: ${lunar.day}/${lunar.month}",
                                fontSize = 26.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(Modifier.width(10.dp))
                            if (lunar.isHoangDao) {
                                AssistChip(onClick = {}, label = { Text("Ngày Hoàng Đạo") })
                            }
                        }
                        Text("Năm ${lunar.yearCanChi} • Ngày ${lunar.dayCanChi}")
                        Spacer(Modifier.height(6.dp))
                        Text("✨ Giờ tốt: ${lunar.goodHours}", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
                    }
                }
            }

            // Thẻ Đếm ngược Ngày Giỗ
            item {
                Card(shape = RoundedCornerShape(20.dp)) {
                    ListItem(
                        headlineContent = { Text("🕯️ Giỗ Ông Nội (22/10 Âm lịch)", fontWeight = FontWeight.Bold) },
                        supportingContent = { Text("Lặp lại hằng năm • Tự động tính năm nhuận") },
                        trailingContent = {
                            Badge { Text("Còn 3 ngày", modifier = Modifier.padding(4.dp)) }
                        }
                    )
                }
            }
        }
    }
}
