package fr.uha.hassenforder.easy.waiter.model

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Ignore
import androidx.room.PrimaryKey
import fr.uha.hassenforder.easy.android.database.model.Timable
import java.time.Instant
import androidx.compose.runtime.Immutable

@Entity(tableName = "lines")
@Immutable
data class Line (
    // Line id
    @PrimaryKey(autoGenerate = true)
    val lid : Long = 0,

    val state : State,
    val assignedTo : Long? = null,

    // Order id
    @ColumnInfo(index=true)
    val orderId : Long,

    // Category id == Meal
    val mealId : Long,

    // the price cumulated with the options
    val lineAmount : Int,

    var lineCreatedDate: Instant? = null,
    var lineUpdatedDate: Instant? = null,
) : Timable {
    @Ignore
    val key = orderId * 1000000 + lid

    enum class State {
        TAKEN,
        ASSIGNED,
        PROCESSING,
        READY,
        DELIVERED,
        CANCELED,
    }

    override fun getCreatedDate(): Instant? {
        return lineCreatedDate
    }

    override fun setCreatedDate(date: Instant) {
        lineCreatedDate = date
    }

    override fun getUpdatedDate(): Instant? {
        return lineUpdatedDate
    }

    override fun setUpdatedDate(date: Instant) {
        lineUpdatedDate = date
    }
}