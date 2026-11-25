package fr.uha.hassenforder.easy.waiter.navigation

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import fr.uha.hassenforder.easy.waiter.ui.cashier.ListBillsScreen
import kotlinx.serialization.Serializable

sealed interface CashierDestination : NavKey {
    @Serializable
    data object ListBillsScreen: NavKey
}

fun EntryProviderScope<NavKey>.cashierNavGraph () {
    entry<CashierDestination.ListBillsScreen> {
        ListBillsScreen()
    }
}