package jp.co.tenposinfo.register

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val CmNavy = Color(0xFF173F6B)
private val CmBlue = Color(0xFF1976B9)
private val CmDanger = Color(0xFFC62828)
private val CmBackground = Color(0xFFF4F7FA)
private val CmBorder = Color(0xFFD5DEE7)
private val CmPaleBlue = Color(0xFFEAF3FA)
private val CmPaleGreen = Color(0xFFEAF5EC)
private val CmPaleYellow = Color(0xFFFFF4D9)

class CatalogSettingsActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        configureRegisterSystemBars(window)
        setContent {
            RegisterSafeAreaV141 {
            MaterialTheme {
                CatalogSettingsApp(onClose = { finish() })
            }
        
            }
        }
    }
}

private enum class CatalogScreen {
    MENU,
    PRODUCTS,
    DEPARTMENTS,
    GROUPS,
    LAYOUT,
    TAXES,
    PROFILES,
}

@Composable
private fun CatalogSettingsApp(onClose: () -> Unit) {
    val context = LocalContext.current
    val store = remember { CatalogMasterStore(context.applicationContext) }
    val actor = remember { OperatorSessionRegistry.current(context.applicationContext)?.name ?: "責任者" }
    val initialBarcode = remember {
        (context as? ComponentActivity)?.intent
            ?.getStringExtra(CatalogNavigationContractV030.EXTRA_PREFILL_BARCODE)
            ?.let { runCatching { CatalogValidation.normalizeBarcode(it) }.getOrNull() }
            .orEmpty()
    }
    val initialScreen = remember {
    when ((context as? ComponentActivity)?.intent?.getStringExtra(CatalogNavigationContractV030.EXTRA_INITIAL_SCREEN)) {
        CatalogNavigationContractV030.PRODUCTS -> CatalogScreen.PRODUCTS
        CatalogNavigationContractV030.DEPARTMENTS -> CatalogScreen.DEPARTMENTS
        CatalogNavigationContractV030.GROUPS -> CatalogScreen.GROUPS
        CatalogNavigationContractV030.LAYOUT -> CatalogScreen.LAYOUT
        CatalogNavigationContractV030.TAXES -> CatalogScreen.TAXES
        CatalogNavigationContractV030.PROFILES -> CatalogScreen.PROFILES
        else -> CatalogScreen.MENU
    }
}
var screen by remember { mutableStateOf(initialScreen) }
    fun returnToCatalogOriginV209() {
        if (initialScreen != CatalogScreen.MENU || screen == CatalogScreen.MENU) onClose()
        else screen = CatalogScreen.MENU
    }
    var refresh by remember { mutableIntStateOf(0) }
    var message by remember { mutableStateOf<String?>(null) }

    DisposableEffect(Unit) {
        onDispose { store.close() }
    }

    fun saved(text: String) {
        refresh++
        message = text
    }

    Surface(Modifier.fillMaxSize(), color = CmBackground) {
        when (screen) {
            CatalogScreen.MENU -> CatalogMenuScreen(
                store = store,
                refresh = refresh,
                message = message,
                onProducts = { message = null; screen = CatalogScreen.PRODUCTS },
                onDepartments = { message = null; screen = CatalogScreen.DEPARTMENTS },
                onGroups = { message = null; screen = CatalogScreen.GROUPS },
                onLayout = { message = null; screen = CatalogScreen.LAYOUT },
                onTaxes = { message = null; screen = CatalogScreen.TAXES },
                onProfiles = { message = null; screen = CatalogScreen.PROFILES },
                onDynamic = { context.startActivity(Intent(context, DynamicCatalogHubActivityV030::class.java)) },
                onClose = onClose,
            )

            CatalogScreen.PRODUCTS -> ProductMasterScreen(
                store = store,
                refresh = refresh,
                actor = actor,
                initialBarcode = initialBarcode,
                onSaved = { saved("商品マスターを保存しました") },
                onBack = ::returnToCatalogOriginV209,
            )

            CatalogScreen.DEPARTMENTS -> DepartmentMasterScreen(
                store = store,
                refresh = refresh,
                actor = actor,
                onSaved = { saved("部門を保存しました") },
                onBack = ::returnToCatalogOriginV209,
            )

            CatalogScreen.GROUPS -> GroupMasterScreen(
                store = store,
                refresh = refresh,
                actor = actor,
                onSaved = { saved("グループを保存しました") },
                onBack = ::returnToCatalogOriginV209,
            )

            CatalogScreen.LAYOUT -> ButtonLayoutScreen(
                store = store,
                refresh = refresh,
                actor = actor,
                onSaved = { saved("商品ボタン配置を保存しました") },
                onBack = ::returnToCatalogOriginV209,
            )

            CatalogScreen.TAXES -> TaxMasterScreen(
                store = store,
                refresh = refresh,
                actor = actor,
                onSaved = { saved("税区分マスターを保存しました") },
                onBack = ::returnToCatalogOriginV209,
            )

            CatalogScreen.PROFILES -> SalesProfileScreen(
                store = store,
                refresh = refresh,
                actor = actor,
                onSaved = { saved(it) },
                onBack = ::returnToCatalogOriginV209,
            )
        }
    }
}

