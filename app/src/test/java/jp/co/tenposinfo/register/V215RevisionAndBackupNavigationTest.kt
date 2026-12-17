package jp.co.tenposinfo.register
import java.io.File
import org.junit.Assert.assertTrue
import org.junit.Assert.assertFalse
import org.junit.Assert.assertEquals
import org.junit.Test

class V215RevisionAndBackupNavigationTest {
    private fun src(name: String) = File("src/main/java/jp/co/tenposinfo/register/$name").readText()

    @Test fun revisionDraftLivesAboveConditionalEditorAndOnlyReloadsAfterExplicitSave() {
        val s = src("MenuRevisionEditorActivity.kt")
        assertTrue(s.contains("remember(selectedRevisionId, selectedProductId)"))
        assertTrue(s.contains("SettingsDraftV213(RevisionDraftV215.from(selectedRow?.revision))"))
        assertTrue(s.contains("if (!threePanels && showEditor) showEditor = false"))
        assertTrue(s.contains("else protectEditorV215(onClose)"))
        assertTrue(s.contains("if (selectedRevisionId != revision.id) protectEditorV215"))
        assertTrue(s.contains("else protectEditorV215 {"))
        assertTrue(s.contains("draft = editorDraftV215"))
        assertTrue(s.contains("protectResetV215 {"))
        assertEquals(2, s.split("draft.markSaved(RevisionDraftV215.from(updated))").size - 1)
        assertTrue(s.contains("store.saveProduct("))
        assertTrue(s.contains("store.resetProductToLive("))
        assertFalse(s.contains("LaunchedEffect(product?.productId, product?.revisionId)"))
    }

    @Test fun syncAndBackupGuardExitAndRebaseAfterPersistence() {
        val sync = src("SyncSettingsActivity.kt")
        assertTrue(sync.contains("rememberUnsavedSettingsExitV211(syncDirtyV215, onClose)"))
        assertTrue(sync.contains("SyHeader(closeSyncV215)"))
        assertTrue(sync.contains("savedSyncV215 = automatic to folderName"))
        val auto = src("AutoBackupSettingsActivity.kt")
        assertTrue(auto.contains("rememberUnsavedSettingsExitV211(backupDirtyV215, onClose)"))
        assertTrue(auto.contains("savedBackupV215 = backupDraftV215()"))
        assertTrue(auto.contains("AutoBackupPeriodicScheduler.apply(appContext, replaceExisting = true)"))
        val ext = src("ExternalBackupSettingsActivity.kt")
        assertTrue(ext.contains("rememberUnsavedSettingsExitV211(externalDirtyV215, onClose)"))
        assertEquals(2, ext.split("markExternalSavedV215(saved)").size - 1)
        assertTrue(ext.contains("releasePreviousPermissionAfterSave(saved)"))
    }

    @Test fun dataProtectionClaimsBusyBeforeLaunchAndReleasesInFinally() {
        val s = src("DataProtectionActivity.kt")
        val task = s.substringAfter("fun runTask(").substringBefore("var pendingExport")
        assertTrue(task.contains("if (busy) return\n        busy = true\n        scope.launch"))
        assertTrue(task.contains("finally {\n                busy = false"))
        assertTrue(s.contains("if (!busy) onClose()"))
        assertTrue(s.contains("RestoreReservationCoordinatorV116.stage(appContext, manager, file, pin)"))
        assertTrue(s.contains("RestoreReservationCoordinatorV116.cancel(appContext, manager, pin)"))
    }
}
