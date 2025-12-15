package br.com.nubank.database.di

import android.content.Context
import androidx.room.Room
import br.com.nubank.database.ShortenerDatabase
import br.com.nubank.database.dao.ShortenedUrlDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    private const val DATABASE_NAME = "shortener_database"

    @Provides
    @Singleton
    fun provideShortenerDatabase(
        @ApplicationContext context: Context
    ): ShortenerDatabase {
        return Room.databaseBuilder(
            context,
            ShortenerDatabase::class.java,
            DATABASE_NAME
        ).build()
    }

    @Provides
    @Singleton
    fun provideShortenedUrlDao(database: ShortenerDatabase): ShortenedUrlDao {
        return database.shortenedUrlDao()
    }
}
