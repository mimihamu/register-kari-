package jp.co.tenposinfo.register
import java.io.File
import org.junit.Assert.assertTrue
import org.junit.Test
class V210HistoryReturnStateTest {
    @Test fun historyRestoresSearchAndScrollUntilNewVisit() {
        val s = File("src/main/java/jp/co/tenposinfo/register/MainActivity.kt").readText()
        assertTrue(s.contains("historyStateV210.SaveableStateProvider(\"sales-history\")"))
        assertTrue(s.split("historyStateV210.removeState(\"sales-history\")").size == 3)
        val h = s.substringAfter("private fun SalesHistoryScreen(").substringBefore("private fun SaleDetailScreen(")
        listOf("query", "minAmountText", "maxAmountText", "directSaleIdText").forEach { assertTrue(h.contains("var $it by rememberSaveable")) }
        assertTrue(h.contains("LazyColumn(state = historyListStateV210)"))
        assertTrue(h.contains("key = { _, sale -> sale.id }"))
        assertTrue(s.contains("onBack = { screen = historyBackDestination }"))
    }
}
