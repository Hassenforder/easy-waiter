package fr.uha.hassenforder.easy.waiter.navigation

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import fr.uha.hassenforder.easy.waiter.ui.categories.CreateCategoryScreen
import fr.uha.hassenforder.easy.waiter.ui.categories.EditCategoryScreen
import fr.uha.hassenforder.easy.waiter.ui.categories.TreeCategoriesScreen
import kotlinx.serialization.Serializable

sealed interface CategoriesDestination : NavKey {

    @Serializable
    data object TreeCategoriesScreen: NavKey

    @Serializable
    data class CreateCategoryScreen(val pid : Long): NavKey

    @Serializable
    data class EditCategoryScreen (val cid : Long, val pid : Long): NavKey
}

fun EntryProviderScope<NavKey>.categoriesNavGraph () {
    entry<CategoriesDestination.TreeCategoriesScreen> {
        TreeCategoriesScreen()
    }
    entry<CategoriesDestination.CreateCategoryScreen> {
        CreateCategoryScreen(pid = it.pid)
    }
    entry<CategoriesDestination.EditCategoryScreen> {
        EditCategoryScreen(cid = it.cid, pid = it.pid)
    }
}