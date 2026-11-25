package fr.uha.hassenforder.easy.waiter.ui.cashier

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.work.WorkManager
import dagger.hilt.android.lifecycle.HiltViewModel
import fr.uha.hassenforder.easy.android.flow.Result
import fr.uha.hassenforder.easy.android.navigation.Navigator
import fr.uha.hassenforder.easy.android.ui.app.UITitle
import fr.uha.hassenforder.easy.android.ui.app.UITitleBuilder
import fr.uha.hassenforder.easy.waiter.dto.IFullLine
import fr.uha.hassenforder.easy.waiter.model.Order
import fr.uha.hassenforder.easy.waiter.repository.WorkplaceRepository
import fr.uha.hassenforder.easy.waiter.worker.DispatcherWorker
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
import androidx.compose.runtime.Immutable
import javax.inject.Inject

@HiltViewModel
class ListBillsViewModel @Inject constructor (
    private val repository: WorkplaceRepository,
    private val workManager: WorkManager,
    private val navigator: Navigator,
): ViewModel() {

    enum class Kind {
        ALL,
        ONLY_PROCESSING,
        ONLY_BILLING,
        ONLY_PAYED,
        ;
    }

    enum class DaySelector {
        ALL,
        TODAY_ONLY,
        SELECTOR,
        ;
    }

    val titleBuilder = UITitleBuilder()

    private val _uiTitle : StateFlow<UITitle> = titleBuilder.uiTitle.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = UITitle()
    )

    private val _kind = MutableStateFlow(Kind.ALL)

    private val _daySelector = MutableStateFlow(DaySelector.TODAY_ONLY)

    private val _nowDay = MutableStateFlow(Instant.now())

    @OptIn(ExperimentalCoroutinesApi::class)
    private val _bills: Flow<Result<List<IFullLine>>> = combine(_daySelector, _nowDay, _kind)
        { s, n, k -> Triple(s, n, k) }
        .flatMapLatest {
            if (it.first == DaySelector.ALL) {
                repository.getAllFullLinesWithout()
            } else {
                when (it.third) {
                    Kind.ALL -> repository.getAllFullLinesWithoutAt(it.second)
                    Kind.ONLY_PROCESSING -> repository.getAllFullLinesWithoutAtInOrderState(it.second, Order.OrderState.PROCESSING)
                    Kind.ONLY_BILLING -> repository.getAllFullLinesWithoutAtInOrderState(it.second, Order.OrderState.BILLING)
                    Kind.ONLY_PAYED -> repository.getAllFullLinesWithoutAtInOrderState(it.second, Order.OrderState.PAYED)
                }
            }
        }
        .map { list -> Result.Success(content = list) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), Result.Loading())

    @Immutable
    data class UIState (
        val uiTitle: UITitle,
        val kind : Kind,
        val daySelector : DaySelector,
        val nowDay : Instant,
        val bills : List<IFullLine>,
    )

    val uiState : StateFlow<Result<UIState>> = combine(_uiTitle, _kind, _daySelector, _nowDay, _bills)
        { t, k, d, n, b ->
            when (b) {
                is Result.Success -> Result.Success(content = UIState(t, k, d, n, b.content))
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
        data class OnDayChanged(val newValue: DaySelector) : UIEvent()
        data class OnNowChanged(val newValue: Instant) : UIEvent()
        // copy of the Event in TakeOrder
        data class OnValidateOrder(val newValue: Long): UIEvent()
    }

    fun send (uiEvent : UIEvent) = viewModelScope.launch {
        when (uiEvent) {
            UIEvent.OnBack -> navigator.navigateUp()
            is UIEvent.OnKindChanged -> _kind.value = uiEvent.newValue
            is UIEvent.OnDayChanged -> {
                _daySelector.value = uiEvent.newValue
                if (_daySelector.value == DaySelector.TODAY_ONLY)
                    _nowDay.value = Instant.now()
            }
            is UIEvent.OnNowChanged -> _nowDay.value = uiEvent.newValue
            is UIEvent.OnValidateOrder -> DispatcherWorker.enqueue(workManager, uiEvent.newValue)
        }
    }

}