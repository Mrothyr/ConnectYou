package net.meekorah.hermes.domain.enums

import androidx.annotation.StringRes
import net.meekorah.hermes.R

enum class ContactsSource(@StringRes val stringRes: Int) {
    DEVICE(R.string.device),
    LOCAL(R.string.local)
}
