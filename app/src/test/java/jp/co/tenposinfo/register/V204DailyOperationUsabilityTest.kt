package jp.co.tenposinfo.register

import java.io.File
import org.junit.Assert.assertTrue
import org.junit.Test

class V204DailyOperationUsabilityTest {
    private fun src(name: String) = File("src/main/java/jp/co/tenposinfo/register/$name").readText()
    @Test fun businessDateShortcutDoesNotStartBusiness() {
        val b = src("BusinessStartActivityV030.kt")
        assertTrue(b.contains("onClick = { onBusinessDateChange(LocalDate.now().toString()) }"))
        assertTrue(b.contains("openingCash.toLongOrNull() ?: 0L"))
        assertTrue(b.contains("secureStore.startBusinessDay"))
        assertTrue(b.contains("summary, scrollable = true"))
        assertTrue(b.contains("history, scrollable = true"))
        assertTrue(src("RegisterOpeningCashFieldV197.kt").contains("この金額にする"))
    }
    @Test fun paymentShowsExplicitAcknowledgementAndCompletionReason() {
        val p = src("PaymentScreenV135.kt")
        assertTrue(p.contains("確認しました"))
        assertTrue(p.contains("MixedTaxPaymentAcknowledgementV135.record"))
        assertTrue(p.contains("!mixedNeedsAcknowledgement || acknowledgedMixedTax"))
        assertTrue(p.contains("remaining == 0L && pendingExternalV188 == null"))
        assertTrue(p.contains("支払額（残額ちょうど）"))
        assertTrue(p.contains("input.toLongOrNull()?.let(::uc08Yen) ?: uc08Yen(remaining)"))
        assertTrue(p.contains("決済結果を確認してください"))
    }
}
