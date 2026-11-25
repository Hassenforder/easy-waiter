package fr.uha.hassenforder.easy.waiter.dto

import androidx.room.Embedded
import fr.uha.hassenforder.easy.waiter.model.Reservation
import fr.uha.hassenforder.easy.waiter.model.Table
import androidx.compose.runtime.Immutable

@Immutable
data class TableWithReservation (
    @Embedded
    val table : Table,

    @Embedded
    val reservation: Reservation?,
)
