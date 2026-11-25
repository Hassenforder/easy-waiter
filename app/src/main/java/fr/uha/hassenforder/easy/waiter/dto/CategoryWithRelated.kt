package fr.uha.hassenforder.easy.waiter.dto

import androidx.room.Embedded
import androidx.room.Relation
import fr.uha.hassenforder.easy.waiter.model.Category
import fr.uha.hassenforder.easy.waiter.model.CategoryCategoryAssociation
import androidx.compose.runtime.Immutable

@Immutable
data class CategoryWithRelated (
    @Embedded
    val category : Category,

    @Relation(entity = CategoryCategoryAssociation::class, parentColumn = "cid", entityColumn = "cid")
    val related : List<AssociatedCategory>
)
