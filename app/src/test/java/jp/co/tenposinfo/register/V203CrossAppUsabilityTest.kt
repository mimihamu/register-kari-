package jp.co.tenposinfo.register

import java.io.File
import org.junit.Assert.assertTrue
import org.junit.Test

class V203CrossAppUsabilityTest {
    @Test fun printerMaintenanceAndCrossAppEntryPointsRemainAvailable() {
        val p = File("src/main/java/jp/co/tenposinfo/register/PrinterToolsHubActivity.kt").readText()
        assertTrue(p.contains("widthIn(max = 540.dp)"))
        assertTrue(p.contains("scroll = true"))
        assertTrue(p.contains("Modifier.weight(1.2f).fillMaxHeight().verticalScroll"))
        assertTrue(p.contains("Modifier.heightIn(min = 56.dp)"))
        assertTrue(p.contains("settingsStore.managerNameForPin(pin)"))
        assertTrue(p.contains("onOpenQueue"))
        val m = File("../management-app/src/main/java/jp/co/tenposinfo/register/plus/ManagementMobileScreen.kt").readText()
        assertTrue(m.contains("showOtherFilters"))
        assertTrue(m.contains("filter.copy(businessDate = null, storeId = null, terminalId = null)"))
        assertTrue(m.contains("filter.copy(businessDate = it)"))
        val z = File("../customer-display/src/main/java/jp/co/tenposinfo/register/cd/MainActivity.kt").readText()
        assertTrue(z.contains("if (!initial.isConfigured) discovery.start()"))
        assertTrue(z.contains("onSave(candidate.toConnectionSettings())"))
        assertTrue(z.contains("CustomerDisplayPrivateLanHostPolicy.isPermitted(host)"))
        assertTrue(z.contains("token.length < 16"))
    }
}
