package net.meekorah.hermes.presentation.screens.contacts.model.state

import net.meekorah.hermes.domain.model.ContactData

sealed interface ContactListState {
    object Loading : ContactListState
    data class Success(var contacts: List<ContactData>) : ContactListState
    object Error : ContactListState
    object Empty : ContactListState
}
