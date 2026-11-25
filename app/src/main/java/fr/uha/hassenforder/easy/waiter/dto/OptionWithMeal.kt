package fr.uha.hassenforder.easy.waiter.dto

import androidx.room.Embedded
import androidx.room.Relation
import fr.uha.hassenforder.easy.waiter.model.CategoryCategoryAssociation
import fr.uha.hassenforder.easy.waiter.model.LineOption
import androidx.compose.runtime.Immutable

@Immutable
class OptionWithMeal (
    @Embedded
    val option : LineOption,

    @Relation(entity = CategoryCategoryAssociation::class, parentColumn = "oid", entityColumn = "rid")
    val meal : AssociatedCategory,
)