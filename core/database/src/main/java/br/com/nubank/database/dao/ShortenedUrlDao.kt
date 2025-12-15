package br.com.nubank.database.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import br.com.nubank.database.entity.ShortenedUrlEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ShortenedUrlDao {

    @Query("SELECT * FROM shortened_urls ORDER BY created_at DESC")
    fun findAll(): Flow<List<ShortenedUrlEntity>>

    @Query("SELECT * FROM shortened_urls WHERE id = :id LIMIT 1")
    fun findById(id: String): Flow<ShortenedUrlEntity?>

    @Upsert
    suspend fun upsert(entity: ShortenedUrlEntity)

    @Query("DELETE FROM shortened_urls")
    suspend fun clearAll()

    @Query("DELETE FROM shortened_urls WHERE id = :id")
    suspend fun deleteById(id: String)
}
