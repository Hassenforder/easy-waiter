package fr.uha.hassenforder.easy.waiter.ui.settings

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.work.WorkInfo
import dagger.hilt.android.lifecycle.HiltViewModel
import fr.uha.hassenforder.easy.android.navigation.Navigator
import fr.uha.hassenforder.easy.android.flow.Result
import fr.uha.hassenforder.easy.waiter.navigation.CategoriesDestination
import fr.uha.hassenforder.easy.waiter.navigation.TablesDestination
import fr.uha.hassenforder.easy.waiter.repository.SettingsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor (
    private val repository: SettingsRepository,
    private val navigator: Navigator
): ViewModel() {

    private val _jobsInfo = repository.jobsInfo

    @Immutable
    data class UIState (
        val jobsInfo : List<WorkInfo>,
    ) {
        companion object {
            fun create(jobsInfo : List<WorkInfo>): UIState {
                return UIState(jobsInfo)
            }
        }
    }

    val uiState : StateFlow<Result<UIState>> = _jobsInfo.map() { j ->
        Result.Success(UIState.create(j))
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = Result.Loading()
    )

    sealed class UIEvent {
        data object OnBack: UIEvent()
        data object OnClearDatabase: UIEvent()
        data class OnPopulateDatabase(val newValue: Int): UIEvent()
        data class OnPopulateCategories(val newValue : Int): UIEvent()
        data object OnEditCategories: UIEvent()
        data object OnPopulateTables: UIEvent()
        data object OnEditTables: UIEvent()
        data object OnJobCancel: UIEvent()
        data object OnCancelAll: UIEvent()
    }

    fun send (uiEvent : UIEvent) = viewModelScope.launch {
        when (uiEvent) {
            is UIEvent.OnBack -> navigator.navigateUp()
            UIEvent.OnClearDatabase -> repository.clear()
            is UIEvent.OnPopulateDatabase -> repository.populate(uiEvent.newValue)
            is UIEvent.OnPopulateCategories -> repository.populateCategories(uiEvent.newValue)
            UIEvent.OnEditCategories -> navigator.navigate(
                destination = CategoriesDestination.TreeCategoriesScreen
            )
            UIEvent.OnPopulateTables -> repository.populateTables()
            UIEvent.OnEditTables -> navigator.navigate(
                destination = TablesDestination.ListTablesScreen
            )
            UIEvent.OnJobCancel -> repository.cancelJob ()
            UIEvent.OnCancelAll -> repository.cancelAll ()
        }
    }

}