@Composable
private fun CatalogMenuScreen(
    store: CatalogMasterStore,
    refresh: Int,
    message: String?,
    onProducts: () -> Unit,
    onDepartments: () -> Unit,
    onGroups: () -> Unit,
    onLayout: () -> Unit,
    onTaxes: () -> Unit,
    onProfiles: () -> Unit,
    onDynamic: () -> Unit,
    onClose: () -> Unit,
) {
    val products = remember(refresh) { store.listProducts() }
    val departments = remember(refresh) { store.listDepartments() }
    val groups = remember(refresh) { store.listGroups() }
    val activeProfile = remember(refresh) { store.activeProfile() }
    Column(Modifier.fillMaxSize()) {
        CatalogHeader("", "商品・部門・税・販売条件", onClose)
        Column(Modifier.fillMaxSize().padding(24.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                SummaryCard("商品", "${products.count { it.enabled }}件", Modifier.weight(1f))
                SummaryCard("部門", "${departments.count { it.enabled }}件", Modifier.weight(1f))
                SummaryCard("グループ", "${groups.count { it.enabled }}件", Modifier.weight(1f))
                SummaryCard("現在の販売プロファイル", activeProfile?.name ?: "未設定", Modifier.weight(1.4f))
            }
            Spacer(Modifier.height(12.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                OutlinedButton(
                    onClick = onDynamic,
                    modifier = Modifier.width(240.dp).height(46.dp),
                ) { Text("任意税率・メニュー改定", fontWeight = FontWeight.Bold) }
            }
            if (message != null) {
                Spacer(Modifier.height(12.dp))
                Text(message, color = Color(0xFF2E7D32), fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(18.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                MenuTile("SCR-600", "商品マスター", "商品コード・名称・価格・税区分・所属", onProducts, Modifier.weight(1f))
                MenuTile("SCR-610", "部門マスター", "商品が所属する部門", onDepartments, Modifier.weight(1f))
                MenuTile("SCR-610", "グループマスター", "部門配下の分析・表示グループ", onGroups, Modifier.weight(1f))
            }
            Spacer(Modifier.height(16.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                MenuTile("SCR-620", "商品ボタン配置", "最大9ページ・各24ボタン", onLayout, Modifier.weight(1f))
                MenuTile("SCR-630A", "税区分マスター", "非課税・10%内外税・8%内外税", onTaxes, Modifier.weight(1f))
                MenuTile("SCR-631", "販売プロファイル", "時間帯別価格・税区分", onProfiles, Modifier.weight(1f))
            }
            Spacer(Modifier.height(16.dp))
            Text(
                "保存後、販売画面へ戻ると商品ボタンと現在時刻の販売プロファイルが自動反映されます。保留済み伝票は登録時の価格・税区分スナップショットを維持します。",
                color = Color.DarkGray,
            )
        }
    }
}

@Composable
private fun DepartmentMasterScreen(
    store: CatalogMasterStore,
    refresh: Int,
    actor: String,
    onSaved: () -> Unit,
    onBack: () -> Unit,
) {
    val rows = remember(refresh) { store.listDepartments() }
    var selected by remember { mutableStateOf<DepartmentRecord?>(null) }
    var code by remember { mutableStateOf("") }
    var name by remember { mutableStateOf("") }
    var order by remember { mutableStateOf("10") }
    var enabled by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }

    var resetRevisionV213 by remember { mutableIntStateOf(0) }
    fun draftV213(): List<Any?> = listOf(code, name, order, enabled)
    var savedDraftV213 by remember { mutableStateOf<List<Any?>?>(null) }
    val dirtyV213 = savedDraftV213 != null && draftV213() != savedDraftV213
    val protectV213 = rememberDraftTransitionV212(dirtyV213)
    LaunchedEffect(selected?.id, resetRevisionV213) {
        code = selected?.code.orEmpty()
        name = selected?.name.orEmpty()
        order = selected?.displayOrder?.toString() ?: "10"
        enabled = selected?.enabled ?: true
        error = null
        savedDraftV213 = draftV213()
    }

    MasterSplitScreen("SCR-610", "部門マスター", { protectV213(onBack) }, left = {
        MasterListHeader("部門一覧", onNew = { protectV213 { selected = null; resetRevisionV213++ } })
        LazyColumn(Modifier.fillMaxSize()) {
            items(rows, key = { it.id }) { row ->
                MasterListRow(
                    title = "${row.code}  ${row.name}",
                    subtitle = "表示順 ${row.displayOrder} / ${if (row.enabled) "有効" else "停止"}",
                    selected = selected?.id == row.id,
                    onClick = { if (selected?.id != row.id) protectV213 { selected = row } },
                )
            }
        }
    }, right = {
        Text(if (selected == null) "部門を追加" else "部門を編集", fontSize = 23.sp, fontWeight = FontWeight.Bold, color = CmNavy)
        Spacer(Modifier.height(12.dp))
        MasterField(code, { code = it }, "部門コード", enabled = selected == null)
        MasterField(name, { name = it }, "部門名")
        MasterField(order, { order = it.filter(Char::isDigit).take(4) }, "表示順", KeyboardType.Number)
        EnabledCheck(enabled, { enabled = it })
        if (dirtyV213) Text("未保存の変更があります", color = Color(0xFFC62828))
        ErrorText(error)
        Spacer(Modifier.weight(1f))
        SaveButton {
            error = runCatching {
                store.saveDepartment(selected?.id, code, name, enabled, order.toIntOrNull() ?: 0, actor)
                onSaved()
                selected = null
                resetRevisionV213++
            }.exceptionOrNull()?.message
        }
    })
}

@Composable
private fun GroupMasterScreen(
    store: CatalogMasterStore,
    refresh: Int,
    actor: String,
    onSaved: () -> Unit,
    onBack: () -> Unit,
) {
    val rows = remember(refresh) { store.listGroups() }
    val departments = remember(refresh) { store.listDepartments().filter { it.enabled } }
    var selected by remember { mutableStateOf<ProductGroupRecord?>(null) }
    var code by remember { mutableStateOf("") }
    var name by remember { mutableStateOf("") }
    var departmentId by remember { mutableStateOf<Long?>(null) }
    var order by remember { mutableStateOf("10") }
    var enabled by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }

    var resetRevisionV213 by remember { mutableIntStateOf(0) }
    fun draftV213(): List<Any?> = listOf(code, name, departmentId, order, enabled)
    var savedDraftV213 by remember { mutableStateOf<List<Any?>?>(null) }
    val dirtyV213 = savedDraftV213 != null && draftV213() != savedDraftV213
    val protectV213 = rememberDraftTransitionV212(dirtyV213)
    LaunchedEffect(selected?.id, resetRevisionV213) {
        code = selected?.code.orEmpty()
        name = selected?.name.orEmpty()
        departmentId = selected?.departmentId ?: departments.firstOrNull()?.id
        order = selected?.displayOrder?.toString() ?: "10"
        enabled = selected?.enabled ?: true
        error = null
        savedDraftV213 = draftV213()
    }

    MasterSplitScreen("SCR-610", "グループマスター", { protectV213(onBack) }, left = {
        MasterListHeader("グループ一覧", onNew = { protectV213 { selected = null; resetRevisionV213++ } })
        LazyColumn(Modifier.fillMaxSize()) {
            items(rows, key = { it.id }) { row ->
                val dept = departments.firstOrNull { it.id == row.departmentId }?.name ?: "部門未設定"
                MasterListRow(
                    title = "${row.code}  ${row.name}",
                    subtitle = "$dept / 表示順 ${row.displayOrder} / ${if (row.enabled) "有効" else "停止"}",
                    selected = selected?.id == row.id,
                    onClick = { if (selected?.id != row.id) protectV213 { selected = row } },
                )
            }
        }
    }, right = {
        Text(if (selected == null) "グループを追加" else "グループを編集", fontSize = 23.sp, fontWeight = FontWeight.Bold, color = CmNavy)
        Spacer(Modifier.height(12.dp))
        MasterField(code, { code = it }, "グループコード", enabled = selected == null)
        MasterField(name, { name = it }, "グループ名")
        CycleButton("所属部門", departments.firstOrNull { it.id == departmentId }?.name ?: "未設定") {
            departmentId = nextId(departments.map { it.id }, departmentId)
        }
        MasterField(order, { order = it.filter(Char::isDigit).take(4) }, "表示順", KeyboardType.Number)
        EnabledCheck(enabled, { enabled = it })
        if (dirtyV213) Text("未保存の変更があります", color = Color(0xFFC62828))
        ErrorText(error)
        Spacer(Modifier.weight(1f))
        SaveButton {
            error = runCatching {
                store.saveGroup(selected?.id, code, name, departmentId, enabled, order.toIntOrNull() ?: 0, actor)
                onSaved()
                selected = null
                resetRevisionV213++
            }.exceptionOrNull()?.message
        }
    })
}

@Composable
private fun ProductMasterScreen(
    store: CatalogMasterStore,
    refresh: Int,
    actor: String,
    initialBarcode: String,
    onSaved: () -> Unit,
    onBack: () -> Unit,
) {
    val products = remember(refresh) { store.listProducts() }
    val departments = remember(refresh) { store.listDepartments().filter { it.enabled } }
    val groups = remember(refresh) { store.listGroups().filter { it.enabled } }
    var selected by remember { mutableStateOf<ProductMasterRecord?>(null) }
    var productId by remember { mutableStateOf("") }
    var name by remember { mutableStateOf("") }
    var kana by remember { mutableStateOf("") }
    var receiptShortName by remember { mutableStateOf("") }
    var barcode by remember(initialBarcode) { mutableStateOf(initialBarcode) }
    var price by remember { mutableStateOf("0") }
    var tax by remember { mutableStateOf(TaxCategory.INCLUDED_10) }
    var quantityMode by remember { mutableStateOf(QuantityMode.INTEGER) }
    var departmentId by remember { mutableStateOf<Long?>(null) }
    var groupId by remember { mutableStateOf<Long?>(null) }
    var enabled by remember { mutableStateOf(true) }
    var color by remember { mutableStateOf("BLUE") }
    var page by remember { mutableStateOf("1") }
    var slot by remember { mutableStateOf("1") }
    var error by remember { mutableStateOf<String?>(null) }
    var showProductDetailsV199 by remember { mutableStateOf(false) }
    var productQueryV205 by remember { mutableStateOf("") }
    var productEditRevisionV205 by remember { mutableIntStateOf(0) }
    var useInitialBarcodeV205 by remember(initialBarcode) { mutableStateOf(true) }
    fun productDraftV212(): List<Any?> = listOf(
        productId, name, kana, receiptShortName, barcode, price, tax, quantityMode,
        departmentId, groupId, enabled, color, page, slot,
    )
    var savedProductV212 by remember { mutableStateOf<List<Any?>?>(null) }
    val productDirtyV212 = savedProductV212 != null && productDraftV212() != savedProductV212
    val protectProductV212 = rememberDraftTransitionV212(productDirtyV212)
    val visibleProductsV205 = products.filter { row ->
        productQueryV205.isBlank() || listOf(row.name, row.productId, row.barcode.orEmpty(), row.kana.orEmpty()).any { it.contains(productQueryV205.trim(), ignoreCase = true) }
    }

    LaunchedEffect(selected?.productId, productEditRevisionV205) {
        productId = selected?.productId.orEmpty()
        name = selected?.name.orEmpty()
        kana = selected?.kana.orEmpty()
        receiptShortName = selected?.receiptShortName.orEmpty()
        barcode = selected?.barcode ?: initialBarcode.takeIf { useInitialBarcodeV205 }.orEmpty()
        price = selected?.basePrice?.toString() ?: "0"
        tax = selected?.baseTaxCategory ?: TaxCategory.INCLUDED_10
        quantityMode = selected?.quantityMode ?: QuantityMode.INTEGER
        departmentId = selected?.departmentId ?: departments.firstOrNull()?.id
        groupId = selected?.groupId
        enabled = selected?.enabled ?: true
        color = selected?.buttonColor ?: "BLUE"
        page = selected?.pageNo?.toString() ?: "1"
        slot = selected?.slotNo?.toString() ?: nextFreeSlot(products).toString()
        error = null
        showProductDetailsV199 = false
        savedProductV212 = productDraftV212()
    }

    MasterSplitScreen("SCR-600", "商品マスター", { protectProductV212(onBack) }, leftWeight = 0.44f, left = {
        MasterListHeader("商品一覧 ${visibleProductsV205.size}件", onNew = {
            protectProductV212 {
                useInitialBarcodeV205 = false
                selected = null
                productEditRevisionV205++
            }
        })
        MasterField(productQueryV205, { productQueryV205 = it }, "商品名・コードで検索")
        LazyColumn(Modifier.fillMaxSize()) {
            if (visibleProductsV205.isEmpty()) item { Text("該当する商品がありません", color = Color.DarkGray) }
            items(visibleProductsV205, key = { it.productId }) { row ->
                val dept = departments.firstOrNull { it.id == row.departmentId }?.name ?: "未分類"
                MasterListRow(
                    title = "${row.productId}  ${row.name}",
                    subtitle = "${row.basePrice}円 / ${row.baseTaxCategory.displayName} / ${row.quantityMode.displayName} / $dept / ${row.pageNo}P-${row.slotNo}",
                    selected = selected?.productId == row.productId,
                    disabled = !row.enabled,
                    onClick = { if (selected?.productId != row.productId) protectProductV212 { selected = row } },
                )
            }
        }
    }, right = {
        Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState())) {
            Text(if (selected == null) "商品を追加" else "商品を編集", fontSize = 23.sp, fontWeight = FontWeight.Bold, color = CmNavy)
            Spacer(Modifier.height(10.dp))
            MasterField(productId, { productId = it }, "商品コード", enabled = selected == null)
            MasterField(name, { name = it }, "商品名")
            MasterField(barcode, { barcode = it.filterNot(Char::isWhitespace).take(64) }, "バーコード（任意・一意）")
            MasterField(price, { price = it.filter(Char::isDigit).take(8) }, "基準価格（円）", KeyboardType.Number)
            CatalogChoiceV205("税区分", tax.displayName, TaxCategory.entries.map { it to it.displayName }) { tax = it }
            CatalogChoiceV205("部門", departments.firstOrNull { it.id == departmentId }?.name ?: "未設定", departments.map { it.id to it.name }) {
                departmentId = it
                val validGroups = groups.filter { it.departmentId == departmentId }
                if (groupId !in validGroups.map { it.id }) groupId = validGroups.firstOrNull()?.id
            }
            val availableGroups = groups.filter { departmentId == null || it.departmentId == departmentId }
            CatalogChoiceV205("グループ", availableGroups.firstOrNull { it.id == groupId }?.name ?: "未設定",
                listOf<Pair<Long?, String>>(null to "未設定") + availableGroups.map { it.id to it.name }) { groupId = it }
            EnabledCheck(enabled, { enabled = it })
            SimpleSettingsDetailsV199(showProductDetailsV199) { showProductDetailsV199 = !showProductDetailsV199 }
            if (showProductDetailsV199) {
            MasterField(receiptShortName, { receiptShortName = it.take(60) }, "レシート用短縮名（任意）")
            MasterField(kana, { kana = it.take(60) }, "かな（検索用・任意）")
            CatalogChoiceV205("数量方式", quantityMode.displayName, QuantityMode.entries.map { it to it.displayName }) { quantityMode = it }
            Text("整数＝通常商品、量り売り＝0.01単位の小数数量を許可します。", color = Color.DarkGray, fontSize = 12.sp)
            CycleButton("ボタン色", color) {
                val colors = CatalogMasterStore.BUTTON_COLORS.toList().sorted()
                color = colors[(colors.indexOf(color).coerceAtLeast(0) + 1) % colors.size]
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Box(Modifier.weight(1f)) { MasterField(page, { page = it.filter(Char::isDigit).take(1) }, "ページ", KeyboardType.Number) }
                Box(Modifier.weight(1f)) { MasterField(slot, { slot = it.filter(Char::isDigit).take(2) }, "位置1～24", KeyboardType.Number) }
            }
            }
        }
        if (productDirtyV212) Text("未保存の変更があります", color = Color(0xFFC62828))
        ErrorText(error)
        Spacer(Modifier.height(6.dp))
        SaveButton {
                error = runCatching {
                    store.saveProduct(
                        originalId = selected?.productId,
                        productId = productId,
                        name = name,
                        basePrice = price.toLongOrNull() ?: 0,
                        taxCategory = tax,
                        departmentId = departmentId,
                        groupId = groupId,
                        enabled = enabled,
                        buttonColor = color,
                        pageNo = page.toIntOrNull() ?: 1,
                        slotNo = slot.toIntOrNull() ?: 1,
                        actor = actor,
                        kana = kana,
                        barcode = barcode,
                        receiptShortName = receiptShortName,
                        quantityMode = quantityMode,
                    )
                    onSaved()
                    useInitialBarcodeV205 = false
                    selected = null
                    productEditRevisionV205++
                }.exceptionOrNull()?.message
            }
    })
}

