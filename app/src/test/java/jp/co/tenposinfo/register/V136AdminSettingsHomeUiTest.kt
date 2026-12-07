package jp.co.tenposinfo.register

import java.io.File
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class V136AdminSettingsHomeUiTest {
    @Test
    fun settingsSearchMatchesTitleDescriptionAndKeywords() {
        assertTrue(
            settingsMenuMatchesV136(
                "プリンター",
                "プリンター設定",
                "機種、IP、用紙、カット、ドロア",
                "周辺機器 紙幅 58mm 80mm",
            ),
        )
        assertTrue(
            settingsMenuMatchesV136(
                "drive",
                "Google Drive・同期",
                "初期設定、アカウント、送信状況、診断",
                "Google Drive 同期 Outbox",
            ),
        )
        assertTrue(
            settingsMenuMatchesV136(
                " バック ",
                "データ保全",
                "整合性診断、バックアップ、復元",
                "DB 整合性",
            ),
        )
        assertFalse(
            settingsMenuMatchesV136(
                "領収書",
                "担当者・権限",
                "担当者登録、停止、並び順、権限",
                "PIN ロール",
            ),
        )
    }

    @Test
    fun settingsHomeKeepsRequiredNavigationAndStatusSignals() {
        val source = File("src/main/java/jp/co/tenposinfo/register/AdminSettingsActivity.kt").readText()

        assertTrue(source.contains("label = { Text(\"設定を検索\") }"))
        assertTrue(source.contains("title = \"その他\""))
        assertTrue(source.contains("showOther -> maintenanceEntries"))
        assertTrue(source.contains("else -> dailyEntries + otherEntry"))
        assertTrue(source.contains("if (showSearch) {"))
        assertTrue(source.contains("BackHandler(enabled = showOther || showSearch)"))
        assertTrue(source.contains("title = \"アプリ更新\""))
        assertFalse(source.contains("AsValueRow(\"未保存変更\""))
        assertTrue(source.contains("items(visibleEntries.chunked(columns))"))
        assertTrue(source.contains("onBack = onClose"))
        assertTrue(source.contains("settingIssueCount > 0"))
        assertTrue(source.contains("driveSyncHasError"))
        assertTrue(source.contains("driveSyncHasError"))
        assertTrue(source.contains("要確認："))
        assertTrue(source.contains("title = \"店舗・レジ設定\""))
        assertTrue(source.contains("title = \"担当者・権限\""))
        assertTrue(source.contains("title = \"商品設定\""))
        assertTrue(source.contains("title = \"周辺機器設定\""))
        assertTrue(source.contains("title = \"税・支払設定\""))
        assertTrue(source.contains("title = \"レシート設定\""))
        assertTrue(source.contains("title = \"顧客表示\""))
        assertTrue(source.contains("title = \"データ保全\""))
        assertTrue(source.contains("title = \"Google Drive・同期\""))
        assertTrue(source.contains("title = \"保守・診断\""))
        assertTrue(source.contains("title = \"監査ログ\""))
        assertTrue(source.contains("title = \"責任者PIN\""))
        assertTrue(source.contains("onTaxInvoice ="))
        assertTrue(source.contains("TaxPaymentSettingsHubActivity::class.java"))
        assertTrue(source.contains("SCR-640"))
        assertTrue(source.contains("onReceiptSettings ="))
        assertTrue(source.contains("ReceiptSettingsActivity::class.java"))
        assertTrue(source.contains("onCustomerDisplay ="))
        assertTrue(source.contains("onDataProtection ="))
        assertTrue(source.contains("onSync ="))
    }
}
