package fr.uha.hassenforder.easy.waiter.navigation

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import fr.uha.hassenforder.easy.waiter.navigation.OrdersDestination.ListOrdersScreen
import fr.uha.hassenforder.easy.waiter.ui.order.ListOrdersListTablesScreen
import fr.uha.hassenforder.easy.waiter.ui.order.TakeOrderScreen
import kotlinx.serialization.Serializable
import java.time.Instant

sealed interface OrdersDestination : NavKey {
    @Serializable
    data object ListOrdersScreen: NavKey

    @Serializable
    data class TakeOrderScreen (val tid : Long, val nowDay : Long): NavKey
}

fun EntryProviderScope<NavKey>.ordersNavGraph () {
    entry<ListOrdersScreen> {
        ListOrdersListTablesScreen()
    }
    entry<OrdersDestination.TakeOrderScreen> {
        TakeOrderScreen(tid = it.tid, nowDay= Instant.ofEpochMilli(it.nowDay))
    }
}