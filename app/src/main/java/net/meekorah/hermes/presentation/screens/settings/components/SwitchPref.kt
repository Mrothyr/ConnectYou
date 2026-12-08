package net.meekorah.hermes.presentation.screens.settings.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import net.meekorah.forma.component.FormaSwitchListItem
import net.meekorah.hermes.util.rememberPreference

@Composable
fun SwitchPrefBase(
    title: String,
    summary: String? = null,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    FormaSwitchListItem(
        headline = title,
        supporting = summary,
        checked = checked,
        onCheckedChange = onCheckedChange
    )
}

@Composable
fun SwitchPref(
    prefKey: String,
    title: String,
    summary: String? = null,
    defaultValue: Boolean = false,
    onCheckedChange: (Boolean) -> Unit = {}
) {
    var checked by rememberPreference(key = prefKey, defaultValue = defaultValue)

    SwitchPrefBase(title = title, summary = summary, checked = checked) {
        checked = it
        onCheckedChange.invoke(it)
    }
}
