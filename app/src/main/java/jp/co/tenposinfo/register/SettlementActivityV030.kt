package jp.co.tenposinfo.register

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val SettlementNavyV030 = Color(0xFF173F6B)
private val SettlementBlueV030 = Color(0xFF1976B9)
private val SettlementBackgroundV030 = Color(0xFFF4F7FA)
private val SettlementBorderV030 = Color(0xFFD5DEE7)
private val SettlementDangerV030 = Color(0xFFC62828)
private val SettlementGreenV030 = Color(0xFF2E7D32)
private val SettlementPaleBlueV030 = Color(0xFFEAF3FA)

/** v0.30のレスポンシブX点検・Z精算画面。v1.35 REP-001/003を統合。 */
class SettlementActivityV030 : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        configureRegisterSystemBars(window)
        val reportType = runCatching {
            SettlementReportType.valueOf(intent.getStringExtra(EXTRA_REPORT_TYPE).orEmpty())
        }.getOrDefault(SettlementReportType.X_INSPECTION)
        setContent {
            RegisterSafeAreaV141 {
            MaterialTheme {
                SettlementRouteV030(reportType = reportType, onClose = { finish() })
            }
        
            }
        }
    }

    companion object {
        private const val EXTRA_REPORT_TYPE = "jp.co.tenposinfo.register.extra.SETTLEMENT_REPORT_TYPE"

        fun intent(context: Context, type: SettlementReportType): Intent =
            Intent(context, SettlementActivityV030::class.java)
                .putExtra(EXTRA_REPORT_TYPE, type.name)
    }
}

@Composable
private fun SettlementRouteV030(
    reportType: SettlementReportType,
    onClose: () -> Unit,
) {
    val context = LocalContext.current
    val appContext = context.applicationContext
    val store = remember { OperationsStore(appContext) }
    val secureStore = remember { SecureOperationsCoordinator(appContext, store) }
    var revision by remember { mutableIntStateOf(0) }
    var message by remember { mutableStateOf<String?>(null) }
    var operator by remember { mutableStateOf(OperatorSessionRegistry.current(appContext)) }

    DisposableEffect(Unit) {
        onDispose { store.close() }
    }

    val requiredPermission = when (reportType) {
        SettlementReportType.X_INSPECTION -> RegisterPermission.X_INSPECTION
        SettlementReportType.Z_SETTLEMENT -> RegisterPermission.Z_SETTLEMENT
    }
    val current = operator
    Surface(Modifier.fillMaxSize(), color = SettlementBackgroundV030) {
        if (current == null || !current.allows(requiredPermission)) {
            SettlementDeniedV030(requiredPermission, onClose)
            return@Surface
        }
        OperatorSessionRegistry.touch(appContext)
        @Suppress("UNUSED_VARIABLE") val refresh = revision
        val session = store.activeBusinessSession()
        val summary = store.dailySummary()
        val history = session?.let { store.recentSettlementsForSession(it.id, reportType) }.orEmpty()
        SettlementScreenV030(
            reportType = reportType,
            session = session,
            summary = summary,
            history = history,
            operatorName = current.name,
            message = message,
            onExecute = { actualCash, managerPin, pendingAcknowledged, backupFailureAcknowledged ->
                val result = runCatching {
                    secureStore.recordSettlement(
                        type = reportType,
                        actualCash = actualCash,
                        managerPin = managerPin,
                        pendingPrintsAcknowledged = pendingAcknowledged,
                        backupFailureAcknowledged = backupFailureAcknowledged,
                    )
                }
                message = result.fold(
                    onSuccess = {
                        if (reportType == SettlementReportType.Z_SETTLEMENT) {
                            "Z精算を保存し、営業を終了しました（No.$it）"
                        } else {
                            "X点検を保存しました（No.$it）"
                        }
                    },
                    onFailure = { it.message ?: "保存に失敗しました" },
                )
                if (result.isSuccess) revision++
                operator = OperatorSessionRegistry.current(appContext)
            },
            onClose = onClose,
        )
    }
}

