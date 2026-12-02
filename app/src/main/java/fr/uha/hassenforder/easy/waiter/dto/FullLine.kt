package fr.uha.hassenforder.easy.waiter.dto

import androidx.room.Embedded
import androidx.room.Ignore
import androidx.room.Relation
import fr.uha.hassenforder.easy.android.model.FlexibleText
import fr.uha.hassenforder.easy.waiter.model.Category
import fr.uha.hassenforder.easy.waiter.model.Line
import fr.uha.hassenforder.easy.waiter.model.LineOption
import fr.uha.hassenforder.easy.waiter.model.Order
import java.time.Instant
import androidx.compose.runtime.Immutable
import fr.uha.hassenforder.easy.waiter.model.LineState
import fr.uha.hassenforder.easy.waiter.model.OrderState

class MinimalOrder (
    val oid : Long,
    val day : Instant,
    val orderState : OrderState,
    val amount : Int,
    val tableName : String,
)

class MinimalLine (
    val oid : Long,
    val lid : Long,
    val state : LineState,
    val amount : Int,
    val mealId : Long,
    val meal : FlexibleText,
    val lastUpdate : Instant,
    val options : List<OptionWithMeal>
)

interface IFullLine {
    @Ignore
    fun getOid() : Long
    @Ignore
    fun getLid() : Long
    @Ignore
    fun getState() : LineState
    @Ignore
    fun getMinimalLine() : MinimalLine
    @Ignore
    fun getMinimalOrder() : MinimalOrder
}

@Immutable
class FullLineWithOptions (
    @Embedded
    val line : Line,

    @Embedded
    val meal : Category,

    @Embedded
    val order : Order,

    val tableName : String,

    @Relation(entity = LineOption::class, parentColumn = "lid", entityColumn = "lid")
    val options : List<OptionWithMeal>

) : IFullLine {
    @Ignore
    override fun getOid(): Long {
        return order.oid
    }

    @Ignore
    override fun getLid(): Long {
        return line.lid
    }

    @Ignore
    override fun getState(): LineState {
        return line.state
    }

    @Ignore
    override fun getMinimalLine(): MinimalLine {
        return MinimalLine(order.oid, line.lid, line.state, amount = line.lineAmount, line.mealId, meal.label, line.lineUpdatedDate!!, options)
    }

    @Ignore
    override fun getMinimalOrder(): MinimalOrder {
        return MinimalOrder(order.oid, order.day, order.orderState, order.orderAmount, tableName)
    }

}

@Immutable
class FullLineWithoutOptions (
    @Embedded
    val line : Line,

    @Embedded
    val meal : Category,

    @Embedded
    val order : Order,

    val tableName : String,

) : IFullLine {
    @Ignore
    override fun getOid(): Long {
        return order.oid
    }

    @Ignore
    override fun getLid(): Long {
        return line.lid
    }

    @Ignore
    override fun getState(): LineState {
        return line.state
    }

    @Ignore
    override fun getMinimalLine(): MinimalLine {
        return MinimalLine(order.oid, line.lid, line.state, amount = line.lineAmount, line.mealId, meal.label, line.lineUpdatedDate!!, emptyList())
    }

    @Ignore
    override fun getMinimalOrder(): MinimalOrder {
        return MinimalOrder(order.oid, order.day, order.orderState, order.orderAmount, tableName)
    }
}