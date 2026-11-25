package fr.uha.hassenforder.easy.waiter.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import fr.uha.hassenforder.easy.android.navigation.Navigator
import fr.uha.hassenforder.easy.waiter.navigation.CategoriesDestination
import fr.uha.hassenforder.easy.waiter.navigation.TablesDestination
import fr.uha.hassenforder.easy.waiter.repository.SettingsRepository
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor (
    private val repository: SettingsRepository,
    private val navigator: Navigator
): ViewModel() {

    sealed class UIEvent {
        data object OnBack: UIEvent()
        data object OnClearDatabase: UIEvent()
        data class OnPopulateDatabase(val newValue: Int): UIEvent()
        data class OnPopulateCategories(val newValue : Int): UIEvent()
        data object OnEditCategories: UIEvent()
        data object OnPopulateTables: UIEvent()
        data object OnEditTables: UIEvent()
    }

    fun send (uiEvent : UIEvent) = viewModelScope.launch {
        when (uiEvent) {
            is UIEvent.OnBack -> navigator.navigateUp()
            UIEvent.OnClearDatabase -> repository.clear()
            is UIEvent.OnPopulateDatabase -> repository.populate(uiEvent.newValue)
            is UIEvent.OnPopulateCategories -> repository.populateCategories(uiEvent.newValue)
            UIEvent.OnEditCategories -> navigator.navigate(
                destination = CategoriesDestination.TreeCategoriesScreen
            )
            UIEvent.OnPopulateTables -> repository.populateTables()
            UIEvent.OnEditTables -> navigator.navigate(
                destination = TablesDestination.ListTablesScreen
            )
        }
    }

}