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
import fr.uha.hassenforder.easy.waiter.database.dao.OrderDao.OrderUpdate
import fr.uha.hassenforder.easy.waiter.dto.FullLineWithOptions
import fr.uha.hassenforder.easy.waiter.model.Line
import fr.uha.hassenforder.easy.waiter.model.Order
import fr.uha.hassenforder.easy.waiter.notification.WaiterNotification
import fr.uha.hassenforder.easy.waiter.repository.WorkerRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.lang.Thread.sleep

@Suppress("SameParameterValue", "unused")
@HiltWorker
class CashierWorker @AssistedInject constructor (
    @Assisted appContext: Context,
    @Assisted params: WorkerParameters,
    private val repository: WorkerRepository,
    private val workManager: WorkManager
) : CoroutineWorker(appContext, params) {

    private fun getOrder (lines : List<FullLineWithOptions>) : Order? {
        val order = lines[0].order
        if (order.orderState != Order.OrderState.PROCESSING) return null
        return order
    }

    private fun checkOrderIsReadyToBill (lines : List<FullLineWithOptions>) : Boolean {
        val states = lines.groupBy { it.getState() }
        var count = 0
        count += states[Line.State.CANCELED]?.size ?: 0
        count += states[Line.State.DELIVERED]?.size ?: 0
        return count == lines.size
    }

    private fun processBilling (lines : List<FullLineWithOptions>) {
        val order = getOrder(lines)
        if (order == null) return
        if (! checkOrderIsReadyToBill(lines)) {
            sendStatusNotification("Cashier", "Pending lines on orderId ${order.oid}")
            return
        }
        val amount = lines.fold (0) { v, m -> v + m.line.lineAmount }
        repository.assignAll(OrderUpdate.Amount(order.oid, amount))
    }

    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {

        val orderId = inputData.getLong(KEY_ORDER_ID, 0)

        try {
            if (orderId == 0L) {
                sendStatusNotification("Cashier", "Failed wrong orderId")
                return@withContext Result.failure()
            }
            val lines = repository.getWorkerAllFullLinesWithOptions(orderId)
            if (lines.isEmpty()) {
                sendStatusNotification("Cashier", "Failed orderId $orderId is empty")
                return@withContext Result.failure()
            }
            sendStatusNotification("Cashier", "Working on orderId $orderId")

            val random = RandomSpread ()

            sleep (random.getLong(1, 7))

            processBilling(lines)

            return@withContext Result.success()
        } catch (throwable: Throwable) {
            throwable.printStackTrace()
            return@withContext Result.failure()
        }

    }

    private fun sendStatusNotification(purpose : String, message: String) {
        WaiterNotification(applicationContext).createAndSendNotification(purpose, message)
    }

    companion object {

        private const val KEY_ORDER_ID = "OrderId"
        private const val WORKPLACE_NAME = "Cashier"

        fun enqueue (workManager : WorkManager, orderId : Long) {
            val data = workDataOf(KEY_ORDER_ID to orderId)
            val workRequest = OneTimeWorkRequestBuilder<CashierWorker>().setInputData(data).build()
            val continuation = workManager.beginUniqueWork(
                WORKPLACE_NAME,
                ExistingWorkPolicy.REPLACE,
                workRequest
            )
            continuation.enqueue()
        }

    }

}