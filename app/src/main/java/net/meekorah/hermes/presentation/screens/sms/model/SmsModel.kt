package net.meekorah.hermes.presentation.screens.sms.model

import android.annotation.SuppressLint
import android.app.Application
import android.content.Context
import android.telephony.SubscriptionInfo
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import net.meekorah.hermes.App
import net.meekorah.hermes.data.database.obj.SmsData
import net.meekorah.hermes.domain.model.ContactData
import net.meekorah.hermes.util.SmsUtil
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SmsModel(application: Application) : AndroidViewModel(application) {
    val app = application as App
    var smsList = app.smsRepo.getSmsStream(context = app.applicationContext).stateIn(
        viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = listOf()
    )

    var currentContactData: ContactData? = null
    var initialMessage: String? by mutableStateOf(null)

    var currentSubscription: SubscriptionInfo? = null

    private fun updateSmsList() {
        smsList = app.smsRepo.getSmsStream(context = app.applicationContext).stateIn(
            viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = listOf()
        )
    }

    fun deleteSms(context: Context, id: Long) {
        viewModelScope.launch(Dispatchers.IO) {
            app.smsRepo.deleteSms(context, id)
        }
    }

    fun deleteThread(context: Context, threadId: Long) {
        viewModelScope.launch(Dispatchers.IO) {
            app.smsRepo.deleteThread(context, threadId)
        }
    }

    @SuppressLint("NewApi")
    fun sendSms(context: Context, address: String, body: String) {
        viewModelScope.launch(Dispatchers.IO) {
            SmsUtil.sendSms(context, address, body, currentSubscription?.subscriptionId)
        }
    }

    fun resendSms(context: Context, smsData: SmsData) {
        viewModelScope.launch(Dispatchers.IO) {
            SmsUtil.resendSms(context, smsData, currentSubscription?.subscriptionId)
        }
    }

    fun refreshLocalSmsPreference() {
        app.initSmsRepo()
        updateSmsList()
    }
}
