package fr.uha.hassenforder.easy.waiter.worker

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import fr.uha.hassenforder.easy.waiter.database.dao.OrderDao.OrderUpdate
import fr.uha.hassenforder.easy.waiter.dto.FullLineWithOptions
import fr.uha.hassenforder.easy.waiter.model.Line
import fr.uha.hassenforder.easy.waiter.model.LineState
import fr.uha.hassenforder.easy.waiter.model.Order
import fr.uha.hassenforder.easy.waiter.model.OrderState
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
) : CoroutineWorker(appContext, params) {

    private fun getOrder (lines : List<FullLineWithOptions>) : Order? {
        val order = lines[0].order
        if (order.orderState != OrderState.PROCESSING) return null
        return order
    }

    private fun checkOrderIsReadyToBill (lines : List<FullLineWithOptions>) : Boolean {
        val states = lines.groupBy { it.getState() }
        var count = 0
        count += states[LineState.CANCELED]?.size ?: 0
        count += states[LineState.DELIVERED]?.size ?: 0
        return count == lines.size
    }

    private fun processBilling (lines : List<FullLineWithOptions>) {
        val order = getOrder(lines)
        if (order == null) return
        if (! checkOrderIsReadyToBill(lines)) {
            notifyStatus("Pending lines on orderId ${order.oid}")
            return
        }
        val amount = lines.fold (0) { v, m -> v + m.line.lineAmount }
        repository.assignAll(OrderUpdate.Amount(order.oid, amount))
    }

    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {

        val orderId = inputData.getLong(KEY_ORDER_ID, 0)

        try {
            if (orderId == 0L) {
                notifyStatus("Failed wrong orderId")
                return@withContext Result.failure()
            }
            val lines = repository.getWorkerAllFullLinesWithOptions(orderId)
            if (lines.isEmpty()) {
                notifyStatus("Failed orderId $orderId is empty")
                return@withContext Result.failure()
            }
            notifyStatus("Working on orderId $orderId")

            val random = RandomSpread ()

            sleep (random.getLong(1, 7))

            processBilling(lines)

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
        private const val NOTIFICATION_NAME = "Cashier"
    }

}