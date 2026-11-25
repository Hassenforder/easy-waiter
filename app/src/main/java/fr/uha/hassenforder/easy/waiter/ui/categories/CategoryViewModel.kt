package fr.uha.hassenforder.easy.waiter.ui.categories

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import fr.uha.hassenforder.easy.android.database.model.ManagementState
import fr.uha.hassenforder.easy.android.flow.Result
import fr.uha.hassenforder.easy.android.model.FlexibleText
import fr.uha.hassenforder.easy.android.navigation.Navigator
import fr.uha.hassenforder.easy.android.ui.app.UITitle
import fr.uha.hassenforder.easy.android.ui.app.UITitleBuilder
import fr.uha.hassenforder.easy.waiter.database.dao.CategoryDao.CategoryUpdate
import fr.uha.hassenforder.easy.waiter.dto.AssociatedCategory
import fr.uha.hassenforder.easy.waiter.model.CCAType
import fr.uha.hassenforder.easy.waiter.model.Category
import fr.uha.hassenforder.easy.waiter.model.CategoryCategoryAssociation
import fr.uha.hassenforder.easy.waiter.repository.CategoryRepository
import fr.uha.hassenforder.easy.waiter.validation.CategoryValidationErrors
import fr.uha.hassenforder.easy.waiter.validation.CategoryValidator
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import androidx.compose.runtime.Immutable
import javax.inject.Inject

@HiltViewModel
class CategoryViewModel @Inject constructor (
    private val repository: CategoryRepository,
    private val navigator: Navigator
): ViewModel() {

    val uiTitleBuilder = UITitleBuilder()

    private val _uiTitle : StateFlow<UITitle> = uiTitleBuilder.uiTitle.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = UITitle()
    )

    private val _ids: MutableStateFlow<Pair<Long, Long>> = MutableStateFlow(Pair<Long, Long>(0,0))

    @OptIn(ExperimentalCoroutinesApi::class)
    private val _category: StateFlow<Result<AssociatedCategory>> = _ids
        .flatMapLatest {
            repository.getAssociationByIds(it.first, it.second)
        }.map { category : AssociatedCategory? ->
            if (category != null) {
                Result.Success(content = category)
            } else {
                Result.Error()
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), Result.Loading())

    private val _translatablePrefix = MutableStateFlow<String>("")

    @OptIn(ExperimentalCoroutinesApi::class)
    private val _translatableLabelIds : StateFlow<List<Int>> = _translatablePrefix
        .flatMapLatest {
            repository.getTranslatableLabelIds(it)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000),emptyList())

    @Immutable
    data class UIState(
        val uiTitle : UITitle,
        val translatableLabelIds: List<Int>,
        val category : AssociatedCategory,
        val validation : CategoryValidationErrors,
    ) {
        companion object {
            fun create (uiTitle : UITitle, translatableLabelIds : List<Int>, category : AssociatedCategory) : UIState {
                val validation = CategoryValidator(category).validateAll()
                return UIState(uiTitle, translatableLabelIds, category, validation)
            }
        }
    }

    val uiState : StateFlow<Result<UIState>> = combine (_uiTitle, _translatableLabelIds, _category)
        { title, labelsId, category ->
            when (category) {
                is Result.Success -> Result.Success(content = UIState.create(title, labelsId, category.content))
                is Result.Error -> Result.Error(title)
                is Result.Loading -> Result.Loading(title)
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = Result.Loading()
        )

    sealed class UIEvent {
        data object OnBack : UIEvent()
        data class LabelChanged(val newValue: String): UIEvent()
        data class TranslatableSelected(val newValue: Int): UIEvent()
        data class RelationChanged(val newValue: CCAType): UIEvent()
        data class HiddenChanged(val newValue: Boolean): UIEvent()
        data class PriceChanged(val newValue: Int): UIEvent()
    }

    private suspend fun update (category : AssociatedCategory, uiEvent : UIEvent) {
        when (uiEvent) {
            is UIEvent.LabelChanged -> repository.update(
                CategoryUpdate.DynamicText(
                    category.category.cid,
                    null,
                    uiEvent.newValue
                )
            )
            is UIEvent.TranslatableSelected -> repository.update(
                CategoryUpdate.DynamicText(
                    category.category.cid,
                    uiEvent.newValue,
                    null
                )
            )
            is UIEvent.HiddenChanged -> repository.update(CategoryUpdate.Hidden(category.category.cid, uiEvent.newValue))
            is UIEvent.PriceChanged -> repository.update(CategoryUpdate.Price(category.category.cid, uiEvent.newValue))
            is UIEvent.RelationChanged -> repository.updateAssociation(category.association.copy(type =  uiEvent.newValue))
            else -> return
        }
    }

    private fun validate (oldCategory : AssociatedCategory, uiEvent : UIEvent) : Boolean {
        val newCategory : AssociatedCategory = when (uiEvent) {
            is UIEvent.LabelChanged -> oldCategory.copy(category = oldCategory.category.copy(label = FlexibleText (label = uiEvent.newValue)))
            is UIEvent.TranslatableSelected -> oldCategory.copy(category = oldCategory.category.copy(label = FlexibleText (labelId = uiEvent.newValue)))
            is UIEvent.HiddenChanged -> oldCategory.copy(category = oldCategory.category.copy(hidden = uiEvent.newValue))
            is UIEvent.PriceChanged -> oldCategory.copy(category = oldCategory.category.copy(price = uiEvent.newValue))
            is UIEvent.RelationChanged -> oldCategory.copy(association = oldCategory.association.copy(type = uiEvent.newValue))
            else -> return false
        }
        val validation = CategoryValidator(newCategory).validateAll()
        val isValid = ! validation.hasError()
        return isValid
    }

    fun send (uiEvent : UIEvent) = viewModelScope.launch {
        if (uiState.value !is Result.Success) return@launch
        val category : AssociatedCategory = (uiState.value as Result.Success<UIState>).content.category
        when (uiEvent) {
            UIEvent.OnBack -> navigator.navigateUp()
            else -> {
                update(category, uiEvent)
                val isValid = validate(category, uiEvent)
                repository.update(CategoryUpdate.ManagementState(category.category.cid, if (isValid) ManagementState.VALID else ManagementState.INVALID))
            }
        }
    }

    /*
     * Edit an existing category
     * need the parent to retrieve the association
     */
    fun edit (cid : Long, pid : Long) = viewModelScope.launch {
        _ids.value = Pair(cid, pid)
    }

    /*
     * Create a new category
     * need the parent to build the association
     */
    fun create(category: Category, pid : Long) = viewModelScope.launch {
        val cid : Long = repository.create(category)
        repository.createAssociation(CategoryCategoryAssociation(cid, pid, CCAType.SUB_MENU))
        _ids.value = Pair(cid, pid)
    }

    fun setPrefix (prefix : String) = viewModelScope.launch {
        _translatablePrefix.value = prefix
    }

}
