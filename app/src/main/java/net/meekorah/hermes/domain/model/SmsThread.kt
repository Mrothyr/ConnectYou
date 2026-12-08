package net.meekorah.hermes.domain.model

import net.meekorah.hermes.data.database.obj.SmsData

data class SmsThread(
    val address: String,
    val contactData: ContactData?,
    val smsList: List<SmsData>
)
