package jp.co.tenposinfo.register.cd

import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.core.view.WindowCompat
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.NumberFormat
import java.util.Locale

private val Background = Color(0xFF081522)
private val Panel = Color(0xFF10283D)
private val PanelLight = Color(0xFF173B58)
private val Accent = Color(0xFF64B5F6)
private val Success = Color(0xFF81C784)
private val Warning = Color(0xFFFFD54F)
private val TextPrimary = Color(0xFFF8FBFF)
private val TextSecondary = Color(0xFFB8C7D4)
private val Border = Color(0xFF36556E)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        AppDistributionUpdateNoticeV147.maybeCheck(applicationContext, "cd")
        WindowCompat.setDecorFitsSystemWindows(window, false)
        if (android.os.Build.VERSION.SDK_INT >= 29) {
            window.isNavigationBarContrastEnforced = false
            window.isStatusBarContrastEnforced = false
        }
        @Suppress("DEPRECATION")
        window.statusBarColor = android.graphics.Color.rgb(8, 21, 34)
        @Suppress("DEPRECATION")
        window.navigationBarColor = android.graphics.Color.rgb(8, 21, 34)
        WindowCompat.getInsetsController(window, window.decorView).apply {
            isAppearanceLightStatusBars = false
            isAppearanceLightNavigationBars = false
        }
        window.decorView.setBackgroundColor(android.graphics.Color.rgb(8, 21, 34))
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        setContent {
            MaterialTheme {
                val settingsStore = remember { CustomerDisplayConnectionSettingsStore(this) }
                val snapshotStore = remember { CustomerDisplaySnapshotStore(this) }
                val connectionEpoch = remember { CustomerDisplayConnectionEpochGuard() }
                var settings by remember { mutableStateOf(settingsStore.load()) }
                var uiState by remember {
                    val restored = snapshotStore.load(settings)
                    mutableStateOf(
                        if (restored == null) {
                            CustomerDisplayUiState()
                        } else {
                            CustomerDisplayUiState(
                                connected = false,
                                snapshot = restored,
                                statusMessage = "再接続準備中",
                                lastError = "保存済み表示状態を復元しました",
                            )
                        },
                    )
                }
                var settingsOpen by remember { mutableStateOf(!settings.isConfigured) }

                DisposableEffect(settings) {
                    val epoch = connectionEpoch.start()
                    val boundSettings = settings
                    val client = if (settings.autoConnect && settings.isConfigured) {
                        CustomerDisplayWebSocketClient(
                            settings = boundSettings,
                            onConnected = {
                                runOnUiThread {
                                    if (connectionEpoch.accepts(epoch)) {
                                        uiState = CustomerDisplayStateReducer.connected(uiState)
                                    }
                                }
                            },
                            onSnapshot = { snapshot ->
                                // Both the UI and the durable cache belong to this
                                // endpoint generation. Never save on the worker
                                // before the reducer has accepted the update.
                                runOnUiThread {
                                    if (connectionEpoch.accepts(epoch)) {
                                        val next = CustomerDisplayStateReducer.received(uiState, snapshot)
                                        if (next.connected && next.snapshot === snapshot) {
                                            snapshotStore.save(snapshot, boundSettings)
                                        }
                                        uiState = next
                                    }
                                }
                            },
                            onDisconnected = { reason ->
                                runOnUiThread {
                                    if (connectionEpoch.accepts(epoch)) {
                                        uiState = CustomerDisplayStateReducer.disconnected(uiState, reason)
                                    }
                                }
                            },
                        ).also { it.start() }
                    } else {
                        uiState = CustomerDisplayStateReducer.disconnected(
                            uiState,
                            if (settings.isConfigured) "自動接続がOFFです" else "接続先を設定してください",
                        )
                        null
                    }
                    onDispose {
                        connectionEpoch.invalidate(epoch)
                        client?.stop()
                    }
                }

                val presentation = uiState.snapshot.presentation
                val currentDensity = LocalDensity.current
                CompositionLocalProvider(
                    LocalDensity provides Density(
                        density = currentDensity.density,
                        fontScale = currentDensity.fontScale * presentation.textScalePercent / 100f,
                    ),
                ) {
                    Surface(
                        modifier = Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing),
                        color = presentation.backgroundColor(),
                    ) {
                    if (settingsOpen) {
                        CustomerDisplayConnectionSettingsScreen(
                            initial = settings,
                            onSave = { updated ->
                                val normalized = updated.copy(
                                    displayDeviceId = settingsStore.load().displayDeviceId,
                                )
                                settingsStore.save(normalized)
                                if (normalized != settings) {
                                    // Invalidate pending main-thread callbacks before
                                    // Compose disposes the previous WebSocket effect.
                                    connectionEpoch.invalidateCurrent()
                                    uiState = CustomerDisplayUiState(statusMessage = "接続準備中")
                                    settings = normalized
                                }
                                settingsOpen = false
                            },
                            onCancel = { if (settings.isConfigured) settingsOpen = false },
                        )
                    } else {
                        CustomerDisplayScreen(
                            state = uiState,
                            connectionLabel = settings.displayAddress,
                            onSettings = { settingsOpen = true },
                        )
                    }
                    }
                }
            }
        }
    }
}

