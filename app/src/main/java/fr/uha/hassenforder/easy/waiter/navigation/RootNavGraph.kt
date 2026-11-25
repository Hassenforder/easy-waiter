package fr.uha.hassenforder.easy.waiter.navigation

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey

fun EntryProviderScope<NavKey>.rootNavGraph () {
    greetingNavGraph()
    reservationsNavGraph()
    ordersNavGraph()
    workplacesNavGraph()
    cashierNavGraph()
    settingsNavGraph()
}