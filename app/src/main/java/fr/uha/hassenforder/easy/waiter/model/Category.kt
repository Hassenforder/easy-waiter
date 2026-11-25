package fr.uha.hassenforder.easy.waiter.model

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.PrimaryKey
import fr.uha.hassenforder.easy.android.database.model.ManagementState
import fr.uha.hassenforder.easy.android.model.FlexibleText
import androidx.compose.runtime.Immutable

@Entity(tableName = "categories")
@Immutable
data class Category (
    @PrimaryKey(autoGenerate = true)
    val cid : Long = 0,
    val management: ManagementState,

    val hidden : Boolean = false,

    /*
     * two kinds of categories :
     * with a label and with price = 0 it is just a common one
     * with an empty label but with a price <> 0 it is a price
     */
    @Embedded
    val label : FlexibleText = FlexibleText(),
    val price : Int = 0,
)
