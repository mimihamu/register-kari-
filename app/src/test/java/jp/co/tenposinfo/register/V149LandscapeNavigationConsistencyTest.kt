package jp.co.tenposinfo.register

import java.io.File
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Guard against landscape menus regressing to one long vertical stack. */
class V149LandscapeNavigationConsistencyTest {
    private val root = File("src/main/java/jp/co/tenposinfo/register")
    private fun source(file: String) = File(root, file).readText()

    @Test fun landscapeCatalogAndRevisionHubsKeepMultipleColumns() {
        val catalog = source("CatalogHubActivityV030.kt")
        assertTrue(catalog.contains("maxWidth < 420.dp -> 1"))
        assertTrue(catalog.contains("maxWidth < 700.dp -> 2"))
        assertTrue(catalog.contains("else -> 3"))
        assertTrue(catalog.contains("tiles.chunked(columns)"))
        assertTrue(catalog.contains("onBack = onClose"))
        val revision = source("DynamicCatalogHubActivityV030.kt")
        assertTrue(revision.contains("val compact = maxWidth < 700.dp"))
        assertTrue(revision.contains("val twoColumn = maxWidth < 1_080.dp"))
        assertTrue(revision.contains("else if (twoColumn)"))
        assertTrue(revision.contains("onBack = onClose"))
        for (src in listOf(catalog, revision)) {
            assertFalse(src.contains("maxHeight < 600.dp"))
            assertFalse(src.contains("metrics.isCompact || maxWidth < 1_080.dp"))
        }
    }

    @Test fun settingsHomeIsActionFirstAndKeepsErrorsVisible() {
        val src = source("AdminSettingsActivity.kt")
        assertTrue(SettingsHomeLayoutV198.columns(480f) == 2)
        assertTrue(SettingsHomeLayoutV198.columns(800f) == 3)
        assertTrue(SettingsHomeLayoutV198.columns(1280f) == 3)
        assertTrue(src.contains("items(visibleEntries.chunked(columns))"))
        assertTrue(src.contains("showOther -> maintenanceEntries"))
        assertTrue(src.contains("else -> dailyEntries + otherEntry"))
        assertTrue(src.contains("要確認："))
        assertFalse(src.contains("AsValueRow(\"未保存変更\""))
        assertTrue(src.contains("onBack = onClose"))
        assertTrue(src.contains("onClick = onLock"))
    }

    @Test fun majorSettingsAndManagementScreensHaveTopLeftBack() {
        val topBar = source("RegisterTopBarV141.kt")
        assertTrue(topBar.contains("onBack: (() -> Unit)? = null"))
        assertTrue(topBar.contains("if (onBack != null)"))
        assertTrue(topBar.contains("onClick = onBack"))
        assertTrue(topBar.contains("Text(\"戻る\""))
        for (file in listOf(
            "OperationsHubActivityV030.kt",
            "CatalogHubActivityV030.kt",
            "DynamicCatalogHubActivityV030.kt",
            "CatalogSettingsActivity.kt",
            "DynamicCatalogSettingsActivity.kt",
            "TaxPaymentSettingsHubActivity.kt",
            "TaxInvoiceSettingsActivity.kt",
            "PaymentSettingsActivity.kt",
            "ReceiptSettingsActivity.kt",
            "CustomerDisplaySettingsActivity.kt",
            "AutoBackupSettingsActivity.kt",
            "InitialReleaseSettingsV135.kt",
            "SyncSettingsActivity.kt",
            "DataProtectionActivity.kt",
            "OutboxDeliverySettingsActivity.kt",
            "PrinterToolsHubActivity.kt",
        )) {
            assertTrue(file, source(file).contains("onBack = "))
        }
        assertFalse(source("CatalogHubActivityV030.kt").contains("CatalogHubBottomV030(metrics, onClose)"))
        assertFalse(source("DynamicCatalogHubActivityV030.kt").contains("DynamicHubBottomV030(metrics, onClose)"))
    }
}
