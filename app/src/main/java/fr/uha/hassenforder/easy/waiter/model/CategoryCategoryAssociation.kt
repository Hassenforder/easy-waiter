package fr.uha.hassenforder.easy.waiter.model

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.ForeignKey.Companion.CASCADE
import androidx.room.Ignore
import androidx.room.Index
import androidx.compose.runtime.Immutable

enum class CCAType {
    ROOT,
    SUB_MENU,
    OPTION_YES,
    OPTION_NO,
    BELONGS,
    WORKPLACE,
    PRICE,
    ;

    companion object {
        val allowed: Array<CCAType> = arrayOf(
            SUB_MENU,
            OPTION_YES, OPTION_NO,
            BELONGS,
            WORKPLACE,
            PRICE,
        )
    }
}

@Entity(
    tableName = "ccas",
    indices = [Index("cid"), Index("rid")],
    primaryKeys = ["cid", "rid"],
    foreignKeys = [
        ForeignKey(
            onDelete = CASCADE,
            entity = Category::class,
            parentColumns = [ "cid" ],
            childColumns = [ "rid" ]
        )
    ]
)
@Immutable
data class CategoryCategoryAssociation (
    val cid: Long,
    val rid: Long,
    val type : CCAType,
) {
    @Ignore
    val key: Long = cid * 1000000 + rid
}



