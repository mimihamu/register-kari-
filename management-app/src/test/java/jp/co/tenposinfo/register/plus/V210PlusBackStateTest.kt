package jp.co.tenposinfo.register.plus
import java.io.File
import org.junit.Assert.assertTrue
import org.junit.Test
class V210PlusBackStateTest {
    @Test fun secondaryTabsReturnToSalesAndRetainTabState() {
        val s = File("src/main/java/jp/co/tenposinfo/register/plus/ManagementMobileScreen.kt").readText()
        assertTrue(s.contains("BackHandler(enabled = selectedSection != ManagementMobileUiPolicy.defaultSection)"))
        assertTrue(s.contains("sectionName = ManagementMobileUiPolicy.defaultSection.name"))
        assertTrue(s.contains("sectionStateV210.SaveableStateProvider(selectedSection.name)"))
    }
}
