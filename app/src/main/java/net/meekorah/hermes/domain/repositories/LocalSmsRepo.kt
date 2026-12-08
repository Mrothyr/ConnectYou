package net.meekorah.hermes.domain.repositories

import android.content.Context
import net.meekorah.hermes.data.database.DatabaseHolder
import net.meekorah.hermes.data.database.obj.SmsData
import net.meekorah.hermes.util.ContactsHelper
import kotlinx.coroutines.flow.Flow
import kotlin.random.Random

class LocalSmsRepo : SmsRepository {
    override fun getSmsStream(context: Context): Flow<List<SmsData>> =
        DatabaseHolder.Db.localSmsDao().getStream()

    override suspend fun persistSms(context: Context, smsData: SmsData): Long {
        return DatabaseHolder.Db.localSmsDao().createSms(smsData)
    }

    override suspend fun updateSms(
        context: Context,
        smsData: SmsData
    ) {
        DatabaseHolder.Db.localSmsDao().updateSms(smsData)
    }

    override suspend fun getSms(context: Context, id: Long): SmsData? {
        return DatabaseHolder.Db.localSmsDao().getSms(id)
    }

    override suspend fun getOrCreateThreadId(context: Context, address: String): Long {
        return DatabaseHolder.Db.localSmsDao()
            .getThreadId(ContactsHelper.normalizePhoneNumber(address))
            ?: Random.nextLong()
    }

    override suspend fun deleteSms(context: Context, id: Long) {
        DatabaseHolder.Db.localSmsDao().deleteSms(id)
    }

    override suspend fun deleteThread(context: Context, threadId: Long) {
        DatabaseHolder.Db.localSmsDao().deleteThread(threadId)
    }
}
