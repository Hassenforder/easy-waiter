package fr.uha.hassenforder.easy.waiter.database.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Update
import fr.uha.hassenforder.easy.android.database.dao.SmartDao
import fr.uha.hassenforder.easy.waiter.model.Order
import fr.uha.hassenforder.easy.waiter.model.OrderState
import kotlinx.coroutines.flow.Flow
import java.time.Instant

@Dao
abstract class OrderDao : SmartDao<Order>() {

    sealed class OrderUpdate (val orderUpdatedDate: Instant = Instant.now()) {
        data class State(val oid : Long, val orderState : OrderState) : OrderUpdate()
        data class Amount(val oid : Long, val orderAmount : Int, val orderState : OrderState = OrderState.BILLING) : OrderUpdate()
    }

    @Query("SELECT * FROM orders WHERE tid = :tid AND day >= :now ORDER BY day DESC ")
    abstract fun getOrdersForAt(tid: Long, now: Instant): Flow<List<Order>>

    @Update(entity = Order::class)
    abstract fun update(update : OrderUpdate.State)

    @Update(entity = Order::class)
    abstract fun update(update : OrderUpdate.Amount)

}