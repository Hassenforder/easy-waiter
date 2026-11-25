package fr.uha.hassenforder.easy.waiter.ui.table

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import fr.uha.hassenforder.easy.android.database.model.ListMode
import fr.uha.hassenforder.easy.android.ui.field.management.ManagementStateText
import fr.uha.hassenforder.easy.android.ui.screen.StateScreen
import fr.uha.hassenforder.easy.android.ui.app.AppTopBar
import fr.uha.hassenforder.easy.android.ui.lazy.SwipeableItem
import fr.uha.hassenforder.easy.android.ui.lazy.animatedItems
import fr.uha.hassenforder.easy.android.ui.field.management.managementListModeMenuEntries
import fr.uha.hassenforder.easy.waiter.R
import fr.uha.hassenforder.easy.waiter.model.Table

@Composable
fun ListTablesScreen(
    vm: ListTablesViewModel = hiltViewModel(),
) {
    val uiState by vm.uiState.collectAsStateWithLifecycle()
    val defaultDocumentName = stringResource(id = R.string.title_tables)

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
    uiState: ListTablesViewModel.UIState,
    send: (ListTablesViewModel.UIEvent) -> Unit,
) {
    val menuEntries = managementListModeMenuEntries(
        uiState.listMode,
        { send(ListTablesViewModel.UIEvent.OnList(it)) }
    )
    val scrollState = rememberLazyListState()
    Scaffold(
        topBar = { AppTopBar( uiState.uiTitle, { send(ListTablesViewModel.UIEvent.OnBack) }, menuEntries ) },
        floatingActionButton = {
            FloatingActionButton(onClick = { send(ListTablesViewModel.UIEvent.OnCreate) }) {
                Icon(Icons.Filled.Add, contentDescription = "create")
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier.padding(innerPadding),
            state = scrollState
        ) {
            animatedItems(
                uiState.tables,
                scrollState,
                key = { table -> table.tid }
            ) { item, backgroundColor ->
                HorizontalDivider(color = MaterialTheme.colorScheme.onBackground)
                SwipeableItem(
                    onEdit = { send(ListTablesViewModel.UIEvent.OnEdit(item)) },
                    onDelete = { send(ListTablesViewModel.UIEvent.OnDelete(item)) },
                ) {
                    TableItem(item, uiState.listMode, backgroundColor)
                }
            }
        }
    }
}

@Composable
private fun TableItem (
    table: Table,
    mode : ListMode,
    backgroundColor : Color,
) {
    val colors : ListItemColors = ListItemDefaults.colors(
        containerColor = backgroundColor
    )
    ListItem(
        modifier = Modifier.fillMaxWidth(),
        colors = colors,
        content = {
            Row (
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(table.tableName)
                Text(pluralStringResource(id = R.plurals.seats, table.seatCount, table.seatCount))
                Spacer(modifier = Modifier.weight(1f))
                ManagementStateText(table.management, mode)
            }
        },
    )
}
