package fr.uha.hassenforder.easy.waiter.worker

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import fr.uha.hassenforder.easy.waiter.database.dao.LineDao.LineUpdate
import fr.uha.hassenforder.easy.waiter.database.dao.OrderDao.OrderUpdate
import fr.uha.hassenforder.easy.waiter.dto.IFullLine
import fr.uha.hassenforder.easy.waiter.model.Line
import fr.uha.hassenforder.easy.waiter.model.LineState
import fr.uha.hassenforder.easy.waiter.model.Order
import fr.uha.hassenforder.easy.waiter.model.OrderState
import fr.uha.hassenforder.easy.waiter.repository.WorkerRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.lang.Thread.sleep

@HiltWorker
class DispatcherWorker @AssistedInject constructor (
    @Assisted appContext: Context,
    @Assisted params: WorkerParameters,
    private val repository: WorkerRepository,
) : CoroutineWorker(appContext, params) {

    @Suppress("unused")
    private fun processTaken (lines : List<IFullLine>, order : Order, tableName : String) : Boolean {

        var todo = false
        if (order.orderState == OrderState.TAKEN) {
            repository.assignAll(OrderUpdate.State(order.oid, OrderState.PROCESSING))
            todo = true
        }

        val takenOnly = lines.filter { it.getState() == LineState.TAKEN }

        val mealBindings = repository.getMealWorkerBindings(takenOnly.map { it.getMinimalLine().mealId })

        val workplaces = mealBindings.values.associateBy { it.cid }

        workplaces.values.forEach { workplace ->
            val toProcess = takenOnly.filter { workplace.cid == mealBindings[it.getMinimalLine().mealId]?.cid }
            if (toProcess.isNotEmpty()) {
                repository.assignAll(toProcess.map { LineUpdate.AssignedTo(it.getMinimalLine().lid, workplace.cid) })
                repository.startAWorkplace (workplace.label.getText(applicationContext), workplace.cid, order.oid)
                todo = true
            }
        }
        return todo
    }

    @Suppress("unused")
    private fun processBilling (lines : List<IFullLine>, order : Order, tableName : String) : Boolean {
        if (order.orderState != OrderState.PROCESSING) return false
        val states = lines.groupBy { it.getState() }
        val trouble = states.keys.filter { it != LineState.CANCELED && it != LineState.DELIVERED }
        val empty = trouble.isEmpty()
        if (! empty) {
            notifyStatus("Pending lines on table ${tableName}, order ${order.oid}")
        } else {
            repository.startACashier (order.oid)
        }
        return ! empty
    }

    @Suppress("unused")
    private fun processPayment (lines : List<IFullLine>, order : Order, tableName : String) : Boolean {
        if (order.orderState != OrderState.BILLING) return false
        repository.assignAll(OrderUpdate.State(order.oid, orderState = OrderState.PAYED))
        return true
    }

    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {

        val orderId = inputData.getLong(KEY_ORDER_ID, 0)

        try {
            if (orderId == 0L) {
                notifyStatus("Failed wrong order")
                return@withContext Result.failure()
            }
            val lines = repository.getWorkerAllFullLinesWithout(orderId)
            if (lines.isEmpty()) {
                notifyStatus("Order $orderId is empty")
                return@withContext Result.failure()
            }
            val order = lines[0].order
            val tableName = lines[0].tableName
            notifyStatus("Working on table ${tableName}, Order $orderId")

            val random = RandomSpread ()

            sleep (random.getLong(1, 7))

            var done = false
            if (!done) done = processTaken(lines, order, tableName)
            if (!done) done = processBilling(lines, order, tableName)
            if (!done) done = processPayment(lines, order, tableName)
            if (!done) notifyStatus("Nothing done on table ${tableName}, Order $orderId")

            return@withContext Result.success()
        } catch (throwable: Throwable) {
            throwable.printStackTrace()
            return@withContext Result.failure()
        }

    }

    private fun notifyStatus(message: String) {
        repository.createAndSendNotification(NOTIFICATION_NAME, message)
    }

    companion object {
        const val KEY_ORDER_ID = "OrderId"
        private const val NOTIFICATION_NAME = "Dispatcher"
    }

}