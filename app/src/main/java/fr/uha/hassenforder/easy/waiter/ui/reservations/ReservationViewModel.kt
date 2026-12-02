package fr.uha.hassenforder.easy.waiter.ui.reservations

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import fr.uha.hassenforder.easy.android.flow.Result
import fr.uha.hassenforder.easy.android.navigation.Navigator
import fr.uha.hassenforder.easy.android.ui.app.UITitle
import fr.uha.hassenforder.easy.android.ui.app.UITitleBuilder
import fr.uha.hassenforder.easy.waiter.database.dao.ReservationDao.ReservationUpdate
import fr.uha.hassenforder.easy.waiter.model.Reservation
import fr.uha.hassenforder.easy.waiter.dto.TableWithReservation
import fr.uha.hassenforder.easy.waiter.repository.ReservationRepository
import fr.uha.hassenforder.easy.waiter.validation.ReservationValidationError
import fr.uha.hassenforder.easy.waiter.validation.ReservationValidator
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import androidx.compose.runtime.Immutable
import fr.uha.hassenforder.easy.waiter.model.ReservationMode
import javax.inject.Inject

@HiltViewModel
class ReservationViewModel @Inject constructor (
    private val repository: ReservationRepository,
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
    private val _table: StateFlow<Result<TableWithReservation>> = _id
        .flatMapLatest { id -> repository.getReservationById(id) }
        .map {
            reservation -> if (reservation?.reservation != null) {
                Result.Success(content = reservation)
            } else {
                Result.Error()
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), Result.Loading())

    @Immutable
    data class UIState(
        val uiTitle : UITitle,
        val table: TableWithReservation,
        val validation: ReservationValidationError
    ) {
        companion object {
            fun create(title: UITitle, table: TableWithReservation): UIState {
                val validation = ReservationValidator(table).validateAll()
                return UIState(title, table, validation)
            }
        }
    }

    val uiState : StateFlow<Result<UIState>> = combine (_uiTitle, _table)
        { title, table ->
            when (table) {
                is Result.Success ->
                    if (table.content.reservation != null)
                        Result.Success(content = UIState.create(title, table.content))
                    else Result.Error(title)
                is Result.Error -> Result.Error(title)
                is Result.Loading -> Result.Loading(title)
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), Result.Loading())

    sealed class UIEvent {
        data object OnBack : UIEvent()
        data class ModeChanged(val newValue: ReservationMode): UIEvent()
        data class CustomerNameChanged(val newValue: String): UIEvent()
        data class ReservationSeatCountChanged(val newValue: Int): UIEvent()
    }

    private fun validate (oldTable: TableWithReservation, uiEvent : UIEvent) : Boolean {
        if (oldTable.reservation == null) return false
        val newTable: TableWithReservation = when (uiEvent) {
            is UIEvent.ModeChanged -> oldTable.copy(reservation = oldTable.reservation.copy(mode = uiEvent.newValue))
            is UIEvent.CustomerNameChanged -> oldTable.copy(reservation = oldTable.reservation.copy(customerName = uiEvent.newValue))
            is UIEvent.ReservationSeatCountChanged -> oldTable.copy(reservation = oldTable.reservation.copy(seats = uiEvent.newValue))
            else -> return false
        }
        val validation = ReservationValidator(oldTable).validateAll()
        val isValid = ! validation.hasError()
        return isValid
    }

    private suspend fun update (reservation : Reservation, uiEvent : UIEvent) {
        when (uiEvent) {
            is UIEvent.ModeChanged -> repository.update(ReservationUpdate.Mode(reservation.rid, uiEvent.newValue))
            is UIEvent.CustomerNameChanged -> repository.update(ReservationUpdate.CustomerName(reservation.rid, uiEvent.newValue))
            is UIEvent.ReservationSeatCountChanged -> repository.update(ReservationUpdate.Seats(reservation.rid, uiEvent.newValue))
            else -> return
        }
    }

    fun send (uiEvent : UIEvent) = viewModelScope.launch {
        if (uiState.value !is Result.Success) return@launch
        val table: TableWithReservation = (uiState.value as Result.Success<UIState>).content.table
        when (uiEvent) {
            UIEvent.OnBack -> navigator.navigateUp()
            else -> {
                if (table.reservation != null) {
                    update(table.reservation, uiEvent)
                    val isValid = validate(table, uiEvent)
                }
            }
        }
    }

    fun edit (rid : Long) = viewModelScope.launch {
        _id.value = rid
    }

    fun create(reservation: Reservation) = viewModelScope.launch {
        val rid : Long = repository.create(reservation)
        _id.value = rid
    }

}
