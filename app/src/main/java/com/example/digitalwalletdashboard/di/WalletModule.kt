package com.example.digitalwalletdashboard.di

import com.example.digitalwalletdashboard.data.remote.api.WalletService
import com.example.digitalwalletdashboard.data.remote.mock.MockWalletService
import com.example.digitalwalletdashboard.data.repository.WalletRepositoryImpl
import com.example.digitalwalletdashboard.domain.repository.WalletRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class WalletModule {

    @Binds
    @Singleton
    abstract fun bindWalletService(
        impl: MockWalletService
    ): WalletService

    @Binds
    @Singleton
    abstract fun bindWalletRepository(
        impl: WalletRepositoryImpl
    ): WalletRepository
}