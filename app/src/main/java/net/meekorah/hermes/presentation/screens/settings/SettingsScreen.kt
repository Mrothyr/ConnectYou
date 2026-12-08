package net.meekorah.hermes.presentation.screens.settings

import android.os.Build
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import net.meekorah.forma.component.FormaExpressiveGroup
import net.meekorah.forma.component.FormaListItem
import net.meekorah.forma.component.FormaMenuTopAppBar
import net.meekorah.hermes.R
import net.meekorah.hermes.navigation.HomeRoutes
import net.meekorah.hermes.presentation.screens.settings.components.AutoBackupPref
import net.meekorah.hermes.presentation.screens.settings.components.BlockPreference
import net.meekorah.hermes.presentation.screens.settings.components.EncryptBackupsPref
import net.meekorah.hermes.presentation.screens.settings.components.MultiBlockPreference
import net.meekorah.hermes.presentation.screens.settings.components.SwitchPref
import net.meekorah.hermes.presentation.screens.settings.components.SwitchPrefBase
import net.meekorah.hermes.presentation.screens.sms.model.SmsModel
import net.meekorah.hermes.presentation.screens.settings.model.ThemeModel
import net.meekorah.hermes.util.BiometricAuthUtil
import net.meekorah.hermes.util.Preferences

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(themeModel: ThemeModel, smsModel: SmsModel, onBackPress: () -> Unit) {
    val context = LocalContext.current

    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior(
        rememberTopAppBarState()
    )

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            FormaMenuTopAppBar(
                text = stringResource(R.string.settings),
                onBackClick = onBackPress,
                scrollBehavior = scrollBehavior
            )
        }
    ) { pV ->
        val scrollState = rememberScrollState()

        Column(
            modifier = Modifier
                .padding(pV)
                .padding(horizontal = 16.dp)
                .verticalScroll(scrollState)
        ) {
            // Appearance
            FormaExpressiveGroup(title = stringResource(R.string.appearance)) {
                item {
                    SwitchPref(
                        prefKey = Preferences.colorfulContactIconsKey,
                        title = stringResource(R.string.colorful_contact_icons)
                    ) {
                        themeModel.colorfulIcons = it
                    }
                }
                item {
                    FormaListItem(
                        headline = stringResource(R.string.theme),
                        supporting = stringResource(R.string.theme_and_colors),
                        onClick = {
                            val intent = context.packageManager
                                .getLaunchIntentForPackage("net.meekorah.forma.sample")
                            if (intent != null) context.startActivity(intent)
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Messages
            FormaExpressiveGroup(title = stringResource(R.string.messages)) {
                item {
                    SwitchPref(
                        prefKey = Preferences.storeSmsLocallyKey,
                        title = stringResource(R.string.private_sms_database),
                        summary = stringResource(R.string.private_sms_database_desc)
                    ) {
                        smsModel.refreshLocalSmsPreference()
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Behavior
            FormaExpressiveGroup(title = stringResource(R.string.behavior)) {
                item {
                    var enabledTabs by remember {
                        mutableStateOf(
                            Preferences.getStringSet(
                                Preferences.enabledTabsKey,
                                HomeRoutes.all.indices.map { it.toString() }.toSet()
                            ).orEmpty().map { it.toInt() }.toList()
                        )
                    }
                    Column {
                        FormaListItem(
                            headline = stringResource(R.string.enabled_tabs)
                        )
                        MultiBlockPreference(
                            preferenceKey = Preferences.enabledTabsKey,
                            entries = HomeRoutes.all.map { stringResource(it.stringRes) },
                            defaultSelections = enabledTabs
                        ) {
                            enabledTabs = it
                        }
                        FormaListItem(
                            headline = stringResource(R.string.start_tab)
                        )
                        BlockPreference(
                            preferenceKey = Preferences.homeTabKey,
                            entries = HomeRoutes.all.filterIndexed { index, _ -> enabledTabs.contains(index) }
                                .map { stringResource(it.stringRes) }
                        )
                    }
                }
                item {
                    SwitchPref(
                        prefKey = Preferences.collapseBottomBarKey,
                        title = stringResource(R.string.collapse_bottom_bar)
                    ) {
                        themeModel.collapsableBottomBar = it
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Security
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                FormaExpressiveGroup(title = stringResource(R.string.security)) {
                    item {
                        var biometricAuthEnabled by remember {
                            mutableStateOf(Preferences.getBoolean(Preferences.biometricAuthKey, false))
                        }

                        SwitchPrefBase(
                            title = stringResource(R.string.biometric_authentication),
                            summary = stringResource(R.string.biometric_authentication_summary),
                            checked = biometricAuthEnabled
                        ) { newValue ->
                            BiometricAuthUtil.requestAuth(context) { authSuccess ->
                                if (authSuccess) {
                                    Preferences.edit { putBoolean(Preferences.biometricAuthKey, newValue) }
                                    biometricAuthEnabled = newValue
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
            }

            // Backup (AutoBackupPref manages its own category header)
            AutoBackupPref()
            EncryptBackupsPref()

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
