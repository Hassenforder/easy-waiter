package fr.uha.hassenforder.easy.waiter.dto

import androidx.room.Embedded
import androidx.room.Relation
import fr.uha.hassenforder.easy.waiter.model.Category
import fr.uha.hassenforder.easy.waiter.model.CategoryCategoryAssociation
import androidx.compose.runtime.Immutable

@Immutable
data class AssociatedCategory (
    @Embedded
    val association : CategoryCategoryAssociation,

    @Relation(parentColumn = "rid", entityColumn = "cid")
    val category : Category
)
