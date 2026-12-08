package net.meekorah.hermes.domain.model

import net.meekorah.hermes.domain.enums.SortOrder
import net.meekorah.hermes.util.Preferences

data class FilterOptions(
    var sortOrder: SortOrder,
    var hiddenAccountIdentifiers: List<String>,
    var visibleGroups: List<ContactsGroup>,
    var favoritesOnly: Boolean
) {
    companion object {
        fun default(): FilterOptions {
            val sortOrder = SortOrder.fromInt(Preferences.getInt(Preferences.sortOrderKey, 0))
            val hiddenAccounts = Preferences.getStringSet(
                Preferences.hiddenAccountsKey,
                emptySet()
            )!!.toList()
            val favoritesOnly = Preferences.getBoolean(Preferences.favoritesOnlyKey, false)
            return FilterOptions(sortOrder, hiddenAccounts, listOf(), favoritesOnly)
        }
    }
}