@Composable
private fun CustomerDisplayScreen(
    state: CustomerDisplayUiState,
    connectionLabel: String,
    onSettings: () -> Unit,
) {
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val layoutMode = CustomerDisplayLayoutPolicy.select(maxWidth.value, maxHeight.value)
        Column(modifier = Modifier.fillMaxSize()) {
            CustomerDisplayHeader(
                storeName = state.snapshot.storeName,
                connected = state.connected,
                statusMessage = state.statusMessage,
                connectionLabel = connectionLabel,
                layoutMode = layoutMode,
                presentation = state.snapshot.presentation,
                onSettings = onSettings,
            )
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(if (layoutMode.compact) 10.dp else 20.dp),
            ) {
                if (!state.connected) {
                    DisconnectedScreen(state.lastError, layoutMode)
                } else {
                    when (state.snapshot.canonicalMode) {
                        "STANDBY" -> StandbyScreen(state.snapshot, layoutMode)
                        "CART" -> SalesScreen(state.snapshot, layoutMode)
                        "SUBTOTAL" -> SalesScreen(state.snapshot, layoutMode)
                        "PAYMENT", "CASH_RECEIVED" -> AccountingScreen(state.snapshot, layoutMode)
                        "CHANGE" -> CompleteScreen(state.snapshot, layoutMode)
                        "COMPLETE" -> CompleteScreen(state.snapshot.copy(changeAmount = 0L), layoutMode)
                        else -> DisconnectedScreen(state.snapshot.message, layoutMode)
                    }
                }
            }
        }
    }
}

@Composable
private fun CustomerDisplayHeader(
    storeName: String,
    connected: Boolean,
    statusMessage: String,
    connectionLabel: String,
    layoutMode: CustomerDisplayLayoutMode,
    presentation: CustomerDisplayPresentation,
    onSettings: () -> Unit,
) {
    if (layoutMode.compact) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Panel)
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                LogoBadge(presentation, compact = true)
                Text(
                    text = storeName,
                    color = TextPrimary,
                    fontSize = 21.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                OutlinedButton(onClick = onSettings, modifier = Modifier.height(40.dp)) {
                    Text("設定", color = TextPrimary, fontSize = 13.sp)
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = if (connected) "● $statusMessage" else "○ $statusMessage",
                    color = if (connected) Success else Warning,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = connectionLabel,
                    color = TextSecondary,
                    fontSize = 10.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.End,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    } else {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Panel)
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            LogoBadge(presentation, compact = true)
            Text(
                text = storeName,
                color = TextPrimary,
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f),
            )
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = if (connected) "● $statusMessage" else "○ $statusMessage",
                    color = if (connected) Success else Warning,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                )
                Text(connectionLabel, color = TextSecondary, fontSize = 11.sp)
            }
            OutlinedButton(onClick = onSettings) {
                Text("設定", color = TextPrimary)
            }
        }
    }
}

