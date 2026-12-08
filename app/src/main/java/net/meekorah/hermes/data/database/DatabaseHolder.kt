package net.meekorah.hermes.data.database

import android.content.Context
import androidx.room.Room
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

object DatabaseHolder {
    private const val DB_NAME = "net.meekorah.hermes"
    lateinit var Db: AppDatabase

    private val MIGRATION_8_9 = object : Migration(8, 9) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL("DROP TABLE IF EXISTS localContacts")
            db.execSQL("DROP TABLE IF EXISTS valuableTypes")
        }
    }

    fun init(context: Context) {
        Db = Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            DB_NAME
        )
            .addMigrations(MIGRATION_8_9)
            .fallbackToDestructiveMigration()
            .build()
    }
}
