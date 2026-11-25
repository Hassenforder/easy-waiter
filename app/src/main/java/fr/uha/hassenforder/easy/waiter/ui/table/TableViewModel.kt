package fr.uha.hassenforder.easy.waiter.ui.table

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import fr.uha.hassenforder.easy.android.database.model.ManagementState
import fr.uha.hassenforder.easy.android.flow.Result
import fr.uha.hassenforder.easy.android.navigation.Navigator
import fr.uha.hassenforder.easy.android.ui.app.UITitle
import fr.uha.hassenforder.easy.android.ui.app.UITitleBuilder
import fr.uha.hassenforder.easy.waiter.database.dao.TableDao.TableUpdate
import fr.uha.hassenforder.easy.waiter.model.Table
import fr.uha.hassenforder.easy.waiter.repository.TableRepository
import fr.uha.hassenforder.easy.waiter.validation.TableValidationErrors
import fr.uha.hassenforder.easy.waiter.validation.TableValidator
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import androidx.compose.runtime.Immutable
import javax.inject.Inject

@HiltViewModel
class TableViewModel @Inject constructor (
    private val repository: TableRepository,
    private val navigator: Navigator
): ViewModel() {

    val uiTitleBuilder = UITitleBuilder()

    private val _uiTitle : StateFlow<UITitle> = uiTitleBuilder.uiTitle.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = UITitle()
    )

    private val _id: MutableStateFlow<Long> = MutableStateFlow(0)

    @OptIn(ExperimentalCoroutinesApi::class)
    private val _table: StateFlow<Result<Table>> = _id
        .flatMapLatest { id -> repository.getById(id) }
        .map { table ->
            if (table != null) {
                uiTitleBuilder.setDocumentName(table.tableName)
                Result.Success(content = table)
            } else {
                Result.Error()
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), Result.Loading())


    @Immutable
    data class UIState(
        val uiTitle : UITitle,
        val table : Table,
        val validation : TableValidationErrors,
    ) {
        companion object {
            fun create (title : UITitle, table : Table) : UIState {
                val validation = TableValidator(table).validateAll()
                return UIState(title, table, validation)
            }
        }
    }

    val uiState : StateFlow<Result<UIState>> = combine (_uiTitle, _table)
        { title, table ->
            when (table) {
                is Result.Success -> Result.Success(content = UIState.create(title, table.content))
                is Result.Error -> Result.Error(title)
                is Result.Loading -> Result.Loading(title)
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), Result.Loading())

    sealed class UIEvent {
        data object OnBack: UIEvent()
        data class NameChanged(val newValue: String): UIEvent()
        data class SeatCountChanged(val newValue: Int): UIEvent()
    }

    private fun validate (oldTable : Table, uiEvent : UIEvent) : Boolean {
        val newTable : Table = when (uiEvent) {
            is UIEvent.NameChanged -> oldTable.copy(tableName = uiEvent.newValue)
            is UIEvent.SeatCountChanged -> oldTable.copy(seatCount = uiEvent.newValue)
            else -> return false
        }
        val validation = TableValidator(newTable).validateAll()
        val isValid = ! validation.hasError()
        return isValid
    }

    private suspend fun update (table : Table, uiEvent : UIEvent) {
        when (uiEvent) {
            is UIEvent.NameChanged -> repository.update(TableUpdate.Tablename(table.tid, uiEvent.newValue))
            is UIEvent.SeatCountChanged -> repository.update(TableUpdate.SeatCount(table.tid, uiEvent.newValue))
            else -> return
        }
    }

    fun send (uiEvent : UIEvent) = viewModelScope.launch {
        if (uiState.value !is Result.Success) return@launch
        val table : Table = (uiState.value as Result.Success<UIState>).content.table
        when (uiEvent) {
            UIEvent.OnBack -> navigator.navigateUp()
            else -> {
                update(table, uiEvent)
                val isValid = validate(table, uiEvent)
                repository.update(TableUpdate.ManagementState(table.tid, if (isValid) ManagementState.VALID else ManagementState.INVALID))
            }
        }
    }

    fun edit (tid : Long) = viewModelScope.launch {
        _id.value = tid
    }

    fun create(table: Table) = viewModelScope.launch {
        val vid : Long = repository.create(table)
        _id.value = vid
    }

}
