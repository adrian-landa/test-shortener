package br.com.nubank.database

import androidx.room.Database
import androidx.room.RoomDatabase
import br.com.nubank.database.dao.ShortenedUrlDao
import br.com.nubank.database.entity.ShortenedUrlEntity

@Database(
    entities = [ShortenedUrlEntity::class],
    version = 1,
    exportSchema = false
)
abstract class ShortenerDatabase : RoomDatabase() {
    abstract fun shortenedUrlDao(): ShortenedUrlDao
}
