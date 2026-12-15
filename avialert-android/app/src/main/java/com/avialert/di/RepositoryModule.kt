package com.avialert.di

import com.avialert.data.repository.AuthRepositoryImpl
import com.avialert.data.repository.ClimaRepositoryImpl
import com.avialert.data.repository.GalponRepositoryImpl
import com.avialert.data.repository.UsuarioAdminRepositoryImpl
import com.avialert.domain.repository.AuthRepository
import com.avialert.domain.repository.ClimaRepository
import com.avialert.domain.repository.GalponRepository
import com.avialert.domain.repository.UsuarioAdminRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds @Singleton
    abstract fun bindAuthRepository(impl: AuthRepositoryImpl): AuthRepository

    @Binds @Singleton
    abstract fun bindGalponRepository(impl: GalponRepositoryImpl): GalponRepository

    @Binds @Singleton
    abstract fun bindClimaRepository(impl: ClimaRepositoryImpl): ClimaRepository

    @Binds @Singleton
    abstract fun bindUsuarioAdminRepository(impl: UsuarioAdminRepositoryImpl): UsuarioAdminRepository
}
