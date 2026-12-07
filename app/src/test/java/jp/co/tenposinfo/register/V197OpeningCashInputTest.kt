package jp.co.tenposinfo.register

import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class V197OpeningCashInputTest {
    private fun source(file: String) =
        File("src/main/java/jp/co/tenposinfo/register/$file").readText()

    @Test fun widthAndFontScaleDriveLayoutWithoutImeHeight() {
        assertTrue(OpeningCashInputPolicyV197.useCompactLayout(960f, 1f))
        assertFalse(OpeningCashInputPolicyV197.useCompactLayout(1100f, 1f))
        assertTrue(OpeningCashInputPolicyV197.useCompactLayout(1200f, 1.3f))
        val business = source("BusinessStartActivityV030.kt")
        val decision = business.substringAfter("val compact = OpeningCashInputPolicyV197.useCompactLayout(")
            .substringBefore("if (compact)")
        assertTrue(decision.contains("maxWidth.value"))
        assertFalse(decision.contains("maxHeight"))
        assertTrue(business.contains("scrollable = true"))
    }

    @Test fun amountEntryHasBoundedDigitsAndCorrection() {
        assertEquals("0", OpeningCashInputPolicyV197.append("", "0"))
        assertEquals("1", OpeningCashInputPolicyV197.append("0", "1"))
        assertEquals("123", OpeningCashInputPolicyV197.append("12", "3"))
        assertEquals("999999999999", OpeningCashInputPolicyV197.append("999999999999", "9"))
        assertEquals("10", OpeningCashInputPolicyV197.append("10", "x"))
        assertEquals("12", OpeningCashInputPolicyV197.backspace("123"))
        assertEquals("", OpeningCashInputPolicyV197.backspace(""))
    }

    @Test fun bothRoutesUseSameInAppFieldAndExistingSecureCommit() {
        for (name in listOf("BusinessStartActivityV030.kt", "OperationsActivity.kt")) {
            val text = source(name)
            assertTrue(text.contains("RegisterOpeningCashFieldV197("))
            assertTrue(text.contains("secureStore.startBusinessDay"))
            assertTrue(text.contains("openingCash.toLongOrNull() ?: 0L"))
        }
        val field = source("RegisterOpeningCashFieldV197.kt")
        assertTrue(field.contains("RegisterExpandedKeypadV179("))
        assertFalse(field.contains("OutlinedTextField("))
        assertTrue(field.contains("onClose = { open = false }"))
        assertTrue(field.contains("onValueChange(draft)"))
        assertFalse(field.contains("startBusinessDay("))
    }
}
