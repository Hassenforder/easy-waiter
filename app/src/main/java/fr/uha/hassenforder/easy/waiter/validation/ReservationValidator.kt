package fr.uha.hassenforder.easy.waiter.validation

import androidx.compose.runtime.Immutable
import fr.uha.hassenforder.easy.waiter.R
import fr.uha.hassenforder.easy.waiter.dto.TableWithReservation
import fr.uha.hassenforder.easy.waiter.model.Reservation
import fr.uha.hassenforder.easy.waiter.model.ReservationMode
import java.time.Instant

@Immutable
data class ReservationValidationError (
    val mode : Int?,
    val customerName : Int?,
    val day : Int?,
    val reservationSeatCount : Int?,
    val tableName : Int?,
    val tableSeatCount : Int?,
) {
    fun hasError () : Boolean {
        return false
    }
    
}

@Suppress("unused")
class ReservationValidator (private val table : TableWithReservation) {

    private fun validateSeatCount(newValue: Int) : Int? {
        return when {
            newValue <  0 ->  R.string.value_cannot_be_negative
            newValue > 21 ->  R.string.value_too_long
            else -> null
        }
    }

    @Suppress("SameReturnValue")
    private fun validateMode(newValue: ReservationMode): Int? {
        if (newValue == ReservationMode.NOT) return R.string.reservation_mode_not_set
        if (newValue == ReservationMode.CANCELED) return R.string.reservation_mode_is_cancelled
        return null
    }

    private fun validateCustomerName(newValue: String): Int? {
        return when {
            newValue.isEmpty()  ->  R.string.value_empty
            newValue.isBlank()  ->  R.string.value_blank
            newValue.length > 12 ->  R.string.value_too_long
            else -> null
        }
    }

    @Suppress("SameReturnValue")
    private fun validateDay(newValue: Instant): Int? {
        return null
    }

    private fun validateReservationSeatCount(newValue: Int): Int? {
        val maxTableSeats = table.table.seatCount
        return when {
            newValue < 0 -> R.string.value_cannot_be_negative
            newValue < 1 -> R.string.reservation_seat_at_least_one
            newValue > 21 -> R.string.value_too_long
            newValue > maxTableSeats -> R.string.reservation_seat_exceeds_table
            else -> null
        }
    }

    private fun validateTableName(newValue: String): Int? {
        return when {
            newValue.isEmpty()  ->  R.string.value_empty
            newValue.isBlank()  ->  R.string.value_blank
            newValue.length > 12 ->  R.string.value_too_long
            else -> null
        }
    }

    private fun validateTableSeatCount(newValue: Int): Int? {
        return when {
            newValue <  0 ->  R.string.value_cannot_be_negative
            newValue > 21 ->  R.string.value_too_long
            else -> null
        }
    }

    fun validateAll () : ReservationValidationError {
        return ReservationValidationError(
            validateMode(table.reservation!!.mode),
            validateCustomerName(table.reservation.customerName),
            validateDay(table.reservation.day),
            validateReservationSeatCount(table.reservation.seats),
            validateTableName(table.table.tableName),
            validateTableSeatCount(table.table.seatCount),
        )
    }

}