@Composable
private fun SettlementScreenV030(
    reportType: SettlementReportType,
    session: BusinessSessionRecord?,
    summary: DailyOperationsSummary,
    history: List<SettlementRecord>,
    operatorName: String,
    message: String?,
    onExecute: (Long?, String, Boolean, Boolean) -> Unit,
    onClose: () -> Unit,
) {
    val context = LocalContext.current
    val metrics = rememberRegisterResponsiveMetrics()
    val isZ = reportType == SettlementReportType.Z_SETTLEMENT
    val pinFreeManagerApproved = ManagerApprovalV145.canUseCurrentManagerSession(context)
    val rep001Totals = SettlementReportingRuntimeV135.currentTotals(summary.businessSessionId)
    val taxBreakdown = SettlementTaxBreakdownRuntimeV135.current(summary.businessSessionId)
    var actualCash by remember { mutableStateOf("") }
    var managerPin by remember { mutableStateOf("") }
    var pendingAcknowledged by remember { mutableStateOf(false) }
    var backupFailureAcknowledged by remember { mutableStateOf(false) }
    var showConfirmation by remember { mutableStateOf(false) }
    var pdfMessage by remember { mutableStateOf<String?>(null) }
    var rightPanelV152 by remember { mutableStateOf(0) }
    val latestRecord = history.firstOrNull()
    val pdfLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument(SettlementPdfExportPolicyV135.MIME_TYPE),
    ) { uri ->
        if (uri != null) {
            val record = latestRecord
            pdfMessage = if (record == null) {
                "PDF保存対象の点検・精算履歴がありません"
            } else {
                runCatching { SettlementPdfExportV135.write(context, record.id, uri) }.fold(
                    onSuccess = { "PDFを保存しました（No.${record.id}）" },
                    onFailure = { it.message ?: "PDF保存に失敗しました" },
                )
            }
        }
    }
    val actual = actualCash.toLongOrNull()
    val previewActual = if (isZ) actual else actual ?: summary.expectedCash
    val variance = previewActual?.let { OperationsMath.variance(it, summary.expectedCash) }
    val preflight = if (isZ) {
        ZSettlementPreflightPolicy.evaluate(
            heldTickets = summary.heldTickets,
            pendingPrints = summary.pendingPrints,
            pendingPrintsAcknowledged = pendingAcknowledged,
            openCartItems = summary.openCartItems,
            incompletePayments = summary.incompletePayments,
            backupFailureMessage = summary.backupFailureMessage,
            actualCashEntered = actual != null,
            backupFailureAcknowledged = backupFailureAcknowledged,
        )
    } else {
        ZSettlementPreflightResult(true, summary.heldTickets, summary.pendingPrints, false, null)
    }

    if (showConfirmation && previewActual != null && variance != null) {
        RegisterModalV154(
            destructive = true,
            onDismissRequest = { showConfirmation = false },
            title = { Text("Z精算して営業を終了しますか？", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("営業日 ${summary.businessDate} / セッションNo.${summary.businessSessionId}")
                    Text("純売上 ${settlementYenV030(summary.netSales)}")
                    Text("客数 ${rep001Totals.guestCount}名 / 点数 ${rep001Totals.itemCount}点")
                    Text("現金実査 ${settlementYenV030(previewActual)} / 過不足 ${settlementSignedYenV030(variance)}")
                    preflight.items.forEach { Text("${it.category.displayName}: ${it.statusText}") }
                    Text("完了後、この営業セッションでは販売できません。", color = SettlementDangerV030, fontWeight = FontWeight.Bold)
                }
            },
            confirmButton = {
                RegisterModalConfirmV154(
                    label = "Z精算して営業終了",
                    destructive = true,
                    onClick = {
                        showConfirmation = false
                        onExecute(actual, managerPin, pendingAcknowledged, backupFailureAcknowledged)
                    },
                    enabled = (pinFreeManagerApproved || managerPin.isNotBlank()) && preflight.mayProceed,
                )
            },
            dismissButton = { RegisterModalCancelV154(onClick = { showConfirmation = false }) },
        )
    }

    Column(Modifier.fillMaxSize()) {
        SettlementHeaderV030(metrics, reportType, onClose)
        BoxWithConstraints(Modifier.weight(1f).fillMaxWidth()) {
            val compact = maxWidth < 700.dp
            val twoPane = maxWidth < 1_080.dp
            if (compact) {
                Column(
                    Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(metrics.screenPaddingDp.dp),
                    verticalArrangement = Arrangement.spacedBy(metrics.panelGapDp.dp),
                ) {
                    SettlementInputPanelV030(
                        Modifier.fillMaxWidth(), reportType, session, summary, operatorName,
                        actualCash, managerPin, pinFreeManagerApproved, pendingAcknowledged, backupFailureAcknowledged,
                        preflight, message,
                        { actualCash = it.filter(Char::isDigit).take(12) },
                        { managerPin = it.filter(Char::isDigit).take(8) },
                        { pendingAcknowledged = it },
                        { backupFailureAcknowledged = it },
                        { if (isZ) { if (preflight.mayProceed) showConfirmation = true } else onExecute(actual, "", false, false) },
                    )
                    SettlementPreviewPanelV030(
                        Modifier.fillMaxWidth(), summary, rep001Totals, taxBreakdown, previewActual, variance, preflight, isZ,
                    )
                    SettlementHistoryPanelV030(Modifier.fillMaxWidth().heightIn(min = 180.dp), history, pdfMessage)
                }
            } else if (twoPane) {
                Row(
                    Modifier.fillMaxSize().padding(metrics.screenPaddingDp.dp),
                    horizontalArrangement = Arrangement.spacedBy(metrics.panelGapDp.dp),
                ) {
                    SettlementInputPanelV030(
                        Modifier.weight(1f).fillMaxHeight(), reportType, session, summary, operatorName,
                        actualCash, managerPin, pinFreeManagerApproved, pendingAcknowledged, backupFailureAcknowledged,
                        preflight, message,
                        { actualCash = it.filter(Char::isDigit).take(12) },
                        { managerPin = it.filter(Char::isDigit).take(8) },
                        { pendingAcknowledged = it },
                        { backupFailureAcknowledged = it },
                        { if (isZ) { if (preflight.mayProceed) showConfirmation = true } else onExecute(actual, "", false, false) },
                        scrollPanel = true,
                    )
                    Column(Modifier.weight(1f).fillMaxHeight()) {
                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            OutlinedButton(
                                onClick = { rightPanelV152 = 0 },
                                modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                                border = BorderStroke(if (rightPanelV152 == 0) 2.dp else 1.dp, if (rightPanelV152 == 0) SettlementDangerV030 else SettlementBorderV030),
                            ) {
                                Text("プレビュー")
                            }
                            OutlinedButton(
                                onClick = { rightPanelV152 = 1 },
                                modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                                border = BorderStroke(if (rightPanelV152 == 1) 2.dp else 1.dp, if (rightPanelV152 == 1) SettlementDangerV030 else SettlementBorderV030),
                            ) {
                                Text("保存履歴")
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        if (rightPanelV152 == 0) {
                            SettlementPreviewPanelV030(
                                Modifier.weight(1f).fillMaxWidth(),
                                summary, rep001Totals, taxBreakdown, previewActual, variance, preflight, isZ,
                                scrollPanel = true,
                            )
                        } else {
                            SettlementHistoryPanelV030(Modifier.weight(1f).fillMaxWidth(), history, pdfMessage)
                        }
                    }
                }
            } else {
                Row(
                    Modifier.fillMaxSize().padding(metrics.screenPaddingDp.dp),
                    horizontalArrangement = Arrangement.spacedBy(metrics.panelGapDp.dp),
                ) {
                    SettlementInputPanelV030(
                        Modifier.weight(1.15f).fillMaxHeight(), reportType, session, summary, operatorName,
                        actualCash, managerPin, pinFreeManagerApproved, pendingAcknowledged, backupFailureAcknowledged,
                        preflight, message,
                        { actualCash = it.filter(Char::isDigit).take(12) },
                        { managerPin = it.filter(Char::isDigit).take(8) },
                        { pendingAcknowledged = it },
                        { backupFailureAcknowledged = it },
                        { if (isZ) { if (preflight.mayProceed) showConfirmation = true } else onExecute(actual, "", false, false) },
                    )
                    SettlementPreviewPanelV030(
                        Modifier.weight(0.9f).fillMaxHeight(), summary, rep001Totals, taxBreakdown, previewActual, variance, preflight, isZ,
                    )
                    SettlementHistoryPanelV030(Modifier.weight(1.05f).fillMaxHeight(), history, pdfMessage)
                }
            }
        }
        SettlementBottomV030(
            metrics = metrics,
            pdfEnabled = latestRecord != null,
            onPdfSave = {
                val record = latestRecord ?: return@SettlementBottomV030
                pdfMessage = null
                pdfLauncher.launch(SettlementPdfExportPolicyV135.fileName(record))
            },
            onClose = onClose,
        )
    }
}

