package fr.uha.hassenforder.easy.waiter.ui.table

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringArrayResource
import fr.uha.hassenforder.easy.android.ui.DecoratorProperties
import fr.uha.hassenforder.easy.android.ui.app.AppTopBar
import fr.uha.hassenforder.easy.android.ui.field.spinner.OutlinedIntSpinnerField
import fr.uha.hassenforder.easy.android.ui.field.spinner.SpinnerProperties
import fr.uha.hassenforder.easy.android.ui.field.text.OutlinedTextField
import fr.uha.hassenforder.easy.android.ui.field.text.TextProperties
import fr.uha.hassenforder.easy.waiter.R

@Composable
fun SuccessTableScreen(
    uiState: TableViewModel.UIState,
    send: (TableViewModel.UIEvent) -> Unit,
) {
    Scaffold(
        topBar = { AppTopBar(uiState.uiTitle, { send(TableViewModel.UIEvent.OnBack) }) },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
        ) {
            OutlinedTextField(
                value = uiState.table.tableName,
                onValueChange = { send(TableViewModel.UIEvent.NameChanged(it)) },
                properties = TextProperties(),
                modifier = Modifier.fillMaxWidth(),
                decorator = DecoratorProperties(
                    labelId = R.string.name,
                    errorId = uiState.validation.name,
                    hintId = R.string.table_hint_name,
                ),
            )
            OutlinedIntSpinnerField(
                value = uiState.table.seatCount,
                onValueChange = { send(TableViewModel.UIEvent.SeatCountChanged(it)) },
                properties = SpinnerProperties(
                    optionLabels = stringArrayResource(id = R.array.seat_counts),
                    optionValues = stringArrayResource(id = R.array.seat_counts),
                ),
                modifier = Modifier.fillMaxWidth(),
                decorator = DecoratorProperties(
                    labelId = R.string.seatcount,
                    errorId = uiState.validation.seatCount,
                    hintId = R.string.table_hint_seatcount,
                ),
            )
        }
    }
}
