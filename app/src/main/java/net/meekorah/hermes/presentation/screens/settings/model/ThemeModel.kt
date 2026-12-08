package net.meekorah.hermes.presentation.screens.settings.model

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import net.meekorah.hermes.util.Preferences

class ThemeModel : ViewModel() {
    var collapsableBottomBar by mutableStateOf(
        Preferences.getBoolean(Preferences.collapseBottomBarKey, false)
    )
    var colorfulIcons by mutableStateOf(
        Preferences.getBoolean(Preferences.colorfulContactIconsKey, false)
    )
}
