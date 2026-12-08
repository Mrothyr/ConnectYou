package net.meekorah.hermes.navigation

import android.annotation.SuppressLint
import android.net.Uri
import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Message
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.core.net.toUri
import androidx.navigation.navDeepLink
import net.meekorah.hermes.R
import kotlinx.serialization.Serializable
import java.net.URLEncoder

@Serializable
sealed class NavRoutes {
    @Serializable
    data object Home : NavRoutes()

    @Serializable
    data object About : NavRoutes()

    @Serializable
    data object Settings : NavRoutes()

    @SuppressLint("UnsafeOptInUsageError")
    @Serializable
    data class MessageThread(
        val address: String,
        val body: String? = null
    ) : NavRoutes() {
        companion object {
            const val address = "address"
            const val body = "body"
            private const val basePath = "connectyou://message"
            const val navAction = "net.meekorah.hermes.SMS"
            val deepLinks = listOf(navDeepLink<MessageThread>(basePath) {
                action = navAction
            })


            fun getDeepLink(number: String, bodyText: String? = null): Uri {
                return if (bodyText == null) {
                    "connectyou://message/${
                        URLEncoder.encode(
                            number,
                            "UTF-8"
                        )
                    }".toUri()
                } else {
                    "connectyou://message/${
                        URLEncoder.encode(
                            number,
                            "UTF-8"
                        )
                    }?body=${URLEncoder.encode(bodyText, "UTF-8")}".toUri()
                }
            }
        }
    }
}

@Serializable
sealed class HomeRoutes {
    @SuppressLint("UnsafeOptInUsageError")
    @Serializable
    data class Phone(
        val phoneNumber: String? = null
    ) : HomeRoutes() {
        companion object {
            const val phoneNumber = "phoneNumber"
            private const val basePath = "connectyou://dial"
            const val navAction = "net.meekorah.hermes.DIAL"
            val deepLinks = listOf(navDeepLink<Phone>(basePath) {
                action = navAction
            })

            fun getDeepLink(number: String) = "connectyou://dial?phoneNumber=$number".toUri()
        }
    }

    @Serializable
    data object Messages : HomeRoutes()

    companion object {
        val all = listOf(
            HomeNavBarItem(Messages, R.string.messages, Icons.AutoMirrored.Rounded.Message),
            HomeNavBarItem(Phone(), R.string.dial, Icons.Rounded.Phone)
        )
    }
}

data class HomeNavBarItem(
    val route: HomeRoutes,
    @StringRes val stringRes: Int,
    val icon: ImageVector
)