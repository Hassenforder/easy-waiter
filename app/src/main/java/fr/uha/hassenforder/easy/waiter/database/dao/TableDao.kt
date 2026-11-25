package fr.uha.hassenforder.easy.waiter.database.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import fr.uha.hassenforder.easy.waiter.model.Table
import fr.uha.hassenforder.easy.waiter.dto.TableWithReservation
import kotlinx.coroutines.flow.Flow
import java.time.Instant

@Dao
abstract class TableDao {

    sealed class TableUpdate {
        data class ManagementState(val tid : Long, val management: fr.uha.hassenforder.easy.android.database.model.ManagementState) : TableUpdate()
        data class Tablename(val tid : Long, val tableName: String) : TableUpdate()
        data class SeatCount(val tid : Long, val seatCount: Int) : TableUpdate()
    }

    @Query("SELECT * FROM tables ")
    abstract fun getAll(): Flow<List<Table>>

    @Query("SELECT * FROM tables WHERE management = 'VALID' OR management = 'INVALID' ")
    abstract fun getFiltered(): Flow<List<Table>>

    @Transaction
    @Query("SELECT * FROM tables T JOIN reservations R ON R.tableId = T.tid WHERE R.day = :now")
    abstract fun getTablesAndReservationsAt(now: Instant) : Flow<List<TableWithReservation>>

    @Query("SELECT * FROM tables WHERE tid = :tid")
    abstract fun getById(tid: Long): Flow<Table?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract fun insert(table : Table)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    abstract suspend fun create(table : Table): Long

    @Update(entity = Table::class)
    abstract suspend fun update(table : TableUpdate.ManagementState)

    @Update(entity = Table::class)
    abstract suspend fun update(table : TableUpdate.Tablename)

    @Update(entity = Table::class)
    abstract suspend fun update(table : TableUpdate.SeatCount)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract suspend fun upsert(table : Table): Long

    @Delete
    abstract suspend fun delete(table : Table)

}