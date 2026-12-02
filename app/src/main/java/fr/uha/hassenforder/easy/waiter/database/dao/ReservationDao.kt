package fr.uha.hassenforder.easy.waiter.database.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Update
import fr.uha.hassenforder.easy.android.database.dao.SmartDao
import fr.uha.hassenforder.easy.waiter.model.Reservation
import fr.uha.hassenforder.easy.waiter.dto.TableWithReservation
import fr.uha.hassenforder.easy.waiter.model.ReservationMode
import kotlinx.coroutines.flow.Flow
import java.time.Instant

@Dao
abstract class ReservationDao : SmartDao<Reservation>() {

    sealed class ReservationUpdate (val reservationUpdatedDate: Instant = Instant.now()) {
        //    data class ReservationManagementState(val tid : Long, val management: ManagementState) : ReservationUpdateDTO()
        data class Mode(val rid : Long, val mode : ReservationMode) : ReservationUpdate()
        data class CustomerName(val rid : Long, val customerName : String) : ReservationUpdate()
        data class Seats(val rid : Long, val seats : Int) : ReservationUpdate()
    }

    @Query("SELECT T.*, R.* FROM tables AS T " +
            " LEFT JOIN reservations AS R " +
            " ON R.tableId = T.tid AND R.day = :day")
    abstract fun getAllReservedTablesAt(day : Instant): Flow<List<TableWithReservation>>

    @Query("SELECT T.*, R.* FROM tables AS T " +
            " LEFT JOIN reservations AS R " +
            " ON R.tableId = T.tid AND R.day = :day")
    abstract fun getFilteredReservedTablesAt(day : Instant): Flow<List<TableWithReservation>>

    @Query("SELECT T.*, R.* FROM tables AS T " +
            " INNER JOIN reservations AS R " +
            " ON R.tableId = T.tid AND R.day = :day")
    abstract fun getOnlyReservedTablesAt(day : Instant): Flow<List<TableWithReservation>>

    @Query("SELECT T.*, R.* FROM tables AS T " +
            " LEFT JOIN reservations AS R " +
            " ON R.tableId = T.tid AND R.tableId IS NULL AND R.day = :day")
    abstract fun getNotReservedTablesAt(day : Instant): Flow<List<TableWithReservation>>

    @Query("SELECT * FROM reservations AS R" +
            " LEFT JOIN tables AS T " +
            " ON R.tableId = T.tid " +
            " WHERE rid = :rid")
    abstract fun getReservationById(rid: Long): Flow<TableWithReservation>

    @Query("SELECT * FROM reservations WHERE day = :now AND tableId IN (:tables)")
    abstract fun getReservationsForAt(tables: List<Long>, now: Instant): Flow<List<Reservation>>

    @Update(entity = Reservation::class)
    abstract suspend fun update (update: ReservationUpdate.Mode)

    @Update(entity = Reservation::class)
    abstract suspend fun update (update: ReservationUpdate.CustomerName)

    @Update(entity = Reservation::class)
    abstract suspend fun update (update: ReservationUpdate.Seats)

}