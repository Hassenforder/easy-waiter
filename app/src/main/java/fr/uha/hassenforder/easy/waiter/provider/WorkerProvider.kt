package fr.uha.hassenforder.easy.waiter.provider

import androidx.annotation.WorkerThread
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequest
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkInfo
import androidx.work.WorkManager
import androidx.work.WorkRequest
import androidx.work.workDataOf
import fr.uha.hassenforder.easy.waiter.worker.CashierWorker
import fr.uha.hassenforder.easy.waiter.worker.DispatcherWorker
import fr.uha.hassenforder.easy.waiter.worker.WorkplaceWorker
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

class WorkerProvider (
    private val dispatcher: CoroutineDispatcher,
    private val workManager : WorkManager,
) {

    val jobsInfo : Flow<List<WorkInfo>> =
        workManager.getWorkInfosByTagFlow(APP_NAME)

    private fun buildDispatcher (orderId : Long) : OneTimeWorkRequest {
        val data = workDataOf(
            DispatcherWorker.KEY_ORDER_ID to orderId
        )
        val workRequest = OneTimeWorkRequestBuilder<DispatcherWorker>()
            .addTag(DISPATCHER_NAME)
            .setInputData(data)
            .build()
        return workRequest
    }

    suspend fun startADispatcher (orderId : Long) = withContext(dispatcher) {
        workManager.enqueueUniqueWork(
            DISPATCHER_NAME,
            ExistingWorkPolicy.APPEND,
            buildDispatcher(orderId),
        )
    }

    private fun buildWorkplace (workplaceName : String, workplaceId: Long, orderId : Long) : OneTimeWorkRequest {
        val data = workDataOf(
            WorkplaceWorker.KEY_ORDER_ID to orderId,
            WorkplaceWorker.KEY_WORKPLACE to workplaceId,
        )
        val workRequest = OneTimeWorkRequestBuilder<WorkplaceWorker>()
            .addTag(WORKPLACE_NAME)
            .addTag(workplaceName)
            .setInputData(data)
            .build()
        return workRequest
    }

    fun startAWorkplace(workplaceName : String, workplaceId: Long, orderId: Long) {
        workManager.enqueueUniqueWork(
            WORKPLACE_NAME,
            ExistingWorkPolicy.APPEND,
            buildWorkplace(workplaceName, workplaceId, orderId),
        )
    }

    private fun buildCashier (orderId : Long) : OneTimeWorkRequest {
        val data = workDataOf(
            CashierWorker.KEY_ORDER_ID to orderId
        )
        val workRequest = OneTimeWorkRequestBuilder<CashierWorker>()
            .addTag(CASHIER_NAME)
            .setInputData(data)
            .build()
        return workRequest
    }

    fun startACashier(orderId: Long) {
        workManager.enqueueUniqueWork(
            CASHIER_NAME,
            ExistingWorkPolicy.APPEND,
            buildCashier(orderId),
        )
    }

    @WorkerThread
    suspend fun cancelCycleWallJob (tagName : String) = withContext(dispatcher) {
        workManager.cancelAllWorkByTag(tagName)
    }

    @WorkerThread
    suspend fun cancelAll () = withContext(dispatcher) {
        workManager.cancelAllWork()
    }

    companion object {

        const val APP_NAME = "Waiter"
        const val DISPATCHER_NAME = "Dispatcher"
        const val WORKPLACE_NAME = "Workplace"
        const val CASHIER_NAME = "Cashier"
    }

}