package fr.uha.hassenforder.easy.waiter.ui.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.work.WorkInfo
import fr.uha.hassenforder.easy.android.ui.UIConverter
import fr.uha.hassenforder.easy.waiter.R
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId

@Composable
fun WorkInfosField(infos : List<WorkInfo>) {
    LazyColumn (
        modifier = Modifier.fillMaxWidth()
    ) {
        if (infos.isEmpty()) item {
            Text(stringResource(R.string.workinfo_no_value))
        }
        items(infos, key = { it.id }) {
            WorkInfoField(it)
        }
    }
}

@Composable
private fun WorkInfoField(info : WorkInfo) {
    val scrollState = rememberLazyListState()
    LazyRow(
        modifier = Modifier.fillMaxWidth(),
        state = scrollState,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        item {
            Text(stringArrayResource(R.array.workinfo_stateValues)[info.state.ordinal])
        }
        if (info.nextScheduleTimeMillis != Long.MAX_VALUE) {
            val day = LocalDateTime.ofInstant(Instant.ofEpochMilli(info.nextScheduleTimeMillis), ZoneId.systemDefault())
            item {
                Text(UIConverter.convert(day))
            }
        }
        items (info.tags.filterNot { it.startsWith("fr.uha.hassenforder") }.toList()) {
            Text (it)
        }
    }
}
