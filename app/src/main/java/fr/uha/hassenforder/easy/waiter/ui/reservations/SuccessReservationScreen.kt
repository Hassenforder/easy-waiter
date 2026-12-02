package fr.uha.hassenforder.easy.waiter.ui.reservations

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringArrayResource
import fr.uha.hassenforder.easy.android.ui.DecoratorProperties
import fr.uha.hassenforder.easy.android.ui.app.AppTopBar
import fr.uha.hassenforder.easy.android.ui.field.date.OutlinedInstantField
import fr.uha.hassenforder.easy.android.ui.field.spinner.OutlinedEnumSpinnerField
import fr.uha.hassenforder.easy.android.ui.field.spinner.OutlinedIntSpinnerField
import fr.uha.hassenforder.easy.android.ui.field.spinner.SpinnerProperties
import fr.uha.hassenforder.easy.android.ui.field.text.OutlinedIntField
import fr.uha.hassenforder.easy.android.ui.field.text.OutlinedTextField
import fr.uha.hassenforder.easy.android.ui.field.text.TextProperties
import fr.uha.hassenforder.easy.waiter.R
import fr.uha.hassenforder.easy.waiter.model.Reservation
import fr.uha.hassenforder.easy.waiter.model.ReservationMode
import fr.uha.hassenforder.easy.waiter.model.ReservationMode.BY_FORM
import fr.uha.hassenforder.easy.waiter.model.ReservationMode.BY_MAIL
import fr.uha.hassenforder.easy.waiter.model.ReservationMode.BY_PHONE
import fr.uha.hassenforder.easy.waiter.model.ReservationMode.BY_TEXT
import fr.uha.hassenforder.easy.waiter.model.ReservationMode.INPLACE

@Composable
fun SuccessReservationScreen(
    uiState: ReservationViewModel.UIState,
    send: (ReservationViewModel.UIEvent) -> Unit,
) {
    Scaffold(
        topBar = { AppTopBar(uiState.uiTitle, { send(ReservationViewModel.UIEvent.OnBack) }) },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
        ) {
            OutlinedEnumSpinnerField(
                value = uiState.table.reservation?.mode ?: ReservationMode.NOT,
                onValueChange = { send(ReservationViewModel.UIEvent.ModeChanged(it)) },
                properties = SpinnerProperties(
                    converter = { ReservationMode.valueOf(it)},
                    optionValues = remember { arrayOf(INPLACE, BY_MAIL, BY_FORM, BY_PHONE, BY_TEXT) },
                    optionLabels = stringArrayResource(id = R.array.reservation_modes),
                ),
                modifier = Modifier.fillMaxWidth(),
                decorator = DecoratorProperties(
                    labelId = R.string.reservation_mode,
                    errorId = uiState.validation.mode,
                    hintId = R.string.reservation_hint_mode,
                ),
            )
            OutlinedTextField(
                value = uiState.table.reservation?.customerName,
                onValueChange = { send(ReservationViewModel.UIEvent.CustomerNameChanged(it)) },
                properties = TextProperties(),
                modifier = Modifier.fillMaxWidth(),
                decorator = DecoratorProperties(
                    labelId = R.string.name,
                    errorId = uiState.validation.customerName,
                    hintId = R.string.reservation_hint_name,
                ),
            )
            OutlinedInstantField(
                value = uiState.table.reservation?.day,
                onValueChange = null,
                decorator = DecoratorProperties(
                    labelId = R.string.reservation_day,
                    errorId = uiState.validation.day,
                    hintId = R.string.reservation_hint_day,
                ),
            )
            OutlinedIntSpinnerField(
                value = uiState.table.reservation?.seats ?: 0,
                onValueChange = { send(ReservationViewModel.UIEvent.ReservationSeatCountChanged(it)) },
                properties = SpinnerProperties(
                    optionLabels = stringArrayResource(id = R.array.seat_counts),
                    optionValues = stringArrayResource(id = R.array.seat_counts),
                ),
                modifier = Modifier.fillMaxWidth(),
                decorator = DecoratorProperties(
                    labelId = R.string.reservation_seatcount,
                    errorId = uiState.validation.reservationSeatCount,
                    hintId = R.string.table_hint_seatcount,
                ),
            )
            OutlinedTextField(
                value = uiState.table.table.tableName,
                onValueChange = null,
                properties = TextProperties(),
                modifier = Modifier.fillMaxWidth(),
                decorator = DecoratorProperties(
                    labelId = R.string.table_name,
                    errorId = uiState.validation.tableName
                ),
            )
            OutlinedIntField(
                value = uiState.table.table.seatCount,
                onValueChange = null,
                modifier = Modifier.fillMaxWidth(),
                decorator = DecoratorProperties(
                    labelId = R.string.table_seatcount,
                    errorId = uiState.validation.tableSeatCount,
                ),
            )
        }
    }
}