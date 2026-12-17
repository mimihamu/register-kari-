package jp.co.tenposinfo.register

import java.io.File
import org.junit.Assert.assertTrue
import org.junit.Assert.assertFalse
import org.junit.Assert.assertEquals
import org.junit.Test

class V216OutboxSettingsUsabilityTest {
    private fun src(name: String) = File("src/main/java/jp/co/tenposinfo/register/$name").readText()
    @Test fun savedDestinationIsProtectedAndRebasedAfterBothSaveActions() {
        val s = src("OutboxDeliverySettingsActivity.kt")
        assertTrue(s.contains("rememberUnsavedSettingsExitV211(deliveryDirtyV216, onClose)"))
        assertTrue(s.contains("onBack = closeDeliveryV216"))
        assertEquals(2, s.split("markDeliverySavedV216(saved)").size - 1)
        assertEquals(2, s.split("releasePreviousPermissionAfterSave(saved)").size - 1)
        assertTrue(s.contains("takePersistableUriPermission"))
        assertTrue(s.contains("hasPersistedWritePermission"))
        assertTrue(s.contains("if (deliveryDirtyV216) \"保存して送信\" else \"今すぐ送信\""))
        assertTrue(s.contains("DriveOutboxScheduler.enqueueNow(appContext)"))
    }
    @Test fun dailyActionsRemainVisibleAndDetailsRequireSavedSettings() {
        val s = src("OutboxDeliverySettingsActivity.kt")
        assertTrue(s.contains("if (showDeliveryDetailsV216) treeUriText"))
        assertTrue(s.contains("SimpleSettingsDetailsV199(showDeliveryDetailsV216)"))
        assertTrue(s.contains("詳細操作の前に送信設定を保存してください"))
        assertTrue(s.contains("OutboxDeliveryOperationsPanel("))
        assertTrue(s.contains("status.lastError?.let"))
        assertTrue(s.contains("coordinator.retryFailed()"))
        val footer = s.substringAfterLast("Modifier.fillMaxWidth().background(RegisterSecondaryActionBarColorV159)")
        assertTrue(footer.contains("heightIn(max = 48.dp)"))
        assertTrue(footer.contains("Modifier.fillMaxWidth().heightIn(min = 48.dp)"))
        assertTrue(footer.contains("設定を保存"))
        assertFalse(footer.contains("Modifier.width(260.dp)"))
    }
    @Test fun syncHasOneDestinationEntry() {
        val s = src("SyncSettingsActivity.kt")
        assertEquals(1, s.split("OutboxDeliverySettingsActivity::class.java").size - 1)
        assertTrue(s.contains("送信先・送信状態"))
        assertTrue(s.contains("store.requeueStaged()"))
        assertTrue(s.contains("GoogleDriveEasyConnectActivity::class.java"))
    }
}
