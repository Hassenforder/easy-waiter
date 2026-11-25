package fr.uha.hassenforder.easy.waiter.dto

import androidx.compose.runtime.Immutable


@Immutable
data class CategoryAncestors (
    val self : Long,
    val parent : Long,
    val grandParent : Long,
)

data class MealPrice (
    val meal : Long,
    val price : Int,
)