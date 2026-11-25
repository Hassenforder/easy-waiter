package fr.uha.hassenforder.easy.waiter.ui.reservations

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemColors
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import fr.uha.hassenforder.easy.android.ui.UIConverter
import fr.uha.hassenforder.easy.android.ui.DecoratorProperties
import fr.uha.hassenforder.easy.android.ui.screen.StateScreen
import fr.uha.hassenforder.easy.android.ui.app.AppMenuEntry
import fr.uha.hassenforder.easy.android.ui.app.AppTopBar
import fr.uha.hassenforder.easy.android.ui.app.appMenuEntriesBuilder
import fr.uha.hassenforder.easy.android.ui.field.date.ActionOneDayLess
import fr.uha.hassenforder.easy.android.ui.field.date.ActionOneDayMore
import fr.uha.hassenforder.easy.android.ui.field.date.OutlinedInstantField
import fr.uha.hassenforder.easy.android.ui.lazy.SwipeableItem
import fr.uha.hassenforder.easy.android.ui.lazy.animatedItems
import fr.uha.hassenforder.easy.waiter.R
import fr.uha.hassenforder.easy.waiter.dto.TableWithReservation
import fr.uha.hassenforder.easy.waiter.ui.order.ListOrdersListTablesViewModel

@Composable
fun ListReservationsScreen(
    vm: ListReservationsViewModel = hiltViewModel(),
) {
    val uiState by vm.uiState.collectAsStateWithLifecycle()
    val defaultDocumentName = stringResource(id = R.string.title_reservations)

    LaunchedEffect(Unit) {
        vm.titleBuilder.setScreenNameId(sid = R.string.title_list)
        vm.titleBuilder.setDefaultDocumentName(defaultDocumentName)
    }

    StateScreen(uiState) {
        SuccessListScreen(it, { vm.send(it) })
    }

}

@Composable
private fun SuccessListScreen(
    uiState : ListReservationsViewModel.UIState,
    send: (ListReservationsViewModel.UIEvent) -> Unit,
) {
    val menuEntries = appMenuEntriesBuilder(
        selected = uiState.kind,
        itemValues = ListReservationsViewModel.Kind.entries.toTypedArray(),
        itemLabels = stringArrayResource(R.array.table_long_state),
        onChange = { send(ListReservationsViewModel.UIEvent.OnKindChanged(it)) }
    )

    Scaffold(
        topBar = { AppTopBar(uiTitle = uiState.uiTitle, { send(ListReservationsViewModel.UIEvent.OnBack) }, menuEntries) },
    ) { innerPadding ->
        Column(
            modifier = Modifier.padding(innerPadding)
        ) {
            OutlinedInstantField(
                value = uiState.nowDay,
                onValueChange = { send(ListReservationsViewModel.UIEvent.OnNowDayChanged(it)) },
                decorator = DecoratorProperties(
                    labelId = R.string.now_in_day,
                    hintId = R.string.order_hint_nowday,
                ),
                trailing = {
                    ActionOneDayLess()
                    ActionOneDayMore()
                }
            )
            val scrollState = rememberLazyListState()
            LazyColumn(state = scrollState) {
                animatedItems(
                    uiState.reservations,
                    scrollState,
                    key = { table -> table.table.tid }
                ) { item, backgroundColor ->
                    HorizontalDivider(color = MaterialTheme.colorScheme.onBackground)
                    SwipeableItem(
                        allowDelete = { item.reservation != null },
                        onDelete = { send ( ListReservationsViewModel.UIEvent.OnDelete(item.reservation!!)) },
                        onEdit = {
                            if (item.reservation == null ) {
                                send ( ListReservationsViewModel.UIEvent.OnCreate(tableId = item.table.tid, day=uiState.nowDay))
                            } else {
                                send ( ListReservationsViewModel.UIEvent.OnEdit(item.reservation.rid))
                            }
                        },
                    ) {
                        TableItem(item, backgroundColor)
                    }
                }
            }
        }
    }
}

@Composable
private fun TableItem (
    table: TableWithReservation,
    backgroundColor : Color,
) {
    val colors : ListItemColors = ListItemDefaults.colors(
        containerColor = backgroundColor
    )
    ListItem(
        modifier = Modifier.fillMaxWidth(),
        supportingContent = {
            if (table.reservation != null) {
                val reservation = table.reservation
                Text(stringResource(id = R.string.reserved_by, reservation.mode.name.lowercase(), reservation.customerName, UIConverter.convert(reservation.day), reservation.seats))
            } else {
                Text(stringResource(id = R.string.reserved_not))
            }
        },
        colors = colors,
        content = {
            Row (
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(table.table.tableName)
                Text(pluralStringResource(id = R.plurals.seats, table.table.seatCount, table.table.seatCount))
            }
        },
    )
}
