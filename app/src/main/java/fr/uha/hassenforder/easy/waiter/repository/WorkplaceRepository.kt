package fr.uha.hassenforder.easy.waiter.repository

import fr.uha.hassenforder.easy.waiter.database.dao.CategoryDao
import fr.uha.hassenforder.easy.waiter.database.dao.LineDao
import fr.uha.hassenforder.easy.waiter.database.dao.LineDao.LineUpdate
import fr.uha.hassenforder.easy.waiter.dto.AssociatedCategory
import fr.uha.hassenforder.easy.waiter.model.CCAType
import fr.uha.hassenforder.easy.waiter.dto.IFullLine
import fr.uha.hassenforder.easy.waiter.model.Line
import fr.uha.hassenforder.easy.waiter.model.LineState
import fr.uha.hassenforder.easy.waiter.model.Order
import fr.uha.hassenforder.easy.waiter.model.OrderState
import fr.uha.hassenforder.easy.waiter.provider.WorkerProvider
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import java.time.Instant
import java.time.temporal.ChronoUnit

class WorkplaceRepository (
    private val dispatcher: CoroutineDispatcher,
    private val lineDao: LineDao,
    private val categoryDao: CategoryDao,
    private val workerProvider: WorkerProvider
){

    fun getWorkplaces () : Flow<List<AssociatedCategory>> {
        return categoryDao.getAssociationByType(CCAType.WORKPLACE)
    }

    fun getAllFullLinesWithout () : Flow<List<IFullLine>> {
        return lineDao.getAllFullLinesWithout()
    }

    fun getAllFullLinesWithoutAt (day : Instant) : Flow<List<IFullLine>> {
        return lineDao.getAllFullLinesWithoutAt(day.truncatedTo(ChronoUnit.DAYS))
    }

    fun getAllFullLinesWithoutAtInLineState (day : Instant, lineState: LineState) : Flow<List<IFullLine>> {
        return lineDao.getAllFullLinesWithoutAtInLineState(day.truncatedTo(ChronoUnit.DAYS), lineState)
    }

    fun getAllFullLinesWithoutAtInOrderState (day : Instant, orderState : OrderState) : Flow<List<IFullLine>> {
        return lineDao.getAllFullLinesWithoutAtInOrderState(day.truncatedTo(ChronoUnit.DAYS), orderState)
    }

    fun getFullLinesWithoutForWorkplace (workplaceId : Long) : Flow<List<IFullLine>> {
        return lineDao.getFullLinesWithoutForWorkplace(workplaceId)
    }

    fun getFullLinesWithoutForWorkplaceAt (workplaceId : Long, day : Instant) : Flow<List<IFullLine>> {
        return lineDao.getFullLinesWithoutForWorkplaceAt(workplaceId, day.truncatedTo(ChronoUnit.DAYS))
    }

    fun getFullLinesWithoutForWorkplaceAtInLineState (workplaceId : Long, day : Instant, lineState: LineState) : Flow<List<IFullLine>> {
        return lineDao.getFullLinesWithoutForWorkplaceAtInLineState(workplaceId, day.truncatedTo(ChronoUnit.DAYS), lineState)
    }

    suspend fun update(update: LineUpdate) = withContext(dispatcher) {
        when (update) {
            is LineUpdate.State -> lineDao.update(update)
            is LineUpdate.AssignedTo -> lineDao.update(update)
            is LineUpdate.Cancel -> lineDao.update(update)
        }
    }

    suspend fun update(update: List<LineUpdate.State>) = withContext(dispatcher) {
        lineDao.updateAll(update)
    }

    suspend fun validateOrder(orderId: Long) {
        workerProvider.startADispatcher(orderId)
    }


}
