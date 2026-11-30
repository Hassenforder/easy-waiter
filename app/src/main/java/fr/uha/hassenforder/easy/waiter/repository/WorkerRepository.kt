package fr.uha.hassenforder.easy.waiter.repository

import fr.uha.hassenforder.easy.waiter.database.dao.CategoryDao
import fr.uha.hassenforder.easy.waiter.database.dao.LineDao
import fr.uha.hassenforder.easy.waiter.database.dao.LineDao.LineUpdate
import fr.uha.hassenforder.easy.waiter.database.dao.OrderDao
import fr.uha.hassenforder.easy.waiter.database.dao.OrderDao.OrderUpdate
import fr.uha.hassenforder.easy.waiter.dto.MealPrice
import fr.uha.hassenforder.easy.waiter.model.Category
import fr.uha.hassenforder.easy.waiter.notification.WaiterNotifier
import fr.uha.hassenforder.easy.waiter.provider.WorkerProvider
import java.util.TreeMap

class WorkerRepository (
    private val orderDao: OrderDao,
    private val lineDao: LineDao,
    private val categoryDao: CategoryDao,
    private val workerProvider: WorkerProvider,
    private val notifier : WaiterNotifier,
) {
    fun getWorkerAllFullLinesWithout (orderId: Long) = lineDao.getWorkerAllFullLinesWithout(orderId)

    fun getWorkerAllFullLinesWithout (orderId: Long, workerId : Long) = lineDao.getWorkerAllFullLinesWithout(orderId, workerId)

    fun getWorkerAllFullLinesWithOptions (orderId: Long) = lineDao.getWorkerAllFullLinesWithOptions(orderId)

    fun getMealWorkerBindings(mealIds: List<Long>): TreeMap<Long, Category> {
        val result = TreeMap<Long, Category>()
        val workplaces = categoryDao.getWorkerWorkplaces()
        val sortedWorkplaces = workplaces.associateBy { it.association.cid }
        val categoryAncestors = categoryDao.getWorkerCategoriesAncestors(mealIds)
        categoryAncestors.forEach {
            val targetId =
                if (sortedWorkplaces[it.self] != null) it.self
                else if (sortedWorkplaces[it.parent] != null) it.parent
                else if (sortedWorkplaces[it.grandParent] != null) it.grandParent
                else null
            if (targetId != null) result[it.self] = sortedWorkplaces[targetId]!!.category
        }
        return result
    }

    // no longer needed as the price of a line is now computed in the order form
    // kept in source for memory as the two dao queries are so ... hard to write

    fun getWorkerNeighboursPrices(mealIds: List<Long>) : List<MealPrice> {
        val childPrices = categoryDao.getWorkerChildPrices(mealIds)
        val mealIdRemaining = mealIds.filter { mealId -> childPrices.find { it.meal == mealId } == null }
        val siblingPrices = categoryDao.getWorkerSiblingPrices(mealIdRemaining)
        return childPrices + siblingPrices
    }

    fun getCategoryById (cid : Long) : Category? = categoryDao.getWorkerCategoryById(cid)

    fun assignAll(update: OrderUpdate) {
        when (update) {
            is OrderUpdate.State -> orderDao.update(update)
            is OrderUpdate.Amount -> orderDao.update(update)
        }
    }

    fun assignAll(update: LineUpdate) {
        when (update) {
            is LineUpdate.State -> lineDao.update(update)
            is LineUpdate.AssignedTo -> lineDao.update(update)
            is LineUpdate.Cancel -> lineDao.update(update)
        }
    }

    fun updateAll(update: List<LineUpdate.State>) {
        lineDao.updateAll(update)
    }

    fun assignAll(update: List<LineUpdate.AssignedTo>) {
        lineDao.assignAll(update)
    }

    fun startAWorkplace(workplaceName : String, workplaceId: Long, orderId: Long) {
        workerProvider.startAWorkplace (workplaceName, workplaceId, orderId)
    }

    fun startACashier(orderId: Long) {
        workerProvider.startACashier (orderId)
    }

    fun createAndSendNotification(purpose: String, message: String) {
        notifier.createAndSendNotification(purpose, message)
    }

//    fun updateStates(states : List<LineState>) = lineStateDao.update(states)


}
