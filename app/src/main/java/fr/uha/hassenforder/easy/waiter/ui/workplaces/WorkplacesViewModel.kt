package fr.uha.hassenforder.easy.waiter.ui.workplaces

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.work.WorkManager
import dagger.hilt.android.lifecycle.HiltViewModel
import fr.uha.hassenforder.easy.android.flow.Quad
import fr.uha.hassenforder.easy.android.flow.Result
import fr.uha.hassenforder.easy.android.flow.combine
import fr.uha.hassenforder.easy.android.navigation.Navigator
import fr.uha.hassenforder.easy.android.ui.app.UITitle
import fr.uha.hassenforder.easy.android.ui.app.UITitleBuilder
import fr.uha.hassenforder.easy.waiter.database.dao.LineDao.LineUpdate
import fr.uha.hassenforder.easy.waiter.model.Category
import fr.uha.hassenforder.easy.waiter.dto.IFullLine
import fr.uha.hassenforder.easy.waiter.model.Line
import fr.uha.hassenforder.easy.waiter.repository.WorkplaceRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.Instant
import java.util.TreeMap
import androidx.compose.runtime.Immutable
import fr.uha.hassenforder.easy.waiter.model.LineState
import javax.inject.Inject

@HiltViewModel
class WorkplacesViewModel @Inject constructor (
    private val repository: WorkplaceRepository,
    private val navigator: Navigator,
): ViewModel() {

    enum class Kind {
        ALL,
        ONLY_READY,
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

    private val _kind = MutableStateFlow(Kind.ONLY_READY)

    private val _daySelector = MutableStateFlow(DaySelector.TODAY_ONLY)

    private val _nowDay = MutableStateFlow(Instant.now())

    private val _workplaces: StateFlow<Result<List<Category>>> =
        repository.getWorkplaces()
        .map { list -> Result.Success(content = list.map { it.category }) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), Result.Loading())

    private val _fetchLinesFor = MutableStateFlow(0L)

    @OptIn(ExperimentalCoroutinesApi::class)
    private val _lines: StateFlow<Result<List<IFullLine>>> = combine (_daySelector, _nowDay, _kind, _fetchLinesFor)
        { s, n, k, w -> Quad(s, n, k, w) }
        .flatMapLatest {
            if (it.first == DaySelector.ALL) {
                if (it.forth == 0L) repository.getAllFullLinesWithout()
                else repository.getFullLinesWithoutForWorkplace(it.forth)
            } else {
                if (it.forth == 0L) {
                    when(it.third) {
                        Kind.ALL -> repository.getAllFullLinesWithoutAt(it.second)
                        Kind.ONLY_READY -> repository.getAllFullLinesWithoutAtInLineState(it.second, LineState.READY)
                    }
                } else {
                    when(it.third) {
                        Kind.ALL -> repository.getFullLinesWithoutForWorkplaceAt(it.forth, it.second)
                        Kind.ONLY_READY -> repository.getFullLinesWithoutForWorkplaceAtInLineState(it.forth, it.second, LineState.READY)
                    }
                }
            }
        }.map { list -> Result.Success(content = list ) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), Result.Loading())

    private val _mapLines = MutableStateFlow (TreeMap<Long, Result<List<IFullLine>>>())

    init {
        combine(_fetchLinesFor, _lines)
            { id, ls ->
                val copy = TreeMap(_mapLines.value)
                copy[id] = ls
                _mapLines.value = copy
            }
            .launchIn(viewModelScope)
    }

    @Immutable
    data class UIState (
        val uiTitle: UITitle,
        val workplaces: List<Category>,
        val kind : Kind,
        val daySelector : DaySelector,
        val nowDay : Instant,
        val mapLines : Map<Long, Result<List<IFullLine>>>,
    )

    val uiState : StateFlow<Result<UIState>> = combine(_uiTitle, _workplaces, _kind, _daySelector, _nowDay, _mapLines)
        { t, w, k, d, n, m ->
            when (w) {
                is Result.Success -> Result.Success(content = UIState(t, w.content, k, d, n, m))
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
        data object OnBack : UIEvent()
        data class OnKindChanged(val newValue: Kind): UIEvent()
        data class OnDayChanged(val newValue: DaySelector): UIEvent()
        data class OnNowChanged(val newValue: Instant): UIEvent()
        data object OnSelectAll : UIEvent()
        data class OnSelectWorkplace(val newValue: Long) : UIEvent()
        data class OnCancelLine(val newValue: IFullLine) : UIEvent()
        //In a dedicated workplace or in all workplace : only pickup meal to deliver
        // no way to get the bill or pay
        data class OnDeliverLines(val newValue: List<IFullLine>) : UIEvent()
    }

    private fun cancel(iLine : IFullLine) = viewModelScope.launch {
        repository.update(LineUpdate.Cancel(iLine.getLid()))
    }

    private fun deliver(lines : List<IFullLine>) = viewModelScope.launch {
        repository.update(lines.filter { it.getState() == LineState.READY }.map { LineUpdate.State(it.getLid(), LineState.DELIVERED) })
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
            is UIEvent.OnSelectAll -> _fetchLinesFor.value = 0L
            is UIEvent.OnSelectWorkplace -> _fetchLinesFor.value = uiEvent.newValue
            is UIEvent.OnCancelLine -> cancel(uiEvent.newValue)
            is UIEvent.OnDeliverLines -> deliver(uiEvent.newValue)
        }
    }


}