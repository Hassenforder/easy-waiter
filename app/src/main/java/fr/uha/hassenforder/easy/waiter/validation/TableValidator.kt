package fr.uha.hassenforder.easy.waiter.validation

import androidx.compose.runtime.Immutable
import fr.uha.hassenforder.easy.waiter.R
import fr.uha.hassenforder.easy.waiter.model.Table

@Immutable
data class TableValidationErrors (
    val name : Int?,
    val seatCount : Int?,
) {
    fun hasError () : Boolean {
        if (name != null) return true
        if (seatCount != null) return true
        return false
    }
}

@Suppress("unused")
class TableValidator (private val table : Table) {

    private fun validateName(newValue: String) : Int? {
        return when {
            newValue.isEmpty()  ->  R.string.value_empty
            newValue.isBlank()  ->  R.string.value_blank
            newValue.length > 12 ->  R.string.value_too_long
            else -> null
        }
    }

    private fun validateSeatCount(newValue: Int) : Int? {
        return when {
            newValue <  0 ->  R.string.value_cannot_be_negative
            newValue > 21 ->  R.string.value_too_long
            else -> null
        }
    }

    fun validateAll () : TableValidationErrors {
        return TableValidationErrors(
            validateName(table.tableName),
            validateSeatCount(table.seatCount),
        )
    }

}