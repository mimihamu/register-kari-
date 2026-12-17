package jp.co.tenposinfo.register
import java.io.File
import org.junit.Assert.assertTrue
import org.junit.Test
class V208SetupUsabilityTest {
    private fun src(name: String) = File("src/main/java/jp/co/tenposinfo/register/$name").readText()
    @Test fun printerSelectionAndDeletionRequireExplicitChoice() {
        val a = src("AdminSettingsActivity.kt")
        assertTrue(a.contains("usbChoicesV208 = devices"))
        assertTrue(a.contains("usbChoicesV208.forEach { device ->"))
        assertTrue(a.contains("requestUsbPermission(device.deviceName)"))
        assertTrue(a.contains("onClick = { deletePrinterV208 = selectedPrinterId }"))
        assertTrue(a.contains("profileStore.delete(targetId, actorName)"))
        assertTrue(a.contains("プリンターを削除しますか？"))
        assertTrue(a.contains("if (drawerEnabled) Button("))
        assertTrue(a.contains("store.testDrawer(it, actorName)"))
        assertTrue(a.contains("enabled = !testing && drawerEnabled"))
    }
    @Test fun settingsKeepSavedIdentityAndExposeUnsavedDraft() {
        val i = src("InitialReleaseSettingsV135.kt")
        assertTrue(i.contains("readOnly = lockedStoreCodeV208"))
        assertTrue(i.contains("lockedStoreCodeV208 = it.storeCode.isNotBlank()"))
        assertTrue(i.contains("require(existingCode.isBlank() || existingCode == clean.storeCode)"))
        val r = src("ReceiptSettingsActivity.kt")
        assertTrue(r.contains("basicDirtyV208"))
        assertTrue(r.contains("基本設定（未保存）"))
        assertTrue(r.contains("未保存の変更があります"))
        assertTrue(r.contains("layoutStore.save(updated)"))
        assertTrue(src("PaymentSettingsActivity.kt").contains("rows.count { it.enabled }"))
    }
}
