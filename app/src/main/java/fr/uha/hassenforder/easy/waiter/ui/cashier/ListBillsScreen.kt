package fr.uha.hassenforder.easy.waiter.ui.cashier

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AllInclusive
import androidx.compose.material.icons.outlined.Hardware
import androidx.compose.material.icons.outlined.Paid
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import fr.uha.hassenforder.easy.android.ui.DecoratorProperties
import fr.uha.hassenforder.easy.android.ui.screen.StateScreen
import fr.uha.hassenforder.easy.android.ui.app.AppMenuEntry
import fr.uha.hassenforder.easy.android.ui.app.AppTopBar
import fr.uha.hassenforder.easy.android.ui.app.appMenuEntriesBuilder
import fr.uha.hassenforder.easy.android.ui.field.date.ActionOneDayLess
import fr.uha.hassenforder.easy.android.ui.field.date.ActionOneDayMore
import fr.uha.hassenforder.easy.android.ui.field.date.OutlinedInstantField
import fr.uha.hassenforder.easy.waiter.R
import fr.uha.hassenforder.easy.waiter.ui.line.ListLinesProperties
import fr.uha.hassenforder.easy.waiter.ui.line.ListLinesScreen

@Composable
fun ListBillsScreen(
    vm: ListBillsViewModel = hiltViewModel(),
) {
    val uiState by vm.uiState.collectAsStateWithLifecycle()
    val defaultDocumentName = stringResource(id = R.string.title_bills)

    LaunchedEffect(Unit) {
        vm.titleBuilder.setScreenNameId(sid = R.string.title_list)
        vm.titleBuilder.setDefaultDocumentName(defaultDocumentName)
    }

    StateScreen(uiState) {
        SuccessListScreen(it, { vm.send(it) } )
    }

}

@Composable
private fun SuccessListScreen(
    uiState : ListBillsViewModel.UIState,
    send: (ListBillsViewModel.UIEvent) -> Unit,
) {
    val daySelectors = appMenuEntriesBuilder(
        selected = uiState.daySelector,
        itemValues = ListBillsViewModel.DaySelector.entries.toTypedArray(),
        itemLabels = stringArrayResource(R.array.day_selector),
        onChange = { send(ListBillsViewModel.UIEvent.OnDayChanged(it)) }
    )
    val kindSelectors = appMenuEntriesBuilder(
        selected = uiState.kind,
        itemValues = ListBillsViewModel.Kind.entries.toTypedArray(),
        itemIcons = arrayOf(Icons.Filled.AllInclusive, Icons.Outlined.Hardware, Icons.Outlined.Paid, Icons.Outlined.Paid),
        onChange = { send(ListBillsViewModel.UIEvent.OnKindChanged(it)) }
    )
    val menuEntries = daySelectors + kindSelectors

    Scaffold(
        topBar = { AppTopBar(uiTitle = uiState.uiTitle, { send(ListBillsViewModel.UIEvent.OnBack) }, menuEntries) },
    ) { innerPadding ->
        Column(
            modifier = Modifier.padding(innerPadding)
        ) {
            if (uiState.daySelector == ListBillsViewModel.DaySelector.SELECTOR) {
                OutlinedInstantField(
                    value = uiState.nowDay,
                    onValueChange = { send(ListBillsViewModel.UIEvent.OnNowChanged(it)) },
                    decorator = DecoratorProperties(
                        labelId = R.string.now_in_day,
                        hintId = R.string.order_hint_nowday,
                    ),
                    trailing = {
                        ActionOneDayLess()
                        ActionOneDayMore()
                    }
                )
            }
            ListLinesScreen(
                lines = uiState.bills,
                day = uiState.nowDay,
                properties = ListLinesProperties(ListLinesProperties.Initial.INITIAL_CLOSED),
                onProcessLines = { oid, _ -> send(ListBillsViewModel.UIEvent.OnValidateOrder(oid)) },
            )
        }
    }
}