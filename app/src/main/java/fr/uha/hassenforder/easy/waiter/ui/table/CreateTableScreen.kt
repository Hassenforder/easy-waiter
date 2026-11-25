package fr.uha.hassenforder.easy.waiter.ui.table

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import fr.uha.hassenforder.easy.android.database.model.ManagementState
import fr.uha.hassenforder.easy.android.ui.screen.StateScreen
import fr.uha.hassenforder.easy.waiter.R
import fr.uha.hassenforder.easy.waiter.model.Table

@Composable
fun CreateTableScreen (
    vm: TableViewModel = hiltViewModel(),
) {
    val uiState by vm.uiState.collectAsStateWithLifecycle()
    val defaultDocumentName = stringResource(id = R.string.title_table)

    LaunchedEffect(Unit) {
        vm.uiTitleBuilder.setScreenNameId(R.string.title_create)
        vm.uiTitleBuilder.setDefaultDocumentName(defaultDocumentName)
        val table = Table (management = ManagementState.CREATED, tableName="", seatCount = 1)
        vm.create(table)
    }

    StateScreen(state = uiState) {
        SuccessTableScreen(it, { vm.send(it) })
    }

}
