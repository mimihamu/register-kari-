package jp.co.tenposinfo.register
import java.io.File
import org.junit.Assert.assertTrue
import org.junit.Assert.assertFalse
import org.junit.Test
class V214AdvancedCatalogDraftTest {
    private fun src(name: String) = File("src/main/java/jp/co/tenposinfo/register/$name").readText()
    @Test fun taxMasterProtectsSelectionAndReloadsSavedRecord() {
        val s = src("CatalogSettingsActivity.kt").substringAfter("private fun TaxMasterScreen(").substringBefore("private fun SalesProfileScreen(")
        assertTrue(s.contains("protectTaxV214(onBack)"))
        assertTrue(s.contains("protectTaxV214 { selected = row }"))
        assertTrue(s.contains("selected = store.listTaxMasters().firstOrNull"))
        assertTrue(s.contains("savedTaxV214 = taxDraftV214()"))
        assertTrue(s.contains("store.saveTaxMaster("))
    }
    @Test fun profileAndOverrideHaveIndependentSaveBoundaries() {
        val s = src("CatalogSettingsActivity.kt").substringAfter("private fun SalesProfileScreen(").substringBefore("private fun MasterSplitScreen(")
        assertTrue(s.contains("rememberDraftTransitionV212(profileDirtyV214 || overrideDirtyV214)"))
        assertTrue(s.contains("rememberDraftTransitionV212(overrideDirtyV214)"))
        assertTrue(s.contains("LaunchedEffect(selected?.id, resetProfileV214)"))
        assertFalse(s.contains("LaunchedEffect(selected?.id, refresh)"))
        val profileSave = s.substringAfter("val id = store.saveProfile(").substringBefore("onSaved(\"販売プロファイルを保存しました\")")
        assertTrue(profileSave.contains("loadProfileV214()"))
        assertFalse(profileSave.contains("loadOverrideV214()"))
        val overrideSave = s.substringAfter("store.saveOverride(").substringBefore("onSaved(\"商品別プロファイル設定を保存しました\")")
        assertTrue(overrideSave.contains("loadOverrideV214()"))
        assertFalse(overrideSave.contains("loadProfileV214()"))
        assertTrue(s.contains("protectOverrideV214 {"))
        assertTrue(s.contains("先にプロファイルを保存してください"))
    }
    @Test fun dynamicTaxAndReservationDraftsAreProtected() {
        val s = src("DynamicCatalogSettingsActivity.kt")
        assertTrue(s.contains("protectRuleV214(onBack)"))
        assertTrue(s.contains("protectRuleV214 { selected = null; resetTaxV214++ }"))
        assertTrue(s.contains("protectRuleV214 { selected = row }"))
        assertTrue(s.contains("protectAssignmentV214(onBack)"))
        assertTrue(s.contains("protectAssignmentV214 { selected = row }"))
        assertTrue(s.contains("if (rules.isNotEmpty())"))
        assertTrue(s.contains("rememberUnsavedSettingsExitV211(revisionDirtyV214, onBack)"))
        assertTrue(s.contains("savedRevisionDateV214 = effectiveDate"))
        assertTrue(s.contains("store.scheduleCurrentMenu(name, effectiveDate, actor)"))
    }
}
