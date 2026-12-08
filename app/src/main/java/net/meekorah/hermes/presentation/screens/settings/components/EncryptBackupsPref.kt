package net.meekorah.hermes.presentation.screens.settings.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import net.meekorah.hermes.R
import net.meekorah.hermes.util.BackupHelper
import net.meekorah.hermes.util.PasswordUtils
import net.meekorah.hermes.util.Preferences

@Composable
fun EncryptBackupsPref() {
    var encryptBackups by remember { mutableStateOf(BackupHelper.encryptBackups) }

    SwitchPref(
        prefKey = Preferences.encryptBackupsKey,
        title = stringResource(R.string.encrypt_backups)
    ) {
        encryptBackups = it
        if (it) {
            Preferences.edit {
                putString(Preferences.encryptBackupPasswordKey, PasswordUtils.randomString(12))
            }
        }
    }

    AnimatedVisibility(encryptBackups) {
        EditTextPreference(
            preferenceKey = Preferences.encryptBackupPasswordKey,
            title = R.string.backup_password,
            isPassword = true,
            defaultValue = "",
        )
    }
}
