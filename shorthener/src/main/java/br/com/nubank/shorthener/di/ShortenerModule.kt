package br.com.nubank.shorthener.di

import br.com.nubank.database.dao.ShortenedUrlDao
import br.com.nubank.shorthener.data.local.UrlShortenerLocalDataSource
import br.com.nubank.shorthener.data.local.UrlShortenerLocalDataSourceImpl
import br.com.nubank.shorthener.data.remote.api.ShortenerApi
import br.com.nubank.shorthener.data.remote.source.UrlShortenerRemoteDataSource
import br.com.nubank.shorthener.data.repository.UrlShortenerRepositoryImpl
import br.com.nubank.shorthener.data.source.UrlShortenerDataSource
import br.com.nubank.shorthener.domain.repository.UrlShortenerRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal class ShortenerModule {

    @Provides
    @Singleton
    fun provideShortenerRetrofitClient(retrofitBuilder: Retrofit.Builder): Retrofit {
        return retrofitBuilder
            .baseUrl(BASE_URL)
            .build()
    }

    @Provides
    @Singleton
    fun provideShortenerApi(retrofit: Retrofit): ShortenerApi {
        return retrofit.create(ShortenerApi::class.java)
    }

    @Provides
    @Singleton
    fun provideUrlShortenerDataSource(api: ShortenerApi): UrlShortenerDataSource {
        return UrlShortenerRemoteDataSource(api)
    }

    @Provides
    @Singleton
    fun provideUrlShortenerLocalDataSource(dao: ShortenedUrlDao): UrlShortenerLocalDataSource {
        return UrlShortenerLocalDataSourceImpl(dao)
    }

    @Provides
    @Singleton
    fun providesUrlShortenerRepository(
        remoteDataSource: UrlShortenerDataSource,
        localDataSource: UrlShortenerLocalDataSource
    ): UrlShortenerRepository {
        return UrlShortenerRepositoryImpl(remoteDataSource, localDataSource)
    }

    companion object {
        private const val BASE_URL = "https://url-shortener-server.onrender.com"
    }
}
