package fr.uha.hassenforder.easy.waiter.ui.line

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemColors
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import fr.uha.hassenforder.easy.android.icons.VerticalBar
import fr.uha.hassenforder.easy.android.icons.filled.TriangleDown
import fr.uha.hassenforder.easy.android.icons.filled.TriangleRight
import fr.uha.hassenforder.easy.android.ui.UIConverter
import fr.uha.hassenforder.easy.android.ui.UIConverter.convertDuration
import fr.uha.hassenforder.easy.android.ui.field.text.Text
import fr.uha.hassenforder.easy.android.ui.lazy.SwipeableItem
import fr.uha.hassenforder.easy.android.ui.lazy.animatedItems
import fr.uha.hassenforder.easy.waiter.R
import fr.uha.hassenforder.easy.waiter.model.CCAType
import fr.uha.hassenforder.easy.waiter.dto.IFullLine
import fr.uha.hassenforder.easy.waiter.model.Line
import fr.uha.hassenforder.easy.waiter.dto.MinimalLine
import fr.uha.hassenforder.easy.waiter.dto.MinimalOrder
import fr.uha.hassenforder.easy.waiter.model.Order
import java.time.Duration
import java.time.Instant

data class ListLinesProperties(
    var initial : Initial = Initial.INITIAL_CLOSED,
) {
    enum class Initial {
//        STAY_CLOSED,
//        STAY_OPENED,
        INITIAL_CLOSED,
        INITIAL_OPENED,
        ;

        fun isExpanded (inList : Boolean) : Boolean {
            return when (this) {
//            STAY_CLOSED -> false
//            STAY_OPENED -> true
            INITIAL_CLOSED -> inList
            INITIAL_OPENED -> ! inList
            }
        }

    }
}

private sealed class Item {
    data class LineItem (val line : MinimalLine, val original : IFullLine) : Item()
    data class OrderItem (val order : MinimalOrder, val original : IFullLine) : Item()
}

private fun buildListItem (lines : List<IFullLine>, initial: ListLinesProperties.Initial, expendedOrders : List<Long>) : List<Item> {
    val items = mutableListOf<Item>()
    lines.groupBy ({ it.getOid() }, { it }).forEach { (oid, lines) ->
        val order = lines[0].getMinimalOrder()
        items.add(Item.OrderItem(order, lines[0]))
        if (initial.isExpanded(expendedOrders.contains(oid))) {
            items.addAll(lines.map { Item.LineItem(it.getMinimalLine(), it) } )
        }
    }
    return items
}

