package fr.uha.hassenforder.easy.waiter.ui.order

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import fr.uha.hassenforder.easy.android.ui.screen.StateScreen
import fr.uha.hassenforder.easy.android.ui.app.AppTopBar
import fr.uha.hassenforder.easy.waiter.R
import java.time.Instant

@Composable
fun TakeOrderScreen(
    vm: TakeOrderViewModel = hiltViewModel(),
    tid : Long,
    nowDay : Instant,
) {
    val uiState by vm.uiState.collectAsStateWithLifecycle()
    val defaultDocumentName = stringResource(id = R.string.title_orders)

    LaunchedEffect(Unit) {
        vm.titleBuilder.setScreenNameId(sid = R.string.title_list)
        vm.titleBuilder.setDefaultDocumentName(defaultDocumentName)
        vm.takeOrder(tid, nowDay)
    }

    StateScreen(uiState) {
        SuccessTakeOrderScreen(it, { vm.send(it) })
    }

}

@Composable
private fun SuccessTakeOrderScreen(
    uiState : TakeOrderViewModel.UIState,
    send: (TakeOrderViewModel.UIEvent) -> Unit,
) {
    Scaffold(
        topBar = { AppTopBar(uiState.uiTitle, { send(TakeOrderViewModel.UIEvent.OnBack) }) },
    ) { innerPadding ->
        Column(
            modifier = Modifier.padding(innerPadding),
        ) {
            if (uiState.categories == null) {
                Text("not yet loaded")
            } else {
                TabbedMealScreen(uiState = uiState, send = send)
            }
        }
    }
}