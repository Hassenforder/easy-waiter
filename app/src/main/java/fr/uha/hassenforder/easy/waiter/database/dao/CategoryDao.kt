package fr.uha.hassenforder.easy.waiter.database.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import fr.uha.hassenforder.easy.waiter.dto.AssociatedCategory
import fr.uha.hassenforder.easy.waiter.model.CCAType
import fr.uha.hassenforder.easy.waiter.dto.CategoryAncestors
import fr.uha.hassenforder.easy.waiter.model.CategoryCategoryAssociation
import fr.uha.hassenforder.easy.waiter.dto.CategoryWithRelated
import fr.uha.hassenforder.easy.waiter.dto.MealPrice
import fr.uha.hassenforder.easy.waiter.model.Category
import kotlinx.coroutines.flow.Flow

@Dao
abstract class CategoryDao {

    sealed class CategoryUpdate {
        data class ManagementState(val cid : Long, val management: fr.uha.hassenforder.easy.android.database.model.ManagementState) : CategoryUpdate()
        data class DynamicText(val cid : Long, val labelId: Int?, val label: String?) : CategoryUpdate()
        data class Hidden(val cid : Long, val hidden : Boolean) : CategoryUpdate()
        data class Price(val cid : Long, val price: Int) : CategoryUpdate()
    }

    @Query("SELECT * FROM categories WHERE cid = :cid")
    abstract fun getCategoryById(cid: Long): Flow<Category?>

    @Query("SELECT cid FROM categories WHERE labelId = :resId")
    abstract fun existCategoryByResourceId(resId : Int): Long?

    @Query("SELECT cid FROM categories WHERE label = :name")
    abstract fun existCategoryByName(name : String): Long?

    @Query("SELECT * FROM categories WHERE labelId = :resId")
    abstract fun getCategoryByResourceId(resId : Int): Flow<Category?>

    @Transaction
    @Query("SELECT * FROM categories WHERE cid IN (:parentIds)")
    abstract fun getChildCategories(parentIds : List<Long>): Flow<List<CategoryWithRelated>>

    @Transaction
    @Query("SELECT * FROM ccas WHERE cid = :cid AND rid == :pid")
    abstract fun getAssociationByIds(cid: Long, pid: Long): Flow<AssociatedCategory?>

    @Transaction
    @Query("SELECT * FROM ccas WHERE type = :type")
    abstract fun getAssociationByType(type : CCAType): Flow<List<AssociatedCategory>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract fun insert(category: Category)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    abstract suspend fun create(category: Category): Long

    @Update (entity = Category::class)
    abstract suspend fun update(update : CategoryUpdate.ManagementState)

    @Update (entity = Category::class)
    abstract suspend fun update(update : CategoryUpdate.DynamicText)

    @Update (entity = Category::class)
    abstract suspend fun update(update : CategoryUpdate.Hidden)

    @Update (entity = Category::class)
    abstract suspend fun update(update : CategoryUpdate.Price)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract suspend fun upsert(category: Category): Long

    @Delete
    abstract suspend fun delete(category: Category)
/*
    @Query("DELETE FROM categories WHERE parentId == :cid")
    abstract suspend fun deleteChildren(cid : Long)

    @Query("DELETE FROM categories WHERE parentId != null")
    abstract suspend fun deleteAll()
*/

    @Insert(onConflict = OnConflictStrategy.ABORT)
    abstract suspend fun createAssociation(association: CategoryCategoryAssociation): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract suspend fun updateAssociation(association: CategoryCategoryAssociation): Long

    @Insert(onConflict = OnConflictStrategy.ABORT)
    abstract suspend fun createAssociations(associations: List<CategoryCategoryAssociation>)

    @Delete
    abstract suspend fun delete(association: CategoryCategoryAssociation)

    @Delete
    abstract suspend fun delete(associations: List<CategoryCategoryAssociation>)

    // Synchronous queries dedicated to FeedDatabase

    @Transaction
    @Query("SELECT * FROM categories WHERE cid = :parentId")
    abstract fun getSynchronousChildCategories(parentId : Long): CategoryWithRelated?

    // Synchronous queries dedicated to workers

    @Transaction
    @Query("SELECT * FROM ccas WHERE type = 'WORKPLACE'")
    abstract fun getWorkerWorkplaces(): List<AssociatedCategory>

    @Transaction
    @Query(
        "SELECT I.rid AS self, I.cid AS parent, J.cid AS grandParent "
        + " FROM ccas AS I "
        + " INNER JOIN ccas AS J "
        + " ON J.rid = I.cid "
        + " WHERE I.rid = :childId "
    )
    abstract fun getWorkerCategoryAncestors(childId: Long): CategoryAncestors

    @Transaction
    @Query(
        "SELECT I.rid AS self, I.cid AS parent, J.cid AS grandParent "
                + " FROM ccas AS I "
                + " INNER JOIN ccas AS J "
                + " ON J.rid = I.cid "
                + " WHERE I.rid IN (:childIds) "
    )
    abstract fun getWorkerCategoriesAncestors(childIds: List<Long>): List<CategoryAncestors>

    @Transaction
    @Query(
        "SELECT PS.price AS price, M.cid as meal "
                + " FROM ccas AS M "
                + " INNER JOIN ccas AS S "
                + " ON M.cid = S.cid AND S.type = 'PRICE' AND M.type = 'PRICE' "
                + "    INNER JOIN categories AS PS "
                + "    ON S.rid = PS.cid "
                + " WHERE M.cid IN (:mealIds) "
    )
    abstract fun getWorkerChildPrices(mealIds: List<Long>): List<MealPrice>

    @Transaction
    @Query(
        "SELECT PS.price AS price, M.rid as meal "
                + " FROM ccas AS M "
                + " INNER JOIN ccas AS S "
                + " ON M.cid = S.cid AND S.type = 'PRICE' AND M.type != 'PRICE' "
                + "    INNER JOIN categories AS PS "
                + "    ON S.rid = PS.cid "
                + " WHERE M.rid IN (:mealIds) "
    )
    abstract fun getWorkerSiblingPrices(mealIds: List<Long>): List<MealPrice>

    @Transaction
    @Query("SELECT * FROM ccas WHERE rid IN (:childIds)")
    abstract fun getWorkerAssociatedCategories(childIds: List<Long>): List<AssociatedCategory>

    @Query("SELECT * FROM categories WHERE cid = :cid")
    abstract fun getWorkerCategoryById(cid: Long): Category?
}