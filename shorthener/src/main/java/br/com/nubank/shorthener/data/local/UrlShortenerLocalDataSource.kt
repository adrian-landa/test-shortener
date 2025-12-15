package br.com.nubank.shorthener.data.local

import br.com.nubank.database.dao.ShortenedUrlDao
import br.com.nubank.database.entity.ShortenedUrlEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

interface UrlShortenerLocalDataSource {
    fun findAll(): Flow<List<ShortenedUrlEntity>>
    fun findById(id: String): Flow<ShortenedUrlEntity?>
    suspend fun save(entity: ShortenedUrlEntity)
    suspend fun deleteById(id: String)
}

class UrlShortenerLocalDataSourceImpl @Inject constructor(
    private val dao: ShortenedUrlDao
) : UrlShortenerLocalDataSource {

    override fun findAll(): Flow<List<ShortenedUrlEntity>> {
        return dao.findAll()
    }

    override fun findById(id: String): Flow<ShortenedUrlEntity?> {
        return dao.findById(id)
    }

    override suspend fun save(entity: ShortenedUrlEntity) {
        dao.upsert(entity)
    }

    override suspend fun deleteById(id: String) {
        dao.deleteById(id)
    }
}