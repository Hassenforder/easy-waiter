package fr.uha.hassenforder.easy.waiter.repository

import fr.uha.hassenforder.easy.waiter.database.dao.TableDao
import fr.uha.hassenforder.easy.waiter.database.dao.TableDao.TableUpdate
import fr.uha.hassenforder.easy.waiter.model.Table
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

class TableRepository (
    private val dispatcher: CoroutineDispatcher,
    private val tableDao: TableDao,
){
    fun getAll(): Flow<List<Table>> {
        return tableDao.getAll()
    }

    fun getFiltered(): Flow<List<Table>> {
        return tableDao.getFiltered()
    }

    fun getById(tid: Long) : Flow<Table?> {
        return tableDao.getById(tid)
    }

    suspend fun create(table : Table): Long = withContext(dispatcher) {
        return@withContext tableDao.create(table)
    }

    suspend fun update(update : TableUpdate) = withContext(dispatcher) {
        when (update) {
            is TableUpdate.ManagementState -> tableDao.update(update)
            is TableUpdate.Tablename -> tableDao.update(update)
            is TableUpdate.SeatCount -> tableDao.update(update)
        }
    }

    suspend fun delete(table : Table) = withContext(dispatcher) {
        tableDao.delete(table)
    }

}
