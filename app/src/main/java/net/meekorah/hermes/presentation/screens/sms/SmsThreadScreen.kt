package net.meekorah.hermes.presentation.screens.sms

import android.annotation.SuppressLint
import android.content.Intent
import android.provider.ContactsContract
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.PersonAddAlt1
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.PlainTooltip
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TooltipBox
import androidx.compose.material3.TooltipDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberTooltipState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import net.meekorah.hermes.R
import net.meekorah.hermes.domain.model.ContactData
import net.meekorah.hermes.presentation.components.ClickableIcon
import net.meekorah.hermes.presentation.components.ElevatedTextInputField
import net.meekorah.hermes.presentation.features.ConfirmationDialog
import net.meekorah.hermes.presentation.screens.contacts.model.ContactsModel
import net.meekorah.hermes.presentation.screens.sms.components.Messages
import net.meekorah.hermes.presentation.screens.sms.components.SimCardSelector
import net.meekorah.hermes.presentation.screens.sms.model.SmsModel
import net.meekorah.hermes.util.SmsUtil

@SuppressLint("NewApi")
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SmsThreadScreen(
    smsModel: SmsModel,
    contactsModel: ContactsModel,
    address: String,
    initialText: String = "",
    contactsData: ContactData? = null,
    onClose: () -> Unit
) {
    val context = LocalContext.current

    val allSmsList by smsModel.smsList.collectAsState()
    val smsList = allSmsList.filter { it.address == address }
    val subscriptions = remember {
        SmsUtil.getSubscriptions(context)
    }
    val contactData = remember {
        contactsData ?: contactsModel.getContactByNumber(address)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    val interactionSource = remember {
                        MutableInteractionSource()
                    }
                    TooltipBox(
                        tooltip = {
                            PlainTooltip {
                                Text(address)
                            }
                        },
                        state = rememberTooltipState(),
                        positionProvider = TooltipDefaults.rememberPlainTooltipPositionProvider()
                    ) {
                        Text(
                            modifier = Modifier
                                .clickable(interactionSource, null) {
                                    if (contactData != null) {
                                        // Open contact in system contacts app (Kallisto)
                                        val lookupUri = ContactsContract.Contacts.getLookupUri(
                                            context.contentResolver,
                                            ContactsContract.Contacts.CONTENT_URI.buildUpon()
                                                .appendPath(contactData.contactId.toString())
                                                .build()
                                        )
                                        if (lookupUri != null) {
                                            context.startActivity(
                                                Intent(Intent.ACTION_VIEW, lookupUri)
                                            )
                                        }
                                    }
                                },
                            text = contactData?.displayName ?: address
                        )
                    }
                },
                navigationIcon = {
                    ClickableIcon(
                        icon = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = R.string.okay
                    ) {
                        onClose.invoke()
                    }
                },
                actions = {
                    if (contactData == null) {
                        ClickableIcon(icon = Icons.Default.PersonAddAlt1) {
                            // Open system "add contact" with phone number pre-filled
                            val intent = Intent(
                                Intent.ACTION_INSERT,
                                ContactsContract.Contacts.CONTENT_URI
                            )
                            intent.putExtra(
                                ContactsContract.Intents.Insert.PHONE,
                                address
                            )
                            context.startActivity(intent)
                        }
                    }
                }
            )
        }
    ) { pV ->
        Column(
            modifier = Modifier
                .padding(pV)
                .imePadding()
        ) {
            Messages(messages = smsList, smsModel = smsModel)

            Spacer(modifier = Modifier.height(10.dp))

            SimCardSelector(subscriptions) { subscription ->
                smsModel.currentSubscription = subscription
            }

            // can't respond to address short codes that don't include a number
            val showSendButton = remember {
                address.any { it.isDigit() }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 10.dp, end = 5.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                var showConfirmSendMultipleSmsDialog by remember {
                    mutableStateOf(false)
                }

                var text by remember {
                    mutableStateOf(initialText)
                }

                ElevatedTextInputField(
                    modifier = Modifier.weight(1f),
                    query = text,
                    onQueryChange = { text = it },
                    placeholder = stringResource(if (showSendButton) R.string.send else R.string.cant_respond),
                    enabled = showSendButton
                )

                Spacer(modifier = Modifier.width(8.dp))

                FilledIconButton(
                    modifier = Modifier.size(48.dp),
                    enabled = showSendButton,
                    onClick = {
                        if (text.isBlank()) return@FilledIconButton
                        if (!SmsUtil.isShortEnoughForSms(text)) {
                            showConfirmSendMultipleSmsDialog = true
                            return@FilledIconButton
                        }

                        smsModel.sendSms(context, address, text)

                        text = ""
                    }
                ) {
                    Icon(
                        imageVector = Icons.Default.Send,
                        contentDescription = stringResource(R.string.send)
                    )
                }

                if (showConfirmSendMultipleSmsDialog) {
                    ConfirmationDialog(
                        onDismissRequest = { showConfirmSendMultipleSmsDialog = false },
                        title = stringResource(R.string.message_too_long),
                        text = stringResource(R.string.send_message_as_multiple)
                    ) {
                        SmsUtil.splitSmsText(text).forEach {
                            smsModel.sendSms(context, address, it)
                        }

                        text = ""
                    }
                }
            }
        }
    }
}
