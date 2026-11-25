package fr.uha.hassenforder.easy.waiter.ui.workplaces

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AllInclusive
import androidx.compose.material.icons.filled.Done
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
import fr.uha.hassenforder.easy.waiter.ui.cashier.ListBillsViewModel

@Composable
fun ListWorkplacesScreen(
    vm: WorkplacesViewModel = hiltViewModel(),
) {
    val uiState by vm.uiState.collectAsStateWithLifecycle()
    val defaultDocumentName = stringResource(id = R.string.title_workplaces)

    LaunchedEffect(Unit) {
        vm.titleBuilder.setScreenNameId(sid = R.string.title_list)
        vm.titleBuilder.setDefaultDocumentName(defaultDocumentName)
    }

    StateScreen(uiState) {
        SuccessWorkplacesScreen(it, { vm.send(it) })
    }

}

@Composable
private fun SuccessWorkplacesScreen(
    uiState: WorkplacesViewModel.UIState,
    send : (WorkplacesViewModel.UIEvent) -> Unit
) {
    val daySelectors = appMenuEntriesBuilder(
        selected = uiState.daySelector,
        itemValues = WorkplacesViewModel.DaySelector.entries.toTypedArray(),
        itemLabels = stringArrayResource(R.array.day_selector),
        onChange = { send(WorkplacesViewModel.UIEvent.OnDayChanged(it)) }
    )
    val kindSelectors = appMenuEntriesBuilder(
        selected = uiState.kind,
        itemValues = WorkplacesViewModel.Kind.entries.toTypedArray(),
        itemLabels = stringArrayResource(R.array.order_selector),
        onChange = { send(WorkplacesViewModel.UIEvent.OnKindChanged(it)) }
    )
    val menuEntries = daySelectors + kindSelectors

    Scaffold(
        topBar = { AppTopBar(uiTitle = uiState.uiTitle, { send(WorkplacesViewModel.UIEvent.OnBack) }, menuEntries) },
    ) { innerPadding ->
        Column(
            modifier = Modifier.padding(innerPadding)
        ) {
            if (uiState.daySelector == WorkplacesViewModel.DaySelector.SELECTOR) {
                OutlinedInstantField(
                    value = uiState.nowDay,
                    onValueChange = { send(WorkplacesViewModel.UIEvent.OnNowChanged(it)) },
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
            TabbedWorkplacesScreen(uiState, send )
        }
    }
}
