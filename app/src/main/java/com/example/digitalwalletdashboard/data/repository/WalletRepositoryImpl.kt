package com.example.digitalwalletdashboard.data.repository

import com.example.digitalwalletdashboard.core.common.dispatcher.IoDispatcher
import com.example.digitalwalletdashboard.data.mapper.toDomain
import com.example.digitalwalletdashboard.data.remote.api.WalletService
import com.example.digitalwalletdashboard.domain.model.WalletDashboard
import com.example.digitalwalletdashboard.domain.repository.WalletRepository
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext

@Singleton
class WalletRepositoryImpl @Inject constructor(
    private val service: WalletService,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher
) : WalletRepository {

    private var memoryCache: WalletDashboard? = null

    override suspend fun getDashboard(forceRefresh: Boolean): WalletDashboard =
        withContext(ioDispatcher) {
            if (!forceRefresh) {
                memoryCache?.let { cachedDashboard ->
                    return@withContext cachedDashboard
                }
            }

            service.getDashboard()
                .toDomain()
                .also { dashboard ->
                    memoryCache = dashboard
                }
        }

    override suspend fun getEmptyDashboard(): WalletDashboard =
        withContext(ioDispatcher) {
            service.getEmptyDashboard().toDomain()
        }

    override suspend fun getErrorDashboard(): WalletDashboard =
        withContext(ioDispatcher) {
            service.getErrorDashboard().toDomain()
        }
}