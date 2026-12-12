package jp.co.tenposinfo.register

import android.Manifest
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.hardware.usb.UsbManager
import android.os.Build
import android.os.Bundle
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.core.content.ContextCompat
import androidx.core.view.WindowCompat
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.BackHandler
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val AsNavy = Color(0xFF173F6B)
private val AsBlue = Color(0xFF1976B9)
private val AsDanger = Color(0xFFC62828)
private val AsGreen = Color(0xFF2E7D32)
private val AsBackground = Color(0xFFF4F7FA)
private val AsBorder = Color(0xFFD5DEE7)
private val AsPaleBlue = Color(0xFFEAF3FA)
private val AsPaleGreen = Color(0xFFEAF5EC)
private val AsPaleYellow = Color(0xFFFFF4D9)

class AdminSettingsActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        configureRegisterSystemBars(window)
        setContent {
            RegisterSafeAreaV141 {
            MaterialTheme {
                AdminSettingsApp(onClose = { finish() })
            }
        
            }
        }
    }
}

private enum class AdminScreen {
    MENU,
    OPERATORS,
    PRINTER,
    SECURITY,
    AUDIT,
}

private data class AdminMenuEntryV136(
    val title: String,
    val description: String,
    val searchTerms: String,
    val background: Color,
    val onClick: () -> Unit,
)

@Composable
private fun AdminSettingsApp(onClose: () -> Unit) {
    val context = LocalContext.current
    val store = remember { AdminSettingsStore(context.applicationContext) }
    var unlocked by remember { mutableStateOf(false) }
    var actorName by remember { mutableStateOf("責任者") }
    var screen by remember { mutableStateOf(AdminScreen.MENU) }
    val menuStateV209 = rememberSaveableStateHolder()

    DisposableEffect(Unit) {
        onDispose { store.close() }
    }

    Surface(Modifier.fillMaxSize(), color = AsBackground) {
        if (!unlocked) {
            AdminUnlockScreen(
                onVerify = { pin ->
                    val name = ManagerApprovalV145.resolve(context.applicationContext, pin)
                    if (name == null) {
                        false
                    } else {
                        actorName = name
                        unlocked = true
                        true
                    }
                },
                onClose = onClose,
            )
        } else {
            when (screen) {
                AdminScreen.MENU -> menuStateV209.SaveableStateProvider("settings-home") {
                    AdminMenuScreen(
                    operatorCount = store.listOperators().count { it.enabled },
                    printer = store.loadPrinterConfiguration(),
                    backupHasError = AutoBackupStatusStore(context.applicationContext).load().lastError != null,
                    driveSyncHasError = GoogleDriveDirectUploadStatusStore(context.applicationContext).load().let {
                        it.blockedCategory != null || it.permanentFailureCount > 0
                    },
                    actorName = actorName,
                    onInitialReleaseSettings = {
                        context.startActivity(
                            Intent(context, InitialReleaseSettingsActivityV135::class.java)
                                .putExtra(InitialReleaseSettingsActivityV135.EXTRA_ACTOR, actorName),
                        )
                    },
                    onOperators = { screen = AdminScreen.OPERATORS },
                    onPrinter = { screen = AdminScreen.PRINTER },
                    onCatalog = { context.startActivity(Intent(context, CatalogHubActivityV030::class.java)) },
                    onTaxInvoice = {
                        context.startActivity(
                            Intent(context, TaxPaymentSettingsHubActivity::class.java)
                                .putExtra(TaxPaymentSettingsHubActivity.EXTRA_ACTOR, actorName),
                        )
                    },
                    onReceiptSettings = {
                        context.startActivity(
                            Intent(context, ReceiptSettingsActivity::class.java)
                                .putExtra(ReceiptSettingsActivity.EXTRA_ACTOR, actorName),
                        )
                    },
                    onCustomerDisplay = { context.startActivity(Intent(context, CustomerDisplaySettingsActivity::class.java)) },
                    onPrinterTools = { context.startActivity(Intent(context, PrinterToolsHubActivity::class.java)) },
                    onCrashReport = {
                        val activity = context as? android.app.Activity
                        if (activity != null && !CrashReportUiV138.sharePending(activity)) {
                            android.widget.Toast.makeText(context, "障害レポートを開けませんでした", android.widget.Toast.LENGTH_SHORT).show()
                        }
                    },
                    onAppUpdate = { context.startActivity(Intent(context, AppDistributionUpdateActivityV146::class.java)) },
                    onDataProtection = { context.startActivity(Intent(context, DataProtectionActivity::class.java)) },
                    onSync = { context.startActivity(Intent(context, SyncSettingsActivity::class.java)) },
                    onSecurity = { screen = AdminScreen.SECURITY },
                    onAudit = { screen = AdminScreen.AUDIT },
                    onLock = { unlocked = false; menuStateV209.removeState("settings-home") },
                    onClose = onClose,
                    )
                }

                AdminScreen.OPERATORS -> OperatorMasterScreen(
                    store = store,
                    actorName = actorName,
                    onBack = { screen = AdminScreen.MENU },
                )

                AdminScreen.PRINTER -> PrinterSettingsScreen(
                    store = store,
                    actorName = actorName,
                    onBack = { screen = AdminScreen.MENU },
                )

                AdminScreen.SECURITY -> ManagerPinScreen(
                    store = store,
                    actorName = actorName,
                    onPinChanged = { unlocked = false },
                    onBack = { screen = AdminScreen.MENU },
                )

                AdminScreen.AUDIT -> AuditLogScreen(
                    store = store,
                    onBack = { screen = AdminScreen.MENU },
                )
            }
        }
    }
}

