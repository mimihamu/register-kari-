package jp.co.tenposinfo.register

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue

/** Explicit discard only; never save or mutate a settings store on Back. */
@Composable
internal fun rememberUnsavedSettingsExitV211(dirty: Boolean, onExit: () -> Unit): () -> Unit {
    var confirmDiscard by remember { mutableStateOf(false) }
    if (confirmDiscard) {
        AlertDialog(
            onDismissRequest = { confirmDiscard = false },
            title = { Text("未保存の変更があります") },
            text = { Text("変更を保存せずに戻りますか？") },
            confirmButton = {
                TextButton(onClick = { confirmDiscard = false; onExit() }) { Text("保存せず戻る") }
            },
            dismissButton = {
                TextButton(onClick = { confirmDiscard = false }) { Text("編集を続ける") }
            },
        )
    }
    return { if (dirty) confirmDiscard = true else onExit() }
}

/** One menu-wide launch gate, not a global lock or a payment guard. */
internal class SettingsLaunchGateV211(private val intervalMillis: Long = 650L) {
    private var lastAccepted: Long? = null
    fun tryEnter(now: Long): Boolean {
        val previous = lastAccepted
        if (previous != null && now >= previous && now - previous < intervalMillis) return false
        lastAccepted = now
        return true
    }
}

// Protect switching to another record as well as leaving the screen.
// Pending callbacks exist only in memory; no PINs or draft values are persisted.
@Composable
internal fun rememberDraftTransitionV212(dirty: Boolean): (() -> Unit) -> Unit {
    var pending by remember { mutableStateOf<(() -> Unit)?>(null) }
    if (pending != null) {
        AlertDialog(
            onDismissRequest = { pending = null },
            title = { Text("未保存の変更があります") },
            text = { Text("変更を保存せずに移動しますか？") },
            confirmButton = {
                TextButton(onClick = {
                    val action = pending
                    pending = null
                    action?.invoke()
                }) { Text("保存せず移動") }
            },
            dismissButton = { TextButton(onClick = { pending = null }) { Text("編集を続ける") } },
        )
    }
    return { action ->
        if (pending == null) {
            if (dirty) pending = action else action()
        }
    }
}

// Typed draft state for the five store/register setting tabs. No implicit writes.
internal class SettingsDraftV213<T>(initial: T) {
    val state = mutableStateOf(initial)
    var value by state
    private var saved by mutableStateOf(initial)
    val dirty: Boolean get() = value != saved
    fun markSaved(value: T) {
        this.value = value
        saved = value
    }
    fun discard() { value = saved }
}
