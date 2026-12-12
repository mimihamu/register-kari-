package jp.co.tenposinfo.register
import java.io.File
import org.junit.Assert.assertTrue
import org.junit.Test
class V205SalesCatalogUsabilityTest {
    private fun src(name: String) = File("src/main/java/jp/co/tenposinfo/register/$name").readText()
    @Test fun saleAndDiscountFeedback() {
        val s = src("MainActivity.kt")
        assertTrue(s.contains("lookupMessage?.let { Text(it, color = Danger"))
        assertTrue(s.contains("numericValue <= 100L"))
        assertTrue(s.contains("previewResultV205.isSuccess && preview != items"))
        assertTrue(s.contains("DiscountEngine.applyToItem"))
        assertTrue(s.contains("DiscountEngine.applyToTransaction"))
        assertTrue(s.contains("数量変更"))
    }
    @Test fun catalogSelectionAndNewProductReset() {
        val s = src("CatalogSettingsActivity.kt")
        assertTrue(s.contains("商品名・コードで検索"))
        assertTrue(s.contains("LaunchedEffect(selected?.productId, productEditRevisionV205)"))
        assertTrue(s.contains("productEditRevisionV205++"))
        assertTrue(s.contains("CatalogChoiceV205(\"税区分\""))
        assertTrue(s.contains("CatalogChoiceV205(\"部門\""))
        assertTrue(s.contains("CatalogChoiceV205(\"グループ\""))
        assertTrue(s.contains("DropdownMenuItem(text = { Text(title) }"))
        assertTrue(s.contains("store.saveProduct("))
    }
}
