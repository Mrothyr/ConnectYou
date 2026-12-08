package net.meekorah.hermes.util

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Build
import android.widget.Toast
import net.meekorah.hermes.R

class ClipboardHelper(private val context: Context) {
    private val clipboard: ClipboardManager =
        context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager

    fun save(text: String) {
        val clip = ClipData.newPlainText(text, text)
        clipboard.setPrimaryClip(clip)

        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
            val copiedText = context.getString(R.string.copied)
            Toast.makeText(context, "$copiedText: $text", Toast.LENGTH_SHORT).show()
        }
    }
}
