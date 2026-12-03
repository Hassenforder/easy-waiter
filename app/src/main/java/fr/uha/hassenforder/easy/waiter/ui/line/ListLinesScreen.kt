package fr.uha.hassenforder.easy.waiter.ui.line

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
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
import fr.uha.hassenforder.easy.android.ui.lazy.animatedItems
import fr.uha.hassenforder.easy.waiter.R
import fr.uha.hassenforder.easy.waiter.model.CCAType
import fr.uha.hassenforder.easy.waiter.dto.IFullLine
import fr.uha.hassenforder.easy.waiter.dto.MinimalLine
import fr.uha.hassenforder.easy.waiter.dto.MinimalOrder
import fr.uha.hassenforder.easy.waiter.model.LineState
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
    onProcessOrder : ((Long, List<IFullLine>) -> Unit)? = null,
) {
    val scrollState = rememberLazyListState()
    val expandedOrders = remember { mutableStateListOf<Long>() }
    val items = buildListItem(lines, properties.initial, expandedOrders)
    LazyColumn(state = scrollState) {
        animatedItems(
            items,
            scrollState,
        ) { item, backgroundColor ->
            when (item) {
            is Item.LineItem -> {
                    val isCancelable = onCancelLine != null && item.line.state == LineState.TAKEN
                    LineItem(item.line,  day, isCancelable, onCancel = { onCancelLine?.invoke (item.original) }, backgroundColor)
                }
            is Item.OrderItem -> {
                    val orderId = item.order.oid
                    val isExpanded = properties.initial.isExpanded(expandedOrders.contains(orderId))
                    val isProcessable = onProcessOrder != null && item.order.orderState.nextState() != null
                    Column {
                        HorizontalDivider(color = MaterialTheme.colorScheme.onBackground)
                        OrderItem(
                            order = item.order,
                            day = day,
                            isExpanded = isExpanded,
                            onToggleExpansion = { if (expandedOrders.contains(orderId)) expandedOrders.remove(orderId) else expandedOrders.add(orderId) },
                            isProcessable = isProcessable,
                            onProcess = { onProcessOrder?.invoke(orderId, lines.filter { it.getOid() == orderId }) },
                            backgroundColor = backgroundColor
                        )
                        HorizontalDivider(color = MaterialTheme.colorScheme.onBackground)
                    }
                }
            }
        }
    }
}

@Composable
private fun OrderItem (
    order : MinimalOrder,
    day : Instant,
    isExpanded : Boolean,
    onToggleExpansion : () -> Unit,
    isProcessable : Boolean,
    onProcess : (() -> Unit)?,
    backgroundColor : Color,
) {
    val colors: ListItemColors = ListItemDefaults.colors(
        containerColor = backgroundColor
    )
    ListItem(
        modifier = Modifier.fillMaxWidth(),
        leadingContent = {
            IconButton(onClick = onToggleExpansion) {
                Icon(imageVector = if(isExpanded) Icons.Filled.TriangleDown else Icons.Filled.TriangleRight, contentDescription = "")
            }
        },
        trailingContent = {
            val nextState = order.orderState.nextState()
            Column (
                horizontalAlignment = Alignment.End,
            ) {
                Row (
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (order.amount != 0) {
                        AmountCentText(order.amount)
                    }
                    if (onProcess != null) {
                        IconButton(
                            onClick = onProcess,
                            enabled = isProcessable,
                            colors = IconButtonDefaults.filledIconButtonColors(
                                containerColor = Color(0xFF80FF80),
                                contentColor = Color.White
                            )
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Check,
                                contentDescription = null,
                                //                            modifier = Modifier.clickable(onClick = onProcess),
                                //                            tint = Color.Green
                            )
                        }
                    }
                }
                if (nextState != null) {
                    Row (
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(stringArrayResource(id = R.array.order_state)[order.orderState.ordinal])
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.ArrowForward,
                            contentDescription = null,
                            modifier = Modifier.height(14.dp)
                        )
                        Text(stringArrayResource(id = R.array.order_state)[nextState.ordinal])
                    }
                } else {
                    Text(stringArrayResource(id = R.array.order_state)[order.orderState.ordinal])
                }
            }
        },
        supportingContent = {
            Text(UIConverter.convert(order.day))
        },
        content = {
            Row {
                Text(stringResource(id = R.string.table), modifier = Modifier.padding(end = 4.dp), fontSize = 20.sp)
                Text(text = order.tableName, modifier = Modifier.weight(1.0F), fontSize = 20.sp)
            }
        },
    )
}

@Composable
private fun LineItem (
    line: MinimalLine,
    day : Instant,
    isCancelable : Boolean,
    onCancel : (() -> Unit)?,
    backgroundColor : Color,
) {
    val colors : ListItemColors = ListItemDefaults.colors(
        containerColor = backgroundColor
    )
    ListItem(
        modifier = Modifier.fillMaxWidth(),
        leadingContent = {
            Icon(imageVector = Icons.Filled.TriangleRight, contentDescription = null)
        },
        trailingContent = {
            Row (
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (line.amount != 0) {
                    AmountCentText (line.amount)
                }
                if (onCancel != null) {
                    IconButton(
                        onClick = onCancel,
                        enabled = isCancelable,
                        colors = IconButtonDefaults.filledIconButtonColors(
                            containerColor = Color(0xFFFF8080),
                            contentColor = Color.White
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Delete,
                            contentDescription = null,
//                            modifier = Modifier.clickable(onClick = onCancel),
//                            tint = Color.Red
                        )
                    }
                }
            }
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
                }
            }
        },
        colors = colors,
        content = {
            Text(value = line.meal, fontSize = 20.sp)
        },
    )
}

@Composable
fun AmountCentText (amount : Int) {
    Text(
        stringResource(R.string.amount, amount / 100.0F),
        fontSize = 20.sp
    )
}