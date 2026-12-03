package fr.uha.hassenforder.easy.waiter.ui.order

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import fr.uha.hassenforder.easy.android.flow.Result
import fr.uha.hassenforder.easy.android.navigation.Navigator
import fr.uha.hassenforder.easy.android.ui.app.UITitle
import fr.uha.hassenforder.easy.android.ui.app.UITitleBuilder
import fr.uha.hassenforder.easy.waiter.R
import fr.uha.hassenforder.easy.waiter.database.dao.LineDao.LineUpdate
import fr.uha.hassenforder.easy.waiter.database.dao.OrderDao.OrderUpdate
import fr.uha.hassenforder.easy.waiter.dto.AssociatedCategory
import fr.uha.hassenforder.easy.waiter.dto.CategoryWithRelated
import fr.uha.hassenforder.easy.waiter.dto.IFullLine
import fr.uha.hassenforder.easy.waiter.model.CCAType
import fr.uha.hassenforder.easy.waiter.model.CategoryCategoryAssociation
import fr.uha.hassenforder.easy.waiter.model.LineState
import fr.uha.hassenforder.easy.waiter.model.Order
import fr.uha.hassenforder.easy.waiter.model.OrderState
import fr.uha.hassenforder.easy.waiter.repository.OrderRepository
import fr.uha.hassenforder.easy.waiter.ui.CategoryTree
import fr.uha.hassenforder.easy.waiter.ui.FetchState
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.Instant
import javax.inject.Inject

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class TakeOrderViewModel @Inject constructor (
    private val repository: OrderRepository,
    private val navigator: Navigator,
): ViewModel() {

    val titleBuilder = UITitleBuilder()

    private val _uiTitle : StateFlow<UITitle> = titleBuilder.uiTitle.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = UITitle()
    )

    private val _categories: MutableStateFlow<CategoryTree?> = MutableStateFlow(null)
    private val _fetchCategories: MutableSharedFlow<List<Long>> = MutableSharedFlow()
    private val _count: MutableStateFlow<Int> = MutableStateFlow(0)

    private val _orderId = MutableStateFlow(0L)
/*
        private val _tableAndDay = MutableStateFlow(0L to Instant.now())

        private val _orderId = _tableAndDay.flatMapLatest {
            repository.getOrdersForTableAt(it.first, it.second).map { orders ->
                if (orders.isEmpty()) {
                    repository.create(Order(oid=0, tid=it.first, day= it.second, orderState = OrderState.TAKEN, orderAmount =  0))
                } else {
                    orders[0].oid
                }
            }
        }
    */
    init {
        repository.getRootCategory(R.string.category_order)
            .map {
                if (it != null) {
                    _categories.value = CategoryTree(
                        AssociatedCategory(CategoryCategoryAssociation(0, it.cid, CCAType.ROOT), it),
                        0, FetchState.NOT_FETCHED)
                    _count.emit(_count.value+1)
                    _fetchCategories.emit(listOf(it.cid))
                }
            }.launchIn(viewModelScope)
        _fetchCategories
            .flatMapLatest { cids -> repository.getChildrenCategories(cids) }
            .map { all : List<CategoryWithRelated> ->
                all.forEach {
                    val parent = _categories.value!!.locate(it.category.cid) ?: return@forEach
                    parent.fetched = FetchState.FETCHED
                    parent.children.addAll (it.related.map { CategoryTree(it, parent.level+1) })
                }
                val copy = _categories.value!!.deepCopy()
                _categories.value = copy
                val children = all.flatMap { it.related }.map { it.category.cid }
                if (children.isNotEmpty()) _fetchCategories.emit(children)
                _count.emit(if (children.isNotEmpty()) _count.value+1 else -1)
            }.launchIn(viewModelScope)
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    private val _lines: StateFlow<Result<List<IFullLine>>> = _orderId
        .flatMapLatest { id -> repository.getFullLinesWithOptionsForOrder(id) }
        .map { lines ->
            Result.Success(content = lines)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), Result.Loading())

    @Immutable
    data class UIState (
        val uiTitle: UITitle,
        val categories: CategoryTree?,
        val orderId : Long,
        val lines : List<IFullLine>
    )

    private fun isFullyDelivered (lines : List<IFullLine>) : Boolean {
        if (lines.isEmpty()) return false
        val remaining = lines.count { it.getState() != LineState.DELIVERED && it.getState() != LineState.CANCELED}
        return remaining == 0
    }

    val uiState : StateFlow<Result<UIState>> = combine(_uiTitle, _categories, _orderId, _lines, _count)
        { t, c, o, l, x ->
            if (x != -1) Result.Loading(t)
            else if (l !is Result.Success) Result.Loading(t)
            else {
                if (isFullyDelivered(l.content)) {
                    // now all meal are DELIVERED so the order can move to DELIVERED
                    repository.update(OrderUpdate.State(o, OrderState.DELIVERED))
                }
                Result.Success(UIState(t, c, o, l.content))
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = Result.Loading()
        )

    sealed class UIEvent {
        data object OnBack : UIEvent()
        data class OnCancelOrder(val newValue: Order): UIEvent()
        data class OnCancelMealLine(val newValue: IFullLine) : UIEvent()
        data class OnAddMealLine(val orderId: Long, val mealId: Long, val options: List<Long>) : UIEvent()
        data class OnValidateOrder(val newValue: Long): UIEvent()
    }

    fun takeOrder (tid : Long, now : Instant) = viewModelScope.launch {
        repository.getOrderIdForTableAt(tid, now).collect {
            _orderId.value = it
        }
    }

    private fun price (cid: Long) : Int{
        val category = _categories.value!!.locate(cid)
        if (category == null) return 0
        // first try the price from a child
        val priceCategory = category.children.filter { it.element.association.type == CCAType.PRICE }
        if (priceCategory.isNotEmpty()) {
            return priceCategory.first().element.category.price
        }
        val parentCategory = _categories.value!!.locate(category.element.association.cid)
        if (parentCategory == null) return 0
        // second try the price from a sibling
        val parentPriceCategory = parentCategory.children.filter { it.element.association.type == CCAType.PRICE }
        if (parentPriceCategory.isNotEmpty()) {
            return parentPriceCategory.first().element.category.price
        }
        // may be no price
        return 0
    }

    private fun addMealLine(orderId: Long, mealId: Long, optionIds: List<Long>) = viewModelScope.launch {
        val mealPrice = price(mealId)
        val fullPrice = optionIds.map { price(it) }.fold (mealPrice) { v, p -> v + p}
        repository.createLineWithOptions(orderId, mealId, optionIds, fullPrice)
    }

    private fun cancelOrder(order : Order) = viewModelScope.launch {
        repository.update(OrderUpdate.State(order.oid, OrderState.CANCELED))
    }

    private fun cancelMealLine(iLine : IFullLine) = viewModelScope.launch {
        repository.update(LineUpdate.Cancel(iLine.getLid()))
    }

    private fun validateOrder(orderId : Long) = viewModelScope.launch {
        repository.validateOrder(orderId)
    }

    fun send (uiEvent : UIEvent) = viewModelScope.launch {
        when (uiEvent) {
            is UIEvent.OnBack -> navigator.navigateUp()
            is UIEvent.OnCancelOrder -> cancelOrder(uiEvent.newValue)
            is UIEvent.OnCancelMealLine -> cancelMealLine(uiEvent.newValue)
            is UIEvent.OnAddMealLine -> addMealLine(uiEvent.orderId, uiEvent.mealId, uiEvent.options)
            is UIEvent.OnValidateOrder -> validateOrder(uiEvent.newValue)
        }
    }

}