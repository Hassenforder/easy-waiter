@file:Suppress("unused")

package fr.uha.hassenforder.easy.waiter.repository

import fr.uha.hassenforder.easy.waiter.R
import fr.uha.hassenforder.easy.waiter.database.dao.CategoryDao
import fr.uha.hassenforder.easy.waiter.database.dao.CategoryDao.CategoryUpdate
import fr.uha.hassenforder.easy.waiter.dto.AssociatedCategory
import fr.uha.hassenforder.easy.waiter.model.Category
import fr.uha.hassenforder.easy.waiter.model.CategoryCategoryAssociation
import fr.uha.hassenforder.easy.waiter.dto.CategoryWithRelated
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withContext
import java.lang.reflect.Field
import kotlin.reflect.KClass

@Suppress("unused")
class CategoryRepository (
    private val dispatcher: CoroutineDispatcher,
    private val categoryDao: CategoryDao,
){
    fun getRootCategory(resId : Int): Flow<Category?> {
        return categoryDao.getCategoryByResourceId(resId)
    }

    fun getChildrenCategories(parentIds : List<Long>): Flow<List<CategoryWithRelated>> {
        return categoryDao.getChildCategories(parentIds)
    }

    fun getCategoryById(cid: Long) : Flow<Category?> {
        return categoryDao.getCategoryById(cid)
    }

    suspend fun delete(category : Category) = withContext(dispatcher) {
        categoryDao.delete(category)
    }

    fun getAssociationByIds(cid: Long, pid: Long) : Flow<AssociatedCategory?> {
        return categoryDao.getAssociationByIds(cid, pid)
    }

    suspend fun createAssociation(association: CategoryCategoryAssociation) = withContext(dispatcher) {
        categoryDao.createAssociation(association)
    }

    suspend fun updateAssociation(association: CategoryCategoryAssociation) = withContext(dispatcher) {
        categoryDao.updateAssociation(association)
    }

    suspend fun createAssociations(associations: List<CategoryCategoryAssociation>) = withContext(dispatcher) {
        categoryDao.createAssociations(associations)
    }

    suspend fun deleteAssociations(associations: List<CategoryCategoryAssociation>) = withContext(dispatcher) {
        categoryDao.delete(associations)
    }

    suspend fun create(category: Category): Long = withContext(dispatcher) {
        return@withContext categoryDao.create(category)
    }

    suspend fun update(update: CategoryUpdate) = withContext(dispatcher) {
        when (update) {
            is CategoryUpdate.DynamicText -> categoryDao.update(update)
            is CategoryUpdate.Hidden -> categoryDao.update(update)
            is CategoryUpdate.ManagementState -> categoryDao.update(update)
            is CategoryUpdate.Price -> categoryDao.update(update)
        }
    }

    private fun getAllResourceFields (
        from : KClass<*>,
        filter : (String) -> Boolean = { true }
    ) : List<Field> {
        return from.java.fields.filter { filter(it.name) }
    }

    fun getTranslatableLabelIds(prefix : String): Flow<List<Int>> {
        return flow {
            emit(
                getAllResourceFields(from = R.string::class)
                    { it.startsWith(prefix) }
                    .mapNotNull { try { it.getInt(Int) } catch (e : Exception) { null } }
            )
        }
    }

}
