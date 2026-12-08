package net.meekorah.hermes.data.database

import androidx.room.Database
import androidx.room.RoomDatabase
import net.meekorah.hermes.data.database.dao.LocalSmsDao
import net.meekorah.hermes.data.database.obj.SmsData

@Database(
    entities = [SmsData::class],
    version = 9
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun localSmsDao(): LocalSmsDao
}
