package net.meekorah.hermes.navigation

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.rememberNavController
import net.meekorah.hermes.presentation.screens.contacts.model.ContactsModel
import net.meekorah.hermes.presentation.screens.settings.model.ThemeModel
import net.meekorah.hermes.presentation.screens.sms.model.SmsModel

@Composable
fun NavContainer(
    enabledTabs: List<HomeNavBarItem>,
    initialTab: HomeRoutes,
) {
    val navController = rememberNavController()
    val smsModel: SmsModel = viewModel()
    val contactsModel: ContactsModel = viewModel(factory = ContactsModel.Factory)
    val themeModel: ThemeModel = viewModel()
    AppNavHost(
        navController,
        enabledTabs = enabledTabs,
        initialTab = initialTab,
        modifier = Modifier
            .fillMaxSize(),
        smsModel = smsModel,
        contactsModel = contactsModel,
        themeModel = themeModel
    )
}