@Composable
private fun SettlementInputPanelV030(
    modifier: Modifier,
    reportType: SettlementReportType,
    session: BusinessSessionRecord?,
    summary: DailyOperationsSummary,
    operatorName: String,
    actualCash: String,
    managerPin: String,
    pinFreeManagerApproved: Boolean,
    pendingAcknowledged: Boolean,
    backupFailureAcknowledged: Boolean,
    preflight: ZSettlementPreflightResult,
    message: String?,
    onActualCashChanged: (String) -> Unit,
    onManagerPinChanged: (String) -> Unit,
    onPendingAcknowledgedChanged: (Boolean) -> Unit,
    onBackupFailureAcknowledgedChanged: (Boolean) -> Unit,
    onExecute: () -> Unit,
    scrollPanel: Boolean = false,
) {
    val isZ = reportType == SettlementReportType.Z_SETTLEMENT
    val actualCashMaySubmit = SettlementActualCashSafetyV105.maySubmit(reportType, actualCash.toLongOrNull())
    var showAllPreflightV207 by remember { mutableStateOf(false) }
    SettlementPanelV030(modifier, scrollable = scrollPanel) {
        Text(
            if (isZ) "Z精算・営業終了" else "X点検",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = if (isZ) SettlementDangerV030 else SettlementNavyV030,
        )
        Spacer(Modifier.height(6.dp))
        Text(
            session?.let { "対象: ${it.businessDate} / セッションNo.${it.id}" } ?: "営業中のセッションがありません",
            color = if (session == null) SettlementDangerV030 else SettlementGreenV030,
            fontWeight = FontWeight.Bold,
        )
        Spacer(Modifier.height(10.dp))
        OutlinedTextField(
            value = actualCash,
            onValueChange = onActualCashChanged,
            label = { Text(if (isZ) "現金実査額（必須）" else "現金実査額（空欄は理論額）") },
            supportingText = {
                Text(
                    if (isZ) SettlementActualCashSafetyV105.Z_REQUIRED_MESSAGE
                    else "未入力ならレジの計算上の現金残高で点検します。",
                )
            },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(8.dp))
        Row(
            Modifier.fillMaxWidth().background(SettlementPaleBlueV030, RoundedCornerShape(8.dp)).padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("操作担当", color = Color.DarkGray)
            Spacer(Modifier.weight(1f))
            Text(operatorName, fontWeight = FontWeight.Bold, color = SettlementNavyV030)
        }
        if (isZ) {
            Spacer(Modifier.height(8.dp))
            if (pinFreeManagerApproved) {
                Text("責任者承認済み（PIN不要）", color = SettlementGreenV030, fontWeight = FontWeight.Bold)
            } else {
                OutlinedTextField(
                    value = managerPin,
                    onValueChange = onManagerPinChanged,
                    label = { Text("責任者PIN") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            Spacer(Modifier.height(8.dp))
            Text("精算前確認（REP-003）", fontWeight = FontWeight.Bold, color = SettlementNavyV030)
            if (preflight.items.none { it.active }) {
                Text("確認事項なし", color = SettlementGreenV030, fontWeight = FontWeight.Bold)
            }
            preflight.items.filter { it.active || showAllPreflightV207 }.forEach { item ->
                Text(
                    "${item.category.displayName}: ${item.statusText}（${item.continuation.displayName}）",
                    color = if (item.active) SettlementDangerV030 else SettlementGreenV030,
                )
                if (item.active && item.category == SettlementPreflightCategoryV135.PENDING_PRINT) {
                    Row(
                        Modifier.fillMaxWidth().clickable { onPendingAcknowledgedChanged(!pendingAcknowledged) },
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Checkbox(checked = pendingAcknowledged, onCheckedChange = onPendingAcknowledgedChanged)
                        Text("未印刷のまま精算することを責任者確認", color = SettlementDangerV030)
                    }
                }
                if (item.active && item.category == SettlementPreflightCategoryV135.BACKUP_FAILURE) {
                    Row(
                        Modifier.fillMaxWidth().clickable { onBackupFailureAcknowledgedChanged(!backupFailureAcknowledged) },
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Checkbox(checked = backupFailureAcknowledged, onCheckedChange = onBackupFailureAcknowledgedChanged)
                        Text("バックアップ失敗を確認して精算を継続", color = SettlementDangerV030)
                    }
                }
            }
            if (preflight.items.any { !it.active }) {
                TextButton(onClick = { showAllPreflightV207 = !showAllPreflightV207 }) {
                    Text(if (showAllPreflightV207) "詳細を閉じる" else "すべての確認項目")
                }
            }
            preflight.message?.let { Text(it, color = SettlementDangerV030, fontWeight = FontWeight.Bold) }
        }
        Spacer(Modifier.height(12.dp))
        Button(
            onClick = onExecute,
            enabled = session != null && actualCashMaySubmit && (!isZ || (!summary.settled && preflight.mayProceed)),
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
            colors = ButtonDefaults.buttonColors(containerColor = if (isZ) SettlementDangerV030 else SettlementBlueV030),
        ) {
            Text(when {
                session == null -> "営業開始が必要です"
                !actualCashMaySubmit -> "現金実査額を入力してください"
                isZ && summary.settled -> "精算済み"
                isZ && !preflight.mayProceed -> "精算前の確認が必要です"
                isZ -> "Z精算の確認へ"
                else -> "X点検を実行"
            }, fontWeight = FontWeight.Bold, maxLines = 2)
        }
        if (message != null) {
            Spacer(Modifier.height(8.dp))
            Text(
                message,
                color = if (message.contains("保存しました") || message.contains("終了しました")) SettlementGreenV030 else SettlementDangerV030,
                fontWeight = FontWeight.SemiBold,
            )
        }
    }
}

@Composable
private fun SettlementPreviewPanelV030(
    modifier: Modifier,
    summary: DailyOperationsSummary,
    rep001Totals: SettlementRep001TotalsV135,
    taxBreakdown: List<SettlementTaxRateBucketV135>,
    previewActual: Long?,
    variance: Long?,
    preflight: ZSettlementPreflightResult,
    isZ: Boolean,
    scrollPanel: Boolean = false,
) {
    val netTax = taxBreakdown.sumOf { it.taxAmountYen }
    val cashSales = summary.paymentTotals.firstOrNull { it.method == PaymentMethod.CASH.name }?.amount ?: 0L
    val nonCashSales = summary.paymentTotals.filterNot { it.method == PaymentMethod.CASH.name }.sumOf { it.amount }
    SettlementPanelV030(modifier, scrollable = scrollPanel) {
        Text("プレビュー", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = SettlementNavyV030)
        Spacer(Modifier.height(10.dp))
        SettlementAmountV030("営業セッション", if (summary.businessSessionId > 0) "No.${summary.businessSessionId}" else "未開始")
        SettlementAmountV030("営業日", summary.businessDate)
        SettlementAmountV030("売上総額", settlementYenV030(summary.salesGross))
        SettlementAmountV030("値引・割引", settlementYenV030(rep001Totals.discountTotalYen))
        SettlementAmountV030("消費税(返品反映後)", settlementSignedYenV030(netTax))
        SettlementAmountV030("返品・取消", "-${settlementYenV030(summary.reversalGross)}")
        SettlementAmountV030("純売上", settlementYenV030(summary.netSales), true)
        SettlementAmountV030("売上件数", "${summary.transactionCount}件")
        SettlementAmountV030("客数", "${rep001Totals.guestCount}名")
        SettlementAmountV030("点数", "${rep001Totals.itemCount}点")
        SettlementAmountV030("客単価", if (rep001Totals.guestCount > 0) settlementYenV030(summary.netSales / rep001Totals.guestCount) else "-")
        Spacer(Modifier.height(6.dp))
        Text("税率別", fontWeight = FontWeight.Bold, color = SettlementNavyV030)
        if (taxBreakdown.isEmpty()) {
            SettlementAmountV030("税対象", settlementYenV030(0))
        } else {
            taxBreakdown.forEach { bucket ->
                SettlementAmountV030("${bucket.label}額", settlementSignedYenV030(bucket.targetAmountYen))
                if (bucket.taxable) SettlementAmountV030("${bucket.ratePercent}%税額", settlementSignedYenV030(bucket.taxAmountYen))
            }
        }
        Spacer(Modifier.height(6.dp))
        SettlementAmountV030("現金売上", settlementSignedYenV030(cashSales))
        SettlementAmountV030("非現金売上", settlementSignedYenV030(nonCashSales))
        summary.paymentTotals.forEach { payment ->
            val label = runCatching { PaymentMethod.valueOf(payment.method).displayName }.getOrElse { payment.method }
            SettlementAmountV030(label, settlementSignedYenV030(payment.amount))
        }
        SettlementAmountV030("現金理論", settlementYenV030(summary.expectedCash))
        SettlementAmountV030("現金実査", previewActual?.let(::settlementYenV030) ?: "未入力")
        SettlementAmountV030("過不足", variance?.let(::settlementSignedYenV030) ?: "未計算", true)
        SettlementAmountV030("未会計保留伝票", "${summary.heldTickets}件")
        SettlementAmountV030("販売途中明細", "${summary.openCartItems}明細")
        SettlementAmountV030("未完了決済", "${summary.incompletePayments}件")
        SettlementAmountV030("未印刷", "${summary.pendingPrints}件")
        SettlementAmountV030("バックアップ", if (summary.backupFailureMessage == null) "問題なし" else "失敗")
        if (isZ) {
            Spacer(Modifier.height(8.dp))
            preflight.items.forEach {
                Text("${it.category.displayName}: ${it.statusText}", color = if (it.active) SettlementDangerV030 else SettlementGreenV030)
            }
        }
    }
}

@Composable
private fun SettlementHistoryPanelV030(
    modifier: Modifier,
    history: List<SettlementRecord>,
    pdfMessage: String?,
) {
    SettlementPanelV030(modifier) {
        Text("保存履歴", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = SettlementNavyV030)
        if (!pdfMessage.isNullOrBlank()) {
            Spacer(Modifier.height(6.dp))
            Text(
                pdfMessage,
                color = if (pdfMessage.contains("保存しました")) SettlementGreenV030 else SettlementDangerV030,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
            )
        }
        Spacer(Modifier.height(8.dp))
        if (history.isEmpty()) {
            Box(Modifier.fillMaxWidth().heightIn(min = 100.dp), contentAlignment = Alignment.Center) {
                Text("履歴はありません", color = Color.Gray)
            }
        } else {
            Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState())) {
                history.take(30).forEach { record ->
                    Column(Modifier.fillMaxWidth().padding(vertical = 7.dp)) {
                        Row(Modifier.fillMaxWidth()) {
                            Text(record.type.displayName, fontWeight = FontWeight.Bold, color = SettlementNavyV030)
                            Spacer(Modifier.weight(1f))
                            Text(settlementDateTimeV030(record.createdAt), color = Color.Gray)
                        }
                        Text("${record.businessDate}  セッションNo.${record.businessSessionId}")
                        Text("純売上 ${settlementYenV030(record.netSales)}  差異 ${settlementSignedYenV030(record.variance)}")
                        Text("担当 ${record.operatorName}", color = Color.Gray)
                    }
                }
            }
        }
    }
}

@Composable
private fun SettlementPanelV030(
    modifier: Modifier,
    scrollable: Boolean = false,
    content: @Composable ColumnScope.() -> Unit,
) {
    val metrics = rememberRegisterResponsiveMetrics()
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, SettlementBorderV030),
        shape = RoundedCornerShape(10.dp),
    ) {
        Column(
            Modifier.fillMaxSize().padding(metrics.cardPaddingDp.dp)
                .then(if (scrollable) Modifier.verticalScroll(rememberScrollState()) else Modifier),
            content = content,
        )
    }
}

