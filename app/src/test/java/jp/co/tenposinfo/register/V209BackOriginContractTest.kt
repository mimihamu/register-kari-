package jp.co.tenposinfo.register
import java.io.File
import org.junit.Assert.assertTrue
import org.junit.Test
class V209BackOriginContractTest {
    private fun src(name: String) = File("src/main/java/jp/co/tenposinfo/register/$name").readText()
    @Test fun topBarAndSystemBackUseSameCallback() {
        val s = src("RegisterTopBarV141.kt")
        assertTrue(s.contains("BackHandler(enabled = onBack != null) { onBack?.invoke() }"))
        assertTrue(s.contains("onClick = onBack"))
        val main = src("MainActivity.kt")
        assertTrue(main.contains("AppScreen.PAYMENT -> returnFromPayment()"))
        assertTrue(main.contains("onBack = ::returnFromPayment"))
    }
    @Test fun directCatalogRoutesReturnToCaller() {
        listOf("CatalogSettingsActivity.kt" to "CatalogScreen", "DynamicCatalogSettingsActivity.kt" to "DynamicCatalogScreen").forEach { (file, screen) ->
            val s = src(file)
            assertTrue(s.contains("if (initialScreen != ${screen}.MENU || screen == ${screen}.MENU) onClose()"))
            assertTrue(s.contains("else screen = ${screen}.MENU"))
            assertTrue(s.contains("onBack = ::returnToCatalogOriginV209"))
        }
    }
    @Test fun nestedSettingsReturnToPreviousLevel() {
        val s = src("AdminSettingsActivity.kt")
        assertTrue(s.contains("rememberSaveableStateHolder()"))
        assertTrue(s.contains("menuStateV209.SaveableStateProvider(\"settings-home\")"))
        assertTrue(s.contains("if (showPermissionsV150) showPermissionsV150 = false else protectOperatorV212(onBack)"))
        assertTrue(src("ReceiptSettingsActivity.kt").contains("onBack = { if (showDetails) showDetails = false else closeBasicV211() }"))
    }
}
