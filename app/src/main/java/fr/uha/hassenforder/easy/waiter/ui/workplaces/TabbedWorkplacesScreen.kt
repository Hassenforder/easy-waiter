package fr.uha.hassenforder.easy.waiter.ui.workplaces

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.SecondaryScrollableTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import fr.uha.hassenforder.easy.android.flow.Result
import fr.uha.hassenforder.easy.android.ui.screen.StateScreen
import fr.uha.hassenforder.easy.android.ui.field.text.Text
import fr.uha.hassenforder.easy.waiter.R
import fr.uha.hassenforder.easy.waiter.ui.line.ListLinesProperties
import fr.uha.hassenforder.easy.waiter.ui.line.ListLinesScreen
import kotlinx.coroutines.launch

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun TabbedWorkplacesScreen(
    uiState : WorkplacesViewModel.UIState,
    send: (WorkplacesViewModel.UIEvent) -> Unit,
) {
    val pagerState = rememberPagerState(
        initialPage = 0,
        initialPageOffsetFraction = 0f,
        pageCount = { uiState.workplaces.size + 1 }
    )

    val coroutineScope = rememberCoroutineScope()

    SecondaryScrollableTabRow(
        selectedTabIndex = pagerState.currentPage,
        edgePadding = 20.dp
    ) {
        Tab(
            selected = 0 == pagerState.currentPage,
            onClick = {
                send(WorkplacesViewModel.UIEvent.OnSelectAll)
                coroutineScope.launch {
                    pagerState.animateScrollToPage(0)
                }
            },
            text = { Text(stringResource(id = R.string.all)) },
        )
        uiState.workplaces.forEachIndexed { index, item ->
            Tab(
                selected = index + 1 == pagerState.currentPage,
                onClick = {
                    send(WorkplacesViewModel.UIEvent.OnSelectWorkplace(item.cid))
                    coroutineScope.launch {
                        pagerState.animateScrollToPage(index + 1)
                    }
                },
                text = { Text(value = item.label) },
            )
        }
    }
    HorizontalPager(
        state = pagerState,
        pageSpacing = 1.dp
    ) {
        val linesStateIndex = if (it == 0) 0 else uiState.workplaces[it - 1].cid
        val uiLineState = uiState.mapLines[linesStateIndex] ?: Result.Loading()
        StateScreen(uiLineState) {
            ListLinesScreen(
                lines = it,
                day = uiState.nowDay,
                properties = ListLinesProperties(if (linesStateIndex == 0L) ListLinesProperties.Initial.INITIAL_CLOSED else ListLinesProperties.Initial.INITIAL_OPENED),
                onCancelLine = { send(WorkplacesViewModel.UIEvent.OnCancelLine(it)) },
                onProcessOrder = { _, list -> send(WorkplacesViewModel.UIEvent.OnDeliverLines(list)) },
            )
        }
    }
}
