package jp.co.tenposinfo.register
import java.io.File
import org.junit.Assert.assertTrue
import org.junit.Assert.assertFalse
import org.junit.Test

class V211SettingsExitGuardTest {
    @Test fun launchGateRejectsRapidRepeatsAndAllowsLaterNavigation() {
        val gate = SettingsLaunchGateV211()
        assertTrue(gate.tryEnter(1000))
        assertFalse(gate.tryEnter(1001))
        assertFalse(gate.tryEnter(1649))
        assertTrue(gate.tryEnter(1650))
        assertFalse(gate.tryEnter(1700))
        assertTrue(gate.tryEnter(2300))
    }

    private fun src(name: String) = File("src/main/java/jp/co/tenposinfo/register/$name").readText()
    @Test fun unsavedExitDoesNotPersistAndKeepsExplicitChoice() {
        val g = src("SettingsExitGuardV211.kt")
        assertTrue(g.contains("if (dirty) confirmDiscard = true else onExit()"))
        assertTrue(g.contains("保存せず戻る"))
        assertTrue(g.contains("編集を続ける"))
        assertFalse(g.contains("store.save("))
        val r = src("ReceiptSettingsActivity.kt")
        assertTrue(r.contains("rememberUnsavedSettingsExitV211(basicDirtyV208, onClose)"))
        assertTrue(r.contains("if (showDetails) showDetails = false else closeBasicV211()"))
        val p = src("PaymentSettingsActivity.kt")
        assertTrue(p.contains("rows != savedRowsV211"))
        assertTrue(p.contains("savedRowsV211 = it.methods"))
        val t = src("TaxInvoiceSettingsActivity.kt")
        assertTrue(t.contains("draftTaxV211 != savedTaxV211"))
        assertTrue(t.contains("savedTaxV211 = it"))
        assertTrue(src("AdminSettingsActivity.kt").contains("menuLaunchGateV211.tryEnter(android.os.SystemClock.elapsedRealtime())"))
    }
}
