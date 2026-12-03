package fr.uha.hassenforder.easy.waiter.repository

import androidx.room.withTransaction
import fr.uha.hassenforder.easy.waiter.database.WaiterDatabase
import fr.uha.hassenforder.easy.waiter.database.dao.CategoryDao
import fr.uha.hassenforder.easy.waiter.database.dao.LineDao
import fr.uha.hassenforder.easy.waiter.database.dao.LineDao.LineUpdate
import fr.uha.hassenforder.easy.waiter.database.dao.OrderDao
import fr.uha.hassenforder.easy.waiter.database.dao.OrderDao.OrderUpdate
import fr.uha.hassenforder.easy.waiter.dto.CategoryWithRelated
import fr.uha.hassenforder.easy.waiter.dto.IFullLine
import fr.uha.hassenforder.easy.waiter.model.Category
import fr.uha.hassenforder.easy.waiter.model.Line
import fr.uha.hassenforder.easy.waiter.model.LineOption
import fr.uha.hassenforder.easy.waiter.model.LineState
import fr.uha.hassenforder.easy.waiter.model.Order
import fr.uha.hassenforder.easy.waiter.model.OrderState
import fr.uha.hassenforder.easy.waiter.model.Reservation
import fr.uha.hassenforder.easy.waiter.provider.WorkerProvider
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.withContext
import java.time.Instant
import java.time.temporal.ChronoUnit

class OrderRepository (
    private val dispatcher: CoroutineDispatcher,
    private val db : WaiterDatabase,
    private val orderDao: OrderDao,
    private val lineDao: LineDao,
    private val categoryDao: CategoryDao,
    private val workerProvider: WorkerProvider,
){
    fun getRootCategory(resId : Int): Flow<Category?> {
        return categoryDao.getCategoryByResourceId(resId)
    }

    fun getChildrenCategories(parentIds : List<Long>): Flow<List<CategoryWithRelated>> {
        return categoryDao.getChildCategories(parentIds)
    }

    fun getOrdersForTableAt(tid : Long, now: Instant): Flow<List<Order>> {
        return orderDao.getOrdersForAt(tid, now.truncatedTo(ChronoUnit.DAYS))
    }

    fun getOrderIdForTableAt(tid : Long, now: Instant): Flow<Long> {
        val orderId = orderDao.getOrdersForAt(tid, now.truncatedTo(ChronoUnit.DAYS)).map {
            if (it.isEmpty()) {
                create(Order(oid=0, tid=tid, day= now, orderState = OrderState.TAKEN, orderAmount =  0))
            } else {
                it[0].oid
            }
        }
        return orderId
    }

    fun getFullLinesWithOptionsForOrder (orderId : Long) : Flow<List<IFullLine>> {
        return lineDao.getFullLinesWithOptionsForOrder(orderId)
    }

    suspend fun update(update: OrderUpdate) = withContext(dispatcher) {
        when (update) {
            is OrderUpdate.State -> orderDao.update(update)
            is OrderUpdate.Amount -> orderDao.update(update)
        }
    }

    suspend fun update(update: LineUpdate) = withContext(dispatcher) {
        when (update) {
            is LineUpdate.State -> lineDao.update(update)
            is LineUpdate.AssignedTo -> lineDao.update(update)
            is LineUpdate.Cancel -> lineDao.update(update)
        }
    }

    suspend fun create(order: Order): Long = withContext(dispatcher) {
        return@withContext orderDao.create(order)
    }

    @Suppress("unused")
    suspend fun update(oldReservation: Reservation, order: Order) : Long = withContext(dispatcher) {
        return@withContext orderDao.update(order)
    }

    suspend fun createLineWithOptions(
        orderId : Long,
        mealId: Long,
        optionIds: List<Long>,
        price: Int,
    ) = withContext(dispatcher) {
        db.withTransaction {
            val lineId = lineDao.create(
                Line(
                    lid=0,
                    state= LineState.TAKEN,
                    assignedTo = null,
                    orderId=orderId,
                    mealId=mealId,
                    lineAmount = price
                )
            )
            lineDao.createOptions (optionIds.map { LineOption(oid=it, lid = lineId) } )
        }
    }

    suspend fun validateOrder (orderId : Long) {
        workerProvider.startADispatcher(orderId)
    }

}
