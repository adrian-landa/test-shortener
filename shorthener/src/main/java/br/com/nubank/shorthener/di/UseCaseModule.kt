package br.com.nubank.shorthener.di

import br.com.nubank.shorthener.domain.usecase.CreateShortLinkUseCase
import br.com.nubank.shorthener.domain.usecase.CreateShortLinkUseCaseImpl
import br.com.nubank.shorthener.domain.usecase.DeleteLinkUseCase
import br.com.nubank.shorthener.domain.usecase.DeleteLinkUseCaseImpl
import br.com.nubank.shorthener.domain.usecase.GetAllLinksUseCase
import br.com.nubank.shorthener.domain.usecase.GetAllLinksUseCaseImpl
import br.com.nubank.shorthener.domain.usecase.GetShortLinkDetailUseCase
import br.com.nubank.shorthener.domain.usecase.GetShortLinkDetailUseCaseImpl
import br.com.nubank.shorthener.domain.usecase.ValidateUrlUseCase
import br.com.nubank.shorthener.domain.usecase.ValidateUrlUseCaseImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
internal abstract class UseCaseModule {

    @Binds
    abstract fun bindValidateUrlUseCase(
        impl: ValidateUrlUseCaseImpl
    ): ValidateUrlUseCase

    @Binds
    abstract fun bindCreateShortLinkUseCase(
        impl: CreateShortLinkUseCaseImpl
    ): CreateShortLinkUseCase

    @Binds
    abstract fun bindGetShortLinkDetailUseCase(
        impl: GetShortLinkDetailUseCaseImpl
    ): GetShortLinkDetailUseCase

    @Binds
    abstract fun bindGetAllLinksUseCase(
        impl: GetAllLinksUseCaseImpl
    ): GetAllLinksUseCase

    @Binds
    abstract fun bindDeleteLinkUseCase(
        impl: DeleteLinkUseCaseImpl
    ): DeleteLinkUseCase
}
