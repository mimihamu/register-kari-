package jp.co.tenposinfo.register

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.TextButton
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.NumberFormat
import java.util.Locale

private val Uc08Navy = Color(0xFF173F6B)
private val Uc08Blue = Color(0xFF1976B9)
private val Uc08PaleBlue = Color(0xFFEAF3FA)
private val Uc08Danger = Color(0xFFC62828)
private val Uc08Warning = Color(0xFFFFE0B2)
private val Uc08Border = Color(0xFFD5DEE7)

/**
 * UC-08 payment screen overload.
 *
 * RegisterApp owns a SnapshotStateList cart, so this overload is more specific than the legacy
 * List<CartItem> overload in MainActivity.kt. Keeping the v1.35 payment closure isolated avoids
 * destabilising the large cumulative screen source while exposing every initial-release tender.
 */
@Composable
internal fun PaymentScreen(
    items: SnapshotStateList<CartItem>,
    state: PaymentState,
    completing: Boolean,
    externalMessage: String?,
    pendingExternalV188: ExternalTenderPendingV188?,
    onStartExternalV188: (PaymentState) -> Boolean,
    onResolveExternalV188: (ExternalTenderResolutionV188) -> Boolean,
    onStateChange: (PaymentState) -> Unit,
    onCancelAllocation: (Int, Boolean) -> Boolean,
    onBack: () -> Unit,
    onComplete: () -> Unit,
) {
    val summary = TaxEngine.calculate(items)
    val remaining = state.remaining(summary.grossAmount)
    val context = LocalContext.current
    val mixedPolicy = remember { TaxInvoiceSettingsStore(context.applicationContext).load().mixedTaxPolicy }
    val paymentSettings = remember { PaymentSettingsStoreV136(context.applicationContext).load() }
    val enabledNonCashMethods = remember(paymentSettings) {
        paymentSettings.enabledMethods().filter { it != PaymentMethod.CASH }
    }
    var input by remember { mutableStateOf("") }
    var paymentPadOpenV179 by remember { mutableStateOf(false) }
    androidx.compose.runtime.LaunchedEffect(completing, remaining) {
        if (!RegisterPaymentInputSafetyV180.canEditTender(remaining, completing)) {
            paymentPadOpenV179 = false
        }
    }
    var operationMessage by remember { mutableStateOf<String?>(null) }
    var pendingTenderCancelIndexV187 by remember { mutableStateOf<Int?>(null) }
    var acknowledgedMixedTax by remember { mutableStateOf(false) }
    val mixed = TaxEngine.validateMixedTax(items, MixedTaxPolicy.ALLOW)
    val mixedBlocked = mixed.hasMixedTax && mixedPolicy == MixedTaxPolicy.BLOCK
    val mixedNeedsAcknowledgement = mixed.hasMixedTax && mixedPolicy == MixedTaxPolicy.WARN

    fun add(method: PaymentMethod) {
        if (completing || pendingExternalV188 != null) return
        if (remaining <= 0L) return
        val amount = input.toLongOrNull()
        if (method !in paymentSettings.enabledMethods()) {
            operationMessage = "この支払方法は設定で無効です"
            return
        }
        runCatching {
            PaymentEngine.addPayment(
                state,
                summary.grossAmount,
                method,
                amount,
                paymentSettings.tenderPolicyFor(method),
            )
        }
            .onSuccess {
                if (ExternalTenderLedgerV188.requiresHandoff(method)) {
                    if (onStartExternalV188(it)) {
                        input = ""
                        operationMessage = null
                    }
                } else {
                    onStateChange(it)
                    input = ""
                    operationMessage = null
                }
            }
            .onFailure { error ->
                operationMessage = error.message ?: "支払を追加できませんでした"
            }
    }

    if (pendingExternalV188 != null) {
        AlertDialog(
            onDismissRequest = {
                // Do not dismiss an unverified terminal payment with Back / outside tap.
            },
            title = { Text("外部決済の結果確認待ち") },
            text = {
                Text(
                    "${pendingExternalV188.allocation.method.displayName} " +
                        "${uc08Yen(pendingExternalV188.allocation.appliedAmount)}\n" +
                        "レジ側には未登録です。端末の取引履歴で実行結果を確認してください。" +
                        "結果が不明な場合は、再決済しないでください。",
                )
            },
            confirmButton = {
                Column {
                    Button(onClick = {
                        onResolveExternalV188(ExternalTenderResolutionV188.APPROVED_BY_OPERATOR)
                    }) { Text("端末で承認確認済み → 支払登録") }
                    OutlinedButton(onClick = {
                        onResolveExternalV188(
                            ExternalTenderResolutionV188.NOT_EXECUTED_OR_REVERSED_BY_OPERATOR,
                        )
                    }) { Text("未実行・取消済みを確認 → 中止") }
                }
            },
            dismissButton = { Text("結果不明の場合は保留して端末履歴を照合") },
        )
    }

    val cancelIndex = pendingTenderCancelIndexV187
    if (cancelIndex != null) {
        val pending = state.allocations.getOrNull(cancelIndex)
        if (pending == null || completing) {
            pendingTenderCancelIndexV187 = null
        } else {
            AlertDialog(
                onDismissRequest = { pendingTenderCancelIndexV187 = null },
                title = { Text("${pending.method.displayName}の支払取消") },
                text = {
                    Text(
                        "決済端末の取消・返金、または金券の返却を確認してください。" +
                            "この操作では外部決済を自動で取り消しません。確認済みの場合のみ支払記録から取り消せます。",
                    )
                },
                confirmButton = {
                    TextButton(onClick = {
                        onCancelAllocation(cancelIndex, true)
                        // Dismiss on failure as well, so the durable-save error is visible.
                        pendingTenderCancelIndexV187 = null
                    }) { Text("取消・返金確認済み") }
                },
                dismissButton = {
                    TextButton(onClick = { pendingTenderCancelIndexV187 = null }) {
                        Text("やめる")
                    }
                },
            )
        }
    }

    Column(Modifier.fillMaxSize()) {
        Uc08Header()
        Row(
            Modifier.weight(1f).fillMaxWidth().padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Uc08Card(Modifier.weight(1.2f).fillMaxHeight()) {
                Text("会計内訳", fontSize = 23.sp, fontWeight = FontWeight.Bold, color = Uc08Navy)
                Spacer(Modifier.height(8.dp))
                LazyColumn(Modifier.weight(1f)) {
                    itemsIndexed(items) { _, item ->
                        Uc08AmountRow(
                            "${item.product.name} × ${item.quantity} ${item.product.taxSymbol}",
                            uc08Yen(item.amountBeforeDiscount),
                        )
                        if (item.discountAmount > 0L) {
                            Uc08AmountRow("  値引", "-${uc08Yen(item.discountAmount)}")
                        }
                    }
                }
                Uc08AmountRow("商品計", uc08Yen(items.sumOf { it.baseAmount }))
                summary.buckets.forEach { bucket ->
                    if (bucket.taxable) {
                        Uc08AmountRow(
                            "${bucket.ratePercent}%対象",
                            "${uc08Yen(bucket.grossAmount)} / 税 ${uc08Yen(bucket.taxAmount)}",
                        )
                    } else {
                        Uc08AmountRow("非課税", uc08Yen(bucket.grossAmount))
                    }
                }
                Uc08AmountRow("合計", uc08Yen(summary.grossAmount), emphasized = true)
                if (mixed.hasMixedTax) {
                    val instruction = when (mixedPolicy) {
                        MixedTaxPolicy.ALLOW -> "設定により許可されています。税率単位で一度だけ端数処理します。"
                        MixedTaxPolicy.WARN -> if (acknowledgedMixedTax) {
                            "確認済みです。会計確定できます。"
                        } else {
                            "内税・外税の混在を確認してください。"
                        }
                        MixedTaxPolicy.BLOCK -> "設定により禁止されています。商品税区分を修正してください。"
                    }
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Uc08Warning),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(Modifier.fillMaxWidth().padding(8.dp)) {
                            Text("${mixed.message}\n$instruction", fontWeight = FontWeight.Bold)
                            if (mixedPolicy == MixedTaxPolicy.WARN && !acknowledgedMixedTax) {
                                OutlinedButton(
                                    onClick = {
                                        if (MixedTaxPaymentAcknowledgementV135.record(context.applicationContext, items.toList())) {
                                            acknowledgedMixedTax = true
                                            operationMessage = null
                                        } else {
                                            acknowledgedMixedTax = false
                                            operationMessage = "税混在の確認履歴を保存できないため、会計確定できません。"
                                        }
                                    },
                                    enabled = !completing && pendingExternalV188 == null,
                                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                                ) { Text("確認しました") }
                            }
                        }
                    }
                }
            }

            Uc08Card(Modifier.weight(0.9f).fillMaxHeight()) {
                BoxWithConstraints(Modifier.fillMaxSize()) {
                    val keypad = RegisterResponsiveLayoutPolicy.keypadMetrics(
                        availableHeightDp = maxHeight.value.toInt(),
                        functionRows = ((enabledNonCashMethods.size + 2) / 3).coerceAtLeast(1),
                        reservedTopDp = 154,
                        preferredMinKeyDp = 72,
                    )
                    val keypadScroll = rememberScrollState()
                    Column(
                        Modifier.fillMaxSize().then(
                            if (keypad.scrollRequired) Modifier.verticalScroll(keypadScroll) else Modifier,
                        ),
                    ) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Column(Modifier.weight(1f)) {
                        Uc08PaymentRow("合計", uc08Yen(summary.grossAmount), true)
                        Uc08PaymentRow("支払済", uc08Yen(state.paidAmount))
                    }
                    Column(Modifier.weight(1f)) {
                        Uc08PaymentRow("残額", uc08Yen(remaining), true)
                        Uc08PaymentRow("お釣り", uc08Yen(state.changeAmount))
                    }
                }
                Spacer(Modifier.height(6.dp))
                LazyColumn(Modifier.fillMaxWidth().heightIn(max = 72.dp)) {
                    itemsIndexed(state.allocations) { index, payment ->
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                "${payment.method.displayName} ${uc08Yen(payment.appliedAmount)}",
                                Modifier.weight(1f),
                                maxLines = 1,
                            )
                            OutlinedButton(
                                onClick = {
                                    if (PaymentTenderCancellationPolicyV187.needsReversalVerification(payment.method)) {
                                        pendingTenderCancelIndexV187 = index
                                    } else {
                                        onCancelAllocation(index, false)
                                    }
                                },
                                enabled = !completing,
                                modifier = Modifier.height(34.dp),
                            ) { Text("取消", maxLines = 1, fontSize = 12.sp) }
                        }
                    }
                }
                val visibleMessage = externalMessage ?: operationMessage
                if (!visibleMessage.isNullOrBlank()) {
                    Text(
                        visibleMessage,
                        color = if (completing) Color(0xFF2E7D32) else Uc08Danger,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 2,
                    )
                }
                if (paymentPadOpenV179 &&
                    RegisterPaymentInputSafetyV180.canEditTender(remaining, completing)
                ) {
                    RegisterExpandedKeypadV179(
                        title = "現金支払",
                        displayValue = input.toLongOrNull()?.let(::uc08Yen) ?: uc08Yen(remaining),
                        onClose = { paymentPadOpenV179 = false },
                    ) { padHeightDp, padGapDp ->
                        Uc08NumberPad(
                            onDigit = { if (input.length < 10) input += it },
                            onClear = { input = "" },
                            onCash = {
                                add(PaymentMethod.CASH)
                                paymentPadOpenV179 = false
                            },
                            enabled = remaining > 0 && !completing,
                            clearEnabled = RegisterPaymentInputSafetyV180.canClear(completing),
                            keyHeightDp = padHeightDp,
                            gapDp = padGapDp,
                        )
                    }
                }
                Text(if (input.isBlank()) "支払額（残額ちょうど）" else "入力した支払額", fontSize = 12.sp, color = Uc08Navy)
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.weight(1f)) {
                        Uc08ValueBox(input.toLongOrNull()?.let(::uc08Yen) ?: uc08Yen(remaining), keypad.valueHeightDp)
                    }
                    OutlinedButton(
                        onClick = { paymentPadOpenV179 = true },
                        enabled = RegisterPaymentInputSafetyV180.canEditTender(remaining, completing),
                        modifier = Modifier.height(keypad.valueHeightDp.dp),
                    ) {
                        Text("拡大", maxLines = 1)
                    }
                }
                Spacer(Modifier.height(keypad.gapDp.dp))
                Uc08NumberPad(
                    onDigit = { if (input.length < 10) input += it },
                    onClear = { input = "" },
                    onCash = { add(PaymentMethod.CASH) },
                    enabled = remaining > 0 && !completing,
                    clearEnabled = RegisterPaymentInputSafetyV180.canClear(completing),
                    keyHeightDp = keypad.keyHeightDp,
                    gapDp = keypad.gapDp,
                )
                Spacer(Modifier.height(keypad.gapDp.dp))
                enabledNonCashMethods.chunked(3).forEachIndexed { rowIndex, methods ->
                    if (rowIndex > 0) Spacer(Modifier.height(keypad.gapDp.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(keypad.gapDp.dp)) {
                        methods.forEach { method ->
                            Uc08TenderButton(
                                method.displayName,
                                remaining > 0 && !completing,
                                Modifier.weight(1f),
                                keypad.functionHeightDp,
                            ) {
                                add(method)
                            }
                        }
                        repeat(3 - methods.size) {
                            Spacer(Modifier.weight(1f))
                        }
                    }
                }
                    }
                }
            }
        }
        Row(
            Modifier.fillMaxWidth().height(58.dp).padding(horizontal = 12.dp, vertical = 5.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            OutlinedButton(onClick = onBack, enabled = !completing, modifier = Modifier.width(150.dp).fillMaxHeight()) {
                Text("戻る")
            }
            Button(
                onClick = onComplete,
                enabled = remaining == 0L && pendingExternalV188 == null && !mixedBlocked && (!mixedNeedsAcknowledgement || acknowledgedMixedTax) && !completing,
                modifier = Modifier.weight(1f).fillMaxHeight(),
                colors = ButtonDefaults.buttonColors(containerColor = Uc08Blue),
            ) {
                Text(
                    when {
                        completing -> "会計確定中…"
                        pendingExternalV188 != null -> "決済結果を確認してください"
                        mixedBlocked -> "商品税区分を確認してください"
                        mixedNeedsAcknowledgement && !acknowledgedMixedTax -> "税区分の確認が必要です"
                        remaining > 0L -> "残り ${uc08Yen(remaining)}"
                        else -> "会計確定"
                    },
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                )
            }
        }
    }
}

