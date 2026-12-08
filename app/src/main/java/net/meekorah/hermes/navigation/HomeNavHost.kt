package net.meekorah.hermes.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import net.meekorah.hermes.presentation.screens.calllog.CallLogsScreen
import net.meekorah.hermes.presentation.screens.contacts.model.ContactsModel
import net.meekorah.hermes.presentation.screens.settings.model.ThemeModel
import net.meekorah.hermes.presentation.screens.sms.SmsListScreen
import net.meekorah.hermes.presentation.screens.sms.model.SmsModel

@Composable
fun HomeNavHost(
    navController: NavHostController,
    onNavigate: (NavRoutes) -> Unit,
    startTab: HomeRoutes,
    modifier: Modifier = Modifier,
    smsModel: SmsModel,
    contactsModel: ContactsModel,
    themeModel: ThemeModel
) {
    val viewModelStoreOwner: ViewModelStoreOwner = LocalViewModelStoreOwner.current!!

    NavHost(navController, startDestination = startTab, modifier = modifier) {
        composable<HomeRoutes.Phone>(
            deepLinks = HomeRoutes.Phone.deepLinks
        ) {
            CallLogsScreen(contactsModel, themeModel, onNavigate)
        }
        composable<HomeRoutes.Messages> {
            CompositionLocalProvider(LocalViewModelStoreOwner provides viewModelStoreOwner) {
                SmsListScreen(
                    smsModel = smsModel,
                    contactsModel = contactsModel,
                    scrollConnection = null,
                    onNavigate = {
                        onNavigate.invoke(it)
                    },
                    onClickMessage = { address, contactData ->
                        smsModel.currentContactData = contactData
                        onNavigate.invoke(NavRoutes.MessageThread(address, smsModel.initialMessage))
                    }
                )
            }
        }
    }
}
