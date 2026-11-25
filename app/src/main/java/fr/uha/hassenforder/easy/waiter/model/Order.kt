package fr.uha.hassenforder.easy.waiter.model

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import fr.uha.hassenforder.easy.android.database.model.Timable
import java.time.Instant
import androidx.compose.runtime.Immutable

@Entity(tableName = "orders")
@Immutable
data class Order (
    @PrimaryKey(autoGenerate = true)
    val oid : Long = 0,

    @ColumnInfo(index=true)
    val tid : Long,
    val day : Instant,

    val orderState : OrderState,

    val orderAmount : Int,

    var orderCreatedDate: Instant? = null,
    var orderUpdatedDate: Instant? = null,

) : Timable {

    enum class OrderState {
        TAKEN,
        PROCESSING,
        BILLING,
        PAYED,
        CANCELED,
    }

    override fun getCreatedDate(): Instant? {
        return orderCreatedDate
    }

    override fun setCreatedDate(date: Instant) {
        orderCreatedDate = date
    }

    override fun getUpdatedDate(): Instant? {
        return orderUpdatedDate
    }

    override fun setUpdatedDate(date: Instant) {
        orderUpdatedDate = date
    }

}
