package fr.uha.hassenforder.easy.waiter.ui.categories

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import fr.uha.hassenforder.easy.android.ui.screen.StateScreen
import fr.uha.hassenforder.easy.waiter.R

@Composable
fun EditCategoryScreen (
    vm: CategoryViewModel = hiltViewModel(),
    pid : Long, // parentId of the category
    cid : Long, // Id of the category
) {
    val uiState by vm.uiState.collectAsStateWithLifecycle()
    val defaultDocumentName = stringResource(id = R.string.title_category)

    LaunchedEffect(Unit) {
        vm.uiTitleBuilder.setScreenNameId(R.string.title_edit)
        vm.uiTitleBuilder.setDefaultDocumentName(defaultDocumentName)
        vm.setPrefix("category_order_")
        vm.edit(cid, pid)
    }

    StateScreen(uiState) {
        SuccessCategoryScreen(it, { vm.send(it) })
    }

}
