package jp.co.tenposinfo.register.cd
import java.io.File
import org.junit.Assert.assertTrue
import org.junit.Test
class V210CdBackStateTest {
    @Test fun systemAndVisibleBackShareSettingsCallback() {
        val s = File("src/main/java/jp/co/tenposinfo/register/cd/MainActivity.kt").readText()
        assertTrue(s.contains("BackHandler { returnFromSettingsV210() }"))
        assertTrue(s.contains("onClick = ::returnFromSettingsV210"))
        assertTrue(s.contains("else if (initial.isConfigured)"))
        assertTrue(s.contains("manualExpanded = false"))
    }
}