@Composable
private fun Uc08Header() {
    RegisterTopBarV141("会計・支払追加")
}

@Composable
private fun Uc08Card(modifier: Modifier, content: @Composable Column.() -> Unit) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Uc08Border),
    ) {
        Column(Modifier.fillMaxSize().padding(12.dp), content = content)
    }
}

@Composable
private fun Uc08AmountRow(label: String, value: String, emphasized: Boolean = false) {
    Row(Modifier.fillMaxWidth().padding(vertical = 3.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(label, Modifier.weight(1f), fontSize = if (emphasized) 18.sp else 14.sp, fontWeight = if (emphasized) FontWeight.Bold else FontWeight.Normal)
        Text(value, fontSize = if (emphasized) 20.sp else 14.sp, fontWeight = FontWeight.Bold, color = if (emphasized) Uc08Navy else Color.Unspecified)
    }
}

@Composable
private fun Uc08PaymentRow(label: String, value: String, emphasized: Boolean = false) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(label, Modifier.weight(1f), fontSize = if (emphasized) 17.sp else 13.sp, fontWeight = if (emphasized) FontWeight.Bold else FontWeight.Normal)
        Text(value, fontSize = if (emphasized) 18.sp else 14.sp, fontWeight = FontWeight.Bold, color = if (emphasized) Uc08Navy else Color.Unspecified)
    }
}