@Composable
private fun ButtonLayoutScreen(
    store: CatalogMasterStore,
    refresh: Int,
    actor: String,
    onSaved: () -> Unit,
    onBack: () -> Unit,
) {
    val products = remember(refresh) { store.listProducts(false) }
    var selectedId by remember { mutableStateOf<String?>(null) }
    var pendingSlotV206 by remember { mutableStateOf<Pair<Int, Int>?>(null) }
    var layoutQueryV206 by remember { mutableStateOf("") }
    var layoutMessageV206 by remember { mutableStateOf<String?>(null) }
    var page by remember { mutableIntStateOf(products.firstOrNull()?.pageNo ?: 1) }
    var error by remember { mutableStateOf<String?>(null) }
    val selected = products.firstOrNull { it.productId == selectedId }
    val pending = pendingSlotV206
    if (pending != null && selected != null) {
        val destination = products.firstOrNull { it.pageNo == pending.first && it.slotNo == pending.second }
        AlertDialog(
            onDismissRequest = { pendingSlotV206 = null },
            title = { Text(if (destination == null) "商品を移動しますか？" else "商品を入れ替えますか？") },
            text = { Text("${selected.name} → ${pending.first}ページ・${pending.second}番" +
                (destination?.let { "\n${it.name} と入れ替えます" } ?: "")) },
            confirmButton = {
                Button(onClick = {
                    pendingSlotV206 = null
                    error = runCatching {
                        store.moveProduct(selected.productId, pending.first, pending.second, actor)
                        layoutMessageV206 = "${selected.name} の配置を変更しました"
                        onSaved()
                    }.exceptionOrNull()?.message
                }) { Text("配置を確定") }
            },
            dismissButton = { TextButton(onClick = { pendingSlotV206 = null }) { Text("やめる") } },
        )
    }

    Column(Modifier.fillMaxSize()) {
        CatalogHeader("SCR-620", "商品ボタン配置", onBack)
        Row(Modifier.fillMaxSize().padding(16.dp), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            CatalogPanel(Modifier.weight(0.45f).fillMaxHeight()) {
                Text("移動する商品", fontSize = 21.sp, fontWeight = FontWeight.Bold, color = CmNavy)
                MasterField(layoutQueryV206, { layoutQueryV206 = it }, "商品名で検索")
                Spacer(Modifier.height(8.dp))
                LazyColumn(Modifier.weight(1f)) {
                    items(products.filter { it.name.contains(layoutQueryV206.trim(), ignoreCase = true) || it.productId.contains(layoutQueryV206.trim(), ignoreCase = true) }, key = { it.productId }) { product ->
                        MasterListRow(
                            title = product.name,
                            subtitle = "${product.pageNo}P-${product.slotNo} / ${product.basePrice}円",
                            selected = selectedId == product.productId,
                            onClick = { selectedId = product.productId; page = product.pageNo; error = null; layoutMessageV206 = null },
                        )
                    }
                }
            }
            CatalogPanel(Modifier.weight(1f).fillMaxHeight()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("ページ $page", fontSize = 23.sp, fontWeight = FontWeight.Bold, color = CmNavy)
                    Spacer(Modifier.weight(1f))
                    OutlinedButton(onClick = { page = if (page <= 1) 9 else page - 1 }) { Text("前") }
                    Spacer(Modifier.width(8.dp))
                    OutlinedButton(onClick = { page = if (page >= 9) 1 else page + 1 }) { Text("次") }
                }
                Text(selected?.let { "移動する商品：${it.name}。配置先を選んでください" } ?: "左の商品一覧から移動する商品を選んでください", color = CmNavy, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(10.dp))
                Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
                    repeat(6) { row ->
                        Row(Modifier.fillMaxWidth().heightIn(min = 64.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            repeat(4) { column ->
                                val slotNo = row * 4 + column + 1
                                val product = products.firstOrNull { it.pageNo == page && it.slotNo == slotNo }
                                Button(
                                    onClick = {
                                        pendingSlotV206 = page to slotNo
                                    },
                                    enabled = selected != null && product?.productId != selectedId,
                                    modifier = Modifier.weight(1f).heightIn(min = 64.dp).padding(vertical = 3.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = layoutColor(product?.buttonColor),
                                        contentColor = CmNavy,
                                    ),
                                    border = BorderStroke(if (product?.productId == selectedId) 3.dp else 1.dp, if (product?.productId == selectedId) CmDanger else CmBorder),
                                ) {
                                    Text(
                                        if (product == null) "$slotNo\n空き" else "$slotNo\n${product.name}\n${product.basePrice}円",
                                        textAlign = TextAlign.Center,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                    )
                                }
                            }
                        }
                    }
                }
                ErrorText(error)
                if (error == null) layoutMessageV206?.let { Text(it, color = Color(0xFF2E7D32), fontWeight = FontWeight.Bold) }
            }
        }
    }
}

