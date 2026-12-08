package net.meekorah.hermes.ui.activities

import android.app.PendingIntent
import android.app.TaskStackBuilder
import android.content.Intent
import android.os.Build
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import net.meekorah.hermes.navigation.HomeRoutes
import net.meekorah.hermes.navigation.NavContainer
import net.meekorah.hermes.navigation.NavRoutes
import net.meekorah.hermes.presentation.features.NumberPickerDialog
import net.meekorah.hermes.ui.theme.HermesTheme
import net.meekorah.hermes.util.BiometricAuthUtil
import net.meekorah.hermes.util.ContactsHelper
import net.meekorah.hermes.util.Preferences
import net.meekorah.hermes.util.rememberPreference
import java.net.URLDecoder

class MainActivity : BaseActivity() {
    private val smsSendSchemes = listOf(
        "sms",
        "smsto"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        setContent {
            HermesTheme {
                val context = LocalContext.current

                var authSuccess by rememberSaveable {
                    mutableStateOf(!Preferences.getBoolean(Preferences.biometricAuthKey, false))
                }

                if (authSuccess) {
                    val enabledTabs by rememberPreference(
                        Preferences.enabledTabsKey,
                        HomeRoutes.all.indices.toList()
                    )

                    NavContainer(
                        enabledTabs = HomeRoutes.all.filterIndexed { index, _ ->
                            enabledTabs.contains(index)
                        },
                        initialTab = getInitialStartTab(enabledTabs)
                    )

                    // handles the case that we got a message text, but no phone number
                    var initialMessageBody by remember {
                        mutableStateOf(getInitialSmsBody())
                    }
                    initialMessageBody?.let {
                        NumberPickerDialog(
                            contactsModel,
                            themeModel,
                            onDismissRequest = { initialMessageBody = null },
                            onNumberSelect = { number, _ ->
                                openSMSThread(number, initialMessageBody)
                            }
                        )
                    }
                }

                LaunchedEffect(Unit) {
                    if (authSuccess) return@LaunchedEffect

                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                        BiometricAuthUtil.requestAuth(context) { success ->
                            if (success) authSuccess = true
                            else finish()
                        }
                    }
                }
            }
        }
        processIntent(intent)
    }

    private fun getInitialStartTab(enabledTabIndices: List<Int>): HomeRoutes {
        val homeTabIndex = Preferences.getInt(Preferences.homeTabKey, -1)

        if (enabledTabIndices.contains(homeTabIndex)) {
            return HomeRoutes.all[homeTabIndex].route
        }
        return HomeRoutes.all[enabledTabIndices.first()].route
    }

    override fun onNewIntent(intent: Intent) {
        processIntent(intent)
        super.onNewIntent(intent)
    }

    private fun processIntent(intent: Intent) {
        val initialSmsAddressAndBody = getInitialSmsAddressAndBody()
        if (initialSmsAddressAndBody != null) {
            openSMSThread(initialSmsAddressAndBody.first, initialSmsAddressAndBody.second)
        }

        var number: String? = null
        if (intent.action == Intent.ACTION_DIAL || intent.action == Intent.ACTION_VIEW) {
            if (intent.data?.scheme == "tel") {
                number = intent.data?.schemeSpecificPart
            }
        }
        if (number != null) openDialPad(number)

        var address: String? = null
        if (intent.action == Intent.ACTION_DIAL || intent.action == Intent.ACTION_VIEW) {
            if (intent.data?.scheme == "sms") {
                address = intent.data?.schemeSpecificPart
            }
        }
        if (address != null) openSMSThread(address, null)
    }

    private fun openDialPad(number: String) {
        val deepLinkIntent = Intent(
            HomeRoutes.Phone.navAction,
            HomeRoutes.Phone.getDeepLink(number),
            this,
            MainActivity::class.java
        )

        val deepLinkPendingIntent: PendingIntent? = TaskStackBuilder.create(this).run {
            addNextIntentWithParentStack(deepLinkIntent)
            getPendingIntent(
                10,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
        }
        deepLinkPendingIntent?.send()
    }

    private fun openSMSThread(address: String, body: String?) {
        val deepLinkIntent = Intent(
            NavRoutes.MessageThread.navAction,
            NavRoutes.MessageThread.getDeepLink(address, body),
            this,
            MainActivity::class.java
        )

        val deepLinkPendingIntent: PendingIntent? = TaskStackBuilder.create(this).run {
            addNextIntentWithParentStack(deepLinkIntent)
            getPendingIntent(
                11,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
        }
        deepLinkPendingIntent?.send()
    }

    // phone number with optional message body to send
    private fun getInitialSmsAddressAndBody(): Pair<String, String?>? {
        if (intent?.scheme !in smsSendSchemes) return null

        val address = intent?.data?.schemeSpecificPart
            // the number is url encoded and hence must be decoded first
            ?.let { URLDecoder.decode(it, "UTF-8") }
            ?: return null
        val body = intent?.getStringExtra(Intent.EXTRA_TEXT)

        return ContactsHelper.normalizePhoneNumber(address) to body
    }

    // body without any phone number, so the contact/number must be selected first
    private fun getInitialSmsBody(): String? {
        if (intent.action !in arrayOf(
                Intent.ACTION_VIEW,
                Intent.ACTION_SEND
            ) || intent.scheme in smsSendSchemes
        ) return null

        return intent.getStringExtra(Intent.EXTRA_TEXT)
    }
}
