package com.example.digitalwalletdashboard.presentation.wallet

import androidx.lifecycle.SavedStateHandle
import com.example.digitalwalletdashboard.R
import com.example.digitalwalletdashboard.core.base.BaseViewModel
import com.example.digitalwalletdashboard.core.common.Constants
import com.example.digitalwalletdashboard.core.common.ErrorMapper
import com.example.digitalwalletdashboard.core.ui.UiText
import com.example.digitalwalletdashboard.core.ui.state.UiLoadState
import com.example.digitalwalletdashboard.domain.usecase.DashboardScenario
import com.example.digitalwalletdashboard.domain.usecase.GetWalletDashboardUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

@HiltViewModel
class WalletDashboardViewModel @Inject constructor(
    private val getWalletDashboard: GetWalletDashboardUseCase,
    private val savedStateHandle: SavedStateHandle
) : BaseViewModel() {

    private val initialScenario: DashboardScenario =
        savedStateHandle[Constants.DASHBOARD_STATE_KEY] ?: DashboardScenario.Loaded

    private val _uiState = MutableStateFlow(
        WalletDashboardUiState(scenario = initialScenario)
    )

    val uiState: StateFlow<WalletDashboardUiState> = _uiState.asStateFlow()

    init {
        loadDashboard(
            scenario = initialScenario,
            forceRefresh = false
        )
    }

    fun onEvent(event: WalletDashboardUiEvent) {
        when (event) {
            WalletDashboardUiEvent.Retry -> {
                loadDashboard(
                    scenario = _uiState.value.scenario,
                    forceRefresh = true
                )
            }

            WalletDashboardUiEvent.TopUpClick -> {
                launch {
                    emitMessage(UiText.Resource(R.string.top_up_not_implemented))
                }
            }
        }
    }

    private fun loadDashboard(
        scenario: DashboardScenario,
        forceRefresh: Boolean
    ) {
        launch(
            onError = { throwable ->
                _uiState.update { current ->
                    current.copy(
                        dashboardState = UiLoadState.Error(
                            ErrorMapper.toUiText(throwable)
                        )
                    )
                }
            }
        ) {
            _uiState.update { current ->
                current.copy(dashboardState = UiLoadState.Loading)
            }

            val dashboard = getWalletDashboard(
                scenario = scenario,
                forceRefresh = forceRefresh
            )

            _uiState.update { current ->
                current.copy(
                    scenario = scenario,
                    dashboardState = UiLoadState.Success(dashboard)
                )
            }
        }
    }
}