@Composable
private fun StandbyScreen(
    snapshot: CustomerDisplaySnapshot,
    layoutMode: CustomerDisplayLayoutMode,
) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(if (layoutMode.compact) 12.dp else 18.dp),
            modifier = Modifier.padding(16.dp),
        ) {
            LogoBadge(snapshot.presentation, compact = layoutMode.compact)
            Text(
                snapshot.storeName,
                color = snapshot.presentation.standbyAccentColor(),
                fontSize = if (layoutMode.compact) 31.sp else 44.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
            )
            Text(
                snapshot.presentation.standbyMessage.ifBlank {
                    snapshot.message ?: "いらっしゃいませ"
                },
                color = snapshot.presentation.standbyPrimaryColor(),
                fontSize = if (layoutMode.compact) 25.sp else 34.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
            )
            Text(
                "商品を登録するとこちらに表示されます",
                color = snapshot.presentation.standbySecondaryColor(),
                fontSize = if (layoutMode.compact) 14.sp else 18.sp,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun SalesScreen(
    snapshot: CustomerDisplaySnapshot,
    layoutMode: CustomerDisplayLayoutMode,
) {
    if (layoutMode.stacked) {
        Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            TotalSummaryCard(snapshot, layoutMode.compact, horizontal = true, modifier = Modifier.fillMaxWidth())
            OrderItemsCard(snapshot, layoutMode.compact, snapshot.presentation, Modifier.weight(1f).fillMaxWidth())
        }
    } else {
        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.spacedBy(if (layoutMode.compact) 10.dp else 18.dp),
        ) {
            OrderItemsCard(snapshot, layoutMode.compact, snapshot.presentation, Modifier.weight(1.45f).fillMaxHeight())
            TotalSummaryCard(snapshot, layoutMode.compact, horizontal = false, modifier = Modifier.weight(0.75f).fillMaxHeight())
        }
    }
}

