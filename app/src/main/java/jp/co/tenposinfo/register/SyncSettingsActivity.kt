package jp.co.tenposinfo.register

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val SyNavy = Color(0xFF173F6B)
private val SyBlue = Color(0xFF1976B9)
private val SyDanger = Color(0xFFC62828)
private val SyBackground = Color(0xFFF4F7FA)
private val SyBorder = Color(0xFFD5DEE7)
private val SyPaleGreen = Color(0xFFEAF5EC)
private val SyPaleYellow = Color(0xFFFFF4D9)

class SyncSettingsActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        configureRegisterSystemBars(window)
        setContent {
            RegisterSafeAreaV141 {
            MaterialTheme {
                SyncSettingsApp(onClose = { finish() })
            }
        
            }
        }
    }
}

@Composable
private fun SyncSettingsApp(onClose: () -> Unit) {
    val context = LocalContext.current
    val store = remember { JournalOutboxStore(context.applicationContext) }
    var refresh by remember { mutableIntStateOf(0) }
    val summary = remember(refresh) { store.summary() }
    val rows = remember(refresh) { store.list(250) }
    val directStatus = remember(refresh) {
        GoogleDriveDirectUploadStatusStore(context.applicationContext).load()
    }
    val initial = remember { DriveSyncSettingsStore.load(context.applicationContext) }
    var automatic by remember { mutableStateOf(initial.automaticStaging) }
    var folderName by remember { mutableStateOf(initial.folderName) }
    var message by remember { mutableStateOf<String?>(null) }
    var showSyncDetailsV199 by remember { mutableStateOf(false) }
    var savedSyncV215 by remember { mutableStateOf(automatic to folderName) }
    val syncDirtyV215 = (automatic to folderName) != savedSyncV215
    val closeSyncV215 = rememberUnsavedSettingsExitV211(syncDirtyV215, onClose)

    DisposableEffect(Unit) { onDispose { store.close() } }

    Surface(Modifier.fillMaxSize(), color = SyBackground) {
        Column(Modifier.fillMaxSize()) {
            SyHeader(closeSyncV215)
            Column(Modifier.fillMaxSize().padding(18.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    SySummary("ジャーナル", summary.journalCount, Modifier.weight(1f))
                    SySummary("送信待ち", summary.pendingCount + summary.retryCount, Modifier.weight(1f))
                    SySummary("送信準備済み", summary.stagedCount, Modifier.weight(1f))
                    SySummary("送信済み", summary.sentCount, Modifier.weight(1f))
                    SySummary("失敗", summary.failedCount, Modifier.weight(1f))
                }
                Spacer(Modifier.height(12.dp))
                Row(Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    Card(
                        Modifier.weight(if (showSyncDetailsV199) 0.9f else 1f).fillMaxHeight(),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        border = BorderStroke(1.dp, SyBorder),
                    ) {
                        Column(Modifier.fillMaxSize().padding(12.dp).verticalScroll(rememberScrollState())) {
                            Text("Google Drive・同期設定", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = SyNavy)
                            Spacer(Modifier.height(10.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Checkbox(automatic, { automatic = it })
                                Text("未送信データを1時間ごとに自動処理")
                            }
                            OutlinedTextField(
                                value = folderName,
                                onValueChange = { folderName = it.take(80) },
                                label = { Text("同期ルート名") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth(),
                            )
                            Spacer(Modifier.height(10.dp))
                            Button(
                                onClick = {
                                    DriveSyncSettingsStore.save(
                                        context.applicationContext,
                                        DriveSyncFoundationSettings(automatic, folderName),
                                    )
                                    val persisted = DriveSyncSettingsStore.load(context.applicationContext)
                                    automatic = persisted.automaticStaging
                                    folderName = persisted.folderName
                                    savedSyncV215 = automatic to folderName
                                    DriveOutboxScheduler.ensurePeriodic(context.applicationContext)
                                    message = "同期設定を保存しました"
                                },
                                modifier = Modifier.fillMaxWidth().height(50.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = SyBlue),
                            ) { Text("設定保存") }
                            Spacer(Modifier.height(10.dp))
                            Button(
                                onClick = {
                                    context.startActivity(Intent(context, OutboxDeliverySettingsActivity::class.java))
                                },
                                modifier = Modifier.fillMaxWidth().height(50.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = SyBlue),
                            ) { Text("Google Driveの送信フォルダを選択") }
                            Spacer(Modifier.height(10.dp))
                            OutlinedButton(
                                onClick = {
                                    val count = store.stagePending(500)
                                    DriveOutboxScheduler.enqueueNow(context.applicationContext)
                                    refresh++
                                    message = "$count 件の未送信データをフォルダ送信キューに登録しました"
                                },
                                modifier = Modifier.fillMaxWidth().height(50.dp),
                            ) { Text("未送信データを今すぐ送信") }
                            Text(directStatus.lastMessage, fontSize = 13.sp)
                            if (syncDirtyV215) Text("未保存の変更があります", color = Color(0xFFC62828))
                            if (message != null) Text(message!!, color = Color(0xFF2E7D32), fontWeight = FontWeight.Bold)
                            SimpleSettingsDetailsV199(showSyncDetailsV199) { showSyncDetailsV199 = !showSyncDetailsV199 }
                            if (showSyncDetailsV199) {
                            OutlinedButton(
                                onClick = {
                                    context.startActivity(Intent(context, GoogleDriveEasyConnectActivity::class.java))
                                },
                                modifier = Modifier.fillMaxWidth().height(46.dp),
                            ) { Text("Googleかんたん接続（API方式・詳細）") }
                            Spacer(Modifier.height(8.dp))
                            OutlinedButton(
                                onClick = {
                                    context.startActivity(Intent(context, GoogleDriveSetupGuideActivity::class.java))
                                },
                                modifier = Modifier.fillMaxWidth().height(46.dp),
                            ) { Text("初期設定ガイド・詳細") }
                            Spacer(Modifier.height(8.dp))
                            OutlinedButton(
                                onClick = {
                                    val count = store.requeueStaged()
                                    DriveOutboxScheduler.enqueueNow(context.applicationContext)
                                    refresh++
                                    message = "$count 件を再送待ちへ戻しました"
                                },
                                modifier = Modifier.fillMaxWidth().height(50.dp),
                            ) { Text("送信準備済みを再送待ちへ") }
                            Spacer(Modifier.height(14.dp))
                            Card(colors = CardDefaults.cardColors(containerColor = SyPaleGreen)) {
                                Column(Modifier.fillMaxWidth().padding(12.dp)) {
                                    Text("同期運用", fontWeight = FontWeight.Bold, color = Color(0xFF2E7D32))
                                    Text(
                                        "通常は共有フォルダへのJSON書き出しを使います。Google CloudのOAuth登録は不要です。Drive API方式は必要な場合のみ詳細から選択します。",
                                        fontSize = 13.sp,
                                    )
                                    Spacer(Modifier.height(5.dp))
                                    Text(directStatus.lastMessage, fontSize = 12.sp)
                                }
                            }
                            Spacer(Modifier.height(10.dp))
                            Button(
                                onClick = {
                                    context.startActivity(Intent(context, OutboxDeliverySettingsActivity::class.java))
                                },
                                modifier = Modifier.fillMaxWidth().height(50.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = SyBlue),
                            ) { Text("送信運用・個別再試行の詳細") }
                            Spacer(Modifier.height(12.dp))
                            Text("端末内の送信準備フォルダ", fontWeight = FontWeight.Bold, color = SyNavy)
                            Text(store.stagingRoot().absolutePath, fontSize = 12.sp, color = Color.DarkGray)
                            Spacer(Modifier.height(8.dp))
                            Card(colors = CardDefaults.cardColors(containerColor = SyPaleGreen)) {
                                Text(
                                    "販売確定時は、売上・明細・支払・税スナップショット・印刷キュー・ジャーナル・未送信キューを同一SQLiteトランザクションで保存します。Google Driveは同期経路であり、唯一の原本にはしません。",
                                    modifier = Modifier.padding(12.dp),
                                    fontSize = 13.sp,
                                )
                            }
                            }
                        }
                    }

                    if (showSyncDetailsV199) Card(
                        Modifier.weight(1f).fillMaxHeight(),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        border = BorderStroke(1.dp, SyBorder),
                    ) {
                        Column(Modifier.fillMaxSize().padding(14.dp)) {
                            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                Text("同期キュー（未送信・送信履歴）", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = SyNavy)
                                Spacer(Modifier.weight(1f))
                                OutlinedButton(onClick = { refresh++ }) { Text("更新") }
                            }
                            Spacer(Modifier.height(8.dp))
                            Row(Modifier.fillMaxWidth().background(SyBackground).padding(8.dp)) {
                                Text("営業日", Modifier.width(100.dp), fontWeight = FontWeight.Bold)
                                Text("種別", Modifier.width(120.dp), fontWeight = FontWeight.Bold)
                                Text("対象", Modifier.width(80.dp), fontWeight = FontWeight.Bold)
                                Text("状態", Modifier.width(90.dp), fontWeight = FontWeight.Bold)
                                Text("試行", Modifier.width(50.dp), fontWeight = FontWeight.Bold)
                                Text("保存キー", Modifier.weight(1f), fontWeight = FontWeight.Bold)
                            }
                            LazyColumn(Modifier.fillMaxSize()) {
                                items(rows, key = { it.id }) { row ->
                                    Column(
                                        Modifier.fillMaxWidth()
                                            .background(statusBackground(row.status), RoundedCornerShape(5.dp))
                                            .padding(horizontal = 8.dp, vertical = 7.dp),
                                    ) {
                                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                            Text(row.businessDate, Modifier.width(100.dp), fontSize = 12.sp)
                                            Text(row.eventType, Modifier.width(120.dp), fontSize = 12.sp)
                                            Text(row.aggregateId, Modifier.width(80.dp), fontSize = 12.sp)
                                            Text(statusLabel(row.status), Modifier.width(90.dp), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                            Text(row.attemptCount.toString(), Modifier.width(50.dp), fontSize = 12.sp, textAlign = TextAlign.Center)
                                            Text(row.objectKey, Modifier.weight(1f), fontSize = 12.sp)
                                        }
                                        if (row.lastError != null) {
                                            Text("${formatEpoch(row.updatedAt)}  ${row.lastError}", color = SyDanger, fontSize = 11.sp)
                                        }
                                    }
                                    Spacer(Modifier.height(4.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SyHeader(onClose: () -> Unit) {
    RegisterTopBarV141(title = "同期キュー・Google Drive", onBack = onClose)
}

@Composable
private fun SySummary(label: String, value: Int, modifier: Modifier) {
    Card(modifier, colors = CardDefaults.cardColors(containerColor = Color.White), border = BorderStroke(1.dp, SyBorder)) {
        Column(Modifier.fillMaxWidth().padding(9.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(label, color = Color.Gray, fontSize = 12.sp)
            Text(value.toString(), color = SyNavy, fontSize = 21.sp, fontWeight = FontWeight.Bold)
        }
    }
}

private fun statusLabel(status: SyncOutboxStatus): String = when (status) {
    SyncOutboxStatus.PENDING -> "待機"
    SyncOutboxStatus.PROCESSING -> "処理中"
    SyncOutboxStatus.RETRY -> "再試行"
    SyncOutboxStatus.STAGED -> "送信準備済"
    SyncOutboxStatus.SENT -> "送信済"
    SyncOutboxStatus.FAILED -> "失敗"
}

private fun statusBackground(status: SyncOutboxStatus): Color = when (status) {
    SyncOutboxStatus.STAGED, SyncOutboxStatus.SENT -> SyPaleGreen
    SyncOutboxStatus.RETRY, SyncOutboxStatus.FAILED -> SyPaleYellow
    else -> Color.Transparent
}

private fun formatEpoch(value: Long): String = SimpleDateFormat("yyyy/MM/dd HH:mm", Locale.JAPAN).format(Date(value))
