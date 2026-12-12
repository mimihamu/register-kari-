package jp.co.tenposinfo.register

import java.io.File
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class V200BackupSettingsUsabilityTest {
    private fun src(name: String) = File("src/main/java/jp/co/tenposinfo/register/$name").readText()

    @Test fun backupSaveButtonsRemainOutsideScrollableContent() {
        for (name in listOf("AutoBackupSettingsActivity.kt", "ExternalBackupSettingsActivity.kt")) {
            val s = src(name)
            val footer = s.substringAfterLast("Modifier.fillMaxWidth().background(RegisterSecondaryActionBarColorV159)")
            assertTrue(footer.contains("heightIn(max = 48.dp)"))
            assertTrue(footer.contains("Modifier.fillMaxWidth().heightIn(min = 48.dp)"))
            assertTrue(footer.contains("設定を保存"))
            assertFalse(footer.contains("Modifier.width(260.dp)"))
        }
    }

    @Test fun invalidScheduleDoesNotShowCurrentTimeAsNextRun() {
        val s = src("AutoBackupSettingsActivity.kt")
        assertTrue(s.contains("入力値を確認してください"))
        assertFalse(s.contains("preview ?: System.currentTimeMillis()"))
        assertTrue(s.contains("periodicEnabled = true"))
        assertTrue(s.contains("settlementAutoBackupEnabled = true"))
        assertTrue(s.contains("AutoBackupPeriodicScheduler.apply(appContext, replaceExisting = true)"))
    }

    @Test fun externalBackupKeepsPermissionAndErrorBoundaries() {
        val s = src("ExternalBackupSettingsActivity.kt")
        assertTrue(s.contains("takePersistableUriPermission"))
        assertTrue(s.contains("hasPersistedWritePermission"))
        assertTrue(s.contains("releasePreviousPermissionAfterSave(saved)"))
        assertTrue(s.contains("ExternalBackupScheduler.apply(appContext, replaceExisting = true)"))
        assertTrue(s.contains("if (status.lastError != null)"))
        assertFalse(s.contains("it.startsWith(\"保存\") || it.contains(\"要求\")"))
    }
}