@Composable
private fun TaxMasterScreen(
    store: CatalogMasterStore,
    refresh: Int,
    actor: String,
    onSaved: () -> Unit,
    onBack: () -> Unit,
) {
    val rows = remember(refresh) { store.listTaxMasters() }
    var selected by remember { mutableStateOf(rows.firstOrNull()) }
    var label by remember { mutableStateOf(selected?.label.orEmpty()) }
    var enabled by remember { mutableStateOf(selected?.enabled ?: true) }
    var validFrom by remember { mutableStateOf(selected?.validFrom.orEmpty()) }
    var validTo by remember { mutableStateOf(selected?.validTo.orEmpty()) }
    var error by remember { mutableStateOf<String?>(null) }

    fun taxDraftV214(): List<Any?> = listOf(label, enabled, validFrom, validTo)
    var savedTaxV214 by remember { mutableStateOf(taxDraftV214()) }
    val taxDirtyV214 = taxDraftV214() != savedTaxV214
    val protectTaxV214 = rememberDraftTransitionV212(taxDirtyV214)
    fun loadTaxV214() {
        label = selected?.label.orEmpty()
        enabled = selected?.enabled ?: true
        validFrom = selected?.validFrom.orEmpty()
        validTo = selected?.validTo.orEmpty()
        error = null
        savedTaxV214 = taxDraftV214()
    }
    LaunchedEffect(selected?.systemKey) { loadTaxV214() }

    MasterSplitScreen("SCR-630A", "税区分マスター", { protectTaxV214(onBack) }, left = {
        Text("税区分一覧", fontSize = 21.sp, fontWeight = FontWeight.Bold, color = CmNavy)
        Spacer(Modifier.height(8.dp))
        LazyColumn(Modifier.fillMaxSize()) {
            items(rows, key = { it.systemKey }) { row ->
                MasterListRow(
                    title = row.label,
                    subtitle = "${row.ratePercent}% / ${row.priceMode} / ${if (row.reduced) "軽減" else "標準"} / ${if (row.enabled) "有効" else "停止"}",
                    selected = selected?.systemKey == row.systemKey,
                    onClick = { if (selected?.systemKey != row.systemKey) protectTaxV214 { selected = row } },
                )
            }
        }
    }, right = {
        val row = selected
        Text("税区分を編集", fontSize = 23.sp, fontWeight = FontWeight.Bold, color = CmNavy)
        Spacer(Modifier.height(12.dp))
        if (row != null) {
            ValueLine("システムキー", row.systemKey)
            ValueLine("税率", "${row.ratePercent}%")
            ValueLine("課税方式", row.priceMode)
            MasterField(label, { label = it }, "表示名")
            MasterField(validFrom, { validFrom = it.take(10) }, "適用開始日 YYYY-MM-DD（任意）")
            MasterField(validTo, { validTo = it.take(10) }, "適用終了日 YYYY-MM-DD（任意）")
            EnabledCheck(enabled, { enabled = it })
            Text("税率・内外税方式は会計整合性のため、この版ではシステム5区分を固定して名称・有効期間のみ編集します。", color = Color.DarkGray, fontSize = 13.sp)
            if (taxDirtyV214) Text("未保存の変更があります", color = Color(0xFFC62828))
            ErrorText(error)
            Spacer(Modifier.weight(1f))
            SaveButton {
                error = runCatching {
                    store.saveTaxMaster(row.copy(label = label, enabled = enabled, validFrom = validFrom, validTo = validTo), actor)
                    selected = store.listTaxMasters().firstOrNull { it.systemKey == row.systemKey }
                    loadTaxV214()
                    onSaved()
                }.exceptionOrNull()?.message
            }
        }
    })
}

