package fr.uha.hassenforder.easy.waiter.repository

import android.content.Context
import androidx.annotation.WorkerThread
import fr.uha.hassenforder.easy.waiter.database.feed.FeedDatabase
import fr.uha.hassenforder.easy.waiter.database.WaiterDatabase
import fr.uha.hassenforder.easy.waiter.provider.WorkerProvider
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext

class SettingsRepository (
    private val dispatcher: CoroutineDispatcher,
    private val context: Context,
    private val db: WaiterDatabase,
    private val workerProvider: WorkerProvider,
){
    val jobsInfo = workerProvider.jobsInfo

    suspend fun populate(mode: Int) = withContext(dispatcher) {
        FeedDatabase(context, db).populate(mode)
    }

    suspend fun clear() = withContext(dispatcher) {
        FeedDatabase(context, db).clear()
    }

    suspend fun populateCategories(mode : Int) = withContext(dispatcher) {
        FeedDatabase(context, db).populateCategories(mode)
    }

    suspend fun populateTables() = withContext(dispatcher) {
        FeedDatabase(context, db).populateTables()
    }

    @WorkerThread
    suspend fun cancelJob () = withContext(dispatcher) {
        workerProvider.cancelCycleWallJob(WorkerProvider.APP_NAME)
    }

    @WorkerThread
    suspend fun cancelAll () = withContext(dispatcher) {
        workerProvider.cancelAll()
    }
}
