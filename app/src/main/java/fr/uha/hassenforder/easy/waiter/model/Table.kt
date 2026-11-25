package fr.uha.hassenforder.easy.waiter.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import fr.uha.hassenforder.easy.android.database.model.ManagementState
import androidx.compose.runtime.Immutable

@Entity(tableName = "tables")
@Immutable
data class Table (
    @PrimaryKey(autoGenerate = true)
    val tid : Long = 0,
    val management: ManagementState,

    val tableName : String,
    val seatCount : Int,
)