@Composable
private fun SalesProfileScreen(
    store: CatalogMasterStore,
    refresh: Int,
    actor: String,
    onSaved: (String) -> Unit,
    onBack: () -> Unit,
) {
    val profiles = remember(refresh) { store.listProfiles() }
    val products = remember(refresh) { store.listProducts() }
    var selected by remember { mutableStateOf<SalesProfileRecord?>(profiles.firstOrNull()) }
    var code by remember { mutableStateOf("") }
    var name by remember { mutableStateOf("") }
    var start by remember { mutableStateOf("00:00") }
    var end by remember { mutableStateOf("00:00") }
    var priority by remember { mutableStateOf("0") }
    var enabled by remember { mutableStateOf(true) }
    var isDefault by remember { mutableStateOf(false) }
    var overrideProductId by remember { mutableStateOf(products.firstOrNull()?.productId) }
    var overridePrice by remember { mutableStateOf("") }
    var overrideTax by remember { mutableStateOf<TaxCategory?>(null) }
    var error by remember { mutableStateOf<String?>(null) }

    var resetProfileV214 by remember { mutableIntStateOf(0) }
    fun profileDraftV214(): List<Any?> = listOf(code, name, start, end, priority, enabled, isDefault)
    fun overrideDraftV214(): List<Any?> = listOf(overridePrice, overrideTax)
    var savedProfileV214 by remember { mutableStateOf<List<Any?>?>(null) }
    var savedOverrideV214 by remember { mutableStateOf<List<Any?>?>(null) }
    val profileDirtyV214 = savedProfileV214 != null && profileDraftV214() != savedProfileV214
    val overrideDirtyV214 = savedOverrideV214 != null && overrideDraftV214() != savedOverrideV214
    val protectProfileV214 = rememberDraftTransitionV212(profileDirtyV214 || overrideDirtyV214)
    val protectOverrideV214 = rememberDraftTransitionV212(overrideDirtyV214)
    fun loadProfileV214() {
        code = selected?.code.orEmpty()
        name = selected?.name.orEmpty()
        start = selected?.let { SalesProfileRecord.minuteText(it.startMinute) } ?: "00:00"
        end = selected?.let { SalesProfileRecord.minuteText(it.endMinute) } ?: "00:00"
        priority = selected?.priority?.toString() ?: "0"
        enabled = selected?.enabled ?: true
        isDefault = selected?.isDefault ?: false
        savedProfileV214 = profileDraftV214()
    }
    fun loadOverrideV214() {
        val currentOverride = selected?.let { profile -> store.listOverrides(profile.id).firstOrNull { it.productId == overrideProductId } }
        overridePrice = currentOverride?.unitPrice?.toString().orEmpty()
        overrideTax = currentOverride?.taxCategory
        savedOverrideV214 = overrideDraftV214()
    }
    // Refreshing the lists after saving one pane must not reset the other pane.
    LaunchedEffect(selected?.id, resetProfileV214) {
        loadProfileV214()
        loadOverrideV214()
        error = null
    }

    Column(Modifier.fillMaxSize()) {
        CatalogHeader("SCR-631", "販売プロファイル", { protectProfileV214(onBack) })
        Row(Modifier.fillMaxSize().padding(14.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            CatalogPanel(Modifier.width(330.dp).fillMaxHeight()) {
                MasterListHeader("プロファイル一覧", onNew = { protectProfileV214 { selected = null; resetProfileV214++ } })
                LazyColumn(Modifier.weight(1f)) {
                    items(profiles, key = { it.id }) { row ->
                        MasterListRow(
                            title = "${row.code}  ${row.name}",
                            subtitle = "${row.timeLabel} / 優先${row.priority} / ${if (row.isDefault) "既定" else "時間帯"}",
                            selected = selected?.id == row.id,
                            disabled = !row.enabled,
                            onClick = { if (selected?.id != row.id) protectProfileV214 { selected = row } },
                        )
                    }
                }
                Text("現在：${store.activeProfile()?.name ?: "未設定"}", color = Color(0xFF2E7D32), fontWeight = FontWeight.Bold)
            }
            CatalogPanel(Modifier.weight(0.95f).fillMaxHeight()) {
                Text(if (selected == null) "プロファイルを追加" else "プロファイルを編集", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = CmNavy)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(Modifier.weight(1f)) { MasterField(code, { code = it }, "コード", enabled = selected == null) }
                    Box(Modifier.weight(1f)) { MasterField(name, { name = it }, "名称") }
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(Modifier.weight(1f)) { MasterField(start, { start = it.take(5) }, "開始 HH:mm") }
                    Box(Modifier.weight(1f)) { MasterField(end, { end = it.take(5) }, "終了 HH:mm") }
                    Box(Modifier.weight(0.7f)) { MasterField(priority, { priority = it.filter(Char::isDigit).take(4) }, "優先度", KeyboardType.Number) }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(enabled, { enabled = it })
                    Text("有効")
                    Spacer(Modifier.width(18.dp))
                    Checkbox(isDefault, { isDefault = it })
                    Text("既定プロファイル")
                }
                Text("開始＝終了は終日。日付をまたぐ時間帯（例 17:00～02:00）にも対応します。", color = Color.DarkGray, fontSize = 13.sp)
                if (profileDirtyV214) Text("プロファイルに未保存の変更があります", color = Color(0xFFC62828))
                ErrorText(error)
                Spacer(Modifier.weight(1f))
                SaveButton {
                    error = runCatching {
                        val id = store.saveProfile(
                            id = selected?.id,
                            code = code,
                            name = name,
                            enabled = enabled,
                            startMinute = CatalogValidation.parseTime(start),
                            endMinute = CatalogValidation.parseTime(end),
                            priority = priority.toIntOrNull() ?: 0,
                            isDefault = isDefault,
                            actor = actor,
                        )
                        selected = store.listProfiles().firstOrNull { it.id == id }
                        loadProfileV214()
                        onSaved("販売プロファイルを保存しました")
                    }.exceptionOrNull()?.message
                }
            }
            CatalogPanel(Modifier.weight(1.05f).fillMaxHeight()) {
                Text("商品別の価格・税区分", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = CmNavy)
                Text("選択中プロファイルだけに適用する上書きです。空欄は商品の基準設定を使用します。", color = Color.DarkGray, fontSize = 13.sp)
                Spacer(Modifier.height(8.dp))
                if (selected == null) {
                    Text("先にプロファイルを保存してください", color = CmNavy)
                } else {
                CycleButton("商品", products.firstOrNull { it.productId == overrideProductId }?.name ?: "商品未登録") {
                    val next = nextString(products.map { it.productId }, overrideProductId)
                    if (next != overrideProductId) protectOverrideV214 {
                        overrideProductId = next
                        loadOverrideV214()
                    }
                }
                MasterField(overridePrice, { overridePrice = it.filter(Char::isDigit).take(8) }, "上書き価格（空欄＝基準）", KeyboardType.Number)
                CycleButton("上書き税区分", overrideTax?.displayName ?: "基準税区分") {
                    overrideTax = when (val current = overrideTax) {
                        null -> TaxCategory.entries.first()
                        TaxCategory.entries.last() -> null
                        else -> TaxCategory.entries[current.ordinal + 1]
                    }
                }
                val product = products.firstOrNull { it.productId == overrideProductId }
                if (product != null) {
                    ValueLine("基準", "${product.basePrice}円 / ${product.baseTaxCategory.displayName}")
                }
                if (overrideDirtyV214) Text("商品別設定に未保存の変更があります", color = Color(0xFFC62828))
                Spacer(Modifier.weight(1f))
                Button(
                    onClick = {
                        val profile = selected
                        val productId = overrideProductId
                        if (profile == null || productId == null) {
                            error = "先に販売プロファイルと商品を選択してください"
                        } else {
                            error = runCatching {
                                store.saveOverride(profile.id, productId, overridePrice.toLongOrNull(), overrideTax, actor)
                                loadOverrideV214()
                                onSaved("商品別プロファイル設定を保存しました")
                            }.exceptionOrNull()?.message
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(54.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = CmBlue),
                ) { Text("商品別設定を保存", fontWeight = FontWeight.Bold) }
                }
            }
        }
    }
}

@Composable
private fun MasterSplitScreen(
    screenId: String,
    title: String,
    onBack: () -> Unit,
    leftWeight: Float = 0.46f,
    left: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit,
    right: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit,
) {
    Column(Modifier.fillMaxSize()) {
        CatalogHeader(screenId, title, onBack)
        Row(Modifier.fillMaxSize().padding(16.dp), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            CatalogPanel(Modifier.weight(leftWeight).fillMaxHeight(), left)
            CatalogPanel(Modifier.weight(1f - leftWeight).fillMaxHeight(), right)
        }
    }
}

@Composable
private fun CatalogHeader(screenId: String, title: String, onBack: () -> Unit) {
    RegisterTopBarV141(title = title, onBack = onBack)
}

@Composable
private fun CatalogPanel(
    modifier: Modifier = Modifier,
    content: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit,
) {
    Card(
        modifier,
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, CmBorder),
    ) {
        Column(Modifier.fillMaxSize().padding(16.dp), content = content)
    }
}

@Composable
private fun SummaryCard(label: String, value: String, modifier: Modifier) {
    Card(modifier, colors = CardDefaults.cardColors(containerColor = Color.White), border = BorderStroke(1.dp, CmBorder)) {
        Column(Modifier.padding(16.dp)) {
            Text(label, color = Color.DarkGray)
            Text(value, fontSize = 24.sp, fontWeight = FontWeight.Bold, color = CmNavy)
        }
    }
}

@Composable
private fun MenuTile(screenId: String, title: String, description: String, onClick: () -> Unit, modifier: Modifier) {
    Card(
        modifier.height(155.dp).clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, CmBorder),
    ) {
        Column(Modifier.fillMaxSize().padding(18.dp)) {
            Text(screenId, color = CmBlue, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            Text(title, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = CmNavy)
            Spacer(Modifier.height(6.dp))
            Text(description, color = Color.DarkGray)
        }
    }
}

@Composable
private fun MasterListHeader(title: String, onNew: () -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(title, fontSize = 21.sp, fontWeight = FontWeight.Bold, color = CmNavy)
        Spacer(Modifier.weight(1f))
        OutlinedButton(onClick = onNew) { Text("新規") }
    }
    Spacer(Modifier.height(8.dp))
}

