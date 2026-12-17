package jp.co.tenposinfo.register.plus

import java.io.File
import org.junit.Assert.assertTrue
import org.junit.Test

class V202PlusSettingsUsabilityTest {
    private fun src(name: String) = File("src/main/java/jp/co/tenposinfo/register/plus/$name").readText()

    @Test fun settingsDialogDoesNotExpandDashboardHeader() {
        val s = src("ManagementFolderSyncScreen.kt")
        val dialog = s.indexOf("AlertDialog(")
        assertTrue(dialog > 0)
        assertTrue(s.indexOf("Text(\"Googleかんたん接続\")") in 0 until dialog)
        assertTrue(s.indexOf("Text(\"税区分マスター\")") > dialog)
        assertTrue(s.contains(".verticalScroll(rememberScrollState())"))
        assertTrue(s.contains("onDismissRequest = { expanded = false }"))
        assertTrue(s.contains("onClick = onForceRescan"))
        assertTrue(s.contains("onClick = onDiagnose"))
        assertTrue(s.contains("onAutoImportChanged"))
        assertTrue(s.contains("expanded = false; onClearFolder()"))
        assertTrue(s.contains("folderState.errorMessage?.let"))
    }

    @Test fun accountKeepsErrorsAndOperationalControlsVisible() {
        val s = src("GoogleDriveAccountActivity.kt")
        assertTrue(s.contains("Text(syncStatus.lastMessage)"))
        assertTrue(s.contains("読込エラー"))
        assertTrue(s.contains("if (advancedV155.value)"))
        assertTrue(s.contains("onClick = onConnect"))
        assertTrue(s.contains("onClick = onSync"))
        assertTrue(s.contains("onClick = onForceSync"))
        assertTrue(s.contains("onClick = onDisconnect"))
    }
}
