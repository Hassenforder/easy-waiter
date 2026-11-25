package fr.uha.hassenforder.easy.waiter.ui.categories

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Clear
import androidx.compose.material.icons.outlined.CopyAll
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.HourglassBottom
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.Translate
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import fr.uha.hassenforder.easy.android.icons.Empty
import fr.uha.hassenforder.easy.android.ui.screen.StateScreen
import fr.uha.hassenforder.easy.android.ui.app.AppTopBar
import fr.uha.hassenforder.easy.android.ui.field.text.Text
import fr.uha.hassenforder.easy.waiter.R
import fr.uha.hassenforder.easy.waiter.model.CCAType
import fr.uha.hassenforder.easy.waiter.ui.CategoryTree
import fr.uha.hassenforder.easy.waiter.ui.FetchState

@Composable
fun TreeCategoriesScreen (
    vm: TreeCategoriesViewModel = hiltViewModel(),
) {
    val uiState by vm.uiState.collectAsStateWithLifecycle()
    val defaultDocumentName = stringResource(id = R.string.title_categories)

    LaunchedEffect(Unit) {
        vm.uiTitleBuilder.setScreenNameId(R.string.title_tree)
        vm.uiTitleBuilder.setDefaultDocumentName(defaultDocumentName)
        vm.loadRoot(R.string.category_order)
    }

    StateScreen(uiState) {
        SuccessTreeScreen(it, { vm.send(it) })
    }

}

private enum class NodeAction {
    EXPAND,
    COLLAPSE,
    NOTHING,
}

private fun buildViewable(categories: CategoryTree, nodeStates: Map<Long, NodeState>): List<CategoryTree> {
    val result = mutableListOf<CategoryTree>()
    result.add(categories)
    when (nodeStates[categories.element.category.cid]) {
        NodeState.EXPANDED ->
            result.addAll(categories.children.flatMap { buildViewable(it, nodeStates) })
        NodeState.EXPANDING ->
            result.addAll(categories.children.flatMap { buildViewable(it, nodeStates) })
        NodeState.COLLAPSED -> {}
        NodeState.LEAF -> {}
        null -> { }
    }
    return result
}

@Composable
private fun SuccessTreeScreen(
    uiState: TreeCategoriesViewModel.UIState,
    send: (TreeCategoriesViewModel.UIEvent) -> Unit,
) {
    val viewable = buildViewable (uiState.categories, uiState.nodeStates)

    val scrollState = rememberLazyListState()
    Scaffold(
        topBar = { AppTopBar( uiState.uiTitle, { send(TreeCategoriesViewModel.UIEvent.OnBack) } ) },
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier.padding(innerPadding),
            state = scrollState
        ) {
            items(
                viewable,
                key = { it.element.association.key }
            ) {
                TreeItem (it, uiState.nodeStates[it.element.category.cid], send = send )
            }
        }
    }
}

@Composable
private fun TreeItem (
    category: CategoryTree,
    state : NodeState?,
    send: (TreeCategoriesViewModel.UIEvent) -> Unit
) {
    Row (
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp, vertical = 4.dp),
        verticalAlignment= Alignment.CenterVertically
    ) {
        val stateIcon = when(state) {
            NodeState.EXPANDED -> Icons.Outlined.KeyboardArrowDown
            NodeState.EXPANDING -> Icons.Outlined.HourglassBottom
            NodeState.COLLAPSED -> Icons.AutoMirrored.Outlined.KeyboardArrowRight
            NodeState.LEAF -> Icons.Empty
            else -> Icons.AutoMirrored.Outlined.KeyboardArrowRight
        }
        val iconAction = when(state) {
            NodeState.EXPANDED -> NodeAction.COLLAPSE
            NodeState.EXPANDING -> NodeAction.NOTHING
            NodeState.COLLAPSED -> NodeAction.EXPAND
            NodeState.LEAF -> NodeAction.NOTHING
            else -> NodeAction.EXPAND
        }
        Icon(
            rememberVectorPainter(stateIcon),
            contentDescription = null,
            modifier = Modifier
                .padding(start=(category.level*8).dp)
                .clickable(enabled = iconAction != NodeAction.NOTHING) {
                    when (iconAction) {
                        NodeAction.EXPAND -> send (TreeCategoriesViewModel.UIEvent.OnExpand(category))
                        NodeAction.COLLAPSE -> send (TreeCategoriesViewModel.UIEvent.OnCollapse(category))
                        else -> { }
                    }
                }
        )
        if (category.element.category.label.isTranslatable()) {
            Icon(rememberVectorPainter(Icons.Outlined.Translate), contentDescription = null, modifier = Modifier.padding(horizontal = 8.dp))
        } else {
            Box (modifier = Modifier.padding(horizontal = 8.dp)) {
                Icon(rememberVectorPainter(Icons.Outlined.Translate), contentDescription = null, tint = Color.Gray)
                Icon(rememberVectorPainter(Icons.Outlined.Clear), contentDescription = null, tint = Color.Red)
            }
        }
        Text(stringArrayResource(R.array.indicator_category_types)[category.element.association.type.ordinal])
        if (category.element.association.type != CCAType.PRICE) {
            Text(
                value = category.element.category.label,
                modifier = Modifier.weight(1.0F),
                hidden = category.element.category.hidden,
            )
        } else {
            Text(
                text = category.element.category.price.toString(),
                modifier = Modifier.weight(1.0F),
            )
        }
        val tintEnabled = MaterialTheme.colorScheme.onSurface
        val tintDisabled = MaterialTheme.colorScheme.onSurface.copy(0.5F)
        val editEnabled = category.level != 0
        val deleteEnabled = category.level != 0 && category.fetched == FetchState.FETCHED
        Icon(
            rememberVectorPainter(Icons.Outlined.Edit),
            contentDescription = null,
            modifier = Modifier
                .padding(horizontal = 4.dp)
                .clickable(enabled = editEnabled) { send (TreeCategoriesViewModel.UIEvent.OnEdit(category)) },
            tint = if (editEnabled) tintEnabled else tintDisabled,
        )
        Icon(
            rememberVectorPainter(Icons.Outlined.CopyAll),
            contentDescription = null,
            modifier = Modifier
                .padding(horizontal = 4.dp)
                .clickable(enabled = editEnabled) { send (TreeCategoriesViewModel.UIEvent.OnClone(category)) },
            tint = if (editEnabled) tintEnabled else tintDisabled,
        )
        Icon(
            rememberVectorPainter(Icons.Outlined.Add),
            contentDescription = null,
            modifier = Modifier
                .padding(horizontal = 4.dp)
                .clickable(enabled = true) { send (TreeCategoriesViewModel.UIEvent.OnInsert(category)) },
            tint = tintEnabled,
        )
        Icon(
            rememberVectorPainter(Icons.Outlined.Delete),
            contentDescription = null,
            modifier = Modifier
                .padding(horizontal = 4.dp)
                .clickable(enabled = deleteEnabled) { send (TreeCategoriesViewModel.UIEvent.OnDelete(category)) },
            tint = if (deleteEnabled) tintEnabled else tintDisabled,
        )
    }
}
