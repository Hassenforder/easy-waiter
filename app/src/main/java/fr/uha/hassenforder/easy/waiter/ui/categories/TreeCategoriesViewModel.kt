package fr.uha.hassenforder.easy.waiter.ui.categories

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import fr.uha.hassenforder.easy.android.flow.Result
import fr.uha.hassenforder.easy.android.navigation.Navigator
import fr.uha.hassenforder.easy.android.ui.app.UITitle
import fr.uha.hassenforder.easy.android.ui.app.UITitleBuilder
import fr.uha.hassenforder.easy.waiter.dto.AssociatedCategory
import fr.uha.hassenforder.easy.waiter.model.CCAType
import fr.uha.hassenforder.easy.waiter.model.CategoryCategoryAssociation
import fr.uha.hassenforder.easy.waiter.dto.CategoryWithRelated
import fr.uha.hassenforder.easy.waiter.navigation.CategoriesDestination
import fr.uha.hassenforder.easy.waiter.repository.CategoryRepository
import fr.uha.hassenforder.easy.waiter.ui.CategoryTree
import fr.uha.hassenforder.easy.waiter.ui.FetchState
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import androidx.compose.runtime.Immutable
import javax.inject.Inject

enum class NodeState {
    EXPANDED,
    COLLAPSED,
    LEAF,
    EXPANDING,
}

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class TreeCategoriesViewModel @Inject constructor (
    private val repository: CategoryRepository,
    private val navigator: Navigator
): ViewModel() {

    val uiTitleBuilder = UITitleBuilder()

    private val _uiTitle : StateFlow<UITitle> = uiTitleBuilder.uiTitle.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = UITitle()
    )

    private val _categories: MutableStateFlow<CategoryTree?> = MutableStateFlow(null)

    private val _rootCategory: MutableSharedFlow<Int> = MutableSharedFlow()

    private val _fetchCategories: MutableSharedFlow<List<Long>> = MutableSharedFlow()

    private val _nodeStates : MutableStateFlow<Map<Long, NodeState>> = MutableStateFlow(mapOf())

    private val _count: MutableStateFlow<Long> = MutableStateFlow(0)

    init {
        _rootCategory
            .flatMapLatest { rid -> repository.getRootCategory(rid) }
            .map {
                if (it != null) {
                    _categories.value = CategoryTree(
                        AssociatedCategory(CategoryCategoryAssociation(0, it.cid, CCAType.ROOT), it),
                        0, FetchState.NOT_FETCHED)
                    _count.emit(_count.value+1)
                }
            }.launchIn(viewModelScope)
        _fetchCategories
            .flatMapLatest { cids -> repository.getChildrenCategories(cids) }
            .map { all : List<CategoryWithRelated> ->
                val toUpdate : MutableMap<Long, NodeState> = mutableMapOf()
                all.forEach {
                    val parent = _categories.value!!.locate(it.category.cid) ?: return@forEach
                    parent.fetched = FetchState.FETCHED
                    if (it.related.isEmpty()) {
                        toUpdate[it.category.cid] = NodeState.LEAF
                    } else {
                        parent.children.addAll(it.related.map { CategoryTree(it, parent.level + 1) })
                        toUpdate[it.category.cid] = NodeState.EXPANDED
                    }
                }
                updateNodeStates (toUpdate)
                val copy = _categories.value!!.deepCopy()
                _categories.value = copy
                _count.emit(_count.value+1)
            }.launchIn(viewModelScope)
    }

    private fun updateNodeStates (toUpdate : Map<Long, NodeState?>) {
        val newMap : MutableMap<Long, NodeState> = mutableMapOf()
        _nodeStates.value.entries.forEach { newMap[it.key] = it.value }
        toUpdate.entries.forEach { if (it.value != null) newMap[it.key] = it.value!! else newMap.remove(it.key) }
        _nodeStates.value = newMap
    }

    private fun buildMissingExpanded(
        categories: CategoryTree,
        nodeStates: Map<Long, NodeState>
    ): List<Long> {
        return nodeStates
            .filter { it.value == NodeState.EXPANDED }
            .filter { val c = categories.locate(it.key); if (c == null) false else c.fetched == FetchState.NOT_FETCHED }
            .map { it.key }
    }

    private fun buildMissingExpandable(
        categories: CategoryTree,
        nodeStates: Map<Long, NodeState>
    ): List<Long> {
        val result = mutableListOf<Long>()
        if (categories.fetched == FetchState.FETCHED && nodeStates[categories.element.category.cid] == null) {
            result.add(categories.element.category.cid)
        }
        result.addAll(categories.children.flatMap { buildMissingExpandable(it, nodeStates) })
        return result
    }

    @Immutable
    data class UIState(
        val uiTitle: UITitle,
        val categories : CategoryTree,
        val nodeStates : Map<Long, NodeState>,
        val count : Long,
    )

    val uiState : StateFlow<Result<UIState>> = combine(_uiTitle, _categories, _nodeStates, _count) {
        t, cs, ns, cc ->
            if (cs != null) {
                val expandedMissing = buildMissingExpanded (cs, ns)
                val expandableMissing =  buildMissingExpandable(cs, ns)
                val allMissing = expandedMissing union expandableMissing
                if (allMissing.isNotEmpty()) {
                    doFetch(allMissing.toList())
                    Result.Loading()
                } else {
                    Result.Success(UIState(t, cs, ns, cc))
                }
            } else Result.Error()
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = Result.Loading()
        )

    sealed class UIEvent {
        data object OnBack : UIEvent()
        data class OnExpand(val categoryTree: CategoryTree) : UIEvent()
        data class OnCollapse(val categoryTree: CategoryTree) : UIEvent()
        data class OnDelete(val categoryTree: CategoryTree) : UIEvent()
        data class OnClone(val categoryTree: CategoryTree) : UIEvent()
        data class OnEdit (val categoryTree: CategoryTree) : UIEvent()
        data class OnInsert (val categoryTree: CategoryTree) : UIEvent()
    }

    private suspend fun doDelete (categoryTree : CategoryTree) {
        if (categoryTree.children.isEmpty()) {
            updateNodeStates (mutableMapOf(categoryTree.element.category.cid to null))
            repository.delete(categoryTree.element.category)
        } else {
            repository.deleteAssociations(categoryTree.children.map { it.element.association })
        }
    }

    private suspend fun doClone (categoryTree : CategoryTree) {
        val newId = repository.create(categoryTree.element.category.copy(cid=0))
        repository.createAssociation(CategoryCategoryAssociation(categoryTree.element.association.cid, newId, categoryTree.element.association.type))
        repository.createAssociations(categoryTree.children.map { CategoryCategoryAssociation(newId, it.element.association.rid, it.element.association.type) } )
    }

    private suspend fun doExpand (categoryTree : CategoryTree) {
        when (categoryTree.fetched) {
        FetchState.NOT_FETCHED -> {
            categoryTree.fetched = FetchState.FETCHING
            updateNodeStates (mutableMapOf(categoryTree.element.category.cid to  NodeState.EXPANDING))
            _fetchCategories.emit (listOf(categoryTree.element.category.cid))
        }
        FetchState.FETCHED ->
            updateNodeStates (mutableMapOf(categoryTree.element.category.cid to  NodeState.EXPANDED))
        FetchState.FETCHING -> {}
        }
    }

    private suspend fun doCollapse (categoryTree : CategoryTree) {
        updateNodeStates (mutableMapOf(categoryTree.element.category.cid to  NodeState.COLLAPSED))
    }

    private suspend fun doFetch (items : List<Long>) {
        items.forEach {
            val tree = _categories.value!!.locate(it) ?: return@forEach
            tree.fetched = FetchState.FETCHING
        }
        _fetchCategories.emit (items)
    }

    fun send (uiEvent : UIEvent) = viewModelScope.launch {
        when (uiEvent) {
            UIEvent.OnBack -> navigator.navigateUp()
            is UIEvent.OnExpand -> doExpand(uiEvent.categoryTree)
            is UIEvent.OnCollapse -> doCollapse(uiEvent.categoryTree)
            is UIEvent.OnDelete -> doDelete (uiEvent.categoryTree)
            is UIEvent.OnClone -> doClone (uiEvent.categoryTree)
            is UIEvent.OnInsert -> navigator.navigate(CategoriesDestination.CreateCategoryScreen(uiEvent.categoryTree.element.association.rid))
            is UIEvent.OnEdit -> navigator.navigate(CategoriesDestination.EditCategoryScreen(uiEvent.categoryTree.element.association.cid, uiEvent.categoryTree.element.association.rid))
        }
    }
//        navigator.navigate(EditCategoryScreenDestination(pid=onItem.element.association.cid, cid=onItem.element.category.cid))
//        NodeAction.INSERT -> navigator.navigate(CreateCategoryScreenDestination(pid=onItem.element.category.cid))

    fun loadRoot(rootCategory: Int) = viewModelScope.launch {
        _rootCategory.emit(rootCategory)
    }

}
