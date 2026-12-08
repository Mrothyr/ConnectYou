package net.meekorah.hermes.presentation.components

import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import net.meekorah.forma.component.FormaAvatar
import net.meekorah.forma.component.formaAvatarStyle
import net.meekorah.hermes.presentation.screens.settings.model.ThemeModel

@Composable
fun ContactIconPlaceholder(
    themeModel: ThemeModel,
    firstChar: Char?
) {
    val style = formaAvatarStyle().copy(colorful = themeModel.colorfulIcons)
    FormaAvatar(
        name = firstChar?.toString() ?: "?",
        modifier = Modifier.size(42.dp),
        style = style
    )
}