@Composable
private fun OrderItemsCard(
    snapshot: CustomerDisplaySnapshot,
    compact: Boolean,
    presentation: CustomerDisplayPresentation,
    modifier: Modifier,
) {
    val visibleItems = CustomerDisplayPresentationPolicy.visibleItems(
        snapshot.orderItems,
        presentation,
    )
    val listState = rememberLazyListState()
    val targetIndex = CustomerDisplayScrollPolicy.targetIndex(visibleItems)
    LaunchedEffect(snapshot.sequence, targetIndex, visibleItems.size) {
        if (targetIndex >= 0) listState.animateScrollToItem(targetIndex)
    }
    Card(modifier = modifier, colors = CardDefaults.cardColors(containerColor = Panel)) {
        Column(modifier = Modifier.fillMaxSize().padding(if (compact) 10.dp else 18.dp)) {
            Row(modifier = Modifier.fillMaxWidth()) {
                Text("商品", color = TextSecondary, fontSize = if (compact) 12.sp else 14.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                Text("数量", color = TextSecondary, fontSize = if (compact) 12.sp else 14.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.End, modifier = Modifier.weight(0.24f))
                Text("金額", color = TextSecondary, fontSize = if (compact) 12.sp else 14.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.End, modifier = Modifier.weight(0.46f))
            }
            HorizontalDivider(color = Border, modifier = Modifier.padding(vertical = if (compact) 5.dp else 8.dp))
            LazyColumn(
                state = listState,
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(presentation.rowSpacingDp.dp),
            ) {
                itemsIndexed(
                    items = visibleItems,
                    key = { index, item -> "${item.productId}-${item.unitPrice}-$index" },
                ) { _, item ->
                    CustomerDisplayItemRow(item, compact, presentation)
                }
            }
        }
    }
}

@Composable
private fun TotalSummaryCard(
    snapshot: CustomerDisplaySnapshot,
    compact: Boolean,
    horizontal: Boolean,
    modifier: Modifier,
) {
    val subtotal = snapshot.canonicalMode == "SUBTOTAL"
    Card(modifier = modifier, colors = CardDefaults.cardColors(containerColor = PanelLight)) {
        if (horizontal) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(if (compact) 12.dp else 18.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column {
                    Text("お買い上げ", color = TextSecondary, fontSize = if (compact) 13.sp else 18.sp)
                    Text("${snapshot.numberOfProducts} 点", color = TextPrimary, fontSize = if (compact) 21.sp else 28.sp, fontWeight = FontWeight.Bold)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(if (subtotal) "小計" else "合計", color = TextSecondary, fontSize = if (compact) 15.sp else 21.sp)
                    Text(yen(if (subtotal) snapshot.subtotalAmount else snapshot.totalAmount), color = TextPrimary, fontSize = if (compact) 31.sp else 44.sp, fontWeight = FontWeight.Bold)
                }
            }
        } else {
            Column(
                modifier = Modifier.fillMaxSize().padding(if (compact) 14.dp else 22.dp),
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("お買い上げ", color = TextSecondary, fontSize = if (compact) 15.sp else 20.sp)
                    Text("${snapshot.numberOfProducts} 点", color = TextPrimary, fontSize = if (compact) 23.sp else 30.sp, fontWeight = FontWeight.Bold)
                }
                Column(horizontalAlignment = Alignment.End, modifier = Modifier.fillMaxWidth()) {
                    Text(if (subtotal) "小計" else "合計", color = TextSecondary, fontSize = if (compact) 18.sp else 24.sp)
                    Text(yen(if (subtotal) snapshot.subtotalAmount else snapshot.totalAmount), color = TextPrimary, fontSize = if (compact) 34.sp else 52.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun CustomerDisplayItemRow(
    item: CustomerDisplayOrderItem,
    compact: Boolean,
    presentation: CustomerDisplayPresentation,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                color = if (item.latest) Color(0xFF244F6D) else Color.Transparent,
                shape = RoundedCornerShape(if (compact) 7.dp else 10.dp),
            )
            .border(
                width = if (item.latest) 2.dp else 0.dp,
                color = if (item.latest) Accent else Color.Transparent,
                shape = RoundedCornerShape(if (compact) 7.dp else 10.dp),
            )
            .padding(horizontal = if (compact) 8.dp else 12.dp, vertical = if (compact) 6.dp else 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                item.name,
                color = if (item.cancelled) TextSecondary else TextPrimary,
                fontSize = if (compact) 17.sp else 22.sp,
                fontWeight = if (item.latest) FontWeight.Bold else FontWeight.Medium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("${yen(item.unitPrice)} × ${item.quantityText}", color = TextSecondary, fontSize = if (compact) 11.sp else 14.sp)
                if (presentation.showTaxSymbol && item.taxSymbol.isNotBlank()) {
                    Text(item.taxSymbol, color = Accent, fontSize = if (compact) 11.sp else 14.sp, fontWeight = FontWeight.Bold)
                }
                if (item.cancelled) {
                    Text("取消", color = Warning, fontSize = if (compact) 11.sp else 14.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
        Text(item.quantityText, color = TextPrimary, fontSize = if (compact) 17.sp else 22.sp, textAlign = TextAlign.End, modifier = Modifier.weight(0.24f))
        Text(yen(item.amount), color = TextPrimary, fontSize = if (compact) 18.sp else 24.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.End, modifier = Modifier.weight(0.46f))
    }
}

@Composable
private fun AccountingScreen(
    snapshot: CustomerDisplaySnapshot,
    layoutMode: CustomerDisplayLayoutMode,
) {
    if (layoutMode.stacked) {
        Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            PaymentSummaryCard(snapshot, layoutMode.compact, Modifier.fillMaxWidth())
            OrderItemsCard(snapshot, layoutMode.compact, snapshot.presentation, Modifier.weight(1f).fillMaxWidth())
        }
    } else {
        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.spacedBy(if (layoutMode.compact) 10.dp else 18.dp),
        ) {
            OrderItemsCard(snapshot, layoutMode.compact, snapshot.presentation, Modifier.weight(1f).fillMaxHeight())
            PaymentSummaryCard(snapshot, layoutMode.compact, Modifier.weight(1f).fillMaxHeight())
        }
    }
}

@Composable
private fun PaymentSummaryCard(
    snapshot: CustomerDisplaySnapshot,
    compact: Boolean,
    modifier: Modifier,
) {
    Card(modifier = modifier, colors = CardDefaults.cardColors(containerColor = PanelLight)) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(if (compact) 13.dp else 24.dp),
            verticalArrangement = Arrangement.spacedBy(if (compact) 6.dp else 16.dp),
        ) {
            AmountLine("合計", snapshot.totalAmount, if (compact) 25 else 30, compact = compact)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("お支払い", color = TextSecondary, fontSize = if (compact) 13.sp else 20.sp)
                Text(snapshot.paymentMethod ?: "未選択", color = TextPrimary, fontSize = if (compact) 16.sp else 22.sp, fontWeight = FontWeight.Bold)
            }
            AmountLine("お預り", snapshot.receivedAmount, if (compact) 22 else 30, compact = compact)
            if (snapshot.shortageAmount > 0L) {
                AmountLine("不足", snapshot.shortageAmount, if (compact) 27 else 34, Warning, compact)
            } else {
                // Never present change in PAYMENT/CASH_RECEIVED before the sale commits.
                Text("お支払い確認中", color = TextPrimary, fontSize = if (compact) 18.sp else 26.sp)
            }
        }
    }
}

@Composable
private fun CompleteScreen(
    snapshot: CustomerDisplaySnapshot,
    layoutMode: CustomerDisplayLayoutMode,
) {
    if (layoutMode.stacked) {
        Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            CompleteTotalCard(snapshot, layoutMode.compact, Modifier.weight(0.8f).fillMaxWidth())
            ChangeCard(snapshot, layoutMode.compact, Modifier.weight(1.2f).fillMaxWidth())
        }
    } else {
        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.spacedBy(if (layoutMode.compact) 10.dp else 18.dp),
        ) {
            CompleteTotalCard(snapshot, layoutMode.compact, Modifier.weight(0.9f).fillMaxHeight())
            ChangeCard(snapshot, layoutMode.compact, Modifier.weight(1.1f).fillMaxHeight())
        }
    }
}

