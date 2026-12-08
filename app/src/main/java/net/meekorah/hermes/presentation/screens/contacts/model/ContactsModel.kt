package net.meekorah.hermes.presentation.screens.contacts.model

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import net.meekorah.hermes.App
import net.meekorah.hermes.domain.model.AccountType
import net.meekorah.hermes.domain.model.ContactData
import net.meekorah.hermes.domain.model.FilterOptions
import net.meekorah.hermes.domain.repositories.ContactsRepository
import net.meekorah.hermes.domain.repositories.DeviceContactsRepository
import net.meekorah.hermes.presentation.screens.contacts.model.state.ContactListState
import net.meekorah.hermes.util.ContactsHelper
import net.meekorah.hermes.util.ExportHelper
import net.meekorah.hermes.util.PermissionHelper
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds

class ContactsModel(
    context: Context,
    private val deviceContactsRepository: DeviceContactsRepository
) : ViewModel() {
    val contactsRepository: ContactsRepository get() = deviceContactsRepository

    private var deviceContacts: MutableState<ContactListState> =
        mutableStateOf(ContactListState.Loading)

    val contactsStateObserver get() = deviceContacts

    var contacts: List<ContactData>
        get() = (deviceContacts.value as? ContactListState.Success)?.contacts.orEmpty()
        private set(value) {
            deviceContacts.value = ContactListState.Success(value)
        }

    init {
        loadContacts(context)
    }

    @SuppressLint("MissingPermission")
    private suspend inline fun getDeviceContacts(context: Context) {
        deviceContacts.value = ContactListState.Loading
        while (!PermissionHelper.hasPermission(context, Manifest.permission.READ_CONTACTS)) {
            deviceContacts.value = ContactListState.Error
            delay(500.milliseconds)
        }
        deviceContacts.value = try {
            deviceContactsRepository.getContactList().takeIf { it.isNotEmpty() }?.let {
                ContactListState.Success(it)
            } ?: ContactListState.Empty
        } catch (_: Exception) {
            ContactListState.Error
        }

        (deviceContacts.value as? ContactListState.Success)?.contacts?.let { contacts ->
            viewModelScope.launch {
                contacts.map {
                    async {
                        deviceContactsRepository.loadAdvancedData(it)
                    }
                }.awaitAll()
            }
        }
    }

    @SuppressLint("MissingPermission")
    private fun loadContacts(context: Context) {
        viewModelScope.launch {
            getDeviceContacts(context)
        }
    }

    suspend fun loadAdvancedContactData(contact: ContactData): ContactData {
        return contactsRepository.loadAdvancedData(contact)
    }

    fun getAvailableAccounts(context: Context): List<AccountType> {
        if (!PermissionHelper.hasPermission(context, Manifest.permission.READ_SYNC_SETTINGS))
            return listOf(AccountType.androidDefault)

        return deviceContactsRepository.getAccountTypes()
    }

    fun getAvailableGroups() = contacts.flatMap { it.groups }.distinct()

    fun getContactByNumber(number: String): ContactData? {
        val normalizedNumber = ContactsHelper.normalizePhoneNumber(number)
        return contacts.firstOrNull {
            it.numbers.any { (value, _) ->
                ContactsHelper.normalizePhoneNumber(value) == normalizedNumber
            }
        }
    }

    fun getContactsFilteredByOptions(filterOptions: FilterOptions): List<ContactData> {
        return contacts.filter {
            !filterOptions.hiddenAccountIdentifiers.contains(it.accountIdentifier)
        }.filter {
            filterOptions.visibleGroups.isEmpty() || filterOptions.visibleGroups.any { group ->
                it.groups.contains(group)
            }
        }.filter {
            !filterOptions.favoritesOnly || it.favorite
        }.sortedBy {
            it.getNameBySortOrder(filterOptions.sortOrder)
        }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val application = this[APPLICATION_KEY] as App
                ContactsModel(
                    application.applicationContext,
                    application.deviceContactsRepository
                )
            }
        }
    }
}
