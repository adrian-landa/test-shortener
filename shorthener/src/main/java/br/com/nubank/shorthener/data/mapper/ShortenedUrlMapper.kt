package br.com.nubank.shorthener.data.mapper

import br.com.nubank.database.entity.ShortenedUrlEntity
import br.com.nubank.shorthener.data.remote.models.ShortenDetailUrlResponse
import br.com.nubank.shorthener.data.remote.models.ShortenUrlResponse
import br.com.nubank.shorthener.domain.LinkHistoryData
import br.com.nubank.shorthener.domain.model.ShortenedLink
import br.com.nubank.shorthener.domain.model.ShortenedLinkDetail

fun ShortenUrlResponse.toEntity(originalUrl: String): ShortenedUrlEntity {
    return ShortenedUrlEntity(
        id = alias,
        originalUrl = originalUrl,
        shortUrl = links.short,
        createdAt = System.currentTimeMillis()
    )
}

fun ShortenUrlResponse.toDomain(originalUrl: String): ShortenedLink {
    return ShortenedLink(
        alias = alias,
        shortUrl = links.short,
        originalUrl = originalUrl
    )
}

fun ShortenDetailUrlResponse.toDomain(): ShortenedLinkDetail {
    return ShortenedLinkDetail(originalUrl = url)
}

fun ShortenedUrlEntity.toDomain(): LinkHistoryData {
    return LinkHistoryData(
        id = id,
        originalUrl = originalUrl,
        shortUrl = shortUrl,
        creationTimestamp = createdAt
    )
}

fun List<ShortenedUrlEntity>.toDomainList(): List<LinkHistoryData> {
    return map { it.toDomain() }
}