@Composable
private fun AdminUnlockScreen(
    onVerify: (String) -> Boolean,
    onClose: () -> Unit,
) {
    var pin by remember { mutableStateOf("") }
    var message by remember { mutableStateOf<String?>(null) }
    val currentContext = LocalContext.current
    val loggedInManagerNoPin = ManagerApprovalV145.canUseCurrentManagerSession(currentContext)
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        AsPanel(Modifier.width(520.dp).height(430.dp)) {
            Text("各種設定", fontSize = 31.sp, fontWeight = FontWeight.Bold, color = AsNavy)
            Spacer(Modifier.height(8.dp))
            Text("責任者認証", fontSize = 21.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(20.dp))
            if (!loggedInManagerNoPin) {
                OutlinedTextField(
                    value = pin,
                    onValueChange = { pin = it.filter(Char::isDigit).take(8) },
                    label = { Text("責任者PIN") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            if (message != null) {
                Spacer(Modifier.height(10.dp))
                Text(message.orEmpty(), color = AsDanger, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.weight(1f))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedButton(onClick = onClose, modifier = Modifier.weight(1f).height(56.dp)) {
                    Text("閉じる")
                }
                Button(
                    onClick = {
                        if (onVerify(pin)) {
                            pin = ""
                            message = null
                        } else {
                            message = "責任者PINが違います"
                        }
                    },
                    modifier = Modifier.weight(1f).height(56.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = AsBlue),
                ) { Text(if (loggedInManagerNoPin) "設定を開く" else "認証", fontWeight = FontWeight.Bold) }
            }
        }
    }
}

@Composable
private fun AdminMenuScreen(
    operatorCount: Int,
    printer: PrinterConfiguration,
    backupHasError: Boolean,
    driveSyncHasError: Boolean,
    actorName: String,
    onInitialReleaseSettings: () -> Unit,
    onOperators: () -> Unit,
    onPrinter: () -> Unit,
    onCatalog: () -> Unit,
    onTaxInvoice: () -> Unit,
    onReceiptSettings: () -> Unit,
    onCustomerDisplay: () -> Unit,
    onPrinterTools: () -> Unit,
    onCrashReport: () -> Unit,
    onAppUpdate: () -> Unit,
    onDataProtection: () -> Unit,
    onSync: () -> Unit,
    onSecurity: () -> Unit,
    onAudit: () -> Unit,
    onLock: () -> Unit,
    onClose: () -> Unit,
) {
    val context = LocalContext.current
    var query by rememberSaveable { mutableStateOf("") }
    var showOther by rememberSaveable { mutableStateOf(false) }
    var showSearch by rememberSaveable { mutableStateOf(false) }
    val menuLaunchGateV211 = remember { SettingsLaunchGateV211() }
    fun backToSettingsHome() {
        if (showSearch) {
            query = ""
            showSearch = false
        } else {
            showOther = false
        }
    }
    BackHandler(enabled = showOther || showSearch) { backToSettingsHome() }
    val settingIssues = listOfNotNull(
        if (operatorCount <= 0) "担当者" else null,
        if (printer.enabled && !printer.usable) "プリンター" else null,
        if (backupHasError) "バックアップ" else null,
        if (driveSyncHasError) "同期" else null,
    )
    val settingIssueCount = settingIssues.size

    val dailyEntries = listOf(
        AdminMenuEntryV136(
            title = "店舗・レジ設定",
            description = "店舗基本、販売操作、営業日・精算、端末・初期設定",
            searchTerms = "店舗・レジ設定  SCR-691～695 店舗 レジ 販売操作 営業日 精算 端末 アプリ 初期設定 SCR-691 SCR-692 SCR-693 SCR-694 SCR-695",
            background = AsPaleBlue,
            onClick = onInitialReleaseSettings,
        ),
        AdminMenuEntryV136(
            title = "担当者・権限",
            description = "担当者登録、停止、並び順、権限",
            searchTerms = "担当者 権限 PIN ロール 責任者",
            background = AsPaleBlue,
            onClick = onOperators,
        ),
        AdminMenuEntryV136(
            title = "商品設定",
            description = "商品、部門、税区分、価格改定",
            searchTerms = "商品 部門 グループ 税区分 価格 バーコード",
            background = Color(0xFFE8F0FC),
            onClick = onCatalog,
        ),
        AdminMenuEntryV136(
            title = "税・支払設定",
            description = "税・インボイス、現金、カード、電子マネー、QR、商品券、掛売",
            searchTerms = "税 税区分 インボイス 適格請求書 内税 外税 支払 現金 カード 電子マネー QR 商品券 掛売 複合支払 SCR-630 SCR-630A SCR-630B",
            background = Color(0xFFF3ECFA),
            onClick = onTaxInvoice,
        ),
        AdminMenuEntryV136(
            title = "レシート設定",
            description = "自動発行、文書別設定、店名スタンプ、58/80mmプレビュー",
            searchTerms = "レシート 領収書 印字 文書別 自動発行 部数 ヘッダ フッタ 店名スタンプ ロゴ 58mm 80mm SCR-640",
            background = Color(0xFFFFF3E5),
            onClick = onReceiptSettings,
        ),
        AdminMenuEntryV136(
            title = "周辺機器設定",
            description = "プリンター、IP、用紙幅、カッター、ドロア",
            searchTerms = "プリンター 周辺機器 紙幅 58mm 80mm カッター ドロア IP SCR-660",
            background = AsPaleGreen,
            onClick = onPrinter,
        ),
        AdminMenuEntryV136(
            title = "顧客表示",
            description = "つぐレジ CDの接続と表示設定",
            searchTerms = "顧客表示 Customer Display CD 接続 ペアリング",
            background = Color(0xFFEDEBFA),
            onClick = onCustomerDisplay,
        ),
        AdminMenuEntryV136(
            title = "アプリ更新",
            description = "最新版の確認・インストール",
            searchTerms = "アプリ 更新 バージョン APK",
            background = AsPaleBlue,
            onClick = onAppUpdate,
        ),
    )
    val maintenanceEntries = listOfNotNull(
        AdminMenuEntryV136(
            title = "データ保全",
            description = "整合性診断、バックアップ、復元",
            searchTerms = "バックアップ 復元 DB 整合性 診断 データ",
            background = Color(0xFFE8F3EE),
            onClick = onDataProtection,
        ),
        AdminMenuEntryV136(
            title = "Google Drive・同期",
            description = "初期設定、アカウント、送信状況、診断",
            searchTerms = "Google Drive 同期 未送信 送信 再送 アカウント",
            background = Color(0xFFE8F0FC),
            onClick = onSync,
        ),
        AdminMenuEntryV136(
            title = "保守・診断",
            description = "プリンター診断、印刷キュー、検証、試験履歴",
            searchTerms = "プリンター 保守 診断 印刷 キュー テスト 試験",
            background = Color(0xFFE5F3FA),
            onClick = onPrinterTools,
        ),
        if (CrashReportRuntimeV138.hasPending(context)) AdminMenuEntryV136(
            title = "障害レポート",
            description = "前回の障害情報を共有",
            searchTerms = "障害 レポート クラッシュ エラー 共有",
            background = AsPaleYellow,
            onClick = onCrashReport,
        ) else null,
        AdminMenuEntryV136(
            title = "監査ログ",
            description = "設定、返品、精算、入出金を確認",
            searchTerms = "監査 ログ 履歴 返品 精算 入出金 設定変更",
            background = Color(0xFFF0EAF8),
            onClick = onAudit,
        ),
        AdminMenuEntryV136(
            title = "責任者PIN",
            description = "責任者PINを安全に更新",
            searchTerms = "責任者 PIN セキュリティ 再認証",
            background = AsPaleYellow,
            onClick = onSecurity,
        ),
    )

    val otherEntry = AdminMenuEntryV136(
        title = "その他",
        description = "",
        searchTerms = "",
        background = Color(0xFFE7EDF3),
        onClick = { showOther = true },
    )
    val visibleEntries = when {
        showSearch -> (dailyEntries + maintenanceEntries).filter {
            settingsMenuMatchesV136(query, it.title, it.description, it.searchTerms)
        }
        showOther -> maintenanceEntries
        else -> dailyEntries + otherEntry
    }

    Column(Modifier.fillMaxSize()) {
        if (showOther || showSearch) {
            AsHeader("SCR-690", if (showSearch) "設定検索" else "その他の設定", actorName,
                onBack = { backToSettingsHome() },
                action = {
                    if (!showSearch) OutlinedButton(
                        onClick = { showSearch = true },
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = Color.Transparent, contentColor = Color.White,
                        ),
                        border = BorderStroke(1.dp, Color.White),
                    ) { Text("検索", color = Color.White) }
                },
            )
        } else {
            AsHeader("SCR-690", "各種設定", actorName, onBack = onClose, action = {
                OutlinedButton(
                    onClick = onLock,
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = Color.Transparent, contentColor = Color.White,
                    ),
                    border = BorderStroke(1.dp, Color.White),
                ) { Text("ロック", color = Color.White) }
            })
        }
        BoxWithConstraints(Modifier.weight(1f).fillMaxWidth().padding(10.dp)) {
            val columns = SettingsHomeLayoutV198.columns(maxWidth.value)
            val tileHeight = SettingsHomeLayoutV198.tileHeight(maxHeight.value, columns).dp
            Column(Modifier.fillMaxSize()) {
                if (settingIssueCount > 0 && !showSearch) {
                    Text(
                        "要確認：" + settingIssues.joinToString("・"),
                        color = AsDanger,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(bottom = 6.dp),
                    )
                }
                if (showSearch) {
                    OutlinedTextField(
                        value = query,
                        onValueChange = { query = it.take(40) },
                        label = { Text("設定を検索") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Spacer(Modifier.height(8.dp))
                }
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(visibleEntries.chunked(columns)) { rowEntries ->
                        Row(
                            Modifier.fillMaxWidth().heightIn(min = tileHeight).height(tileHeight),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            rowEntries.forEach { entry ->
                                AsMenuTile(
                                    entry.title,
                                    entry.description,
                                    entry.background,
                                    Modifier.weight(1f),
                                    { if (menuLaunchGateV211.tryEnter(android.os.SystemClock.elapsedRealtime())) entry.onClick() },
                                )
                            }
                            repeat(columns - rowEntries.size) {
                                Spacer(Modifier.weight(1f))
                            }
                        }
                    }
                    if (visibleEntries.isEmpty()) {
                        item {
                            Text("該当する設定はありません", modifier = Modifier.padding(16.dp), color = AsNavy)
                        }
                    }
                }
            }
        }
    }
}

internal object SettingsHomeLayoutV198 {
    fun columns(widthDp: Float): Int = when {
        widthDp < 420f -> 1
        widthDp < 600f -> 2
        else -> 3
    }

    // 9 home tiles. Fit three rows when possible, otherwise scroll with
    // accessible touch targets. Width, not IME height, determines columns.
    fun tileHeight(heightDp: Float, columns: Int): Float {
        val rows = (9 + columns - 1) / columns
        return ((heightDp - (rows - 1) * 8f - 12f) / rows).coerceIn(64f, 112f)
    }
}

internal fun settingsMenuMatchesV136(query: String, vararg texts: String): Boolean {
    val normalized = query.trim().lowercase(Locale.JAPAN)
    if (normalized.isBlank()) return true
    return texts.any { it.lowercase(Locale.JAPAN).contains(normalized) }
}

@Composable
private fun OperatorMasterScreen(
    store: AdminSettingsStore,
    actorName: String,
    onBack: () -> Unit,
) {
    var revision by remember { mutableStateOf(0) }
    val operators = remember(revision) { store.listOperators() }
    var selectedId by remember { mutableStateOf<Long?>(operators.firstOrNull()?.id) }
    val selected = operators.firstOrNull { it.id == selectedId }
    var code by remember { mutableStateOf("") }
    var name by remember { mutableStateOf("") }
    var role by remember { mutableStateOf(OperatorRole.CASHIER) }
    var enabled by remember { mutableStateOf(true) }
    var pin by remember { mutableStateOf("") }
    var pinRequired by remember { mutableStateOf(true) }
    var permissions by remember { mutableStateOf(OperatorPermissionPolicy.defaults(OperatorRole.CASHIER)) }
    var message by remember { mutableStateOf<String?>(null) }
    var showPermissionsV150 by remember { mutableStateOf(false) }
    var newOperatorRevisionV207 by remember { mutableStateOf(0) }
    fun operatorDraftV212(): List<Any?> = listOf(code, name, role, enabled, pinRequired, permissions)
    var savedOperatorV212 by remember { mutableStateOf<List<Any?>?>(null) }
    val operatorDirtyV212 = pin.isNotBlank() || (savedOperatorV212 != null && operatorDraftV212() != savedOperatorV212)
    val protectOperatorV212 = rememberDraftTransitionV212(operatorDirtyV212)

    LaunchedEffect(selected?.id, selected?.updatedAt, newOperatorRevisionV207) {
        if (selected == null) {
            code = ""
            name = ""
            role = OperatorRole.CASHIER
            enabled = true
            pin = ""
            pinRequired = true
            permissions = OperatorPermissionPolicy.defaults(role)
        } else {
            code = selected.code
            name = selected.name
            role = selected.role
            enabled = selected.enabled
            pin = ""
            pinRequired = selected.pinRequired
            permissions = selected.permissions
        }
        savedOperatorV212 = operatorDraftV212()
    }

    Column(Modifier.fillMaxSize()) {
        AsHeader("SCR-650", "担当者・権限マスター", "有効 ${operators.count { it.enabled }}名", onBack = {
            if (showPermissionsV150) showPermissionsV150 = false else protectOperatorV212(onBack)
        }, action = {
            OutlinedButton(
                onClick = { showPermissionsV150 = !showPermissionsV150 },
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = Color.White,
                    contentColor = AsNavy,
                ),
            ) { Text(if (showPermissionsV150) "担当者の編集" else "権限の詳細", color = AsNavy) }
        })
        Row(Modifier.weight(1f).padding(16.dp), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            if (!showPermissionsV150) {
            AsPanel(Modifier.weight(0.9f).fillMaxHeight()) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text("担当者一覧", fontSize = 23.sp, fontWeight = FontWeight.Bold, color = AsNavy)
                    Spacer(Modifier.weight(1f))
                    Button(
                        onClick = { protectOperatorV212 { selectedId = null; message = null; newOperatorRevisionV207++ } },
                        colors = ButtonDefaults.buttonColors(containerColor = AsBlue),
                    ) { Text("新規") }
                }
                Spacer(Modifier.height(8.dp))
                LazyColumn(Modifier.weight(1f)) {
                    items(operators, key = { it.id }) { operator ->
                        val selectedRow = operator.id == selectedId
                        Column(
                            Modifier
                                .fillMaxWidth()
                                .background(if (selectedRow) AsPaleBlue else Color.Transparent)
                                .clickable { if (selectedId != operator.id) protectOperatorV212 { selectedId = operator.id; message = null } }
                                .padding(horizontal = 10.dp, vertical = 10.dp),
                        ) {
                            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                Text(operator.name, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                                Spacer(Modifier.weight(1f))
                                Text(operator.role.displayName, color = AsNavy)
                            }
                            Text("${operator.code} / ${if (operator.enabled) "有効" else "停止"}", color = if (operator.enabled) AsGreen else AsDanger)
                        }
                    }
                }
                if (selected != null) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = { store.moveOperator(selected.id, -1, actorName); revision++ },
                            enabled = !operatorDirtyV212,
                            modifier = Modifier.weight(1f),
                        ) { Text("上へ") }
                        OutlinedButton(
                            onClick = { store.moveOperator(selected.id, 1, actorName); revision++ },
                            enabled = !operatorDirtyV212,
                            modifier = Modifier.weight(1f),
                        ) { Text("下へ") }
                    }
                }
            }

            AsPanel(Modifier.weight(1.1f).fillMaxHeight()) {
                Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState())) {
                Text(if (selected == null) "担当者を追加" else "担当者を編集", fontSize = 19.sp, fontWeight = FontWeight.Bold, color = AsNavy)
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(code, { code = it.uppercase().take(20) }, label = { Text("担当者コード") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(6.dp))
                OutlinedTextField(name, { name = it.take(30) }, label = { Text("表示名") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(8.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AsChoiceButton("担当者", role == OperatorRole.CASHIER, Modifier.weight(1f)) {
                        if (role != OperatorRole.CASHIER) {
                            role = OperatorRole.CASHIER
                            permissions = OperatorPermissionPolicy.defaults(role)
                        }
                    }
                    AsChoiceButton("責任者", role == OperatorRole.MANAGER, Modifier.weight(1f)) {
                        if (role != OperatorRole.MANAGER) {
                            role = OperatorRole.MANAGER
                            pinRequired = true
                            permissions = OperatorPermissionPolicy.defaults(role)
                        }
                    }
                }
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = enabled, onCheckedChange = { enabled = it })
                    Text("有効")
                }
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(
                        checked = pinRequired,
                        enabled = true,
                        onCheckedChange = { pinRequired = it },
                    )
                    Text("ログイン時にPINを使う", fontWeight = FontWeight.Medium)
                }
                if (pinRequired) {
                    OutlinedTextField(
                        value = pin,
                        onValueChange = { pin = it.filter(Char::isDigit).take(8) },
                        label = { Text(if (selected == null || selected.pinRequired == false) "PIN（4～8桁）" else "PIN変更") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                }
                Spacer(Modifier.height(6.dp))
                Button(
                    onClick = {
                        val result = runCatching {
                            store.saveOperator(
                                selected?.id, code, name, role, enabled,
                                pin.takeIf { pinRequired && it.isNotBlank() },
                                permissions, actorName, pinRequired = pinRequired,
                            )
                        }
                        message = result.fold(
                            onSuccess = { "保存しました（ID $it）" },
                            onFailure = { it.message ?: "保存に失敗しました" },
                        )
                        if (result.isSuccess) {
                            revision++
                            selectedId = result.getOrNull()
                            pin = ""
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = AsBlue),
                ) { Text("保存", fontWeight = FontWeight.Bold) }
                if (operatorDirtyV212) Text("未保存の変更があります", color = AsDanger)
                if (message != null && !operatorDirtyV212) {
                    Spacer(Modifier.height(8.dp))
                    Text(message.orEmpty(), color = resultColor(message.orEmpty()))
                } else if (message != null && !message.orEmpty().startsWith("保存しました")) {
                    Text(message.orEmpty(), color = AsDanger)
                }
            }

            }
            if (showPermissionsV150) AsPanel(Modifier.fillMaxSize()) {
                Text("権限", fontSize = 23.sp, fontWeight = FontWeight.Bold, color = AsNavy)
                Spacer(Modifier.height(6.dp))
                Text(name.ifBlank { "新規担当者" }, fontWeight = FontWeight.Bold, color = AsNavy)
                Text("変更後は「担当者の編集」で保存してください。", color = AsNavy)
                Spacer(Modifier.height(8.dp))
                Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
                    RegisterPermissionCompatibilityV026.selectablePermissions.forEach { permission ->
                        Row(
                            Modifier.fillMaxWidth().clickable {
                                permissions = if (permission in permissions) permissions - permission else permissions + permission
                            },
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Checkbox(
                                checked = permission in permissions,
                                onCheckedChange = { checked ->
                                    permissions = if (checked) permissions + permission else permissions - permission
                                },
                            )
                            Column {
                                Text(permission.displayName, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
                Button(onClick = { showPermissionsV150 = false },
                    modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = AsBlue),
                ) { Text("担当者の編集へ戻る（未保存）", fontWeight = FontWeight.Bold) }
            }
        }
    }
}

@Composable
private fun PrinterSettingsScreen(
    store: AdminSettingsStore,
    actorName: String,
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    val profileStore = remember(context) { PrinterProfileStoreV136(context.applicationContext) }
    DisposableEffect(profileStore) {
        onDispose { profileStore.close() }
    }
    var profiles by remember { mutableStateOf(profileStore.list()) }
    var routes by remember { mutableStateOf(profileStore.routes()) }
    val initial = remember {
        val defaultId = profileStore.defaultPrinterId(DocumentPrintKindV136.SALE_RECEIPT)
        defaultId?.let(profileStore::load) ?: profiles.firstOrNull() ?: store.loadPrinterConfiguration()
    }
    var selectedPrinterId by remember { mutableStateOf(initial.printerId) }
    var name by remember { mutableStateOf(initial.name) }
    var host by remember { mutableStateOf(initial.host) }
    var port by remember { mutableStateOf(initial.port.toString()) }
    var connectionType by remember { mutableStateOf(initial.connectionType) }
    var usbDeviceName by remember { mutableStateOf(initial.usbDeviceName) }
    var bluetoothAddress by remember { mutableStateOf(initial.bluetoothAddress) }
    var paperWidth by remember { mutableStateOf(initial.paperWidthMm) }
    var printableDotWidth by remember { mutableStateOf(initial.printableDotWidth.toString()) }
    var feedLines by remember { mutableStateOf(initial.feedLines.toString()) }
    var timeout by remember { mutableStateOf(initial.timeoutMillis.toString()) }
    var enabled by remember { mutableStateOf(initial.enabled) }
    var receiptAutoPrint by remember { mutableStateOf(initial.receiptAutoPrintEnabled) }
    var profile by remember { mutableStateOf(initial.profile) }
    var cutMode by remember { mutableStateOf(initial.cutMode) }
    var drawerEnabled by remember { mutableStateOf(initial.drawerEnabled) }
    var drawerOpenOnCash by remember { mutableStateOf(initial.drawerOpenOnCashSale) }
    var drawerOpenOnCashRefund by remember { mutableStateOf(initial.drawerOpenOnCashRefund) }
    var drawerOpenOnCashMovement by remember { mutableStateOf(initial.drawerOpenOnCashMovement) }
    var drawerOpenOnExchange by remember { mutableStateOf(initial.drawerOpenOnExchange) }
    var drawerPort by remember { mutableStateOf(initial.drawerPort) }
    var drawerOnMillis by remember { mutableStateOf(initial.drawerOnMillis.toString()) }
    var drawerOffMillis by remember { mutableStateOf(initial.drawerOffMillis.toString()) }
    var message by remember { mutableStateOf<String?>(null) }
    var testing by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val usbManager = remember(context) {
        context.applicationContext.getSystemService(Context.USB_SERVICE) as UsbManager
    }
    val bluetoothPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { granted ->
        message = if (granted) "Bluetooth接続を許可しました" else "Bluetooth接続権限が許可されませんでした"
    }
    val usbPermissionAction = remember(context) { "${context.packageName}.USB_PERMISSION_V136" }
    DisposableEffect(context, usbPermissionAction) {
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(receiverContext: Context?, intent: Intent?) {
                if (intent?.action != usbPermissionAction) return
                val granted = intent.getBooleanExtra(UsbManager.EXTRA_PERMISSION_GRANTED, false)
                message = if (granted) "USBプリンター接続を許可しました" else "USBプリンター接続が許可されませんでした"
            }
        }
        ContextCompat.registerReceiver(
            context,
            receiver,
            IntentFilter(usbPermissionAction),
            ContextCompat.RECEIVER_NOT_EXPORTED,
        )
        onDispose { runCatching { context.unregisterReceiver(receiver) } }
    }

    fun requestUsbPermission(deviceName: String) {
        val device = usbManager.deviceList.values.firstOrNull { it.deviceName == deviceName }
        if (device == null) {
            message = "選択したUSB機器が接続されていません"
            return
        }
        if (usbManager.hasPermission(device)) {
            message = "USBプリンター接続は許可済みです"
            return
        }
        val intent = Intent(usbPermissionAction).setPackage(context.packageName)
        val flags = PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        usbManager.requestPermission(device, PendingIntent.getBroadcast(context, 0, intent, flags))
    }

    fun currentConfiguration() = PrinterConfiguration(
        printerId = selectedPrinterId,
        name = name,
        host = host,
        port = port.toIntOrNull() ?: 0,
        connectionType = connectionType,
        usbDeviceName = usbDeviceName,
        bluetoothAddress = bluetoothAddress,
        paperWidthMm = paperWidth,
        printableDotWidth = printableDotWidth.toIntOrNull() ?: 0,
        feedLines = feedLines.toIntOrNull() ?: 0,
        timeoutMillis = timeout.toIntOrNull() ?: 0,
        enabled = enabled,
        receiptAutoPrintEnabled = receiptAutoPrint,
        profile = profile,
        cutMode = cutMode,
        drawerEnabled = drawerEnabled,
        drawerOpenOnCashSale = drawerOpenOnCash,
        drawerOpenOnCashRefund = drawerOpenOnCashRefund,
        drawerOpenOnCashMovement = drawerOpenOnCashMovement,
        drawerOpenOnExchange = drawerOpenOnExchange,
        drawerStandaloneEnabled = false,
        drawerOpenReasonRequired = true,
        drawerPort = drawerPort,
        drawerOnMillis = drawerOnMillis.toIntOrNull() ?: 0,
        drawerOffMillis = drawerOffMillis.toIntOrNull() ?: 0,
    )

    fun printerDraftV212(): List<Any?> = listOf(
        currentConfiguration(), port, printableDotWidth, feedLines, timeout, drawerOnMillis, drawerOffMillis,
    )
    var savedPrinterV212 by remember { mutableStateOf(printerDraftV212()) }

    fun loadProfile(configuration: PrinterConfiguration) {
        selectedPrinterId = configuration.printerId
        name = configuration.name
        host = configuration.host
        port = configuration.port.toString()
        connectionType = configuration.connectionType
        usbDeviceName = configuration.usbDeviceName
        bluetoothAddress = configuration.bluetoothAddress
        paperWidth = configuration.paperWidthMm
        printableDotWidth = configuration.printableDotWidth.toString()
        feedLines = configuration.feedLines.toString()
        timeout = configuration.timeoutMillis.toString()
        enabled = configuration.enabled
        receiptAutoPrint = configuration.receiptAutoPrintEnabled
        profile = configuration.profile
        cutMode = configuration.cutMode
        drawerEnabled = configuration.drawerEnabled
        drawerOpenOnCash = configuration.drawerOpenOnCashSale
        drawerOpenOnCashRefund = configuration.drawerOpenOnCashRefund
        drawerOpenOnCashMovement = configuration.drawerOpenOnCashMovement
        drawerOpenOnExchange = configuration.drawerOpenOnExchange
        drawerPort = configuration.drawerPort
        drawerOnMillis = configuration.drawerOnMillis.toString()
        drawerOffMillis = configuration.drawerOffMillis.toString()
        savedPrinterV212 = printerDraftV212()
    }

    fun refreshProfiles() {
        profiles = profileStore.list()
        routes = profileStore.routes()
    }

    fun selectPaper(widthMm: Int) {
        paperWidth = widthMm
        printableDotWidth = PrinterProfileContractV136.standardPrintableDotWidth(widthMm).toString()
    }

    fun executeTest(kind: String, action: suspend (PrinterConfiguration) -> Result<Unit>) {
        val config = currentConfiguration()
        testing = true
        message = "${kind}を実行しています…"
        scope.launch {
            val result = withContext(Dispatchers.IO) { runCatching { action(config).getOrThrow() } }
            message = result.fold(
                onSuccess = { "${kind}を送信しました" },
                onFailure = { "${kind}失敗：${it.message ?: it.javaClass.simpleName}" },
            )
            withContext(Dispatchers.IO) {
                if (kind == "ドロアテスト") {
                    runCatching { store.recordDrawerTest(config, result.isSuccess, message.orEmpty(), actorName) }
                } else {
                    runCatching { store.recordPrinterTest(config, result.isSuccess, message.orEmpty(), actorName) }
                }
            }
            testing = false
        }
    }

    var showRoutesV150 by remember { mutableStateOf(false) }
    var showPrinterDetailsV199 by remember { mutableStateOf(false) }
    var usbChoicesV208 by remember { mutableStateOf<List<android.hardware.usb.UsbDevice>>(emptyList()) }
    var deletePrinterV208 by remember { mutableStateOf<String?>(null) }
    val printerDirtyV212 = printerDraftV212() != savedPrinterV212 || profiles.none { it.printerId == selectedPrinterId }
    val protectPrinterV212 = rememberDraftTransitionV212(printerDirtyV212)
    if (usbChoicesV208.isNotEmpty()) {
        AlertDialog(
            onDismissRequest = { usbChoicesV208 = emptyList() },
            title = { Text("接続するUSB機器を選択") },
            text = {
                Column(Modifier.heightIn(max = 320.dp).verticalScroll(rememberScrollState())) {
                    usbChoicesV208.forEach { device ->
                        OutlinedButton(
                            onClick = {
                                usbDeviceName = device.deviceName
                                usbChoicesV208 = emptyList()
                                requestUsbPermission(device.deviceName)
                            },
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text("${device.productName ?: "USB機器"}\n${device.deviceName}")
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { usbChoicesV208 = emptyList() }) { Text("閉じる") } },
        )
    }
    deletePrinterV208?.let { targetId ->
        AlertDialog(
            onDismissRequest = { deletePrinterV208 = null },
            title = { Text("プリンターを削除しますか？") },
            text = { Text("${profiles.firstOrNull { it.printerId == targetId }?.name ?: targetId}\n削除後は文書の出力先が変更される場合があります。" + if (printerDirtyV212) "\n未保存の変更も破棄されます。" else "") },
            confirmButton = {
                Button(onClick = {
                    deletePrinterV208 = null
                    val result = runCatching {
                        require(profiles.any { it.printerId == targetId }) { "未保存のプリンターです" }
                        profileStore.delete(targetId, actorName)
                        refreshProfiles()
                        val next = profileStore.resolve(DocumentPrintKindV136.SALE_RECEIPT)
                            ?: profiles.firstOrNull()
                            ?: error("プリンターがありません")
                        loadProfile(next)
                        PrinterConfigurationRegistry.reload(context.applicationContext)
                    }
                    message = result.fold(
                        onSuccess = { "プリンターを削除し、既定出力先を再割当しました" },
                        onFailure = { it.message ?: "削除できませんでした" },
                    )
                }, colors = ButtonDefaults.buttonColors(containerColor = AsDanger)) { Text("削除する") }
            },
            dismissButton = { TextButton(onClick = { deletePrinterV208 = null }) { Text("やめる") } },
        )
    }
    Column(Modifier.fillMaxSize()) {
        AsHeader("SCR-660", "プリンター・ドロア設定", profile.displayName, onBack = {
            if (!testing) protectPrinterV212(onBack)
        })
        Row(Modifier.weight(1f).padding(16.dp), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            AsPanel(Modifier.fillMaxSize()) {
                Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
                    Text("登録プリンター", fontWeight = FontWeight.Bold, color = AsNavy)
                    profiles.forEach { candidate ->
                        OutlinedButton(
                            onClick = { if (candidate.printerId != selectedPrinterId) protectPrinterV212 { loadProfile(candidate); message = null } },
                            enabled = !testing,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(
                                if (candidate.printerId == selectedPrinterId) {
                                    "● ${candidate.name}  ${candidate.paperWidthMm}mm"
                                } else {
                                    "${candidate.name}  ${candidate.paperWidthMm}mm"
                                },
                            )
                        }
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = {
                                protectPrinterV212 {
                                    val draft = profileStore.createDraft()
                                    loadProfile(draft)
                                    message = "新しいプリンター設定を入力し、保存してください"
                                }
                            },
                            enabled = !testing,
                            modifier = Modifier.weight(1f),
                        ) { Text("プリンター追加") }
                        OutlinedButton(
                            onClick = { deletePrinterV208 = selectedPrinterId },
                            enabled = !testing && profiles.size > 1 && profiles.any { it.printerId == selectedPrinterId },
                            modifier = Modifier.weight(1f),
                        ) { Text("選択プリンター削除") }
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = enabled, onCheckedChange = { enabled = it })
                        Text("このプリンターを実印刷に使用")
                    }
                    OutlinedTextField(name, { name = it.take(40) }, label = { Text("プリンター名") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Spacer(Modifier.height(6.dp))
                    Text("接続方式", fontWeight = FontWeight.Bold, color = AsNavy)
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        PrinterConnectionTypeV136.entries.forEach { candidate ->
                            AsChoiceButton(
                                candidate.displayName,
                                connectionType == candidate,
                                Modifier.weight(1f),
                            ) { connectionType = candidate }
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    when (connectionType) {
                        PrinterConnectionTypeV136.TCP_9100 -> {
                            OutlinedTextField(host, { host = it.take(255) }, label = { Text("IPアドレス／ホスト名") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                            Spacer(Modifier.height(6.dp))
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(
                                    port,
                                    { port = it.filter(Char::isDigit).take(5) },
                                    label = { Text("ポート") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    singleLine = true,
                                    modifier = Modifier.weight(1f),
                                )
                                OutlinedTextField(
                                    timeout,
                                    { timeout = it.filter(Char::isDigit).take(5) },
                                    label = { Text("タイムアウトms") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    singleLine = true,
                                    modifier = Modifier.weight(1f),
                                )
                            }
                        }
                        PrinterConnectionTypeV136.USB -> {
                            OutlinedTextField(
                                usbDeviceName,
                                { usbDeviceName = it.take(255) },
                                label = { Text("USB機器名") },
                                supportingText = { Text("接続中のAndroid USB deviceNameを保存します") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth(),
                            )
                            Spacer(Modifier.height(4.dp))
                            OutlinedButton(
                                onClick = {
                                    val devices = usbManager.deviceList.values.sortedBy { it.deviceName }
                                    if (devices.isEmpty()) {
                                        message = "USBケーブルを確認し、もう一度選択してください"
                                    } else {
                                        usbChoicesV208 = devices
                                    }
                                },
                                modifier = Modifier.fillMaxWidth(),
                            ) { Text("接続中USB機器を選択・許可") }
                        }
                        PrinterConnectionTypeV136.BLUETOOTH -> {
                            OutlinedTextField(
                                bluetoothAddress,
                                { bluetoothAddress = it.uppercase().filter { c -> c.isDigit() || c in 'A'..'F' || c == ':' }.take(17) },
                                label = { Text("Bluetoothアドレス") },
                                supportingText = { Text("AA:BB:CC:DD:EE:FF") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth(),
                            )
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                                Spacer(Modifier.height(4.dp))
                                OutlinedButton(
                                    onClick = { bluetoothPermissionLauncher.launch(Manifest.permission.BLUETOOTH_CONNECT) },
                                    modifier = Modifier.fillMaxWidth(),
                                ) { Text("Bluetooth接続を許可") }
                            }
                        }
                    }
                    if (connectionType != PrinterConnectionTypeV136.TCP_9100) {
                        Spacer(Modifier.height(6.dp))
                        OutlinedTextField(
                            timeout,
                            { timeout = it.filter(Char::isDigit).take(5) },
                            label = { Text("タイムアウトms") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Text("プリンターの機種・メーカー", fontWeight = FontWeight.Bold, color = AsNavy)
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        PrinterProfile.entries.forEach { candidate ->
                            AsChoiceButton(
                                candidate.displayName.replace("（日本語）", ""),
                                profile == candidate,
                                Modifier.weight(1f),
                            ) { profile = candidate }
                        }
                    }
                    Text("用紙幅", fontWeight = FontWeight.Bold, color = AsNavy)
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        AsChoiceButton("58mm", paperWidth == 58, Modifier.weight(1f)) { selectPaper(58) }
                        AsChoiceButton("80mm", paperWidth == 80, Modifier.weight(1f)) { selectPaper(80) }
                    }
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = drawerEnabled, onCheckedChange = { drawerEnabled = it })
                        Text("プリンター接続ドロアを使用")
                    }
                    SimpleSettingsDetailsV199(showPrinterDetailsV199) { showPrinterDetailsV199 = !showPrinterDetailsV199 }
                    if (showPrinterDetailsV199) {
                    Text(profile.description, color = Color.Gray, fontSize = 13.sp)
                    OutlinedButton(
                        onClick = { showRoutesV150 = !showRoutesV150 },
                        modifier = Modifier.fillMaxWidth().height(50.dp),
                    ) { Text(if (showRoutesV150) "文書別出力先を閉じる" else "文書別出力先の詳細") }
                    if (showRoutesV150) {
                    Text("文書別の既定出力先", fontWeight = FontWeight.Bold, color = AsNavy)
                    Text(
                        "58mmと80mmを同時登録できます。文書ごとに送信先を選択してください。",
                        color = Color.Gray,
                        fontSize = 12.sp,
                    )
                    DocumentPrintKindV136.entries.forEach { kind ->
                        Text(kind.displayName, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        profiles.chunked(2).forEach { rowProfiles ->
                            Row(
                                Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                rowProfiles.forEach { candidate ->
                                    AsChoiceButton(
                                        candidate.name,
                                        routes[kind] == candidate.printerId,
                                        Modifier.weight(1f),
                                    ) {
                                        runCatching {
                                            profileStore.setDefault(kind, candidate.printerId, actorName)
                                            refreshProfiles()
                                            if (kind == DocumentPrintKindV136.SALE_RECEIPT) {
                                                PrinterConfigurationRegistry.reload(context.applicationContext)
                                            }
                                        }.onSuccess {
                                            message = "${kind.displayName}の出力先を${candidate.name}に変更しました"
                                        }.onFailure {
                                            message = it.message ?: "出力先を変更できませんでした"
                                        }
                                    }
                                }
                                if (rowProfiles.size == 1) Spacer(Modifier.weight(1f))
                            }
                        }
                    }

                    }
                    Spacer(Modifier.height(10.dp))
                    Spacer(Modifier.height(8.dp))
                    Text("レシート発行", fontWeight = FontWeight.Bold, color = AsNavy)
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = receiptAutoPrint, onCheckedChange = { receiptAutoPrint = it })
                        Column {
                            Text("会計確定時にレシートを自動発行")
                            Text("OFFでも売上一覧・会計完了から後レシート／再印字できます", color = Color.Gray, fontSize = 12.sp)
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    DocumentPrintSettingsPanelV136(receiptAutoPrintEnabled = receiptAutoPrint)
                    Spacer(Modifier.height(8.dp))
                    Text("印字幅・紙送り・カット", fontWeight = FontWeight.Bold, color = AsNavy)
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = printableDotWidth,
                            onValueChange = { printableDotWidth = it.filter(Char::isDigit).take(4) },
                            label = { Text("印字可能幅 dot") },
                            supportingText = {
                                Text(
                                    "標準: ${PrinterProfileContractV136.standardPrintableDotWidth(paperWidth)}dot。機種仕様に合わせて変更可",
                                )
                            },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                        )
                        OutlinedTextField(
                            value = feedLines,
                            onValueChange = { feedLines = it.filter(Char::isDigit).take(1) },
                            label = { Text("カット前紙送り行数") },
                            supportingText = { Text("${PrinterProfileContractV136.MIN_FEED_LINES}～${PrinterProfileContractV136.MAX_FEED_LINES}行") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                        )
                    }
                    Text(
                        "注意：紙幅とプリンター機種が一致しない場合、文字切れやカッター位置ずれが発生することがあります。保存後は4文書テスト印刷で確認してください。",
                        color = AsDanger,
                        fontSize = 12.sp,
                        lineHeight = 17.sp,
                    )
                    Spacer(Modifier.height(4.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        PrinterCutMode.entries.forEach { candidate ->
                            AsChoiceButton(candidate.displayName, cutMode == candidate, Modifier.weight(1f)) { cutMode = candidate }
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Text("キャッシュドロア", fontWeight = FontWeight.Bold, color = AsNavy)
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = drawerOpenOnCash, onCheckedChange = { drawerOpenOnCash = it }, enabled = drawerEnabled)
                        Text("現金会計")
                        Spacer(Modifier.width(12.dp))
                        Checkbox(checked = drawerOpenOnCashRefund, onCheckedChange = { drawerOpenOnCashRefund = it }, enabled = drawerEnabled)
                        Text("現金返金")
                    }
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = drawerOpenOnCashMovement, onCheckedChange = { drawerOpenOnCashMovement = it }, enabled = drawerEnabled)
                        Text("入金・出金")
                        Spacer(Modifier.width(12.dp))
                        Checkbox(checked = drawerOpenOnExchange, onCheckedChange = { drawerOpenOnExchange = it }, enabled = drawerEnabled)
                        Text("両替")
                    }
                    Text("単独開放は無効。開放は業務確定後に理由・担当者付きで監査記録します。", color = Color.Gray, fontSize = 12.sp)
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        AsChoiceButton("DK1", drawerPort == 0, Modifier.weight(1f)) { drawerPort = 0 }
                        AsChoiceButton("DK2", drawerPort == 1, Modifier.weight(1f)) { drawerPort = 1 }
                        OutlinedTextField(
                            drawerOnMillis,
                            { drawerOnMillis = it.filter(Char::isDigit).take(3) },
                            label = { Text("ON ms") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                        )
                        OutlinedTextField(
                            drawerOffMillis,
                            { drawerOffMillis = it.filter(Char::isDigit).take(3) },
                            label = { Text("OFF ms") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                        )
                    }
                    }
                }
                Spacer(Modifier.height(8.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = {
                            val config = currentConfiguration()
                            val duplicateTcpIds = profileStore.duplicateTcpPrinterIds(config)
                            val result = runCatching {
                                val saved = if (
                                    config.printerId == PrinterProfileContractV136.SINGLE_PRINTER_ID
                                ) {
                                    store.savePrinterConfiguration(config, actorName)
                                    profileStore.load(config.printerId)
                                        ?: error("保存後のプリンタープロファイルが見つかりません")
                                } else {
                                    profileStore.save(config, actorName)
                                }
                                refreshProfiles()
                                val reloaded = profileStore.load(saved.printerId)
                                    ?: error("プリンタープロファイルの保存後再読込に失敗しました")
                                require(
                                    reloaded.printableDotWidth == config.printableDotWidth &&
                                        reloaded.feedLines == config.feedLines &&
                                        reloaded.connectionType == config.connectionType &&
                                        reloaded.usbDeviceName == config.usbDeviceName.trim() &&
                                        reloaded.bluetoothAddress == config.bluetoothAddress.trim().uppercase()
                                ) {
                                    "プリンタープロファイルの保存後再読込に失敗しました"
                                }
                                reloaded
                            }
                            message = result.fold(
                                onSuccess = { reloaded ->
                                    loadProfile(reloaded)
                                    PrinterConfigurationRegistry.reload(context.applicationContext)
                                    if (duplicateTcpIds.isEmpty()) {
                                        "設定を保存し、再読込を確認しました"
                                    } else {
                                        "設定を保存しました。注意：同じIPの登録があります（${duplicateTcpIds.joinToString()}）"
                                    }
                                },
                                onFailure = { it.message ?: "保存に失敗しました" },
                            )
                        },
                        enabled = !testing,
                        modifier = Modifier.weight(1f).height(54.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = AsBlue),
                    ) { Text("保存", fontWeight = FontWeight.Bold) }
                    Button(
                        onClick = { executeTest("テスト印刷") { store.testPrinter(it) } },
                        enabled = !testing,
                        modifier = Modifier.weight(1f).height(54.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = AsGreen),
                    ) { Text("テスト印刷", fontWeight = FontWeight.Bold) }
                    if (showPrinterDetailsV199) Button(
                        onClick = { executeTest("4文書テスト印刷") { store.testFourDocuments(it) } },
                        enabled = !testing,
                        modifier = Modifier.weight(1f).height(54.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = AsGreen),
                    ) { Text("4文書テスト", fontWeight = FontWeight.Bold) }
                    if (drawerEnabled) Button(
                        onClick = { executeTest("ドロアテスト") { store.testDrawer(it, actorName) } },
                        enabled = !testing && drawerEnabled,
                        modifier = Modifier.weight(1f).height(54.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = AsGreen),
                    ) { Text("ドロアを開く", fontWeight = FontWeight.Bold) }
                }
                if (message != null) {
                    Spacer(Modifier.height(6.dp))
                    Text(message.orEmpty(), color = resultColor(message.orEmpty()), fontWeight = FontWeight.Bold)
                }
            }


        }
    }
}

@Composable
private fun ManagerPinScreen(
    store: AdminSettingsStore,
    actorName: String,
    onPinChanged: () -> Unit,
    onBack: () -> Unit,
) {
    var currentPin by remember { mutableStateOf("") }
    var newPin by remember { mutableStateOf("") }
    var confirmation by remember { mutableStateOf("") }
    var message by remember { mutableStateOf<String?>(null) }

    Column(Modifier.fillMaxSize()) {
        AsHeader("SCR-650", "責任者PIN設定", "認証：$actorName", onBack = onBack)
        Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
            AsPanel(Modifier.width(600.dp).height(520.dp)) {
                Text("責任者PINを変更", fontSize = 27.sp, fontWeight = FontWeight.Bold, color = AsNavy)
                Spacer(Modifier.height(10.dp))
                Text("PINは平文保存せず、ランダムソルト付きPBKDF2-HMAC-SHA256で保存します。", color = Color.DarkGray)
                Spacer(Modifier.height(18.dp))
                AsPinField("現在のPIN", currentPin) { currentPin = it }
                Spacer(Modifier.height(8.dp))
                AsPinField("新しいPIN（4～8桁）", newPin) { newPin = it }
                Spacer(Modifier.height(8.dp))
                AsPinField("新しいPIN（確認）", confirmation) { confirmation = it }
                Spacer(Modifier.weight(1f))
                Button(
                    onClick = {
                        val result = runCatching {
                            require(newPin == confirmation) { "新しいPINと確認入力が一致しません" }
                            store.changeManagerPin(currentPin, newPin, actorName)
                        }
                        message = result.fold(
                            onSuccess = { "責任者PINを変更しました。新しいPINで再認証してください" },
                            onFailure = { it.message ?: "PIN変更に失敗しました" },
                        )
                        if (result.isSuccess) {
                            currentPin = ""
                            newPin = ""
                            confirmation = ""
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(58.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = AsBlue),
                ) { Text("PINを変更", fontWeight = FontWeight.Bold) }
                if (message != null) {
                    Spacer(Modifier.height(10.dp))
                    Text(message.orEmpty(), color = resultColor(message.orEmpty()), fontWeight = FontWeight.Bold)
                }
                if (message?.contains("変更しました") == true) {
                    Spacer(Modifier.height(8.dp))
                    OutlinedButton(onClick = onPinChanged, modifier = Modifier.fillMaxWidth().height(52.dp)) {
                        Text("再認証へ")
                    }
                }
            }
        }
    }
}

@Composable
private fun AuditLogScreen(
    store: AdminSettingsStore,
    onBack: () -> Unit,
) {
    var query by remember { mutableStateOf("") }
    var revision by remember { mutableStateOf(0) }
    val logs = remember(query, revision) { store.listAuditLogs(query = query) }

    Column(Modifier.fillMaxSize()) {
        AsHeader("SCR-680", "監査ログ", "${logs.size}件表示", onBack = onBack)
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it.take(80) },
                label = { Text("イベント・内容・担当者で検索") },
                singleLine = true,
                modifier = Modifier.weight(1f),
            )
            OutlinedButton(onClick = { revision++ }, modifier = Modifier.width(150.dp).height(56.dp)) { Text("更新") }
        }
        AsPanel(Modifier.weight(1f).fillMaxWidth().padding(horizontal = 18.dp)) {
            if (logs.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Text("該当する監査ログはありません", color = Color.Gray) }
            } else {
                LazyColumn {
                    items(logs, key = { it.id }) { log ->
                        Column(Modifier.fillMaxWidth().padding(horizontal = 6.dp, vertical = 9.dp)) {
                            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                Text(log.eventType, color = AsNavy, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                                Spacer(Modifier.weight(1f))
                                Text(asDateTime(log.createdAt), color = Color.Gray)
                            }
                            Text(log.detail)
                            Text("担当 ${log.operatorName} / Ref.${log.referenceId} / Log.${log.id}", color = Color.Gray, fontSize = 13.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AsPinField(label: String, value: String, onValueChange: (String) -> Unit) {
    OutlinedTextField(
        value = value,
        onValueChange = { onValueChange(it.filter(Char::isDigit).take(8)) },
        label = { Text(label) },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
        visualTransformation = PasswordVisualTransformation(),
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
    )
}

@Composable
private fun AsHeader(
    screenId: String,
    title: String,
    status: String,
    onBack: (() -> Unit)? = null,
    action: (@Composable () -> Unit)? = null,
) {
    RegisterTopBarV141(title = title, action = action, onBack = onBack)
}

@Composable
private fun AsPanel(modifier: Modifier = Modifier, content: @Composable Column.() -> Unit) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, AsBorder),
        shape = RoundedCornerShape(10.dp),
    ) {
        Column(Modifier.fillMaxSize().padding(18.dp), content = content)
    }
}

@Composable
private fun AsMenuTile(title: String, description: String, background: Color, modifier: Modifier, onClick: () -> Unit) {
    Card(
        modifier = modifier.fillMaxHeight().clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = background),
        shape = RoundedCornerShape(12.dp),
    ) {
        Column(
            Modifier.fillMaxSize().padding(12.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(title, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = AsNavy, textAlign = TextAlign.Center)
        }
    }
}

@Composable
private fun AsChoiceButton(label: String, selected: Boolean, modifier: Modifier, onClick: () -> Unit) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.height(48.dp),
        border = BorderStroke(if (selected) 3.dp else 1.dp, if (selected) AsDanger else AsBorder),
    ) { Text(label, fontWeight = FontWeight.Bold, color = AsNavy, textAlign = TextAlign.Center) }
}

@Composable
private fun AsValueRow(label: String, value: String) {
    Row(Modifier.fillMaxWidth().padding(vertical = 7.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(label, modifier = Modifier.weight(1f), color = Color.DarkGray)
        Text(value, fontSize = 18.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun AsFlowStep(number: String, text: String) {
    Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier.width(38.dp).height(38.dp).background(AsPaleBlue, RoundedCornerShape(19.dp)),
            contentAlignment = Alignment.Center,
        ) { Text(number, fontWeight = FontWeight.Bold, color = AsNavy) }
        Spacer(Modifier.width(12.dp))
        Text(text, fontSize = 17.sp, modifier = Modifier.weight(1f))
    }
}

@Composable
private fun AsBottomBar(label: String, onBack: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().height(72.dp).background(RegisterSecondaryActionBarColorV159).padding(horizontal = 18.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        OutlinedButton(onClick = onBack, modifier = Modifier.width(240.dp).fillMaxHeight()) {
            Text(label, fontWeight = FontWeight.Bold)
        }
    }
}

private fun resultColor(message: String): Color = if (
    message.contains("失敗") ||
    message.contains("違い") ||
    message.contains("入力") ||
    message.contains("一致しません") ||
    message.contains("できません")
) AsDanger else AsGreen

private fun asDateTime(epochMillis: Long): String =
    SimpleDateFormat("yyyy/MM/dd HH:mm:ss", Locale.JAPAN).format(Date(epochMillis))