@Composable
private fun Uc08ValueBox(value: String, heightDp: Int) {
    Box(
        Modifier.fillMaxWidth().height(heightDp.dp).background(Uc08PaleBlue, RoundedCornerShape(8.dp)).padding(horizontal = 12.dp),
        contentAlignment = Alignment.CenterEnd,
    ) {
        Text(value, fontSize = 23.sp, fontWeight = FontWeight.Bold, color = Uc08Navy, maxLines = 1)
    }
}

@Composable
private fun Uc08NumberPad(
    onDigit: (String) -> Unit,
    onClear: () -> Unit,
    onCash: () -> Unit,
    enabled: Boolean,
    clearEnabled: Boolean,
    keyHeightDp: Int,
    gapDp: Int,
) {
    val rows = listOf(listOf("7", "8", "9"), listOf("4", "5", "6"), listOf("1", "2", "3"))
    rows.forEach { row ->
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(gapDp.dp)) {
            row.forEach { digit ->
                OutlinedButton(onClick = { onDigit(digit) }, enabled = enabled, modifier = Modifier.weight(1f).height(keyHeightDp.dp)) {
                    Text(digit, fontSize = if (keyHeightDp >= 72) 26.sp else 20.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
        Spacer(Modifier.height(gapDp.dp))
    }
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(gapDp.dp)) {
        OutlinedButton(onClick = onClear, enabled = clearEnabled, modifier = Modifier.weight(1f).height(keyHeightDp.dp)) {
            Text("C", color = Uc08Danger, fontSize = if (keyHeightDp >= 72) 26.sp else 20.sp)
        }
        OutlinedButton(onClick = { onDigit("0") }, enabled = enabled, modifier = Modifier.weight(1f).height(keyHeightDp.dp)) {
            Text("0", fontSize = if (keyHeightDp >= 72) 26.sp else 20.sp)
        }
        Button(
            onClick = onCash,
            enabled = enabled,
            modifier = Modifier.weight(1f).height(keyHeightDp.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Uc08Blue),
        ) { Text("現金", fontWeight = FontWeight.Bold) }
    }
}

@Composable
private fun Uc08TenderButton(label: String, enabled: Boolean, modifier: Modifier, heightDp: Int, onClick: () -> Unit) {
    OutlinedButton(onClick = onClick, enabled = enabled, modifier = modifier.height(heightDp.dp)) {
        Text(label, fontSize = 12.sp, maxLines = 1, textAlign = TextAlign.Center)
    }
}

private fun uc08Yen(amount: Long): String = NumberFormat.getCurrencyInstance(Locale.JAPAN).format(amount)
