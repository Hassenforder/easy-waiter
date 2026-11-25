package fr.uha.hassenforder.easy.waiter.navigation

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import fr.uha.hassenforder.easy.waiter.ui.reservations.CreateReservationScreen
import fr.uha.hassenforder.easy.waiter.ui.reservations.EditReservationScreen
import fr.uha.hassenforder.easy.waiter.ui.reservations.ListReservationsScreen
import kotlinx.serialization.Serializable
import java.time.Instant

sealed interface ReservationsDestination : NavKey {
    @Serializable
    data object ListReservationsScreen: NavKey

    @Serializable
    data class CreateReservationScreen(val tableId : Long, val day : Long): NavKey

    @Serializable
    data class EditReservationScreen (val rid : Long): NavKey
}

fun EntryProviderScope<NavKey>.reservationsNavGraph () {
    entry<ReservationsDestination.ListReservationsScreen> {
        ListReservationsScreen()
    }
    entry<ReservationsDestination.CreateReservationScreen> {
        CreateReservationScreen(tableId = it.tableId, day = Instant.ofEpochMilli(it.day))
    }
    entry<ReservationsDestination.EditReservationScreen> {
        EditReservationScreen(rid = it.rid)
    }
}