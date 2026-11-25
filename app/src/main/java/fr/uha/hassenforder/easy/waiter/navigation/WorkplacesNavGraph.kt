package fr.uha.hassenforder.easy.waiter.navigation

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import fr.uha.hassenforder.easy.waiter.ui.workplaces.ListWorkplacesScreen
import kotlinx.serialization.Serializable

sealed interface WorkplacesDestination : NavKey {
    @Serializable
    data object ListWorkplacesScreen: NavKey
}

fun EntryProviderScope<NavKey>.workplacesNavGraph () {
    entry<WorkplacesDestination.ListWorkplacesScreen> {
        ListWorkplacesScreen()
    }
}