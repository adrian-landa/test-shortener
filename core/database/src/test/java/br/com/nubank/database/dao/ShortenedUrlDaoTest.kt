package br.com.nubank.database.dao

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import app.cash.turbine.test
import br.com.nubank.database.ShortenerDatabase
import br.com.nubank.database.entity.ShortenedUrlEntity
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class ShortenedUrlDaoTest {

    private lateinit var database: ShortenerDatabase
    private lateinit var dao: ShortenedUrlDao

    @Before
    fun setup() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, ShortenerDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        dao = database.shortenedUrlDao()
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun `findAll returns empty list when database is empty`() = runTest {
        dao.findAll().test {
            assertEquals(emptyList<ShortenedUrlEntity>(), awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `upsert inserts entity and findAll returns it`() = runTest {
        val entity = createEntity("alias1", createdAt = 1000L)

        dao.upsert(entity)

        dao.findAll().test {
            val result = awaitItem()
            assertEquals(1, result.size)
            assertEquals(entity, result.first())
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `findAll returns entities ordered by createdAt descending`() = runTest {
        val entity1 = createEntity("alias1", createdAt = 1000L)
        val entity2 = createEntity("alias2", createdAt = 3000L)
        val entity3 = createEntity("alias3", createdAt = 2000L)

        dao.upsert(entity1)
        dao.upsert(entity2)
        dao.upsert(entity3)

        dao.findAll().test {
            val result = awaitItem()
            assertEquals(3, result.size)
            assertEquals("alias2", result[0].id)
            assertEquals("alias3", result[1].id)
            assertEquals("alias1", result[2].id)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `findById returns entity when exists`() = runTest {
        val entity = createEntity("alias1")
        dao.upsert(entity)

        dao.findById("alias1").test {
            assertEquals(entity, awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `findById returns null when entity does not exist`() = runTest {
        dao.findById("nonexistent").test {
            assertNull(awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `upsert updates existing entity`() = runTest {
        val entity = createEntity("alias1", originalUrl = "https://original.com")
        dao.upsert(entity)

        val updatedEntity = entity.copy(originalUrl = "https://updated.com")
        dao.upsert(updatedEntity)

        dao.findById("alias1").test {
            val result = awaitItem()
            assertEquals("https://updated.com", result?.originalUrl)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `deleteById removes entity`() = runTest {
        val entity = createEntity("alias1")
        dao.upsert(entity)

        dao.deleteById("alias1")

        dao.findById("alias1").test {
            assertNull(awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `clearAll removes all entities`() = runTest {
        dao.upsert(createEntity("alias1"))
        dao.upsert(createEntity("alias2"))

        dao.clearAll()

        dao.findAll().test {
            assertEquals(emptyList<ShortenedUrlEntity>(), awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
    }

    private fun createEntity(
        id: String,
        originalUrl: String = "https://example.com/$id",
        shortUrl: String = "https://short.url/$id",
        createdAt: Long = System.currentTimeMillis()
    ) = ShortenedUrlEntity(
        id = id,
        originalUrl = originalUrl,
        shortUrl = shortUrl,
        createdAt = createdAt
    )
}
