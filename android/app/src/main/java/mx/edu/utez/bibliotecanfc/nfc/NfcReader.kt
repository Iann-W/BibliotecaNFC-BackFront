package mx.edu.utez.bibliotecanfc.nfc

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.nfc.NfcAdapter
import android.os.Bundle
import android.os.SystemClock
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext

fun Context.findActivity(): Activity? {
    var currentContext = this
    while (currentContext is ContextWrapper) {
        if (currentContext is Activity) return currentContext
        currentContext = currentContext.baseContext
    }
    return null
}

fun ByteArray.toHexUid(): String =
    joinToString(":") { "%02X".format(it) }

@Composable
fun NfcScanEffect(
    enabled: Boolean = true,
    cooldownMs: Long = 2500L,
    onTagScanned: (String) -> Unit
) {
    val context = LocalContext.current
    val currentOnTagScanned by rememberUpdatedState(onTagScanned)
    var ultimoEscaneoMs by remember { mutableLongStateOf(0L) }

    DisposableEffect(context, enabled) {
        val activity = context.findActivity()
        val nfcAdapter = activity?.let { NfcAdapter.getDefaultAdapter(it) }

        if (activity != null && nfcAdapter != null && enabled) {
            val flags = NfcAdapter.FLAG_READER_NFC_A or
                    NfcAdapter.FLAG_READER_NFC_B or
                    NfcAdapter.FLAG_READER_NFC_F or
                    NfcAdapter.FLAG_READER_NFC_V or
                    NfcAdapter.FLAG_READER_NO_PLATFORM_SOUNDS

            val extras = Bundle().apply {
                // Reduce la frecuencia con la que el hardware re-consulta la misma etiqueta
                putInt(NfcAdapter.EXTRA_READER_PRESENCE_CHECK_DELAY, 2500)
            }

            val callback = NfcAdapter.ReaderCallback { tag ->
                val ahora = SystemClock.elapsedRealtime()
                if (ahora - ultimoEscaneoMs >= cooldownMs) {
                    ultimoEscaneoMs = ahora
                    val uidHex = tag.id.toHexUid()
                    activity.runOnUiThread {
                        currentOnTagScanned(uidHex)
                    }
                }
            }

            nfcAdapter.enableReaderMode(activity, callback, flags, extras)
        }

        onDispose {
            if (activity != null && nfcAdapter != null) {
                nfcAdapter.disableReaderMode(activity)
            }
        }
    }
}