@Composable
private fun MasterListRow(
    title: String,
    subtitle: String,
    selected: Boolean,
    disabled: Boolean = false,
    onClick: () -> Unit,
) {
    Column(
        Modifier.fillMaxWidth()
            .background(if (selected) CmPaleBlue else Color.Transparent, RoundedCornerShape(6.dp))
            .clickable(onClick = onClick)
            .padding(10.dp),
    ) {
        Text(title, fontWeight = FontWeight.Bold, color = if (disabled) Color.Gray else CmNavy)
        Text(subtitle, fontSize = 13.sp, color = if (disabled) CmDanger else Color.DarkGray)
    }
}

@Composable
private fun MasterField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    keyboardType: KeyboardType = KeyboardType.Text,
    enabled: Boolean = true,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        singleLine = true,
        enabled = enabled,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
    )
}

@Composable
private fun <T> CatalogChoiceV205(label: String, current: String, choices: List<Pair<T, String>>, onSelected: (T) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    Box(Modifier.fillMaxWidth()) {
        OutlinedButton(onClick = { expanded = true }, enabled = choices.isNotEmpty(),
            modifier = Modifier.fillMaxWidth().height(54.dp)) {
            Text("$label：$current", modifier = Modifier.weight(1f), textAlign = TextAlign.Start)
            Text("▼")
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            choices.forEach { (option, title) ->
                DropdownMenuItem(text = { Text(title) }, onClick = { expanded = false; onSelected(option) })
            }
        }
    }
}

