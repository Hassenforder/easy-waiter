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
import fr.uha.hassenforder.easy.waiter.model.Category
import fr.uha.hassenforder.easy.waiter.model.Line
import fr.uha.hassenforder.easy.waiter.model.LineState
import fr.uha.hassenforder.easy.waiter.notification.WaiterNotifier
import fr.uha.hassenforder.easy.waiter.repository.WorkerRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.lang.Thread.sleep

@HiltWorker
class WorkplaceWorker @AssistedInject constructor (
    @Assisted appContext: Context,
    @Assisted params: WorkerParameters,
    private val repository: WorkerRepository,
) : CoroutineWorker(appContext, params) {


    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {

        val orderId = inputData.getLong(KEY_ORDER_ID, 0)
        val workplaceId = inputData.getLong(KEY_WORKPLACE, 0)

        try {
            val workplace = repository.getCategoryById(workplaceId)
            if (workplace == null) {
                notifyStatus(workplace, "Unable to retrieve workplace ${workplaceId}")
                return@withContext Result.failure()
            }
            if (orderId == 0L) {
                notifyStatus(workplace, "Unable to process a null orderId")
                return@withContext Result.failure()
            }

            val lines = repository.getWorkerAllFullLinesWithout(orderId, workplaceId)
            if (lines.isEmpty()) {
                notifyStatus(workplace, "Failed to process orderId ${orderId} empty lines")
                return@withContext Result.failure()
            }
            val order = lines[0]
            val random = RandomSpread ()

            sleep (random.getLong(3, 6))

            // Processing not ready yet -> done ASAP
            repository.updateAll(lines.filter { it.getState() == LineState.PROCESSING }.map { LineUpdate.State(it.line.lid, LineState.READY) })

            // Assigned take a little bit time
            val assignedOnly = lines.filter { it.getState() == LineState.ASSIGNED }

            repository.updateAll(assignedOnly.map { LineUpdate.State(it.line.lid, LineState.PROCESSING) })

            sleep (random.getLong(3, 7))

            assignedOnly.forEach {
                sleep (random.getLong(2, 4))
                repository.assignAll(LineUpdate.State(it.line.lid, LineState.READY))
            }

            sleep (random.getLong(2, 4))
            notifyStatus(workplace, "order for table ${order.tableName} is ready")

            return@withContext Result.success()
        } catch (throwable: Throwable) {
            throwable.printStackTrace()
            return@withContext Result.failure()
        }

    }

    private fun notifyStatus(workplace : Category?, message: String) {
        val workplaceName = workplace?.label?.getText(applicationContext) ?: NOTIFICATION_UNKNOWN_NAME
        repository.createAndSendNotification(workplaceName, message)
    }

    companion object {

        const val KEY_ORDER_ID = "OrderId"
        const val KEY_WORKPLACE = "Workplace"

        private const val NOTIFICATION_UNKNOWN_NAME = "Unknown workplace"

        fun enqueue (
            workManager : WorkManager,
            workplaceId : Long,
            orderId : Long,
        ) {
            val data = workDataOf(
                KEY_ORDER_ID to orderId,
                KEY_WORKPLACE to workplaceId,
            )
            val workRequest = OneTimeWorkRequestBuilder<WorkplaceWorker>().setInputData(data).build()
            val continuation = workManager.beginUniqueWork(
                workplaceId.toString(),
                ExistingWorkPolicy.APPEND_OR_REPLACE,
                workRequest
            )
            continuation.enqueue()
        }

    }

}