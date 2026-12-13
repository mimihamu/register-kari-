package jp.co.tenposinfo.register
import java.io.File
import org.junit.Assert.assertTrue
import org.junit.Assert.assertFalse
import org.junit.Assert.assertEquals
import org.junit.Test
class V213SettingsDraftTest {
    private fun src(name: String) = File("src/main/java/jp/co/tenposinfo/register/$name").readText()
    @Test fun draftOnlyUpdatesBaselineOnSuccessfulSave() {
        val d = SettingsDraftV213("before")
        assertFalse(d.dirty)
        d.value = "after"
        assertTrue(d.dirty)
        d.discard()
        assertEquals("before", d.value)
        assertFalse(d.dirty)
        d.value = "edited"
        d.markSaved("normalized")
        assertEquals("normalized", d.value)
        assertFalse(d.dirty)
    }
    @Test fun departmentAndGroupProtectRecordTransitionsAndResetNew() {
        val s = src("CatalogSettingsActivity.kt")
        listOf(
            s.substringAfter("private fun DepartmentMasterScreen(").substringBefore("private fun GroupMasterScreen("),
            s.substringAfter("private fun GroupMasterScreen(").substringBefore("private fun ProductMasterScreen(")
        ).forEach {
            assertTrue(it.contains("protectV213(onBack)"))
            assertTrue(it.contains("protectV213 { selected = row }"))
            assertTrue(it.contains("protectV213 { selected = null; resetRevisionV213++ }"))
            assertTrue(it.contains("LaunchedEffect(selected?.id, resetRevisionV213)"))
            assertTrue(it.contains("savedDraftV213 = draftV213()"))
            assertTrue(it.contains("selected = null\n                resetRevisionV213++"))
        }
    }
    @Test fun fiveTabsUseTypedDraftAndGuardSwitchAndExit() {
        val s = src("InitialReleaseSettingsV135.kt")
        listOf("store", "sales", "business", "device", "wizard").forEach {
            assertTrue(s.contains("${it}DraftV213.dirty"))
            assertTrue(s.contains("store, actor, ${it}DraftV213"))
        }
        assertTrue(s.contains("protectTabV213(onClose)"))
        assertTrue(s.contains("protectTabV213 { screen = item }"))
        assertEquals(5, s.split("draft.markSaved(it)").size - 1)
        assertTrue(s.contains("value.practiceTransactionCompleted && value.initialBackupCompleted"))
    }
    @Test fun displayTracksSaveAndPairingButPreservesTokenRegeneration() {
        val s = src("CustomerDisplaySettingsActivity.kt")
        assertTrue(s.contains("displayDraftV213() != savedDisplayV213"))
        assertTrue(s.contains("rememberUnsavedSettingsExitV211(displayDirtyV213, onClose)"))
        assertEquals(2, s.split("savedDisplayV213 = displayDraftV213()").size - 1)
        assertTrue(s.contains("store.regenerateToken()"))
        assertTrue(s.contains("CustomerDisplayRuntime.applySettings(context, runningConfig)"))
    }
}