@Composable
private fun SettlementAmountV030(label: String, value: String, emphasized: Boolean = false) {
    Row(Modifier.fillMaxWidth().padding(vertical = 5.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(
            label,
            modifier = Modifier.weight(1f),
            color = if (emphasized) SettlementNavyV030 else Color.DarkGray,
            fontWeight = if (emphasized) FontWeight.Bold else FontWeight.Normal,
        )
        Text(
            value,
            fontSize = if (emphasized) 20.sp else 16.sp,
            fontWeight = FontWeight.Bold,
            color = if (emphasized) SettlementNavyV030 else Color.Black,
        )
    }
}

@Composable
private fun SettlementHeaderV030(
    metrics: RegisterResponsiveMetrics,
    reportType: SettlementReportType,
    onClose: () -> Unit,
) {
    RegisterTopBarV141(
        title = if (reportType == SettlementReportType.Z_SETTLEMENT) "Z精算・営業終了" else "X点検",
        onBack = onClose,
    )
}

@Composable
private fun SettlementBottomV030(
    metrics: RegisterResponsiveMetrics,
    pdfEnabled: Boolean,
    onPdfSave: () -> Unit,
    onClose: () -> Unit,
) {
    Row(
        Modifier.fillMaxWidth().height(metrics.bottomBarHeightDp.dp).background(RegisterSecondaryActionBarColorV159)
            .padding(horizontal = metrics.screenPaddingDp.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(metrics.panelGapDp.dp),
    ) {
        Button(
            onClick = onPdfSave,
            enabled = pdfEnabled,
            modifier = Modifier.fillMaxWidth().fillMaxHeight(),
            colors = ButtonDefaults.buttonColors(containerColor = SettlementBlueV030),
        ) {
            Text("最新の保存履歴をPDF保存", fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun SettlementDeniedV030(permission: RegisterPermission, onClose: () -> Unit) {
    Column(
        Modifier.fillMaxSize().padding(32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text("${permission.displayName}を利用できません", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = SettlementDangerV030)
        Spacer(Modifier.height(12.dp))
        Text("権限がないか、ログインセッションが失効しています。")
        Spacer(Modifier.height(24.dp))
        Button(onClick = onClose, modifier = Modifier.heightIn(min = 48.dp)) { Text("閉じる") }
    }
}

private fun settlementYenV030(value: Long): String = NumberFormat.getCurrencyInstance(Locale.JAPAN).format(value)

private fun settlementSignedYenV030(value: Long): String = when {
    value > 0 -> "+${settlementYenV030(value)}"
    value < 0 -> "-${settlementYenV030(-value)}"
    else -> settlementYenV030(0)
}

private fun settlementDateTimeV030(epochMillis: Long): String =
    SimpleDateFormat("MM/dd HH:mm", Locale.JAPAN).format(Date(epochMillis))
