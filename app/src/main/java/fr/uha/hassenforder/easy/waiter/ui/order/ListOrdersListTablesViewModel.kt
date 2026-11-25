package fr.uha.hassenforder.easy.waiter.ui.order

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import fr.uha.hassenforder.easy.android.flow.Result
import fr.uha.hassenforder.easy.android.navigation.Navigator
import fr.uha.hassenforder.easy.android.ui.app.UITitle
import fr.uha.hassenforder.easy.android.ui.app.UITitleBuilder
import fr.uha.hassenforder.easy.waiter.dto.TableWithReservation
import fr.uha.hassenforder.easy.waiter.navigation.OrdersDestination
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
class ListOrdersListTablesViewModel @Inject constructor (
    private val repository: ReservationRepository,
    private val navigator: Navigator
): ViewModel() {

    enum class Kind {
        ALL,
        ONLY_RESERVED,
        ;
    }

    val titleBuilder = UITitleBuilder()

    private val _uiTitle : StateFlow<UITitle> = titleBuilder.uiTitle.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = UITitle()
    )

    private val _nowDay = MutableStateFlow(Instant.now())

    private val _kind = MutableStateFlow(Kind.ONLY_RESERVED)

    @OptIn(ExperimentalCoroutinesApi::class)
    private val _tables: Flow<Result<List<TableWithReservation>>> = combine(_nowDay, _kind)
        { n, k -> n to k }
        .flatMapLatest {
            when (it.second) {
                Kind.ALL -> repository.getAllReservedTablesAt(it.first)
                Kind.ONLY_RESERVED -> repository.getOnlyReservedTablesAt(it.first)
            }
        }
        .map { list -> Result.Success(content = list) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), Result.Loading())

    @Immutable
    data class UIState (
        val uiTitle: UITitle,
        val kind : Kind,
        val nowDay : Instant,
        val tables : List<TableWithReservation>
    )

    val uiState : StateFlow<Result<UIState>> = combine(_uiTitle, _kind, _nowDay, _tables)
        { t, k, a, r ->
            when (r) {
                is Result.Success -> Result.Success(content = UIState(t, k, a, r.content))
                is Result.Error -> Result.Error(t)
                is Result.Loading -> Result.Loading(t)
            }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = Result.Loading()
        )

    sealed class UIEvent {
        data object OnBack: UIEvent()
        data class OnKindChanged(val newValue: Kind) : UIEvent()
        data class OnNowDayChanged(val newValue: Instant) : UIEvent()
        data class OnTakeOrder(val tableId : Long, val nowDay: Instant) : UIEvent()
    }

    fun send (uiEvent : UIEvent) = viewModelScope.launch {
        when (uiEvent) {
            is UIEvent.OnBack -> navigator.navigateUp()
            is UIEvent.OnKindChanged -> _kind.value = uiEvent.newValue
            is UIEvent.OnNowDayChanged -> _nowDay.value = uiEvent.newValue.truncatedTo(ChronoUnit.DAYS)
            is UIEvent.OnTakeOrder -> navigator.navigate(
                OrdersDestination.TakeOrderScreen (uiEvent.tableId, uiEvent.nowDay.toEpochMilli())
            )
        }
    }

}