@Composable
fun ListLinesScreen(
    lines : List<IFullLine>,
    day : Instant,
    properties: ListLinesProperties, //= ListLinesProperties(),
    onCancelLine : ((IFullLine) -> Unit)? = null,
    onProcessLines : ((Long, List<IFullLine>) -> Unit)? = null,
) {
    val scrollState = rememberLazyListState()
    val expendedOrders = remember { mutableStateListOf<Long>() }
    val items = buildListItem(lines, properties.initial, expendedOrders)
//    val items = remember { derivedStateOf { buildListItem(lines, properties.initial, expendedOrders) } }
    LazyColumn(state = scrollState) {
        animatedItems(
            items,
            scrollState,
        ) { item, backgroundColor ->
            when (item) {
            is Item.LineItem -> {
                val isCancelable = onCancelLine != null && item.line.state == Line.State.TAKEN
                SwipeableItem(
                    allowDelete = { isCancelable },
                    onDelete = { if (onCancelLine != null) onCancelLine(item.original) },
                ) {
                    LineItem(item.line, isCancelable, day, backgroundColor)
                }
            }
            is Item.OrderItem -> {
                    val orderId = item.order.oid
                    val nextState = if (onProcessLines != null) {
                        when (item.order.orderState) {
                        Order.OrderState.TAKEN -> Order.OrderState.PROCESSING.ordinal
                        Order.OrderState.PROCESSING -> Order.OrderState.BILLING.ordinal
                        Order.OrderState.BILLING -> Order.OrderState.PAYED.ordinal
                        Order.OrderState.PAYED -> null
                        Order.OrderState.CANCELED -> null
                        }
                    } else null
                    val isExpanded = properties.initial.isExpanded(expendedOrders.contains(orderId))
                    SwipeableItem(
                        allowEdit = { onProcessLines != null },
                        onEdit = { if (onProcessLines != null) onProcessLines(orderId, lines.filter { it.getOid() == orderId }) },
                    ) {
                        Column {
                            HorizontalDivider(color = MaterialTheme.colorScheme.onBackground)
                            OrderItem(item.order, nextState, day, isExpanded, { if (expendedOrders.contains(orderId)) expendedOrders.remove(orderId) else expendedOrders.add(orderId) }, backgroundColor)
                            HorizontalDivider(color = MaterialTheme.colorScheme.onBackground)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun OrderItem (
    order : MinimalOrder,
    nextState : Int?,
    day : Instant,
    isExpanded : Boolean,
    toggle : () -> Unit,
    backgroundColor : Color,
) {
    val colors: ListItemColors = ListItemDefaults.colors(
        containerColor = backgroundColor
    )
    ListItem(
        modifier = Modifier.fillMaxWidth(),
        leadingContent = {
            IconButton(onClick = { toggle() }) {
                Icon(imageVector = if(isExpanded) Icons.Filled.TriangleDown else Icons.Filled.TriangleRight, contentDescription = "")
            }
        },
        supportingContent = {
            Row (verticalAlignment = Alignment.CenterVertically) {
                Text(UIConverter.convert(order.day), modifier = Modifier.weight(1.0F))
                Text(stringArrayResource(id = R.array.order_state)[order.orderState.ordinal])
                if (nextState != null) {
                    Icon(imageVector = Icons.AutoMirrored.Outlined.ArrowForward, contentDescription = null, modifier = Modifier.height(14.dp))
                    Text(stringArrayResource(id = R.array.order_state)[nextState], modifier = Modifier.padding(start = 4.dp))
                }
            }
        },
        content = {
            Row {
                Text(stringResource(id = R.string.table), modifier = Modifier.padding(end = 4.dp), fontSize = 20.sp)
                Text(text = order.tableName, modifier = Modifier.weight(1.0F), fontSize = 20.sp)
                if (order.amount != 0) {
                    Text(
                        stringResource(R.string.amount, order.amount / 100.0F),
                        fontSize = 20.sp
                    )
                }
            }
        },
    )
}

@Composable
private fun LineItem (
    line: MinimalLine,
    isCancelable : Boolean,
    day : Instant,
    backgroundColor : Color,
) {
    val colors : ListItemColors = ListItemDefaults.colors(
        containerColor = backgroundColor
    )
    ListItem(
        modifier = Modifier.fillMaxWidth(),
        leadingContent = {
            Icon(imageVector = Icons.VerticalBar, contentDescription = null)
        },
        supportingContent = {
            Column {
                Row {
                    line.options.forEach {
                        val option = when (it.meal.association.type) {
                            CCAType.OPTION_YES -> "+"
                            CCAType.OPTION_NO -> "-"
                            else -> ""
                        }
                        Text (text = option)
                        Text (value = it.meal.category.label, modifier = Modifier.padding(horizontal = 4.dp))
                    }
                }
                Duration.between(line.lastUpdate, day)
                Row {
                    Text(stringArrayResource(id = R.array.line_state)[line.state.ordinal])
                    Text(stringResource(id = R.string.since), modifier = Modifier.padding(horizontal = 4.dp))
                    Text(convertDuration(line.lastUpdate, day), modifier = Modifier.weight(1.0F))
                    if (isCancelable) {
                        Icon(imageVector = Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = null, modifier = Modifier.height(14.dp))
                        Text(stringResource(id = R.string.cancelable), modifier = Modifier.padding(start = 4.dp))
                    }
                }
            }
        },
        colors = colors,
        content = {
            Row {
                Text(value = line.meal, fontSize = 20.sp, modifier = Modifier.weight(1.0F))
                if (line.amount != 0) {
                    Text(
                        stringResource(R.string.amount, line.amount / 100.0F),
                        fontSize = 20.sp
                    )
                }
            }
        },
    )
}