@Composable
private fun CycleButton(label: String, value: String, onClick: () -> Unit) {
    OutlinedButton(onClick = onClick, modifier = Modifier.fillMaxWidth().height(54.dp).padding(vertical = 3.dp)) {
        Text("$label：$value", textAlign = TextAlign.Center)
    }
}

@Composable
private fun EnabledCheck(enabled: Boolean, onChanged: (Boolean) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Checkbox(checked = enabled, onCheckedChange = onChanged)
        Text(if (enabled) "有効" else "停止", fontWeight = FontWeight.Bold, color = if (enabled) Color(0xFF2E7D32) else CmDanger)
    }
}

@Composable
private fun SaveButton(onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().height(56.dp),
        colors = ButtonDefaults.buttonColors(containerColor = CmBlue),
    ) { Text("保存", fontWeight = FontWeight.Bold, fontSize = 17.sp) }
}

@Composable
private fun ErrorText(error: String?) {
    if (error != null) {
        Spacer(Modifier.height(8.dp))
        Text(error, color = CmDanger, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun ValueLine(label: String, value: String) {
    Row(Modifier.fillMaxWidth().padding(vertical = 5.dp)) {
        Text(label, modifier = Modifier.width(130.dp), color = Color.DarkGray)
        Text(value, fontWeight = FontWeight.Bold, color = CmNavy)
    }
}

private fun nextId(values: List<Long>, current: Long?): Long? {
    if (values.isEmpty()) return null
    val index = values.indexOf(current)
    return values[(index + 1).coerceAtLeast(0) % values.size]
}

private fun nextNullableId(values: List<Long>, current: Long?): Long? {
    if (values.isEmpty()) return null
    if (current == null) return values.first()
    val index = values.indexOf(current)
    return if (index < 0 || index == values.lastIndex) null else values[index + 1]
}

private fun nextString(values: List<String>, current: String?): String? {
    if (values.isEmpty()) return null
    val index = values.indexOf(current)
    return values[(index + 1).coerceAtLeast(0) % values.size]
}

private fun nextFreeSlot(products: List<ProductMasterRecord>): Int =
    (1..24).firstOrNull { slot -> products.none { it.pageNo == 1 && it.slotNo == slot } } ?: 1

private fun layoutColor(name: String?): Color = when (name) {
    "GREEN" -> CmPaleGreen
    "YELLOW" -> CmPaleYellow
    "PINK" -> Color(0xFFFFEAF0)
    "GRAY" -> Color(0xFFECEFF1)
    "WHITE" -> Color.White
    else -> CmPaleBlue
}
