package fr.uha.hassenforder.easy.waiter.ui.settings

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import fr.uha.hassenforder.easy.android.ui.app.AppTopBar
import fr.uha.hassenforder.easy.android.ui.app.UITitle
import fr.uha.hassenforder.easy.android.ui.screen.StateScreen
import fr.uha.hassenforder.easy.waiter.R

@Composable
fun SettingsScreen(
    vm: SettingsViewModel = hiltViewModel(),
) {
    val uiState by vm.uiState.collectAsStateWithLifecycle()

    StateScreen(uiState) {
        SettingsScreenInternal(it, vm::send)
    }
}

@Composable
private fun SettingsScreenInternal (
    uiState : SettingsViewModel.UIState,
    send : (SettingsViewModel.UIEvent) -> Unit
) {
    Scaffold(
        topBar = { AppTopBar(UITitle(screenNameId = R.string.title_settings), { send(SettingsViewModel.UIEvent.OnBack) }) },
    ) { innerPadding ->
        Column(modifier = Modifier.padding(innerPadding).padding(horizontal = 16.dp)) {
            DatabaseField(uiState, send)
            CategoriesField (uiState, send)
            TablesField(uiState, send)
            WorkersField(uiState, send)
        }
    }
}

@Composable
private fun DatabaseField (
    uiState : SettingsViewModel.UIState,
    send : (SettingsViewModel.UIEvent) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(stringResource(id = R.string.database))
        HorizontalDivider(thickness = 2.dp)
        Row(modifier = Modifier.fillMaxWidth()) {
            Button(onClick = { send(SettingsViewModel.UIEvent.OnClearDatabase) }, modifier = Modifier.weight(1.0F)) {
                Text(stringResource(id = R.string.clear))
            }
        }
    }
}

@Composable
private fun CategoriesField (
    uiState : SettingsViewModel.UIState,
    send : (SettingsViewModel.UIEvent) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(stringResource(id = R.string.categories), modifier = Modifier.padding(top = 4.dp))
        HorizontalDivider(thickness = 2.dp)
        Row(modifier = Modifier.fillMaxWidth()) {
            Button(onClick = { send(SettingsViewModel.UIEvent.OnPopulateCategories(1)) }, modifier = Modifier.weight(1.0F)) {
                Text(stringResource(id = R.string.small))
            }
            Button(onClick = { send(SettingsViewModel.UIEvent.OnPopulateCategories(2)) }, modifier = Modifier.weight(1.0F)) {
                Text(stringResource(id = R.string.full))
            }
            Button(
                onClick = { send(SettingsViewModel.UIEvent.OnEditCategories) },
                modifier = Modifier.weight(1.0F)
            ) {
                Text(stringResource(id = R.string.edit))
            }
        }
    }

}

@Composable
private fun TablesField (
    uiState : SettingsViewModel.UIState,
    send : (SettingsViewModel.UIEvent) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(stringResource(id = R.string.tables), modifier = Modifier.padding(top = 4.dp))
        HorizontalDivider(thickness = 2.dp)
        Row(modifier = Modifier.fillMaxWidth()) {
            Button(onClick = { send(SettingsViewModel.UIEvent.OnPopulateTables) }, modifier = Modifier.weight(1.0F)) {
                Text(stringResource(id = R.string.populate))
            }
            Button(
                onClick = { send(SettingsViewModel.UIEvent.OnEditTables) },
                modifier = Modifier.weight(1.0F)
            ) {
                Text(stringResource(id = R.string.edit))
            }
        }
    }
}

@Composable
private fun WorkersField (
    uiState : SettingsViewModel.UIState,
    send : (SettingsViewModel.UIEvent) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(stringResource(id = R.string.workers))
        HorizontalDivider(thickness = 2.dp)
        WorkInfosField(uiState.jobsInfo)
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Button(onClick = { send(SettingsViewModel.UIEvent.OnJobCancel) }) {
                Text(stringResource(id = R.string.cancel))
            }
            Spacer(modifier = Modifier.weight(1f))
            Button(onClick = { send(SettingsViewModel.UIEvent.OnCancelAll) }) {
                Text(stringResource(id = R.string.cancel_all))
            }
        }
    }
}
