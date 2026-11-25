package fr.uha.hassenforder.easy.waiter.validation

import androidx.compose.runtime.Immutable
import fr.uha.hassenforder.easy.android.model.FlexibleText
import fr.uha.hassenforder.easy.waiter.R
import fr.uha.hassenforder.easy.waiter.dto.AssociatedCategory
import fr.uha.hassenforder.easy.waiter.model.CCAType

@Immutable
data class CategoryValidationErrors (
    val label : Int?,
    val relation : Int?,
    val hidden : Int?,
    val price : Int?,
) {
    fun hasError () : Boolean {
        if (label != null) return true
        if (relation != null) return true
        if (hidden != null) return true
        if (price != null) return true
        return false
    }
}

@Suppress("unused", "SameReturnValue")
class CategoryValidator (
    private val category: AssociatedCategory
) {
    private fun validateTex(newValue: FlexibleText) : Int? {
        val relation = category.association.type
        if (relation == CCAType.PRICE) return null
        return when {
            newValue.labelId == null && newValue.label == null -> R.string.dynamic_text_no_set
            newValue.labelId != null && newValue.label == null -> validateLabelId(newValue.labelId)
            newValue.labelId == null && newValue.label != null -> validateLabel(newValue.label)
            newValue.labelId != null && newValue.label != null -> R.string.dynamic_text_both_set
            else -> R.string.dynamic_text_strange_set
        }
    }

    private fun validateLabel(newValue: String?) : Int? {
        return when {
            newValue == null    ->  R.string.value_null
            newValue.isEmpty()  ->  R.string.value_empty
            newValue.isBlank()  ->  R.string.value_blank
            else -> null
        }
    }

    @Suppress("UNUSED_PARAMETER", "SameReturnValue")
    private fun validateLabelId(newValue: Int?) : Int? {
        return null
    }

    @Suppress("UNUSED_PARAMETER", "SameReturnValue")
    private fun validateTranslatableIds(newValue: List<Int>) : Int? {
        return null
    }

    private fun validateRelation(newValue: CCAType?): Int? {
        if (newValue == null) return R.string.value_null
        return null
    }

    private fun validateHidden(newValue: Boolean): Int? {
        return null
    }

    private fun validatePrice(newValue: Int): Int? {
        val relation = category.association.type
        if (relation != CCAType.PRICE) return null
        if (newValue == 0) return R.string.value_0
        return null
    }

    fun validateAll () : CategoryValidationErrors {
        return CategoryValidationErrors(
            validateTex(category.category.label),
            validateRelation(category.association.type),
            validateHidden(category.category.hidden),
            validatePrice(category.category.price),
        )
    }

}