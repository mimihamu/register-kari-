package jp.co.tenposinfo.register
import java.io.File
import org.junit.Assert.assertTrue
import org.junit.Test
class V206ReversalTicketLayoutUsabilityTest {
    private fun src(name: String) = File("src/main/java/jp/co/tenposinfo/register/$name").readText()
    @Test fun reversalKeepsSafetyAndAllowsBlankQuantityIncrement() {
        val s = src("OperationsActivity.kt")
        assertTrue(s.contains("(inputText.isBlank() || parsedRequested != null)"))
        assertTrue(s.contains("返品（一部可）"))
        assertTrue(s.contains("取消（全商品）"))
        assertTrue(s.contains("enabled = canExecute"))
        assertTrue(s.contains("onExecute(saleId, type, quantityHundredths, reason, pin, requestId)"))
    }
    @Test fun placementRequiresExplicitSelectionAndConfirmation() {
        val s = src("CatalogSettingsActivity.kt").substringAfter("private fun ButtonLayoutScreen(").substringBefore("private fun TaxMasterScreen(")
        assertTrue(s.contains("mutableStateOf<String?>(null)"))
        assertTrue(s.contains("pendingSlotV206 = page to slotNo"))
        assertTrue(s.contains("配置を確定"))
        assertTrue(s.contains("store.moveProduct(selected.productId, pending.first, pending.second, actor)"))
        assertTrue(s.indexOf("confirmButton =") < s.indexOf("store.moveProduct("))
    }
    @Test fun ticketSplitKeepsValidation() {
        val s = src("MainActivity.kt")
        assertTrue(s.contains("保留して開く"))
        assertTrue(s.contains("splitDetailsV206"))
        assertTrue(s.contains("confirmEnabled = validation.canConfirm"))
    }
}