@Composable
private fun CompleteTotalCard(
    snapshot: CustomerDisplaySnapshot,
    compact: Boolean,
    modifier: Modifier,
) {
    Card(modifier = modifier, colors = CardDefaults.cardColors(containerColor = Panel)) {
        Column(
            modifier = Modifier.fillMaxSize().padding(if (compact) 14.dp else 24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text("お会計完了", color = Success, fontSize = if (compact) 25.sp else 36.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(if (compact) 7.dp else 18.dp))
            Text(snapshot.paymentMethod ?: "お支払い", color = TextSecondary, fontSize = if (compact) 15.sp else 22.sp)
            Text(yen(snapshot.totalAmount), color = TextPrimary, fontSize = if (compact) 35.sp else 46.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun ChangeCard(
    snapshot: CustomerDisplaySnapshot,
    compact: Boolean,
    modifier: Modifier,
) {
    Card(modifier = modifier, colors = CardDefaults.cardColors(containerColor = PanelLight)) {
        Column(
            modifier = Modifier.fillMaxSize().padding(if (compact) 16.dp else 28.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            if (snapshot.changeAmount > 0L) {
                Text("お釣り", color = TextSecondary, fontSize = if (compact) 21.sp else 30.sp)
                Text(yen(snapshot.changeAmount), color = Success, fontSize = if (compact) 48.sp else 70.sp, fontWeight = FontWeight.Bold)
            } else {
                Text(
                    "ありがとうございました",
                    color = TextPrimary,
                    fontSize = if (compact) 28.sp else 42.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                )
            }
            snapshot.message?.let {
                Spacer(Modifier.height(if (compact) 7.dp else 16.dp))
                Text(it, color = TextSecondary, fontSize = if (compact) 14.sp else 20.sp, textAlign = TextAlign.Center)
            }
        }
    }
}

@Composable
private fun DisconnectedScreen(
    reason: String?,
    layoutMode: CustomerDisplayLayoutMode,
) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Card(
            colors = CardDefaults.cardColors(containerColor = Panel),
            modifier = if (layoutMode.compact) Modifier.fillMaxWidth() else Modifier.fillMaxWidth(0.72f),
        ) {
            Column(
                modifier = Modifier.padding(if (layoutMode.compact) 20.dp else 34.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(if (layoutMode.compact) 9.dp else 14.dp),
            ) {
                Text("レジへ接続できません", color = Warning, fontSize = if (layoutMode.compact) 25.sp else 34.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                Text("接続が戻るまで金額は表示しません", color = TextPrimary, fontSize = if (layoutMode.compact) 16.sp else 22.sp, textAlign = TextAlign.Center)
                reason?.let { Text(it, color = TextSecondary, fontSize = if (layoutMode.compact) 12.sp else 16.sp, textAlign = TextAlign.Center) }
                Text("右上の［設定］→［レジを探す］で接続し直してください", color = TextSecondary, fontSize = if (layoutMode.compact) 12.sp else 16.sp, textAlign = TextAlign.Center)
            }
        }
    }
}

@Composable
private fun AmountLine(
    label: String,
    amount: Long,
    fontSize: Int,
    color: Color = TextPrimary,
    compact: Boolean = false,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Bottom,
    ) {
        Text(label, color = TextSecondary, fontSize = if (compact) 14.sp else 22.sp)
        Text(yen(amount), color = color, fontSize = fontSize.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun CustomerDisplayConnectionSettingsScreen(
    initial: CustomerDisplayConnectionSettings,
    onSave: (CustomerDisplayConnectionSettings) -> Unit,
    onCancel: () -> Unit,
) {
    val context = LocalContext.current
    var host by remember(initial) { mutableStateOf(initial.host) }
    var portText by remember(initial) { mutableStateOf(initial.port.toString()) }
    var token by remember(initial) { mutableStateOf(initial.token) }
    var autoConnect by remember(initial) { mutableStateOf(initial.autoConnect) }
    var manualExpanded by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf<String?>(null) }
    var discoveryState by remember { mutableStateOf(CustomerDisplayDiscoveryState()) }
    var discoveredRegisters by remember { mutableStateOf<List<DiscoveredRegister>>(emptyList()) }
    val discovery = remember(context) {
        CustomerDisplayNsdDiscovery(
            context = context,
            onStateChanged = { state -> discoveryState = state },
            onFound = { candidate ->
                discoveredRegisters = (discoveredRegisters + candidate)
                    .distinctBy { it.identity }
                    .sortedBy { it.storeName }
            },
        )
    }
    DisposableEffect(discovery) {
        onDispose { discovery.stop(null) }
    }
    LaunchedEffect(discovery) {
        if (!initial.isConfigured) discovery.start()
    }
    fun returnFromSettingsV210() {
        if (manualExpanded) {
            manualExpanded = false
            message = null
        } else if (initial.isConfigured) {
            onCancel()
        }
    }
    // During first setup there is no usable display to return to.
    BackHandler { returnFromSettingsV210() }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val compact = CustomerDisplayLayoutPolicy.select(maxWidth.value, maxHeight.value).compact
        val space = if (compact) 12.dp else 18.dp
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFF4F7FA))
                .verticalScroll(rememberScrollState())
                .padding(if (compact) 16.dp else 28.dp),
            verticalArrangement = Arrangement.spacedBy(space),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    "接続先",
                    fontSize = if (compact) 24.sp else 30.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF173F6B),
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = { context.startActivity(android.content.Intent(context, AppDistributionUpdateActivityV146::class.java)) },
                    ) { Text("アプリ更新") }
                    if (initial.isConfigured || manualExpanded) {
                        OutlinedButton(onClick = ::returnFromSettingsV210) { Text("戻る") }
                    }
                }
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFEAF3FA)),
            ) {
                Column(
                    modifier = Modifier.padding(if (compact) 16.dp else 22.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    if (initial.isConfigured) {
                        Text("現在の接続先：${initial.host}", color = Color(0xFF173F6B), fontWeight = FontWeight.Bold)
                    }
                    Button(
                        onClick = {
                            discoveredRegisters = emptyList()
                            message = null
                            discovery.start()
                        },
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            if (discoveryState.status == CustomerDisplayDiscoveryStatus.SEARCHING)
                                "再検索" else "レジを探す",
                        )
                    }

                    if (discoveryState.status == CustomerDisplayDiscoveryStatus.SEARCHING) {
                        Text("検索中…", color = Color(0xFF1565C0))
                    }
                    if (discoveredRegisters.isEmpty() &&
                        discoveryState.status == CustomerDisplayDiscoveryStatus.FINISHED
                    ) {
                        Text(
                            discoveryState.message?.takeIf {
                                it.contains("できません") || it.contains("失敗")
                            } ?: "見つかりません。同じWi-Fiとレジ側の受付状態を確認してください。",
                            color = Color(0xFFC62828),
                        )
                    }
                    discoveredRegisters.forEach { candidate ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                        ) {
                            if (compact) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Text(candidate.storeName, fontWeight = FontWeight.Bold, color = Color(0xFF173F6B))
                                    Text("${candidate.host}:${candidate.port}", color = Color(0xFF607D8B), fontSize = 12.sp)
                                    Button(
                                        onClick = {
                                            discovery.stop(null)
                                            onSave(candidate.toConnectionSettings())
                                        },
                                        modifier = Modifier.fillMaxWidth(),
                                    ) { Text("接続") }
                                }
                            } else {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(candidate.storeName, fontWeight = FontWeight.Bold, color = Color(0xFF173F6B))
                                        Text("${candidate.host}:${candidate.port}", color = Color(0xFF607D8B))
                                    }
                                    Button(onClick = {
                                        discovery.stop(null)
                                        onSave(candidate.toConnectionSettings())
                                    }) { Text("接続") }
                                }
                            }
                        }
                    }
                }
            }

            OutlinedButton(
                onClick = {
                    manualExpanded = !manualExpanded
                    message = null
                    if (manualExpanded) discovery.stop(null)
                },
                modifier = if (compact) Modifier.fillMaxWidth() else Modifier,
            ) {
                Text(if (manualExpanded) "手動入力を閉じる" else "手動設定（IP・トークン）")
            }
            if (manualExpanded) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                ) {
                    Column(
                        modifier = Modifier.padding(if (compact) 16.dp else 22.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        if (compact) {
                            OutlinedTextField(
                                value = host,
                                onValueChange = { host = it.trim().take(255) },
                                label = { Text("レジIP") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth(),
                            )
                            OutlinedTextField(
                                value = portText,
                                onValueChange = { portText = it.filter(Char::isDigit).take(5) },
                                label = { Text("ポート") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth(),
                            )
                        } else {
                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                OutlinedTextField(
                                    value = host,
                                    onValueChange = { host = it.trim().take(255) },
                                    label = { Text("レジIP") },
                                    singleLine = true,
                                    modifier = Modifier.weight(2f),
                                )
                                OutlinedTextField(
                                    value = portText,
                                    onValueChange = { portText = it.filter(Char::isDigit).take(5) },
                                    label = { Text("ポート") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    singleLine = true,
                                    modifier = Modifier.weight(1f),
                                )
                            }
                        }
                        OutlinedTextField(
                            value = token,
                            onValueChange = { token = it.trim().take(128) },
                            label = { Text("トークン") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                        )
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Switch(checked = autoConnect, onCheckedChange = { autoConnect = it })
                            Text("自動接続")
                        }
                        message?.let { Text(it, color = Color(0xFFC62828), fontWeight = FontWeight.Bold) }
                        Button(
                            onClick = {
                                val port = portText.toIntOrNull()
                                when {
                                    !CustomerDisplayPrivateLanHostPolicy.isPermitted(host) ->
                                        message = "レジと同じWi-Fiに接続し、レジの顧客表示設定にあるIPアドレスを入力してください"
                                    port == null || port !in 1024..65535 ->
                                        message = "ポートは1024～65535で入力してください"
                                    token.length < 16 -> message = "レジの顧客表示設定にあるトークンを入力してください"
                                    else -> onSave(
                                        CustomerDisplayConnectionSettings(
                                            host = host,
                                            port = port,
                                            token = token,
                                            autoConnect = autoConnect,
                                        ),
                                    )
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                        ) { Text("保存して接続") }
                    }
                }
            }
        }
    }
}

@Composable
private fun LogoBadge(
    presentation: CustomerDisplayPresentation,
    compact: Boolean,
) {
    if (!presentation.showLogo) return
    Box(
        modifier = Modifier
            .background(Accent, RoundedCornerShape(999.dp))
            .padding(
                horizontal = if (compact) 10.dp else 18.dp,
                vertical = if (compact) 5.dp else 9.dp,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            presentation.logoText.ifBlank { "つぐ" },
            color = Background,
            fontSize = if (compact) 16.sp else 25.sp,
            fontWeight = FontWeight.Black,
            textAlign = TextAlign.Center,
        )
    }
}

private fun yen(value: Long): String = "¥${NumberFormat.getIntegerInstance(Locale.JAPAN).format(value)}"
