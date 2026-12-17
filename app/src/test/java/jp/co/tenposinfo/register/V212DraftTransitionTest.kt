package jp.co.tenposinfo.register
import java.io.File
import org.junit.Assert.assertTrue
import org.junit.Assert.assertFalse
import org.junit.Test

class V212DraftTransitionTest {
    private fun src(name: String) = File("src/main/java/jp/co/tenposinfo/register/$name").readText()
    @Test fun draftGuardUsesExplicitDiscardAndOnePendingAction() {
        val s = src("SettingsExitGuardV211.kt").substringAfter("fun rememberDraftTransitionV212")
        assertTrue(s.contains("if (pending == null)"))
        assertTrue(s.contains("if (dirty) pending = action else action()"))
        assertTrue(s.contains("保存せず移動"))
        assertTrue(s.contains("編集を続ける"))
        assertTrue(s.contains("pending = null"))
        assertFalse(s.contains("store.save("))
    }
    @Test fun productProtectsSelectionAndNewAndBack() {
        val s = src("CatalogSettingsActivity.kt")
        assertTrue(s.contains("productDraftV212() != savedProductV212"))
        assertTrue(s.contains("savedProductV212 = productDraftV212()"))
        assertTrue(s.contains("protectProductV212(onBack)"))
        assertTrue(s.contains("protectProductV212 { selected = row }"))
        assertTrue(s.contains("protectProductV212 {\n                useInitialBarcodeV205 = false"))
        assertTrue(s.contains("store.saveProduct("))
    }
    @Test fun operatorProtectsDraftWithoutPersistingPin() {
        val s = src("AdminSettingsActivity.kt")
        assertTrue(s.contains("listOf(code, name, role, enabled, pinRequired, permissions)"))
        assertTrue(s.contains("pin.isNotBlank() ||"))
        assertTrue(s.contains("protectOperatorV212(onBack)"))
        assertTrue(s.contains("protectOperatorV212 { selectedId = operator.id"))
        assertTrue(s.contains("protectOperatorV212 { selectedId = null"))
        assertTrue(s.contains("enabled = !operatorDirtyV212"))
        assertTrue(s.contains("store.saveOperator("))
    }
    @Test fun printerProtectsProfileSwitchAndBusyExit() {
        val s = src("AdminSettingsActivity.kt")
        assertTrue(s.contains("printerDraftV212() != savedPrinterV212"))
        assertTrue(s.contains("savedPrinterV212 = printerDraftV212()"))
        assertTrue(s.contains("if (!testing) protectPrinterV212(onBack)"))
        assertTrue(s.contains("protectPrinterV212 { loadProfile(candidate)"))
        assertTrue(s.contains("protectPrinterV212 {\n                                    val draft = profileStore.createDraft()"))
        assertTrue(s.contains("未保存の変更も破棄されます。"))
        assertTrue(s.contains("store.savePrinterConfiguration(config, actorName)"))
    }
}
