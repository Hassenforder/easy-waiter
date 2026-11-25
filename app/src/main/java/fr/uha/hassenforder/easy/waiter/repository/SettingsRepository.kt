package fr.uha.hassenforder.easy.waiter.repository

import android.content.Context
import fr.uha.hassenforder.easy.waiter.database.feed.FeedDatabase
import fr.uha.hassenforder.easy.waiter.database.WaiterDatabase
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext

class SettingsRepository (
    private val dispatcher: CoroutineDispatcher,
    private val context: Context,
    private val db: WaiterDatabase,
){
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

}
