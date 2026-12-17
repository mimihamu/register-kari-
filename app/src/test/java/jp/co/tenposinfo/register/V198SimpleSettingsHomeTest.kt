package jp.co.tenposinfo.register

import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class V198SimpleSettingsHomeTest {
    @Test fun landscapeHomeUsesThreeColumnsAndAccessibleHeight() {
        assertEquals(3, SettingsHomeLayoutV198.columns(800f))
        assertEquals(3, SettingsHomeLayoutV198.columns(1280f))
        assertEquals(2, SettingsHomeLayoutV198.columns(480f))
        assertEquals(1, SettingsHomeLayoutV198.columns(320f))
        assertEquals(64f, SettingsHomeLayoutV198.tileHeight(150f, 3))
        assertEquals(112f, SettingsHomeLayoutV198.tileHeight(900f, 3))
    }
    @Test fun allAdvancedEntriesStayReachableAndSearchIsOptional() {
        val s = File("src/main/java/jp/co/tenposinfo/register/AdminSettingsActivity.kt").readText()
        assertTrue(s.contains("var showOther by rememberSaveable { mutableStateOf(false) }"))
        assertTrue(s.contains("var showSearch by rememberSaveable { mutableStateOf(false) }"))
        assertTrue(s.contains("showSearch -> (dailyEntries + maintenanceEntries).filter"))
        assertTrue(s.contains("showOther -> maintenanceEntries"))
        assertTrue(s.contains("onClick = { showOther = true }"))
        assertTrue(s.contains("onClick = { showSearch = true }"))
        assertTrue(s.contains("onAppUpdate = { context.startActivity(Intent(context, AppDistributionUpdateActivityV146::class.java)) }"))
        assertTrue(s.contains("ManagerApprovalV145.resolve"))
        assertTrue(s.contains("onClick = onDataProtection"))
        assertTrue(s.contains("onClick = onSync"))
        assertTrue(s.contains("onClick = onPrinterTools"))
        assertTrue(s.contains("onClick = onSecurity"))
        assertTrue(s.contains("onClick = onAudit"))
    }
}
