package jp.co.tenposinfo.register

import java.io.File
import org.junit.Assert.assertTrue
import org.junit.Assert.assertFalse
import org.junit.Test

class V201DataProtectionUsabilityTest {
    private val s = File("src/main/java/jp/co/tenposinfo/register/DataProtectionActivity.kt").readText()

    @Test fun bothPanelsScrollAndBackupListIsBounded() {
        assertTrue(s.contains(".verticalScroll(leftScroll)"))
        assertTrue(s.contains(".verticalScroll(rightScroll)"))
        assertTrue(s.contains("Modifier.weight(0.85f).fillMaxHeight()"))
        assertTrue(s.contains("heightIn(min = 80.dp, max = if (responsive.isCompact) 150.dp else 260.dp)"))
        assertFalse(s.contains("Modifier.width(if (responsive.isCompact)"))
    }

    @Test fun specialistDiagnosticsAreOptionalButErrorsRemainVisible() {
        val details = s.indexOf("if (showTechnicalDetailsV201)")
        assertTrue(details > 0)
        assertTrue(s.indexOf("AppUpdateDiagnosticsPanelV090(appContext)") > details)
        assertTrue(s.indexOf("autoStatus.lastError?.let") in 0 until details)
        assertTrue(s.indexOf("if (driveSyncStatus.blockedCategory != null || driveSyncStatus.permanentFailureCount > 0)") in 0 until details)
        assertTrue(s.indexOf("if (pending.staged)") < s.indexOf("items(backups, key ="))
    }

    @Test fun selectionAndRestoreSafetyArePreserved() {
        assertTrue(s.contains("if (metadata != null && selected == backup.fileName)"))
        assertTrue(s.contains("manager.preflightRestore(file)"))
        assertTrue(s.contains("RestoreReservationCoordinatorV116.stage(appContext, manager, file, pin)"))
        assertTrue(s.contains("RestoreReservationCoordinatorV116.cancel(appContext, manager, pin)"))
        assertTrue(s.contains("report?.restoreReady == true"))
        assertTrue(s.contains("oldTerminalStopped"))
        assertTrue(s.contains("pin.length >= 4"))
    }
}
