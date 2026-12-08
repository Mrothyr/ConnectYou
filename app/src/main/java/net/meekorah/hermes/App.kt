package net.meekorah.hermes

import android.app.Application
import net.meekorah.hermes.data.database.DatabaseHolder
import net.meekorah.hermes.domain.repositories.CallLogRepository
import net.meekorah.hermes.domain.repositories.DeviceContactsRepository
import net.meekorah.hermes.domain.repositories.DeviceSmsRepo
import net.meekorah.hermes.domain.repositories.LocalSmsRepo
import net.meekorah.hermes.domain.repositories.PhoneLookupRepository
import net.meekorah.hermes.domain.repositories.SmsRepository
import net.meekorah.hermes.util.NotificationHelper
import net.meekorah.hermes.util.Preferences
import net.meekorah.hermes.util.ShortcutHelper
import net.meekorah.hermes.util.workers.BackupWorker
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class App : Application() {
    val deviceContactsRepository by lazy {
        DeviceContactsRepository(this)
    }
    val callLogRepository by lazy {
        CallLogRepository(this)
    }
    val phoneLookupRepository by lazy {
        PhoneLookupRepository(this)
    }
    lateinit var smsRepo: SmsRepository

    fun initSmsRepo() {
        smsRepo = if (Preferences.getBoolean(Preferences.storeSmsLocallyKey, false)) {
            LocalSmsRepo()
        } else {
            DeviceSmsRepo()
        }
    }

    override fun onCreate() {
        super.onCreate()

        DatabaseHolder.init(this)

        Preferences.init(this)

        BackupWorker.enqueue(this)

        NotificationHelper.createChannels(this)

        CoroutineScope(Dispatchers.IO).launch {
            ShortcutHelper.createShortcuts(this@App)
        }

        initSmsRepo()
    }
}
