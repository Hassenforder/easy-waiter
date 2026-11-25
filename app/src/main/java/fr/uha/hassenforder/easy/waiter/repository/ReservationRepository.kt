package fr.uha.hassenforder.easy.waiter.repository

import fr.uha.hassenforder.easy.waiter.database.dao.ReservationDao
import fr.uha.hassenforder.easy.waiter.database.dao.ReservationDao.ReservationUpdate
import fr.uha.hassenforder.easy.waiter.model.Reservation
import fr.uha.hassenforder.easy.waiter.dto.TableWithReservation
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import java.time.Instant
import java.time.temporal.ChronoUnit

class ReservationRepository (
    private val dispatcher: CoroutineDispatcher,
    private val reservationDao: ReservationDao,
){
    fun getAllReservedTablesAt(day : Instant): Flow<List<TableWithReservation>> {
        return reservationDao.getFilteredReservedTablesAt(day.truncatedTo(ChronoUnit.DAYS))
    }

    fun getOnlyReservedTablesAt(day : Instant): Flow<List<TableWithReservation>> {
        return reservationDao.getOnlyReservedTablesAt(day.truncatedTo(ChronoUnit.DAYS))
    }

    fun getNotReservedTablesAt(day : Instant): Flow<List<TableWithReservation>> {
        return reservationDao.getNotReservedTablesAt(day.truncatedTo(ChronoUnit.DAYS))
    }

    fun getUnfilteredReservedTablesAt(day : Instant): Flow<List<TableWithReservation>> {
        return reservationDao.getAllReservedTablesAt(day.truncatedTo(ChronoUnit.DAYS))
    }

    fun getReservationById(rid: Long) : Flow<TableWithReservation?> {
        return reservationDao.getReservationById(rid)
    }

    suspend fun update (update : ReservationUpdate) {
        when (update) {
            is ReservationUpdate.CustomerName -> reservationDao.update(update)
            is ReservationUpdate.Mode -> reservationDao.update(update)
            is ReservationUpdate.Seats -> reservationDao.update(update)
        }
    }

    suspend fun delete(reservation: Reservation) = withContext(dispatcher) {
        reservationDao.delete(reservation)
    }

    suspend fun create(reservation: Reservation): Long = withContext(dispatcher) {
        return@withContext reservationDao.create(reservation)
    }

}
