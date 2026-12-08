package net.meekorah.hermes.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import net.meekorah.forma.FormaTheme
import net.meekorah.forma.provider.rememberSharedFormaConfig

@Composable
fun HermesTheme(
    content: @Composable () -> Unit
) {
    val config = rememberSharedFormaConfig()
    val darkTheme = isSystemInDarkTheme()

    CompositionLocalProvider(LocalDarkTheme provides darkTheme) {
        FormaTheme(config) {
            content()
        }
    }
}

val LocalDarkTheme = compositionLocalOf { false }
