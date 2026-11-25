package fr.uha.hassenforder.easy.waiter.model

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import fr.uha.hassenforder.easy.android.database.model.Timable
import fr.uha.hassenforder.easy.android.ui.UIConverter
import java.time.Instant
import androidx.compose.runtime.Immutable

@Entity(tableName = "reservations")
@Immutable
data class Reservation (
    @PrimaryKey(autoGenerate = true)
    val rid : Long = 0,

    @ColumnInfo(index=true)
    val tableId : Long,
    val mode : Mode,
    val customerName : String,
    val day : Instant,
    val seats : Int,
    var reservationCreatedDate: Instant? = null,
    var reservationUpdatedDate: Instant? = null,
) : Timable {

    enum class Mode {
        NOT,
        BY_MAIL,
        BY_FORM,
        BY_PHONE,
        BY_TEXT,
        INPLACE,
        CANCELED,
        ;
        companion object {
            val allowed: Array<Mode> = arrayOf(INPLACE, BY_MAIL, BY_FORM, BY_PHONE, BY_TEXT)
        }
    }

    override fun getCreatedDate(): Instant? {
        return reservationCreatedDate
    }

    override fun setCreatedDate(date: Instant) {
        reservationCreatedDate = date
    }

    override fun getUpdatedDate(): Instant? {
        return reservationUpdatedDate
    }

    override fun setUpdatedDate(date: Instant) {
        reservationUpdatedDate = date
    }

    override fun toString(): String {
        val result = StringBuilder()
        result.append(rid)
        result.append(" : ")
        result.append(tableId)
        result.append(", ")
        result.append(mode.name.lowercase())
        result.append(", ")
        result.append(" @ ")
        result.append(UIConverter.convert(day))
        result.append(" #")
        result.append(seats)
        return result.toString()
    }
}
