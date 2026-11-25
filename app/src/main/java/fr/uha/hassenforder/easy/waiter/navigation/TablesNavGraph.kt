package fr.uha.hassenforder.easy.waiter.navigation

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import fr.uha.hassenforder.easy.waiter.ui.table.CreateTableScreen
import fr.uha.hassenforder.easy.waiter.ui.table.EditTableScreen
import fr.uha.hassenforder.easy.waiter.ui.table.ListTablesScreen
import kotlinx.serialization.Serializable

sealed interface TablesDestination : NavKey {
    @Serializable
    data object ListTablesScreen: NavKey

    @Serializable
    data object CreateTableScreen: NavKey

    @Serializable
    data class EditTableScreen (val tid : Long): NavKey
}

fun EntryProviderScope<NavKey>.tablesNavGraph () {
    entry<TablesDestination.ListTablesScreen> {
        ListTablesScreen()
    }
    entry<TablesDestination.CreateTableScreen> {
        CreateTableScreen()
    }
    entry<TablesDestination.EditTableScreen> {
        EditTableScreen(tid = it.tid)
    }
}