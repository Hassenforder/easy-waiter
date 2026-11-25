package fr.uha.hassenforder.easy.waiter.ui

import fr.uha.hassenforder.easy.waiter.dto.AssociatedCategory

enum class FetchState {
    NOT_FETCHED,
    FETCHED,
    FETCHING,
    ;

    fun short () : String {
        return when (this) {
            NOT_FETCHED -> "N"
            FETCHED -> "F"
            FETCHING -> "I"
        }
    }
}

data class CategoryTree (
    val element : AssociatedCategory,
    val level : Int,
    var fetched : FetchState = FetchState.NOT_FETCHED,
    val children : MutableList<CategoryTree> = mutableListOf()
) {
    fun locate (cid : Long?) : CategoryTree? {
        if (element.category.cid == cid) return this
        children.forEach {
            val result = it.locate(cid)
            if (result != null) return result
        }
        return null
    }

    fun deepCopy () : CategoryTree {
        return CategoryTree(element, level, fetched, children.map { it.deepCopy() }.toMutableList() )
    }

    override fun toString(): String {
        val tmp = StringBuilder()
        tmp.append("cid = ${element.category.cid}")
        tmp.append(" L = ${level}")
        tmp.append(" F = ${fetched.short()}")
        tmp.append(" C = ${children.size}")
        return tmp.toString()
    }

}
