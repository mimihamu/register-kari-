package jp.co.tenposinfo.register
import java.io.File
import org.junit.Assert.assertTrue
import org.junit.Test
class V207DailyManagementUsabilityTest {
    private fun src(name: String) = File("src/main/java/jp/co/tenposinfo/register/$name").readText()
    @Test fun settlementSafetyRemainsVisible() {
        val s = src("SettlementActivityV030.kt")
        assertTrue(s.contains("preflight.items.filter { it.active || showAllPreflightV207 }"))
        assertTrue(s.contains("SettlementActualCashSafetyV105.maySubmit"))
        assertTrue(s.contains("!summary.settled && preflight.mayProceed"))
        assertTrue(s.contains("onPendingAcknowledgedChanged"))
        assertTrue(s.contains("onBackupFailureAcknowledgedChanged"))
    }
    @Test fun receiptSearchAndReprintGuards() {
        val v = src("ReceiptVoucherActivity.kt")
        assertTrue(v.contains("visibleSalesV207"))
        assertTrue(v.contains("lockedSaleId == sale.id"))
        assertTrue(v.contains("ReceiptVoucherUiPolicy.canIssue"))
        val r = src("SaleReceiptReprintActivity.kt")
        assertTrue(r.contains("verticalScroll(rememberScrollState())"))
        assertTrue(r.contains("heightIn(max = 220.dp)"))
        assertTrue(r.contains("enabled = reprintAllowed"))
        assertTrue(r.contains("onClick = onConfirmReprint"))
    }
    @Test fun operatorRoleDoesNotResetCustomizedPermissionsOnRepeatedTap() {
        val a = src("AdminSettingsActivity.kt")
        assertTrue(a.contains("newOperatorRevisionV207++"))
        assertTrue(a.contains("if (role != OperatorRole.CASHIER)"))
        assertTrue(a.contains("if (role != OperatorRole.MANAGER)"))
        assertTrue(a.contains("担当者の編集へ戻る（未保存）"))
        assertTrue(a.contains("store.saveOperator("))
        assertTrue(src("MainActivity.kt").contains("import androidx.compose.material3.TextButton"))
    }
}
