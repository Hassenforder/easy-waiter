package fr.uha.hassenforder.easy.waiter.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import fr.uha.hassenforder.easy.android.database.dao.SmartDao
import fr.uha.hassenforder.easy.waiter.dto.FullLineWithOptions
import fr.uha.hassenforder.easy.waiter.dto.FullLineWithoutOptions
import fr.uha.hassenforder.easy.waiter.model.Line
import fr.uha.hassenforder.easy.waiter.model.LineOption
import fr.uha.hassenforder.easy.waiter.model.LineState
import fr.uha.hassenforder.easy.waiter.model.Order
import fr.uha.hassenforder.easy.waiter.model.OrderState
import kotlinx.coroutines.flow.Flow
import java.time.Instant

@Dao
abstract class LineDao : SmartDao<Line>() {

    sealed class LineUpdate (val lineUpdatedDate: Instant = Instant.now()) {
        data class State(val lid : Long, val state : LineState) : LineUpdate()
        data class AssignedTo(val lid : Long, val assignedTo : Long?, val state : LineState = LineState.ASSIGNED) : LineUpdate()
        data class Cancel(val lid : Long, val assignedTo : Long? = null, val state : LineState = LineState.CANCELED) : LineUpdate()
    }

// getters without Options

    @Transaction
    @Query(
        "SELECT " +
            " L.*, C.*, O.*, " +
            " T.tableName AS 'tableName'" +
        " FROM lines AS L " +
            " INNER JOIN categories AS C " +
                " ON L.mealId = C.cid " +
            " INNER JOIN orders AS O " +
                " ON L.orderId = O.oid" +
            " INNER JOIN tables AS T " +
                " ON O.tid = T.tid "
    )
    abstract fun getAllFullLinesWithout(): Flow<List<FullLineWithoutOptions>>

    @Transaction
    @Query(
        "SELECT " +
                " L.*, C.*, O.*, " +
                " T.tableName AS 'tableName'" +
                " FROM lines AS L " +
                " INNER JOIN categories AS C " +
                " ON L.mealId = C.cid " +
                " INNER JOIN orders AS O " +
                " ON L.orderId = O.oid AND O.day == :day" +
                " INNER JOIN tables AS T " +
                " ON O.tid = T.tid "
    )
    abstract fun getAllFullLinesWithoutAt(day : Instant): Flow<List<FullLineWithoutOptions>>

    @Transaction
    @Query(
        "SELECT " +
                " L.*, C.*, O.*, " +
                " T.tableName AS 'tableName'" +
                " FROM lines AS L " +
                " INNER JOIN categories AS C " +
                " ON L.mealId = C.cid " +
                " INNER JOIN orders AS O " +
                " ON L.orderId = O.oid AND O.day == :day" +
                " INNER JOIN tables AS T " +
                " ON O.tid = T.tid " +
                " WHERE L.state = :lineState"
    )
    abstract fun getAllFullLinesWithoutAtInLineState(day : Instant, lineState : LineState): Flow<List<FullLineWithoutOptions>>

    @Transaction
    @Query(
        "SELECT " +
                " L.*, C.*, O.*, " +
                " T.tableName AS 'tableName'" +
                " FROM lines AS L " +
                " INNER JOIN categories AS C " +
                " ON L.mealId = C.cid " +
                " INNER JOIN orders AS O " +
                " ON L.orderId = O.oid AND O.day == :day AND O.orderState = :state " +
                " INNER JOIN tables AS T " +
                " ON O.tid = T.tid "
    )
    abstract fun getAllFullLinesWithoutAtInOrderState(day : Instant, state : OrderState): Flow<List<FullLineWithoutOptions>>

    @Transaction
    @Query(
        "SELECT " +
                " L.*, C.*, O.*, " +
                " T.tableName AS 'tableName'" +
                " FROM lines AS L " +
                " INNER JOIN categories AS C " +
                " ON L.mealId = C.cid " +
                " INNER JOIN orders AS O " +
                " ON L.orderId = O.oid AND O.oid = :orderId" +
                " INNER JOIN tables AS T " +
                " ON O.tid = T.tid "
    )
    abstract fun getFullLinesWithoutForOrder(orderId : Long): Flow<List<FullLineWithoutOptions>>

    @Transaction
    @Query(
        "SELECT " +
                " L.*, C.*, O.*, " +
                " T.tableName AS 'tableName'" +
                " FROM lines AS L " +
                " INNER JOIN categories AS C " +
                " ON L.mealId = C.cid " +
                " INNER JOIN orders AS O " +
                " ON L.orderId = O.oid" +
                " INNER JOIN tables AS T " +
                " ON O.tid = T.tid " +
                " WHERE L.assignedTo = :wid"
    )
    abstract fun getFullLinesWithoutForWorkplace(wid : Long): Flow<List<FullLineWithoutOptions>>

