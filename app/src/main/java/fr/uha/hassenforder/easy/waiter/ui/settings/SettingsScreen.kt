package fr.uha.hassenforder.easy.waiter.ui.settings

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import fr.uha.hassenforder.easy.android.ui.app.AppTopBar
import fr.uha.hassenforder.easy.android.ui.app.UITitle
import fr.uha.hassenforder.easy.waiter.R

@Composable
fun SettingsScreen(
    vm: SettingsViewModel = hiltViewModel(),
) {
    Scaffold(
        topBar = { AppTopBar(UITitle(screenNameId = R.string.title_settings), { vm.send(SettingsViewModel.UIEvent.OnBack) }) },
    ) { innerPadding ->
        Column(modifier = Modifier.padding(innerPadding).padding(horizontal = 16.dp)) {
            Text(stringResource(id = R.string.database))
            HorizontalDivider(thickness = 2.dp)
            Row(modifier = Modifier.fillMaxWidth()) {
                Button(onClick = { vm.send(SettingsViewModel.UIEvent.OnClearDatabase) }, modifier = Modifier.weight(1.0F)) {
                    Text(stringResource(id = R.string.clear))
                }
            }
            Text(stringResource(id = R.string.categories), modifier = Modifier.padding(top = 4.dp))
            HorizontalDivider(thickness = 2.dp)
            Row(modifier = Modifier.fillMaxWidth()) {
                Button(onClick = { vm.send(SettingsViewModel.UIEvent.OnPopulateCategories(1)) }, modifier = Modifier.weight(1.0F)) {
                    Text(stringResource(id = R.string.small))
                }
                Button(onClick = { vm.send(SettingsViewModel.UIEvent.OnPopulateCategories(2)) }, modifier = Modifier.weight(1.0F)) {
                    Text(stringResource(id = R.string.full))
                }
                Button(
                    onClick = { vm.send(SettingsViewModel.UIEvent.OnEditCategories) },
                    modifier = Modifier.weight(1.0F)
                ) {
                    Text(stringResource(id = R.string.edit))
                }
            }
            Text(stringResource(id = R.string.tables), modifier = Modifier.padding(top = 4.dp))
            HorizontalDivider(thickness = 2.dp)
            Row(modifier = Modifier.fillMaxWidth()) {
                Button(onClick = { vm.send(SettingsViewModel.UIEvent.OnPopulateTables) }, modifier = Modifier.weight(1.0F)) {
                    Text(stringResource(id = R.string.populate))
                }
                Button(
                    onClick = { vm.send(SettingsViewModel.UIEvent.OnEditTables) },
                    modifier = Modifier.weight(1.0F)
                ) {
                    Text(stringResource(id = R.string.edit))
                }
            }
        }
    }
}