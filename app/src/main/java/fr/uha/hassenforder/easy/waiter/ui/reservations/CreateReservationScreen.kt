package fr.uha.hassenforder.easy.waiter.ui.reservations

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import fr.uha.hassenforder.easy.android.ui.screen.StateScreen
import fr.uha.hassenforder.easy.waiter.R
import fr.uha.hassenforder.easy.waiter.model.Reservation
import fr.uha.hassenforder.easy.waiter.model.ReservationMode
import java.time.Instant

@Composable
fun CreateReservationScreen (
    vm: ReservationViewModel = hiltViewModel(),
    tableId : Long,
    day : Instant,
) {
    val uiState by vm.uiState.collectAsStateWithLifecycle()
    val defaultDocumentName = stringResource(id = R.string.title_reservation)

    LaunchedEffect(Unit) {
        vm.uiTitleBuilder.setScreenNameId(R.string.title_create)
        vm.uiTitleBuilder.setDefaultDocumentName(defaultDocumentName)
        val reservation = Reservation (0, tableId, ReservationMode.INPLACE,"", day, 1)
        vm.create(reservation)
    }

    StateScreen(uiState) {
        SuccessReservationScreen(it, { vm.send(it) } )
    }

}