    @Transaction
    @Query(
        "SELECT " +
                " L.*, C.*, O.*, " +
                " T.tableName AS 'tableName'" +
                " FROM lines AS L " +
                " INNER JOIN categories AS C " +
                " ON L.mealId = C.cid " +
                " INNER JOIN orders AS O " +
                " ON L.orderId = O.oid AND O.day == :day" +
                " INNER JOIN tables AS T " +
                " ON O.tid = T.tid " +
                " WHERE L.assignedTo = :wid"
    )
    abstract fun getFullLinesWithoutForWorkplaceAt(wid : Long, day : Instant): Flow<List<FullLineWithoutOptions>>

    @Transaction
    @Query(
        "SELECT " +
                " L.*, C.*, O.*, " +
                " T.tableName AS 'tableName'" +
                " FROM lines AS L " +
                " INNER JOIN categories AS C " +
                " ON L.mealId = C.cid " +
                " INNER JOIN orders AS O " +
                " ON L.orderId = O.oid AND O.day == :day" +
                " INNER JOIN tables AS T " +
                " ON O.tid = T.tid " +
                " WHERE L.assignedTo = :wid AND L.state = :lineState"
    )
    abstract fun getFullLinesWithoutForWorkplaceAtInLineState(wid : Long, day : Instant, lineState : LineState): Flow<List<FullLineWithoutOptions>>

// getters with Options

    @Transaction
    @Query(
        "SELECT " +
                " L.*, C.*, O.*, " +
                " T.tableName AS 'tableName'" +
                " FROM lines AS L " +
                " INNER JOIN categories AS C " +
                " ON L.mealId = C.cid " +
                " INNER JOIN orders AS O " +
                " ON L.orderId = O.oid AND O.oid = :orderId" +
                " INNER JOIN tables AS T " +
                " ON O.tid = T.tid " +
                " WHERE L.state != 'CANCELED' "
    )
    abstract fun getFullLinesWithOptionsForOrder(orderId : Long): Flow<List<FullLineWithOptions>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract fun createOptions(options: List<LineOption>)

    // Synchronous queries dedicated to workers

    @Transaction
    @Query(
        "SELECT " +
                " L.*, C.*, O.*, " +
                " T.tableName AS 'tableName'" +
                " FROM lines AS L " +
                " INNER JOIN categories AS C " +
                " ON L.mealId = C.cid " +
                " INNER JOIN orders AS O " +
                " ON L.orderId = O.oid AND O.oid = :orderId" +
                " INNER JOIN tables AS T " +
                " ON O.tid = T.tid "
    )
    abstract fun getWorkerAllFullLinesWithout(orderId : Long): List<FullLineWithoutOptions>

    @Transaction
    @Query(
        "SELECT " +
                " L.*, C.*, O.*, " +
                " T.tableName AS 'tableName'" +
                " FROM lines AS L " +
                " INNER JOIN categories AS C " +
                " ON L.mealId = C.cid " +
                " INNER JOIN orders AS O " +
                " ON L.orderId = O.oid AND O.oid = :orderId" +
                " INNER JOIN tables AS T " +
                " ON O.tid = T.tid "
    )
    abstract fun getWorkerAllFullLinesWithOptions(orderId : Long): List<FullLineWithOptions>

    @Transaction
    @Query(
        "SELECT " +
                " L.*, C.*, O.*, " +
                " T.tableName AS 'tableName'" +
                " FROM lines AS L " +
                " INNER JOIN categories AS C " +
                " ON L.mealId = C.cid " +
                " INNER JOIN orders AS O " +
                " ON L.orderId = O.oid AND O.oid = :orderId" +
                " INNER JOIN tables AS T " +
                " ON O.tid = T.tid " +
                " WHERE L.assignedTo = :wid "
    )
    abstract fun getWorkerAllFullLinesWithout(orderId : Long, wid : Long): List<FullLineWithoutOptions>

    @Update(entity = Line::class)
    abstract fun update (update : LineUpdate.State)

    @Update(entity = Line::class)
    abstract fun updateAll (update : List<LineUpdate.State>)

    @Update(entity = Line::class)
    abstract fun update (update : LineUpdate.AssignedTo)

    @Update(entity = Line::class)
    abstract fun assignAll (update : List<LineUpdate.AssignedTo>)

    @Update(entity = Line::class)
    abstract fun update (update : LineUpdate.Cancel)

}