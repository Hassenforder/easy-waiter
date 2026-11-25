package fr.uha.hassenforder.easy.waiter.model

import androidx.room.Entity
import androidx.room.Index
import androidx.compose.runtime.Immutable

@Entity(
    tableName = "options",
    indices = [Index("oid"), Index("lid")],
    primaryKeys = ["oid", "lid"],
)
@Immutable
class LineOption (
    // Category id == Option
    val oid : Long,
    val lid : Long,
)
