package fr.uha.hassenforder.easy.waiter.ui.table

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import fr.uha.hassenforder.easy.android.database.model.ListMode
import fr.uha.hassenforder.easy.android.flow.Result
import fr.uha.hassenforder.easy.android.navigation.Navigator
import fr.uha.hassenforder.easy.android.ui.app.UITitle
import fr.uha.hassenforder.easy.android.ui.app.UITitleBuilder
import fr.uha.hassenforder.easy.waiter.model.Table
import fr.uha.hassenforder.easy.waiter.navigation.TablesDestination
import fr.uha.hassenforder.easy.waiter.repository.TableRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import androidx.compose.runtime.Immutable
import javax.inject.Inject

@HiltViewModel
class ListTablesViewModel @Inject constructor (
    private val repository: TableRepository,
    private val navigator: Navigator
): ViewModel() {

    val titleBuilder = UITitleBuilder()

    private val _uiTitle : StateFlow<UITitle> = titleBuilder.uiTitle.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = UITitle()
    )

    private val _mode = MutableStateFlow(ListMode.FILTERED)

    @OptIn(ExperimentalCoroutinesApi::class)
    private val _tables: Flow<List<Table>> = _mode
        .flatMapLatest { m ->
            when(m) {
                ListMode.ALL -> repository.getAll()
                ListMode.FILTERED -> repository.getFiltered()
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    @Immutable
    data class UIState (
        val uiTitle: UITitle,
        val listMode : ListMode,
        val tables : List<Table>
    )

    val uiState : StateFlow<Result<UIState>> = combine(_uiTitle, _mode, _tables)
        { title, mode, list ->
            Result.Success(content = UIState(title, mode, list))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = Result.Loading()
        )

    sealed class UIEvent {
        data object OnBack: UIEvent()
        data class OnList(val newValue: ListMode): UIEvent()
        data object OnCreate: UIEvent()
        data class OnEdit(val newValue: Table): UIEvent()
        data class OnDelete(val newValue: Table): UIEvent()
    }

    fun send (uiEvent : UIEvent) = viewModelScope.launch {
        when (uiEvent) {
            is UIEvent.OnBack -> navigator.navigateUp()
            is UIEvent.OnList -> _mode.value = uiEvent.newValue
            is UIEvent.OnCreate -> navigator.navigate(
                destination = TablesDestination.CreateTableScreen,
            )
            is UIEvent.OnEdit -> navigator.navigate(
                destination = TablesDestination.EditTableScreen(uiEvent.newValue.tid),
            )
            is UIEvent.OnDelete -> repository.delete(uiEvent.newValue)
        }
    }

}