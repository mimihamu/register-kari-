package jp.co.tenposinfo.register

import java.io.File
import org.junit.Assert.assertTrue
import org.junit.Assert.assertFalse
import org.junit.Test

class V199IndividualSettingsUsabilityTest {
    private fun src(name: String) = File("src/main/java/jp/co/tenposinfo/register/$name").readText()

    @Test fun productAndPrinterDetailsDefaultClosedButKeepOriginalPersistence() {
        val product = src("CatalogSettingsActivity.kt").substringAfter("private fun ProductMasterScreen(").substringBefore("private fun ButtonLayoutScreen(")
        assertTrue(product.contains("showProductDetailsV199 by remember { mutableStateOf(false) }"))
        assertTrue(product.indexOf("if (showProductDetailsV199)") < product.indexOf("MasterField(receiptShortName"))
        assertTrue(product.contains("store.saveProduct("))
        assertTrue(product.contains("quantityMode = quantityMode"))
        val printer = src("AdminSettingsActivity.kt").substringAfter("private fun PrinterSettingsScreen(").substringBefore("private fun ManagerPinScreen(")
        assertTrue(printer.contains("showPrinterDetailsV199 by remember { mutableStateOf(false) }"))
        assertTrue(printer.indexOf("if (showPrinterDetailsV199)") < printer.indexOf("DocumentPrintSettingsPanelV136"))
        assertTrue(printer.contains("profileStore.setDefault("))
        assertTrue(printer.contains("store.savePrinterConfiguration(config, actorName)"))
        assertTrue(printer.contains("store.testFourDocuments(it)"))
        assertTrue(printer.contains("store.testDrawer(it, actorName)"))
    }

    @Test fun choicesAndSavingAreExplicit() {
        val initial = src("InitialReleaseSettingsV135.kt")
        assertTrue(initial.contains("DropdownMenu(expanded = expanded"))
        assertTrue(initial.contains("onChange(option)"))
        assertFalse(initial.contains("onChange(values[(value.ordinal + 1) % values.size])"))
        assertTrue(initial.contains("Column(Modifier.weight(1f).fillMaxWidth().verticalScroll("))
        val receipt = src("ReceiptSettingsActivity.kt")
        assertTrue(receipt.contains("store.loadPrinterConfiguration()"))
        assertTrue(receipt.contains("if (updated != currentLayout) layoutStore.save(updated)"))
        assertTrue(receipt.contains("自動発行は保存済み。残りの設定を保存できません"))
        assertFalse(receipt.contains("自動発行設定を保存"))
        assertFalse(receipt.contains("表示・再印字設定を保存"))
    }

    @Test fun specializedOperationsStayReachable() {
        val tax = src("TaxInvoiceSettingsActivity.kt")
        assertTrue(tax.contains("if (showTaxDetailsV199) Card("))
        assertTrue(tax.contains("mixedTaxPolicy = policy"))
        val sync = src("SyncSettingsActivity.kt")
        assertTrue(sync.contains("if (showSyncDetailsV199) Card("))
        assertTrue(sync.contains("store.requeueStaged()"))
        assertTrue(sync.contains("GoogleDriveEasyConnectActivity::class.java"))
        assertTrue(sync.contains("未送信データを今すぐ送信"))
        val cd = src("CustomerDisplaySettingsActivity.kt")
        assertTrue(cd.contains("modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp).height(52.dp)"))
        assertTrue(cd.contains("CustomerDisplayRuntime.applySettings(context, config)"))
    }
}
