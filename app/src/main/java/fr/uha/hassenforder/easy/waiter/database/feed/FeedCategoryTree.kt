package fr.uha.hassenforder.easy.waiter.database.feed

import fr.uha.hassenforder.easy.waiter.model.CCAType

data class FeedCategoryTree (
    val type : CCAType,
    val label : String? = null,
    val labelId : Int? = null,
    val labelIdName : String? = null,
    val hidden : Boolean = false,
    val link : String? = null,
    val price : Int = 0,
    val children : List<FeedCategoryTree> = emptyList(),
    val noCheck : Boolean = false
)

