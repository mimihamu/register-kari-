package jp.co.tenposinfo.register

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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val TiNavy = Color(0xFF173F6B)
private val TiBlue = Color(0xFF1976B9)
private val TiDanger = Color(0xFFC62828)
private val TiBorder = Color(0xFFD5DEE7)
private val TiBackground = Color(0xFFF4F7FA)

class TaxInvoiceSettingsActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        configureRegisterSystemBars(window)
        setContent {
            RegisterSafeAreaV141 {
            MaterialTheme {
                TaxInvoiceSettingsScreen(onClose = { finish() })
            }
        
            }
        }
    }
}

@Composable
private fun TaxInvoiceSettingsScreen(onClose: () -> Unit) {
    val context = LocalContext.current
    val store = remember { TaxInvoiceSettingsStore(context.applicationContext) }
    val initial = remember { store.load() }
    var savedTaxV211 by remember { mutableStateOf(initial) }
    var policy by remember { mutableStateOf(initial.mixedTaxPolicy) }
    var aggregationBasis by remember { mutableStateOf(initial.invoiceAggregationBasis) }
    var storeName by remember { mutableStateOf(initial.issuer.storeName) }
    var address by remember { mutableStateOf(initial.issuer.address) }
    var phone by remember { mutableStateOf(initial.issuer.phone) }
    var registration by remember { mutableStateOf(initial.issuer.registrationNumber) }
    var message by remember { mutableStateOf<String?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    var showTaxDetailsV199 by remember { mutableStateOf(false) }
    val draftTaxV211 = TaxInvoiceSettings(
        mixedTaxPolicy = policy,
        invoiceAggregationBasis = aggregationBasis,
        issuer = InvoiceIssuerProfile(storeName, address, phone, registration),
    )
    val closeTaxV211 = rememberUnsavedSettingsExitV211(draftTaxV211 != savedTaxV211, onClose)

    Surface(Modifier.fillMaxSize(), color = TiBackground) {
        Column(Modifier.fillMaxSize()) {
            RegisterTopBarV141(title = "税計算・インボイス設定", onBack = closeTaxV211)

            Row(
                Modifier.weight(1f).fillMaxWidth().padding(12.dp),
                horizontalArrangement = Arrangement.spacedBy(18.dp),
            ) {
                if (showTaxDetailsV199) Card(
                    Modifier.weight(0.92f).fillMaxSize(),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, TiBorder),
                ) {
                    Column(Modifier.fillMaxSize().padding(12.dp).verticalScroll(rememberScrollState())) {
                        Text("同率の内税・外税混在", color = TiNavy, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(12.dp))
                        MixedPolicyButton("許可", "警告なしで会計できます", MixedTaxPolicy.ALLOW, policy) { policy = it }
                        Spacer(Modifier.height(8.dp))
                        MixedPolicyButton("警告", "会計画面で確認操作後に確定できます", MixedTaxPolicy.WARN, policy) { policy = it }
                        Spacer(Modifier.height(8.dp))
                        MixedPolicyButton("禁止", "商品税区分を直すまで会計確定できません（既定）", MixedTaxPolicy.BLOCK, policy) { policy = it }
                        Spacer(Modifier.height(16.dp))
                        Text("適格請求書の税率別対価額", color = TiNavy, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(8.dp))
                        AggregationBasisButton(
                            title = "税込へ統一",
                            value = InvoiceAggregationBasisV136.TAX_INCLUDED,
                            selected = aggregationBasis,
                        ) { aggregationBasis = it }
                        Spacer(Modifier.height(6.dp))
                        AggregationBasisButton(
                            title = "税抜へ統一",
                            value = InvoiceAggregationBasisV136.TAX_EXCLUDED,
                            selected = aggregationBasis,
                        ) { aggregationBasis = it }
                        Spacer(Modifier.height(12.dp))
                        Text(
                            "同一税率の内税・外税が混在しても、税額は税率ごとに最後に1回だけ端数処理します。選択した対価額基準は会計時に保存され、後から設定を変えても過去伝票は変わりません。",
                            color = Color.DarkGray,
                            fontSize = 13.sp,
                        )
                    }
                }

                Card(
                    Modifier.weight(1.35f).fillMaxSize(),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, TiBorder),
                ) {
                    Column(Modifier.fillMaxSize().padding(12.dp)) {
                        Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState())) {
                        Text("インボイス発行者", color = TiNavy, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        SimpleSettingsDetailsV199(showTaxDetailsV199) { showTaxDetailsV199 = !showTaxDetailsV199 }
                        Spacer(Modifier.height(6.dp))
                        OutlinedTextField(
                            value = storeName,
                            onValueChange = { storeName = it.take(80) },
                            label = { Text("店舗名（必須）") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                        )
                        Spacer(Modifier.height(8.dp))
                        OutlinedTextField(
                            value = address,
                            onValueChange = { address = it.take(160) },
                            label = { Text("住所") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                        )
                        Spacer(Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedTextField(
                                value = phone,
                                onValueChange = { phone = it.take(40) },
                                label = { Text("電話番号") },
                                modifier = Modifier.weight(1f),
                                singleLine = true,
                            )
                            OutlinedTextField(
                                value = registration,
                                onValueChange = { registration = it.uppercase().take(16) },
                                label = { Text("登録番号（T＋13桁）") },
                                modifier = Modifier.weight(1f),
                                singleLine = true,
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        Text("登録番号が空欄の場合はレシートへ印字しません。実際に交付する前に正しい情報を登録してください。", color = TiDanger, fontSize = 13.sp)
                        }
                        if (!error.isNullOrBlank()) {
                            Spacer(Modifier.height(8.dp))
                            Text(error!!, color = TiDanger, fontWeight = FontWeight.Bold)
                        }
                        if (!message.isNullOrBlank()) {
                            Spacer(Modifier.height(8.dp))
                            Text(message!!, color = Color(0xFF2E7D32), fontWeight = FontWeight.Bold)
                        }
                        Spacer(Modifier.height(6.dp))
                        Button(
                            onClick = {
                                runCatching {
                                    store.save(
                                        TaxInvoiceSettings(
                                            mixedTaxPolicy = policy,
                                            invoiceAggregationBasis = aggregationBasis,
                                            issuer = InvoiceIssuerProfile(storeName, address, phone, registration),
                                        ),
                                    )
                                }.onSuccess {
                                    savedTaxV211 = it
                                    policy = it.mixedTaxPolicy
                                    aggregationBasis = it.invoiceAggregationBasis
                                    storeName = it.issuer.storeName
                                    address = it.issuer.address
                                    phone = it.issuer.phone
                                    registration = it.issuer.registrationNumber
                                    error = null
                                    message = "税計算・インボイス設定を保存しました"
                                }.onFailure {
                                    message = null
                                    error = it.message ?: "保存できませんでした"
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = TiBlue),
                            modifier = Modifier.fillMaxWidth().height(52.dp),
                        ) {
                            Text("保存", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MixedPolicyButton(
    title: String,
    description: String,
    value: MixedTaxPolicy,
    selected: MixedTaxPolicy,
    onSelect: (MixedTaxPolicy) -> Unit,
) {
    OutlinedButton(
        onClick = { onSelect(value) },
        modifier = Modifier.fillMaxWidth().height(58.dp),
        border = BorderStroke(if (selected == value) 3.dp else 1.dp, if (selected == value) TiDanger else TiBorder),
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(title, modifier = Modifier.width(62.dp), color = TiNavy, fontWeight = FontWeight.Bold)
            Text(description, color = Color.DarkGray, fontSize = 13.sp)
        }
    }
}

@Composable
private fun AggregationBasisButton(
    title: String,
    value: InvoiceAggregationBasisV136,
    selected: InvoiceAggregationBasisV136,
    onSelect: (InvoiceAggregationBasisV136) -> Unit,
) {
    OutlinedButton(
        onClick = { onSelect(value) },
        modifier = Modifier.fillMaxWidth().height(46.dp),
        border = BorderStroke(if (selected == value) 3.dp else 1.dp, if (selected == value) TiDanger else TiBorder),
    ) {
        Text(title, color = TiNavy, fontWeight = FontWeight.Bold)
    }
}
