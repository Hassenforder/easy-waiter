package fr.uha.hassenforder.easy.waiter.worker

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import fr.uha.hassenforder.easy.waiter.database.dao.LineDao.LineUpdate
import fr.uha.hassenforder.easy.waiter.database.dao.OrderDao.OrderUpdate
import fr.uha.hassenforder.easy.waiter.dto.IFullLine
import fr.uha.hassenforder.easy.waiter.model.Line
import fr.uha.hassenforder.easy.waiter.model.Order
import fr.uha.hassenforder.easy.waiter.notification.WaiterNotification
import fr.uha.hassenforder.easy.waiter.repository.WorkerRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.lang.Thread.sleep

@HiltWorker
class DispatcherWorker @AssistedInject constructor (
    @Assisted appContext: Context,
    @Assisted params: WorkerParameters,
    private val repository: WorkerRepository,
    private val workManager: WorkManager
) : CoroutineWorker(appContext, params) {

    @Suppress("unused")
    private fun processTaken (lines : List<IFullLine>, order : Order, tableName : String) : Boolean {

        var todo = false
        if (order.orderState == Order.OrderState.TAKEN) {
            repository.assignAll(OrderUpdate.State(order.oid, Order.OrderState.PROCESSING))
            todo = true
        }

        val takenOnly = lines.filter { it.getState() == Line.State.TAKEN }

        val mealBindings = repository.getMealWorkerBindings(takenOnly.map { it.getMinimalLine().mealId })

        val workplaces = mealBindings.values.associateBy { it.cid }

        workplaces.values.forEach { workplace ->
            val toProcess = takenOnly.filter { workplace.cid == mealBindings[it.getMinimalLine().mealId]?.cid }
            if (toProcess.isNotEmpty()) {
                repository.assignAll(toProcess.map { LineUpdate.AssignedTo(it.getMinimalLine().lid, workplace.cid) })
                todo = true
                WorkplaceWorker.enqueue(
                    workManager,
                    workplace.cid,
                    order.oid
                )
            }
        }
        return todo
    }

    @Suppress("unused")
    private fun processBilling (lines : List<IFullLine>, order : Order, tableName : String) : Boolean {
        if (order.orderState != Order.OrderState.PROCESSING) return false
        val states = lines.groupBy { it.getState() }
        val trouble = states.keys.filter { it != Line.State.CANCELED && it != Line.State.DELIVERED}
        return if (trouble.isNotEmpty()) {
            sendStatusNotification("Dispatcher", "Pending lines on table ${tableName}, order ${order.oid}")
            false
        } else {
            CashierWorker.enqueue(workManager, order.oid)
            true
        }
    }

    @Suppress("unused")
    private fun processPayment (lines : List<IFullLine>, order : Order, tableName : String) : Boolean {
        if (order.orderState != Order.OrderState.BILLING) return false
        repository.assignAll(OrderUpdate.State(order.oid, orderState = Order.OrderState.PAYED))
        return true
    }

    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {

        val orderId = inputData.getLong(KEY_ORDER_ID, 0)

        try {
            if (orderId == 0L) {
                sendStatusNotification("Dispatcher", "Failed wrong order")
                return@withContext Result.failure()
            }
            val lines = repository.getWorkerAllFullLinesWithout(orderId)
            if (lines.isEmpty()) {
                sendStatusNotification("Dispatcher", "Order $orderId is empty")
                return@withContext Result.failure()
            }
            val order = lines[0].order
            val tableName = lines[0].tableName
            sendStatusNotification("Dispatcher", "Working on table ${tableName}, Order $orderId")

            val random = RandomSpread ()

            sleep (random.getLong(1, 7))

            var done = false
            if (!done) done = processTaken(lines, order, tableName)
            if (!done) done = processBilling(lines, order, tableName)
            if (!done) done = processPayment(lines, order, tableName)
            if (!done) sendStatusNotification("Dispatcher", "Nothing done on table ${tableName}, Order $orderId")

            return@withContext Result.success()
        } catch (throwable: Throwable) {
            throwable.printStackTrace()
            return@withContext Result.failure()
        }

    }

    @Suppress("SameParameterValue")
    private fun sendStatusNotification(purpose : String, message: String) {
        WaiterNotification(applicationContext).createAndSendNotification(purpose, message)
    }

    companion object {

        private const val KEY_ORDER_ID = "OrderId"
        private const val WORKPLACE_NAME = "Dispatcher"

        fun enqueue (workManager : WorkManager, orderId : Long) {
            val data = workDataOf(KEY_ORDER_ID to orderId)
            val workRequest = OneTimeWorkRequestBuilder<DispatcherWorker>().setInputData(data).build()
            val continuation = workManager.beginUniqueWork(
                WORKPLACE_NAME,
                ExistingWorkPolicy.REPLACE,
                workRequest
            )
            continuation.enqueue()
        }

    }

}