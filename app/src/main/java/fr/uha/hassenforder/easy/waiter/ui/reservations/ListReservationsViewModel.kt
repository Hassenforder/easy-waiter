package fr.uha.hassenforder.easy.waiter.ui.reservations

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import fr.uha.hassenforder.easy.android.flow.Result
import fr.uha.hassenforder.easy.android.navigation.Navigator
import fr.uha.hassenforder.easy.android.ui.app.UITitle
import fr.uha.hassenforder.easy.android.ui.app.UITitleBuilder
import fr.uha.hassenforder.easy.waiter.model.Reservation
import fr.uha.hassenforder.easy.waiter.dto.TableWithReservation
import fr.uha.hassenforder.easy.waiter.navigation.ReservationsDestination
import fr.uha.hassenforder.easy.waiter.repository.ReservationRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.temporal.ChronoUnit
import androidx.compose.runtime.Immutable
import javax.inject.Inject

@HiltViewModel
class ListReservationsViewModel @Inject constructor (
    private val repository: ReservationRepository,
    private val navigator: Navigator
): ViewModel() {

    enum class Kind {
        ALL,
        ONLY_RESERVED,
        NOT_RESERVED,
        ;
    }

    val titleBuilder = UITitleBuilder()

    private val _uiTitle : StateFlow<UITitle> = titleBuilder.uiTitle.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = UITitle()
    )

    private val _nowDay = MutableStateFlow(Instant.now().truncatedTo(ChronoUnit.DAYS))

    private val _kind = MutableStateFlow(Kind.ALL)

    @OptIn(ExperimentalCoroutinesApi::class)
    private val _reservations: Flow<Result<List<TableWithReservation>>> = combine(_nowDay, _kind)
        { n, k -> n to k }
        .flatMapLatest {
            when (it.second) {
                Kind.ALL -> repository.getAllReservedTablesAt(it.first)
                Kind.ONLY_RESERVED -> repository.getOnlyReservedTablesAt(it.first)
                Kind.NOT_RESERVED -> repository.getNotReservedTablesAt(it.first)
            }
        }
        .map { list -> Result.Success(content = list) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), Result.Loading())

    @Immutable
    data class UIState (
        val uiTitle: UITitle,
        val kind : Kind,
        val nowDay : Instant,
        val reservations : List<TableWithReservation>
    )

    val uiState : StateFlow<Result<UIState>> = combine(_uiTitle, _kind, _nowDay, _reservations)
        { t, k, a, r ->
            when (r) {
                is Result.Success -> Result.Success(content = UIState(t, k, a, r.content))
                is Result.Error -> Result.Error(t)
                is Result.Loading -> Result.Loading(t)
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = Result.Loading()
        )

    sealed class UIEvent {
        data object OnBack: UIEvent()
        data class OnKindChanged(val newValue: Kind) : UIEvent()
        data class OnNowDayChanged(val newValue: Instant) : UIEvent()
        data class OnCreate(val tableId : Long, val day : Instant): UIEvent()
        data class OnEdit(val newValue: Long): UIEvent()
        data class OnDelete(val newValue: Reservation): UIEvent()
    }

    fun send (uiEvent : UIEvent) = viewModelScope.launch {
        when (uiEvent) {
            is UIEvent.OnBack -> navigator.navigateUp()
            is UIEvent.OnKindChanged -> _kind.value = uiEvent.newValue
            is UIEvent.OnNowDayChanged -> _nowDay.value = uiEvent.newValue.truncatedTo(ChronoUnit.DAYS)
            is UIEvent.OnCreate -> navigator.navigate(
                destination = ReservationsDestination.CreateReservationScreen(uiEvent.tableId, uiEvent.day.toEpochMilli()),
            )
            is UIEvent.OnEdit -> navigator.navigate(
                destination = ReservationsDestination.EditReservationScreen(uiEvent.newValue),
            )
            is UIEvent.OnDelete -> repository.delete(uiEvent.newValue)
        }
    }

}