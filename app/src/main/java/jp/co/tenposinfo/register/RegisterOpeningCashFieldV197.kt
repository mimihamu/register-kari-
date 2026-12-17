package jp.co.tenposinfo.register

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.NumberFormat
import java.util.Locale

internal object OpeningCashInputPolicyV197 {
    const val MAX_DIGITS = 12

    // Height is intentionally excluded: the IME may change it mid-edit.
    fun useCompactLayout(widthDp: Float, fontScale: Float): Boolean =
        widthDp < 1050f || fontScale >= 1.30f

    fun append(value: String, digit: String): String {
        if (digit.length != 1 || digit[0] !in '0'..'9') return value
        return (value + digit).trimStart('0').ifEmpty { "0" }.take(MAX_DIGITS)
    }

    fun backspace(value: String): String = value.dropLast(1)
}

/** Cash entry stays inside Compose, without requesting an Android IME session. */
@Composable
internal fun RegisterOpeningCashFieldV197(
    value: String,
    onValueChange: (String) -> Unit,
) {
    val focusManager = LocalFocusManager.current
    var open by rememberSaveable { mutableStateOf(false) }
    var draft by rememberSaveable { mutableStateOf("") }
    fun formatted(raw: String): String =
        NumberFormat.getCurrencyInstance(Locale.JAPAN).format(raw.toLongOrNull() ?: 0L)

    OutlinedButton(
        onClick = {
            focusManager.clearFocus(force = true)
            draft = value
            open = true
        },
        modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp),
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text("準備金を入力", modifier = Modifier.weight(1f))
            Text(formatted(value), fontWeight = FontWeight.Bold, fontSize = 20.sp)
        }
    }

    if (open) {
        RegisterExpandedKeypadV179(
            title = "準備金入力",
            displayValue = formatted(draft),
            onClose = { open = false },
        ) { heightDp, gapDp ->
            Column(verticalArrangement = Arrangement.spacedBy(gapDp.dp)) {
                listOf(
                    listOf("7", "8", "9"),
                    listOf("4", "5", "6"),
                    listOf("1", "2", "3"),
                    listOf("C", "0", "⌫"),
                ).forEach { keys ->
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(gapDp.dp),
                    ) {
                        keys.forEach { key ->
                            OutlinedButton(
                                onClick = {
                                    draft = when (key) {
                                        "C" -> ""
                                        "⌫" -> OpeningCashInputPolicyV197.backspace(draft)
                                        else -> OpeningCashInputPolicyV197.append(draft, key)
                                    }
                                },
                                modifier = Modifier.weight(1f).heightIn(min = heightDp.dp),
                            ) { Text(key, fontSize = 24.sp, fontWeight = FontWeight.Bold) }
                        }
                    }
                }
                Button(
                    onClick = {
                        // Explicitly confirm the amount, not the business start.
                        onValueChange(draft)
                        open = false
                    },
                    modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp)
                        .padding(bottom = 4.dp),
                ) { Text("この金額にする", fontWeight = FontWeight.Bold, fontSize = 18.sp) }
            }
        }
    }
}
