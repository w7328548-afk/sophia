package com.sophia.ia.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.sophia.ia.data.local.dao.ConversationDao
import com.sophia.ia.data.local.dao.MessageDao
import com.sophia.ia.data.model.Conversation
import com.sophia.ia.data.model.Message
import com.sophia.ia.data.model.MessageConverters

@Database(
    entities = [Message::class, Conversation::class],
    version = 1,
    exportSchema = false
)
@TypeConverters(MessageConverters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun messageDao(): MessageDao
    abstract fun conversationDao(): ConversationDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "sophia_database"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
